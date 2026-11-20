package com.example.cloud

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.CertificateRecordEntity
import com.example.data.local.CourseEnrollmentEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.UserPreferences
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.model.ThemeMode
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

interface CloudSyncGateway {
    suspend fun fetchAccountSnapshot(uid: String): Result<CloudAccountSnapshot>
    suspend fun upsertUserProfile(uid: String, prefs: UserPreferences): Result<Unit>
    suspend fun upsertLessonProgress(uid: String, progress: LessonProgressEntity): Result<Unit>
    suspend fun upsertCourseEnrollment(uid: String, enrollment: CourseEnrollmentEntity): Result<Unit>
    suspend fun deleteCourseEnrollment(uid: String, courseId: String): Result<Unit>
    suspend fun upsertDailyActivity(uid: String, activity: DailyActivityEntity): Result<Unit>
    suspend fun upsertCertificate(uid: String, certificate: CertificateRecordEntity): Result<Unit>
    suspend fun deleteAllCloudUserData(uid: String): Result<Unit>
}

object NoOpCloudSyncGateway : CloudSyncGateway {
    override suspend fun fetchAccountSnapshot(uid: String): Result<CloudAccountSnapshot> =
        Result.success(CloudAccountSnapshot(null, emptyList(), emptyList(), emptyList(), emptyList()))

    override suspend fun upsertUserProfile(uid: String, prefs: UserPreferences): Result<Unit> = Result.success(Unit)
    override suspend fun upsertLessonProgress(uid: String, progress: LessonProgressEntity): Result<Unit> = Result.success(Unit)
    override suspend fun upsertCourseEnrollment(uid: String, enrollment: CourseEnrollmentEntity): Result<Unit> = Result.success(Unit)
    override suspend fun deleteCourseEnrollment(uid: String, courseId: String): Result<Unit> = Result.success(Unit)
    override suspend fun upsertDailyActivity(uid: String, activity: DailyActivityEntity): Result<Unit> = Result.success(Unit)
    override suspend fun upsertCertificate(uid: String, certificate: CertificateRecordEntity): Result<Unit> = Result.success(Unit)
    override suspend fun deleteAllCloudUserData(uid: String): Result<Unit> = Result.success(Unit)
}

internal interface AuthoritativeUpsertRunner {
    suspend fun upsert(
        db: FirebaseFirestore,
        docRef: DocumentReference,
        createFields: Map<String, Any>,
        updateFields: Map<String, Any>
    )
}

internal object RealFirestoreTransactionRunner : AuthoritativeUpsertRunner {
    override suspend fun upsert(
        db: FirebaseFirestore,
        docRef: DocumentReference,
        createFields: Map<String, Any>,
        updateFields: Map<String, Any>
    ) {
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            if (snapshot.exists()) {
                transaction.update(docRef, updateFields)
            } else {
                transaction.set(docRef, createFields)
            }
            null
        }.await()
    }
}

class FirestoreSyncRepository internal constructor(
    private val appContext: Context,
    private val firestoreOverride: FirebaseFirestore? = null,
    private val authOverride: FirebaseAuth? = null,
    private val ownerUidOverride: (() -> String?)? = null,
    private val transactionRunner: AuthoritativeUpsertRunner = RealFirestoreTransactionRunner,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : CloudSyncGateway {

    constructor(appContext: Context) : this(
        appContext = appContext,
        firestoreOverride = null,
        authOverride = null,
        ownerUidOverride = null,
        transactionRunner = RealFirestoreTransactionRunner,
        ioDispatcher = Dispatchers.IO
    )

    private val writeMutex = Mutex()

    private fun getFirestore(): FirebaseFirestore? {
        firestoreOverride?.let { return it }
        return try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            if (FirebaseApp.getApps(appContext).isEmpty()) return null
            val dbId = appContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId)
        } catch (e: Exception) {
            Log.w(TAG, "Firestore unavailable: ${e.message}")
            null
        }
    }

    private fun getAuth(): FirebaseAuth? {
        authOverride?.let { return it }
        return try {
            if (FirebaseApp.getApps(appContext).isEmpty()) null else FirebaseAuth.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    private fun isActiveAuthenticatedOwner(uid: String): Boolean {
        val currentUid = ownerUidOverride?.invoke() ?: getAuth()?.currentUser?.uid ?: return false
        return uid.isNotBlank() && currentUid == uid
    }

    override suspend fun fetchAccountSnapshot(uid: String): Result<CloudAccountSnapshot> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) {
            return@withContext Result.failure(IllegalStateException("Unauthenticated cloud read blocked."))
        }
        val db = getFirestore()
            ?: return@withContext Result.failure(IllegalStateException("Cloud Firestore is not initialized."))
        val userDocPath = "users/$uid"
        try {
            val userDocRef = db.collection("users").document(uid)
            val (profileSnap, progressDocs, enrollDocs, activityDocs, certDocs) = coroutineScope {
                val profileDeferred = async { userDocRef.get().await() }
                val progressDeferred = async { userDocRef.collection("lesson_progress").get().await() }
                val enrollDeferred = async { userDocRef.collection("course_enrollments").get().await() }
                val activityDeferred = async { userDocRef.collection("daily_activity").get().await() }
                val certDeferred = async { userDocRef.collection("certificates").get().await() }
                Tuple5(
                    profileDeferred.await(),
                    progressDeferred.await(),
                    enrollDeferred.await(),
                    activityDeferred.await(),
                    certDeferred.await()
                )
            }

            val profile = if (profileSnap.exists()) parseProfile(profileSnap, uid) else null

            val lessonProgress = progressDocs.documents.mapNotNull { doc ->
                CloudLessonProgressRecord(
                    lessonId = doc.id,
                    subjectId = doc.getString("subjectId") ?: return@mapNotNull null,
                    completed = doc.getBoolean("completed") ?: false,
                    bookmarked = doc.getBoolean("bookmarked") ?: false,
                    bestQuizScore = (doc.getLong("bestQuizScore") ?: 0L).toInt().coerceIn(0, 20),
                    quizTotalQuestions = (doc.getLong("quizTotalQuestions") ?: 0L).toInt().coerceIn(0, 20),
                    lastOpenedAtMs = (doc.getLong("lastOpenedAtMs") ?: 0L).coerceAtLeast(0L)
                )
            }

            val enrollments = enrollDocs.documents.map { doc ->
                CloudCourseEnrollmentRecord(
                    courseId = doc.id,
                    enrolledAtMs = (doc.getLong("enrolledAtMs") ?: 0L).coerceAtLeast(0L),
                    lastAccessedAtMs = (doc.getLong("lastAccessedAtMs") ?: 0L).coerceAtLeast(0L)
                )
            }

            val activities = activityDocs.documents.map { doc ->
                CloudDailyActivityRecord(
                    dateKey = doc.id,
                    lessonsCompleted = (doc.getLong("lessonsCompleted") ?: 0L).toInt().coerceAtLeast(0),
                    quizzesCompleted = (doc.getLong("quizzesCompleted") ?: 0L).toInt().coerceAtLeast(0),
                    challengesCompleted = (doc.getLong("challengesCompleted") ?: 0L).toInt().coerceAtLeast(0),
                    xpEarned = (doc.getLong("xpEarned") ?: 0L).toInt().coerceAtLeast(0),
                    minutesStudied = (doc.getLong("minutesStudied") ?: 0L).toInt().coerceAtLeast(0)
                )
            }

            val certificates = certDocs.documents.mapNotNull { doc ->
                CloudCertificateRecord(
                    courseId = doc.id,
                    certificateCode = doc.getString("certificateCode") ?: return@mapNotNull null,
                    learnerName = doc.getString("learnerName") ?: "Learner",
                    courseTitle = doc.getString("courseTitle") ?: return@mapNotNull null,
                    averageScorePercent = (doc.getLong("averageScorePercent") ?: 0L).toInt().coerceIn(0, 100),
                    issuedAtMs = (doc.getLong("issuedAtMs") ?: 0L).coerceAtLeast(0L)
                )
            }

            Result.success(
                CloudAccountSnapshot(
                    profile = profile,
                    lessonProgress = lessonProgress,
                    courseEnrollments = enrollments,
                    dailyActivity = activities,
                    certificates = certificates
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, userDocPath, getAuth())
            Result.failure(e)
        }
    }

    private fun parseProfile(snap: DocumentSnapshot, uid: String): CloudUserProfileData? {
        val name = snap.getString("displayName")?.takeIf { it.isNotBlank() } ?: return null
        val langCode = snap.getString("preferredLanguage")
        val levelId = snap.getString("learningLevel")
        val audienceId = snap.getString("audienceGroup")
        val rawFavs = snap.get("favouriteSubjects") as? List<*>
        val favs = rawFavs?.mapNotNull { it as? String }?.toSet().orEmpty()
        val consent = snap.getBoolean("parentalConsentConfirmed") ?: false
        val largeText = snap.getBoolean("largeTextEnabled") ?: false
        val themeId = snap.getString("themeMode")
        val createdTs = snap.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val updatedTs = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return CloudUserProfileData(
            userId = uid,
            displayName = name,
            preferredLanguage = AppLanguage.fromCode(langCode),
            learningLevel = SkillLevel.entries.firstOrNull { it.id == levelId } ?: SkillLevel.BEGINNER,
            audienceGroup = AudienceGroup.fromId(audienceId),
            favouriteSubjects = favs,
            parentalConsentConfirmed = consent,
            largeTextEnabled = largeText,
            themeMode = ThemeMode.fromId(themeId),
            createdAtMs = createdTs?.toDate()?.time ?: 0L,
            updatedAtMs = updatedTs?.toDate()?.time ?: 0L
        )
    }

    override suspend fun upsertUserProfile(uid: String, prefs: UserPreferences): Result<Unit> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) return@withContext Result.failure(IllegalStateException("Unauthenticated write blocked."))
        val db = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        val path = "users/$uid"
        val effectiveConsent = if (prefs.audience == AudienceGroup.CHILDREN) {
            prefs.parentalConsentConfirmed
        } else {
            prefs.parentalConsentConfirmed
        }
        val effectiveAudience = if (prefs.audience == AudienceGroup.CHILDREN && !effectiveConsent) {
            // Firestore rules enforce parentalConsentConfirmed == true for 'children'
            AudienceGroup.ALL_AGES
        } else {
            prefs.audience
        }
        val validDisplayName = prefs.learnerName.trim().let {
            if (it.length < 2) "Learner" else it.take(40)
        }
        writeMutex.withLock {
            try {
                val docRef = db.collection("users").document(uid)
                val updateFields = mapOf<String, Any>(
                    "displayName" to validDisplayName,
                    "preferredLanguage" to prefs.language.code,
                    "learningLevel" to prefs.preferredLevel.id,
                    "audienceGroup" to effectiveAudience.id,
                    "favouriteSubjects" to prefs.favouriteSubjects.take(16),
                    "parentalConsentConfirmed" to effectiveConsent,
                    "largeTextEnabled" to prefs.largeTextEnabled,
                    "themeMode" to prefs.themeMode.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val createFields = updateFields + mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                transactionRunner.upsert(
                    db = db,
                    docRef = docRef,
                    createFields = createFields,
                    updateFields = updateFields
                )
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path, getAuth())
                Result.failure(e)
            }
        }
    }

    override suspend fun upsertLessonProgress(uid: String, progress: LessonProgressEntity): Result<Unit> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) return@withContext Result.failure(IllegalStateException("Unauthenticated write blocked."))
        val db = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        val docId = sanitizeDocId(progress.lessonId)
        val path = "users/$uid/lesson_progress/$docId"
        writeMutex.withLock {
            try {
                val docRef = db.collection("users").document(uid)
                    .collection("lesson_progress").document(docId)
                val updateFields = mapOf<String, Any>(
                    "subjectId" to progress.subjectId.take(64),
                    "completed" to progress.isCompleted,
                    "bookmarked" to progress.isBookmarked,
                    "bestQuizScore" to progress.bestQuizScore.coerceIn(0, 20),
                    "quizTotalQuestions" to progress.quizTotalQuestions.coerceIn(0, 20),
                    "lastOpenedAtMs" to progress.lastOpenedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val createFields = updateFields + mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                transactionRunner.upsert(
                    db = db,
                    docRef = docRef,
                    createFields = createFields,
                    updateFields = updateFields
                )
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path, getAuth())
                Result.failure(e)
            }
        }
    }

    override suspend fun upsertCourseEnrollment(uid: String, enrollment: CourseEnrollmentEntity): Result<Unit> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) return@withContext Result.failure(IllegalStateException("Unauthenticated write blocked."))
        val db = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        val docId = sanitizeDocId(enrollment.courseId)
        val path = "users/$uid/course_enrollments/$docId"
        writeMutex.withLock {
            try {
                val docRef = db.collection("users").document(uid)
                    .collection("course_enrollments").document(docId)
                val updateFields = mapOf<String, Any>(
                    "enrolledAtMs" to enrollment.enrolledAt.coerceAtLeast(0L),
                    "lastAccessedAtMs" to enrollment.lastAccessedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val createFields = updateFields + mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                transactionRunner.upsert(
                    db = db,
                    docRef = docRef,
                    createFields = createFields,
                    updateFields = updateFields
                )
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path, getAuth())
                Result.failure(e)
            }
        }
    }

    override suspend fun deleteCourseEnrollment(uid: String, courseId: String): Result<Unit> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) return@withContext Result.failure(IllegalStateException("Unauthenticated delete blocked."))
        val db = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        val docId = sanitizeDocId(courseId)
        val path = "users/$uid/course_enrollments/$docId"
        writeMutex.withLock {
            try {
                db.collection("users").document(uid)
                    .collection("course_enrollments").document(docId)
                    .delete().await()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, path, getAuth())
                Result.failure(e)
            }
        }
    }

    override suspend fun upsertDailyActivity(uid: String, activity: DailyActivityEntity): Result<Unit> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) return@withContext Result.failure(IllegalStateException("Unauthenticated write blocked."))
        val db = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        val docId = sanitizeDocId(activity.dateKey)
        val path = "users/$uid/daily_activity/$docId"
        writeMutex.withLock {
            try {
                val docRef = db.collection("users").document(uid)
                    .collection("daily_activity").document(docId)
                val updateFields = mapOf<String, Any>(
                    "lessonsCompleted" to activity.lessonsCompleted.coerceIn(0, 1000),
                    "quizzesCompleted" to activity.quizzesCompleted.coerceIn(0, 1000),
                    "challengesCompleted" to activity.challengesCompleted.coerceIn(0, 100),
                    "xpEarned" to activity.xpEarned.coerceIn(0, 1_000_000),
                    "minutesStudied" to activity.minutesStudied.coerceIn(0, 10_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val createFields = updateFields + mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                transactionRunner.upsert(
                    db = db,
                    docRef = docRef,
                    createFields = createFields,
                    updateFields = updateFields
                )
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path, getAuth())
                Result.failure(e)
            }
        }
    }

    override suspend fun upsertCertificate(uid: String, certificate: CertificateRecordEntity): Result<Unit> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) return@withContext Result.failure(IllegalStateException("Unauthenticated write blocked."))
        val db = getFirestore() ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        val docId = sanitizeDocId(certificate.courseId)
        val path = "users/$uid/certificates/$docId"
        writeMutex.withLock {
            try {
                val docRef = db.collection("users").document(uid)
                    .collection("certificates").document(docId)
                val safeName = certificate.learnerName.trim().ifBlank { "Learner" }.take(60)
                val safeScore = certificate.averageScorePercent.coerceIn(0, 100)
                val updateFields = mapOf<String, Any>(
                    "learnerName" to safeName,
                    "averageScorePercent" to safeScore,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val createFields = updateFields + mapOf(
                    "userId" to uid,
                    "certificateCode" to certificate.certificateCode.take(40),
                    "courseTitle" to certificate.courseTitle.take(120),
                    "issuedAtMs" to certificate.issuedAt.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                transactionRunner.upsert(
                    db = db,
                    docRef = docRef,
                    createFields = createFields,
                    updateFields = updateFields
                )
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path, getAuth())
                Result.failure(e)
            }
        }
    }

    override suspend fun deleteAllCloudUserData(uid: String): Result<Unit> = withContext(ioDispatcher) {
        if (!isActiveAuthenticatedOwner(uid)) {
            return@withContext Result.failure(IllegalStateException("Unauthenticated delete blocked."))
        }
        val db = getFirestore()
            ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        val userDocRef = db.collection("users").document(uid)
        val subcollections = listOf(
            "lesson_progress",
            "course_enrollments",
            "daily_activity",
            "certificates"
        )
        try {
            for (sub in subcollections) {
                val snaps = userDocRef.collection(sub).get().await()
                if (!snaps.isEmpty) {
                    val batch = db.batch()
                    snaps.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            val profileSnap = userDocRef.get().await()
            if (profileSnap.exists()) {
                userDocRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "users/$uid", getAuth())
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(rawId: String): String {
        val cleaned = rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.take(128).ifBlank { "doc_default" }
    }

    private data class Tuple5<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )

    companion object {
        private const val TAG = "FirestoreSyncRepository"
    }
}
