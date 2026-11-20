package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.PendingGeminiIntegrationGateway
import com.example.cloud.AuthActionResult
import com.example.cloud.AuthGateway
import com.example.cloud.AuthUserSummary
import com.example.cloud.CloudAccountSnapshot
import com.example.cloud.CloudLessonProgressRecord
import com.example.cloud.CloudSyncGateway
import com.example.cloud.CloudSyncStatus
import com.example.cloud.AuthoritativeUpsertRunner
import com.example.cloud.FirestoreErrorHandler
import com.example.cloud.FirestoreSyncRepository
import com.example.data.local.CertificateRecordEntity
import com.example.data.local.CourseEnrollmentEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.LearningRepository
import com.example.data.local.LessonProgressEntity
import com.example.data.local.SmartLifeDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.model.ThemeMode
import com.example.ui.viewmodel.SmartLifeViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CloudSyncAndErrorTest {

    private lateinit var database: SmartLifeDatabase
    private lateinit var repository: LearningRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SmartLifeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LearningRepository(
            progressDao = database.learningProgressDao(),
            preferencesDataStore = UserPreferencesDataStore(context)
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun pumpUntil(timeoutMs: Long = 5_000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            Thread.sleep(20)
        }
    }

    @Test
    fun `signed-in cloud sync uses matching auth uid and surfaces clear firestore permission errors`() {
        val permEx = FirebaseFirestoreException(
            "PERMISSION_DENIED: Missing or insufficient permissions.",
            FirebaseFirestoreException.Code.PERMISSION_DENIED
        )
        val formatted = FirestoreErrorHandler.formatUserFriendlyMessage(
            permEx,
            "save lesson progress"
        )
        assertTrue(formatted.contains("permission denied", ignoreCase = true))
        assertTrue(formatted.contains("save lesson progress", ignoreCase = true))

        val signedInUser = AuthUserSummary(
            uid = "uid_asha_999",
            displayName = "Asha Devi",
            email = "asha@example.com"
        )
        val fakeAuth = object : AuthGateway {
            private val state = MutableStateFlow<AuthUserSummary?>(signedInUser)
            override val authStateFlow: Flow<AuthUserSummary?> = state
            override fun currentUser(): AuthUserSummary? = state.value
            override suspend fun attemptAutoSignIn(context: Context): AuthActionResult = AuthActionResult.Success(signedInUser)
            override suspend fun signInWithGoogle(activityContext: Context): AuthActionResult = AuthActionResult.Success(signedInUser)
            override suspend fun signOut(context: Context, onBeforeSignOut: suspend () -> Unit) {
                onBeforeSignOut()
                state.value = null
            }
            override suspend fun deleteAuthUser(
                context: Context,
                onBeforeDelete: suspend (String) -> Result<Unit>
            ): Result<Unit> = Result.success(Unit)
        }

        val recordedUids = mutableListOf<String>()
        var failNextLessonWrite = false
        val fakeCloud = object : CloudSyncGateway {
            override suspend fun fetchAccountSnapshot(uid: String): Result<CloudAccountSnapshot> {
                recordedUids += "fetch:$uid"
                return Result.success(
                    CloudAccountSnapshot(
                        profile = null,
                        lessonProgress = listOf(
                            CloudLessonProgressRecord(
                                lessonId = "eng_1",
                                subjectId = "english",
                                completed = true,
                                bookmarked = false,
                                bestQuizScore = 5,
                                quizTotalQuestions = 5,
                                lastOpenedAtMs = 1700000000000L
                            )
                        ),
                        courseEnrollments = emptyList(),
                        dailyActivity = emptyList(),
                        certificates = emptyList()
                    )
                )
            }
            override suspend fun upsertUserProfile(uid: String, prefs: UserPreferences): Result<Unit> {
                recordedUids += "profile:$uid"
                return Result.success(Unit)
            }
            override suspend fun upsertLessonProgress(uid: String, progress: LessonProgressEntity): Result<Unit> {
                recordedUids += "lesson:$uid:${progress.lessonId}"
                return if (failNextLessonWrite) Result.failure(permEx) else Result.success(Unit)
            }
            override suspend fun upsertCourseEnrollment(uid: String, enrollment: CourseEnrollmentEntity): Result<Unit> {
                recordedUids += "enroll:$uid:${enrollment.courseId}"
                return Result.success(Unit)
            }
            override suspend fun deleteCourseEnrollment(uid: String, courseId: String): Result<Unit> {
                recordedUids += "unenroll:$uid:$courseId"
                return Result.success(Unit)
            }
            override suspend fun upsertDailyActivity(uid: String, activity: DailyActivityEntity): Result<Unit> {
                recordedUids += "activity:$uid:${activity.dateKey}"
                return Result.success(Unit)
            }
            override suspend fun upsertCertificate(uid: String, certificate: CertificateRecordEntity): Result<Unit> {
                recordedUids += "cert:$uid:${certificate.courseId}"
                return Result.success(Unit)
            }
            override suspend fun deleteAllCloudUserData(uid: String): Result<Unit> = Result.success(Unit)
        }

        val vm = SmartLifeViewModel(
            repository = repository,
            aiGateway = PendingGeminiIntegrationGateway(),
            authGateway = fakeAuth,
            cloudSyncGateway = fakeCloud
        )

        val collectJob = CoroutineScope(Dispatchers.Main.immediate).launch {
            vm.uiState.collect {}
        }
        try {
            pumpUntil {
                vm.uiState.value.cloudSyncStatus == CloudSyncStatus.SYNCED &&
                    vm.uiState.value.progressByLessonId["eng_1"]?.isCompleted == true
            }
            assertEquals(
                "Expected SYNCED, got status=${vm.uiState.value.cloudSyncStatus}, error=${vm.uiState.value.accountErrorMessage}, recorded=$recordedUids",
                CloudSyncStatus.SYNCED,
                vm.uiState.value.cloudSyncStatus
            )
            assertTrue(recordedUids.contains("fetch:uid_asha_999"))
            assertTrue(recordedUids.contains("profile:uid_asha_999"))
            assertTrue(vm.uiState.value.progressByLessonId["eng_1"]?.isCompleted == true)

            // Trigger a permission denied failure on lesson write and verify UI surfaces clear error
            failNextLessonWrite = true
            vm.toggleLessonCompleted("py_b1")
            pumpUntil { vm.uiState.value.cloudSyncStatus == CloudSyncStatus.ERROR }
            assertEquals(CloudSyncStatus.ERROR, vm.uiState.value.cloudSyncStatus)
            assertTrue(
                vm.uiState.value.accountErrorMessage?.contains("permission denied", ignoreCase = true) == true
            )
            assertTrue(recordedUids.contains("lesson:uid_asha_999:py_b1"))
        } finally {
            collectJob.cancel()
        }
    }

    @Test
    fun `profile validation enforces display name bounds, child parental consent, and guest mode zero cloud calls`() {
        assertTrue(com.example.cloud.ProfileValidation.validateDisplayName("A") != null)
        assertTrue(com.example.cloud.ProfileValidation.validateDisplayName("A".repeat(41)) != null)
        assertEquals(null, com.example.cloud.ProfileValidation.validateDisplayName("Asha Learner"))

        assertTrue(com.example.cloud.ProfileValidation.validateChildSafetyConsent(com.example.model.AudienceGroup.CHILDREN, false) != null)
        assertEquals(null, com.example.cloud.ProfileValidation.validateChildSafetyConsent(com.example.model.AudienceGroup.CHILDREN, true))
        assertEquals(null, com.example.cloud.ProfileValidation.validateChildSafetyConsent(com.example.model.AudienceGroup.ADULTS, false))

        var cloudCalls = 0
        val spyCloud = object : CloudSyncGateway {
            override suspend fun fetchAccountSnapshot(uid: String): Result<CloudAccountSnapshot> {
                cloudCalls++
                return Result.success(CloudAccountSnapshot(null, emptyList(), emptyList(), emptyList(), emptyList()))
            }
            override suspend fun upsertUserProfile(uid: String, prefs: UserPreferences): Result<Unit> {
                cloudCalls++; return Result.success(Unit)
            }
            override suspend fun upsertLessonProgress(uid: String, progress: LessonProgressEntity): Result<Unit> {
                cloudCalls++; return Result.success(Unit)
            }
            override suspend fun upsertCourseEnrollment(uid: String, enrollment: CourseEnrollmentEntity): Result<Unit> {
                cloudCalls++; return Result.success(Unit)
            }
            override suspend fun deleteCourseEnrollment(uid: String, courseId: String): Result<Unit> {
                cloudCalls++; return Result.success(Unit)
            }
            override suspend fun upsertDailyActivity(uid: String, activity: DailyActivityEntity): Result<Unit> {
                cloudCalls++; return Result.success(Unit)
            }
            override suspend fun upsertCertificate(uid: String, certificate: CertificateRecordEntity): Result<Unit> {
                cloudCalls++; return Result.success(Unit)
            }
            override suspend fun deleteAllCloudUserData(uid: String): Result<Unit> {
                cloudCalls++; return Result.success(Unit)
            }
        }
        val guestVm = SmartLifeViewModel(
            repository = repository,
            aiGateway = PendingGeminiIntegrationGateway(),
            cloudSyncGateway = spyCloud
        )
        guestVm.setLearnerName("Rohan")
        guestVm.setPreferredLevel(com.example.model.SkillLevel.INTERMEDIATE)
        guestVm.toggleFavouriteSubject("programming")
        guestVm.toggleLessonCompleted("py_b1")
        shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(50)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(0, cloudCalls)

        val achievements = com.example.cloud.AchievementCalculator.compute(
            completedLessonCount = 5,
            progressList = listOf(
                LessonProgressEntity(
                    lessonId = "py_b1",
                    subjectId = "programming",
                    isCompleted = true,
                    bestQuizScore = 5,
                    quizTotalQuestions = 5
                )
            ),
            completedProjectsCount = 1,
            activeStreakDays = 3,
            challengesAnsweredCount = 1,
            certificatesCount = 1,
            dailyActivities = listOf(
                DailyActivityEntity(
                    dateKey = "2026-11-16",
                    minutesStudied = 35
                )
            )
        )
        assertTrue(achievements.all { it.earned })
    }

    @Test
    fun `firestore sync repository creates new documents and updates existing documents without overwriting createdAt or userId`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val testAppName = "smartlife-tx-test"
        val firebaseApp = FirebaseApp.getApps(context).firstOrNull { it.name == testAppName }
            ?: FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setProjectId("test-project-id")
                    .setApplicationId("1:1234567890:android:abcdef123456")
                    .setApiKey("test-api-key")
                    .build(),
                testAppName
            )
        val db = FirebaseFirestore.getInstance(firebaseApp, "test-enterprise-db")

        val authoritativeDocs = mutableMapOf<String, MutableMap<String, Any>>()
        val recordedOps = mutableListOf<Pair<String, String>>()

        val fakeTxRunner = object : AuthoritativeUpsertRunner {
            override suspend fun upsert(
                db: FirebaseFirestore,
                docRef: DocumentReference,
                createFields: Map<String, Any>,
                updateFields: Map<String, Any>
            ) {
                val path = docRef.path
                val existing = authoritativeDocs[path]
                if (existing == null) {
                    recordedOps += path to "create"
                    assertTrue("$path create must include userId", createFields.containsKey("userId"))
                    assertTrue("$path create must include createdAt", createFields.containsKey("createdAt"))
                    assertTrue("$path create must include updatedAt", createFields.containsKey("updatedAt"))
                    val stored = createFields.toMutableMap()
                    stored["createdAt"] = "ORIG_CREATED_TS"
                    stored["updatedAt"] = "TS_1"
                    authoritativeDocs[path] = stored
                } else {
                    recordedOps += path to "update"
                    assertTrue(
                        "$path update must NOT include createdAt",
                        !updateFields.containsKey("createdAt")
                    )
                    assertTrue(
                        "$path update must NOT include userId",
                        !updateFields.containsKey("userId")
                    )
                    assertTrue("$path update must include updatedAt", updateFields.containsKey("updatedAt"))
                    if (path.contains("/certificates/")) {
                        assertTrue(
                            "$path certificate update must NOT include immutable fields",
                            !updateFields.containsKey("certificateCode") &&
                                !updateFields.containsKey("courseTitle") &&
                                !updateFields.containsKey("issuedAtMs")
                        )
                    }
                    existing.putAll(updateFields)
                    existing["updatedAt"] = "TS_2"
                }
            }
        }

        val uid = "uid_asha_tx"
        val repo = FirestoreSyncRepository(
            appContext = context,
            firestoreOverride = db,
            ownerUidOverride = { uid },
            transactionRunner = fakeTxRunner
        )

        // 1. Cross-user write rejected before touching Firestore
        val crossUserRes = repo.upsertUserProfile("uid_other", UserPreferences(learnerName = "Intruder"))
        assertTrue(crossUserRes.isFailure)

        // 2. First pass: New document creation for all 5 collections
        assertTrue(
            repo.upsertUserProfile(
                uid,
                UserPreferences(
                    language = AppLanguage.HINDI,
                    audience = AudienceGroup.ADULTS,
                    preferredLevel = SkillLevel.BEGINNER,
                    favouriteSubjects = setOf("programming"),
                    parentalConsentConfirmed = false,
                    themeMode = ThemeMode.LIGHT,
                    largeTextEnabled = false,
                    learnerName = "Asha Learner"
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertLessonProgress(
                uid,
                LessonProgressEntity(
                    lessonId = "py_b1",
                    subjectId = "programming",
                    isCompleted = false,
                    isBookmarked = true,
                    bestQuizScore = 3,
                    quizTotalQuestions = 5,
                    lastOpenedAt = 1000L
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertCourseEnrollment(
                uid,
                CourseEnrollmentEntity(
                    courseId = "academy_python_programming",
                    enrolledAt = 1000L,
                    lastAccessedAt = 1000L
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertDailyActivity(
                uid,
                DailyActivityEntity(
                    dateKey = "2026-11-18",
                    lessonsCompleted = 1,
                    quizzesCompleted = 1,
                    challengesCompleted = 0,
                    xpEarned = 25,
                    minutesStudied = 10
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertCertificate(
                uid,
                CertificateRecordEntity(
                    courseId = "academy_python_programming",
                    certificateCode = "SL-PYTH-54321",
                    learnerName = "Asha Learner",
                    courseTitle = "Python Foundations",
                    averageScorePercent = 88,
                    issuedAt = 2000L
                )
            ).isSuccess
        )

        assertEquals(5, recordedOps.count { it.second == "create" })

        // 3. Second pass: Existing document updates must preserve createdAt and userId
        assertTrue(
            repo.upsertUserProfile(
                uid,
                UserPreferences(
                    language = AppLanguage.ODIA,
                    audience = AudienceGroup.ADULTS,
                    preferredLevel = SkillLevel.INTERMEDIATE,
                    favouriteSubjects = setOf("programming", "ai"),
                    parentalConsentConfirmed = false,
                    themeMode = ThemeMode.DARK,
                    largeTextEnabled = true,
                    learnerName = "Asha Devi"
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertLessonProgress(
                uid,
                LessonProgressEntity(
                    lessonId = "py_b1",
                    subjectId = "programming",
                    isCompleted = true,
                    isBookmarked = true,
                    bestQuizScore = 5,
                    quizTotalQuestions = 5,
                    lastOpenedAt = 5000L
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertCourseEnrollment(
                uid,
                CourseEnrollmentEntity(
                    courseId = "academy_python_programming",
                    enrolledAt = 1000L,
                    lastAccessedAt = 5000L
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertDailyActivity(
                uid,
                DailyActivityEntity(
                    dateKey = "2026-11-18",
                    lessonsCompleted = 2,
                    quizzesCompleted = 2,
                    challengesCompleted = 1,
                    xpEarned = 70,
                    minutesStudied = 25
                )
            ).isSuccess
        )
        assertTrue(
            repo.upsertCertificate(
                uid,
                CertificateRecordEntity(
                    courseId = "academy_python_programming",
                    certificateCode = "SL-PYTH-54321",
                    learnerName = "Asha Devi",
                    courseTitle = "Python Foundations",
                    averageScorePercent = 96,
                    issuedAt = 2000L
                )
            ).isSuccess
        )

        assertEquals(5, recordedOps.count { it.second == "update" })
        // Verify original immutable fields were preserved and updated fields persisted
        authoritativeDocs.values.forEach { doc ->
            assertEquals(uid, doc["userId"])
            assertEquals("ORIG_CREATED_TS", doc["createdAt"])
            assertEquals("TS_2", doc["updatedAt"])
        }
        assertEquals("Asha Devi", authoritativeDocs["users/$uid"]?.get("displayName"))
        assertEquals(true, authoritativeDocs["users/$uid/lesson_progress/py_b1"]?.get("completed"))
        assertEquals(5000L, authoritativeDocs["users/$uid/course_enrollments/academy_python_programming"]?.get("lastAccessedAtMs"))
        assertEquals(70, authoritativeDocs["users/$uid/daily_activity/2026-11-18"]?.get("xpEarned"))
        assertEquals(96, authoritativeDocs["users/$uid/certificates/academy_python_programming"]?.get("averageScorePercent"))
        assertEquals("SL-PYTH-54321", authoritativeDocs["users/$uid/certificates/academy_python_programming"]?.get("certificateCode"))
    }
}
