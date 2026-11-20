package com.example.data.local

import com.example.data.catalog.DailyChallengeCatalog
import com.example.data.catalog.LearningCatalog
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.Lesson
import com.example.model.SkillLevel
import com.example.model.ThemeMode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.Locale

class LearningRepository(
    private val progressDao: LearningProgressDao,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    val lessonProgressFlow: Flow<List<LessonProgressEntity>> =
        progressDao.observeAllLessonProgress().flowOn(ioDispatcher)

    val dailyChallengesFlow: Flow<List<DailyChallengeRecordEntity>> =
        progressDao.observeDailyChallenges().flowOn(ioDispatcher)

    val courseProjectProgressFlow: Flow<List<CourseProjectProgressEntity>> =
        progressDao.observeCourseProjectProgress().flowOn(ioDispatcher)

    val enrollmentsFlow: Flow<List<CourseEnrollmentEntity>> =
        progressDao.observeCourseEnrollments().flowOn(ioDispatcher)

    val dailyActivityFlow: Flow<List<DailyActivityEntity>> =
        progressDao.observeDailyActivity().flowOn(ioDispatcher)

    val certificatesFlow: Flow<List<CertificateRecordEntity>> =
        progressDao.observeCertificates().flowOn(ioDispatcher)

    val activeAiChatFlow: Flow<List<AiChatHistoryEntity>> =
        progressDao.observeActiveAiChat().flowOn(ioDispatcher)

    val askedQuestionsHistoryFlow: Flow<List<AiChatHistoryEntity>> =
        progressDao.observeAskedQuestionsHistory().flowOn(ioDispatcher)

    val aiGeneratedQuizzesFlow: Flow<List<AiGeneratedQuizEntity>> =
        progressDao.observeAiGeneratedQuizzes().flowOn(ioDispatcher)

    val userPreferencesFlow: Flow<UserPreferences> =
        preferencesDataStore.preferencesFlow.flowOn(ioDispatcher)

    suspend fun setLanguage(language: AppLanguage) = withContext(ioDispatcher) {
        preferencesDataStore.setLanguage(language)
    }

    suspend fun setAudience(audience: AudienceGroup) = withContext(ioDispatcher) {
        preferencesDataStore.setAudience(audience)
    }

    suspend fun setThemeMode(themeMode: ThemeMode) = withContext(ioDispatcher) {
        preferencesDataStore.setThemeMode(themeMode)
    }

    suspend fun setLargeTextEnabled(enabled: Boolean) = withContext(ioDispatcher) {
        preferencesDataStore.setLargeTextEnabled(enabled)
    }

    suspend fun setLearnerName(name: String) = withContext(ioDispatcher) {
        preferencesDataStore.setLearnerName(name)
    }

    suspend fun setPreferredLevel(level: SkillLevel) = withContext(ioDispatcher) {
        preferencesDataStore.setPreferredLevel(level)
    }

    suspend fun setFavouriteSubjects(subjectIds: Set<String>) = withContext(ioDispatcher) {
        preferencesDataStore.setFavouriteSubjects(subjectIds)
    }

    suspend fun toggleFavouriteSubject(subjectId: String) = withContext(ioDispatcher) {
        preferencesDataStore.toggleFavouriteSubject(subjectId)
    }

    suspend fun setParentalConsentConfirmed(confirmed: Boolean) = withContext(ioDispatcher) {
        preferencesDataStore.setParentalConsentConfirmed(confirmed)
    }

    suspend fun applyCloudProfilePreferences(
        learnerName: String,
        language: AppLanguage,
        preferredLevel: SkillLevel,
        audience: AudienceGroup,
        favouriteSubjects: Set<String>,
        parentalConsentConfirmed: Boolean,
        largeTextEnabled: Boolean,
        themeMode: ThemeMode
    ) = withContext(ioDispatcher) {
        preferencesDataStore.applyCloudProfilePreferences(
            learnerName = learnerName,
            language = language,
            preferredLevel = preferredLevel,
            audience = audience,
            favouriteSubjects = favouriteSubjects,
            parentalConsentConfirmed = parentalConsentConfirmed,
            largeTextEnabled = largeTextEnabled,
            themeMode = themeMode
        )
    }

    suspend fun resetProfileSettings() = withContext(ioDispatcher) {
        preferencesDataStore.resetProfileSettings()
    }

    suspend fun enrollCourse(courseId: String) = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val existing = progressDao.getCourseEnrollment(courseId)
        progressDao.upsertCourseEnrollment(
            existing?.copy(lastAccessedAt = now)
                ?: CourseEnrollmentEntity(courseId = courseId, enrolledAt = now, lastAccessedAt = now)
        )
    }

    suspend fun toggleEnrollment(courseId: String) = withContext(ioDispatcher) {
        val existing = progressDao.getCourseEnrollment(courseId)
        if (existing != null) {
            progressDao.deleteCourseEnrollment(courseId)
        } else {
            enrollCourse(courseId)
        }
    }

    private suspend fun ensureAcademyEnrolled(lesson: Lesson) {
        LearningCatalog.getAcademyCourseForLesson(lesson)?.id?.let { academyCourseId ->
            enrollCourse(academyCourseId)
        }
    }

    private suspend fun recordDailyActivityDelta(
        dateKey: String = DailyChallengeCatalog.currentDateKey(),
        lessonsDelta: Int = 0,
        quizzesDelta: Int = 0,
        challengesDelta: Int = 0,
        xpDelta: Int = 0,
        minutesDelta: Int = 0
    ) {
        val now = System.currentTimeMillis()
        val existing = progressDao.getDailyActivity(dateKey)
            ?: DailyActivityEntity(dateKey = dateKey)
        progressDao.upsertDailyActivity(
            existing.copy(
                lessonsCompleted = (existing.lessonsCompleted + lessonsDelta).coerceAtLeast(0),
                quizzesCompleted = (existing.quizzesCompleted + quizzesDelta).coerceAtLeast(0),
                challengesCompleted = (existing.challengesCompleted + challengesDelta).coerceAtLeast(0),
                xpEarned = (existing.xpEarned + xpDelta).coerceAtLeast(0),
                minutesStudied = (existing.minutesStudied + minutesDelta).coerceAtLeast(0),
                updatedAt = now
            )
        )
    }

    suspend fun markLessonOpened(lessonId: String) = withContext(ioDispatcher) {
        val lesson = LearningCatalog.getLessonById(lessonId) ?: return@withContext
        ensureAcademyEnrolled(lesson)
        val existing = progressDao.getLessonProgress(lessonId)
        val now = System.currentTimeMillis()
        val updated = existing?.copy(lastOpenedAt = now)
            ?: LessonProgressEntity(
                lessonId = lessonId,
                subjectId = lesson.subjectId,
                lastOpenedAt = now
            )
        progressDao.upsertLessonProgress(updated)
    }

    suspend fun toggleLessonCompleted(lessonId: String) = withContext(ioDispatcher) {
        val lesson = LearningCatalog.getLessonById(lessonId) ?: return@withContext
        ensureAcademyEnrolled(lesson)
        val existing = progressDao.getLessonProgress(lessonId)
        val now = System.currentTimeMillis()
        val wasCompleted = existing?.isCompleted ?: false
        val newCompleted = !wasCompleted
        val updated = (existing ?: LessonProgressEntity(lessonId = lessonId, subjectId = lesson.subjectId))
            .copy(
                isCompleted = newCompleted,
                lastOpenedAt = now,
                completedAt = if (newCompleted) now else null
            )
        progressDao.upsertLessonProgress(updated)
        if (!wasCompleted && newCompleted) {
            recordDailyActivityDelta(
                lessonsDelta = 1,
                xpDelta = 20,
                minutesDelta = lesson.durationMinutes
            )
        }
    }

    suspend fun toggleLessonBookmark(lessonId: String) = withContext(ioDispatcher) {
        val lesson = LearningCatalog.getLessonById(lessonId) ?: return@withContext
        val existing = progressDao.getLessonProgress(lessonId)
        val now = System.currentTimeMillis()
        val newBookmarked = !(existing?.isBookmarked ?: false)
        val updated = (existing ?: LessonProgressEntity(lessonId = lessonId, subjectId = lesson.subjectId))
            .copy(
                isBookmarked = newBookmarked,
                lastOpenedAt = if ((existing?.lastOpenedAt ?: 0L) == 0L) now else existing?.lastOpenedAt ?: now
            )
        progressDao.upsertLessonProgress(updated)
    }

    suspend fun recordQuizResult(lessonId: String, score: Int, totalQuestions: Int) = withContext(ioDispatcher) {
        val lesson = LearningCatalog.getLessonById(lessonId) ?: return@withContext
        ensureAcademyEnrolled(lesson)
        val existing = progressDao.getLessonProgress(lessonId)
        val now = System.currentTimeMillis()
        val wasCompleted = existing?.isCompleted ?: false
        val bestScore = maxOf(existing?.bestQuizScore ?: 0, score)
        val passed = totalQuestions > 0 && score * 2 >= totalQuestions
        val completed = wasCompleted || passed
        val updated = (existing ?: LessonProgressEntity(lessonId = lessonId, subjectId = lesson.subjectId))
            .copy(
                isCompleted = completed,
                bestQuizScore = bestScore,
                quizTotalQuestions = totalQuestions,
                lastOpenedAt = now,
                completedAt = existing?.completedAt ?: if (completed) now else null
            )
        progressDao.upsertLessonProgress(updated)
        recordDailyActivityDelta(
            lessonsDelta = if (!wasCompleted && completed) 1 else 0,
            quizzesDelta = 1,
            xpDelta = if (!wasCompleted && completed) 20 else 5,
            minutesDelta = if (!wasCompleted && completed) lesson.durationMinutes else 3
        )
    }

    suspend fun recordDailyChallenge(
        challengeId: String,
        isCorrect: Boolean,
        xpReward: Int,
        dateKey: String = DailyChallengeCatalog.currentDateKey()
    ) = withContext(ioDispatcher) {
        val earned = if (isCorrect) xpReward else 5
        progressDao.upsertDailyChallenge(
            DailyChallengeRecordEntity(
                challengeId = challengeId,
                isCorrect = isCorrect,
                xpEarned = earned,
                completedAt = System.currentTimeMillis()
            )
        )
        recordDailyActivityDelta(
            dateKey = dateKey,
            challengesDelta = 1,
            xpDelta = earned,
            minutesDelta = 2
        )
    }

    suspend fun toggleCourseProjectCompleted(courseId: String, projectId: String) = withContext(ioDispatcher) {
        val existing = progressDao.getCourseProjectProgress(projectId)
        val newCompleted = !(existing?.isCompleted ?: false)
        progressDao.upsertCourseProjectProgress(
            CourseProjectProgressEntity(
                projectId = projectId,
                courseId = courseId,
                isCompleted = newCompleted,
                completedAt = if (newCompleted) System.currentTimeMillis() else null
            )
        )
        if (newCompleted) {
            recordDailyActivityDelta(xpDelta = 30, minutesDelta = 15)
        }
    }

    suspend fun issueCertificate(
        courseId: String,
        learnerName: String,
        courseTitle: String,
        averageScorePercent: Int
    ): CertificateRecordEntity = withContext(ioDispatcher) {
        val existing = progressDao.getCertificate(courseId)
        val now = System.currentTimeMillis()
        val code = existing?.certificateCode ?: buildCertificateCode(courseId, now)
        val record = CertificateRecordEntity(
            courseId = courseId,
            certificateCode = code,
            learnerName = learnerName.ifBlank { "Learner" },
            courseTitle = courseTitle,
            averageScorePercent = averageScorePercent.coerceIn(0, 100),
            issuedAt = existing?.issuedAt ?: now
        )
        progressDao.upsertCertificate(record)
        record
    }

    private fun buildCertificateCode(courseId: String, timestamp: Long): String {
        val prefix = courseId.removePrefix("academy_")
            .take(4)
            .uppercase(Locale.US)
            .replace("_", "")
            .ifBlank { "ACAD" }
        val suffix = (timestamp % 100_000L).toString().padStart(5, '0')
        return "SL-$prefix-$suffix"
    }

    suspend fun saveAiChatMessage(message: AiChatHistoryEntity): Long = withContext(ioDispatcher) {
        progressDao.insertAiChatMessage(message)
    }

    suspend fun archiveActiveAiChat() = withContext(ioDispatcher) {
        progressDao.archiveActiveAiChat()
    }

    suspend fun clearAllAiHistory() = withContext(ioDispatcher) {
        progressDao.clearAllAiChatHistory()
        progressDao.clearAiGeneratedQuizzes()
    }

    suspend fun saveAiGeneratedQuiz(quiz: AiGeneratedQuizEntity) = withContext(ioDispatcher) {
        progressDao.upsertAiGeneratedQuiz(quiz)
    }

    suspend fun recordAiQuizScore(quizId: String, score: Int) = withContext(ioDispatcher) {
        progressDao.updateAiQuizBestScore(quizId, score)
    }

    suspend fun getAllLessonProgressOnce(): List<LessonProgressEntity> = withContext(ioDispatcher) {
        lessonProgressFlow.first()
    }

    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity? = withContext(ioDispatcher) {
        progressDao.getLessonProgress(lessonId)
    }

    suspend fun upsertLessonProgressDirect(progress: LessonProgressEntity) = withContext(ioDispatcher) {
        progressDao.upsertLessonProgress(progress)
    }

    suspend fun getAllEnrollmentsOnce(): List<CourseEnrollmentEntity> = withContext(ioDispatcher) {
        enrollmentsFlow.first()
    }

    suspend fun getCourseEnrollment(courseId: String): CourseEnrollmentEntity? = withContext(ioDispatcher) {
        progressDao.getCourseEnrollment(courseId)
    }

    suspend fun upsertEnrollmentDirect(enrollment: CourseEnrollmentEntity) = withContext(ioDispatcher) {
        progressDao.upsertCourseEnrollment(enrollment)
    }

    suspend fun getAllDailyActivityOnce(): List<DailyActivityEntity> = withContext(ioDispatcher) {
        dailyActivityFlow.first()
    }

    suspend fun getDailyActivity(dateKey: String): DailyActivityEntity? = withContext(ioDispatcher) {
        progressDao.getDailyActivity(dateKey)
    }

    suspend fun upsertDailyActivityDirect(activity: DailyActivityEntity) = withContext(ioDispatcher) {
        progressDao.upsertDailyActivity(activity)
    }

    suspend fun getAllCertificatesOnce(): List<CertificateRecordEntity> = withContext(ioDispatcher) {
        certificatesFlow.first()
    }

    suspend fun upsertCertificateDirect(certificate: CertificateRecordEntity) = withContext(ioDispatcher) {
        progressDao.upsertCertificate(certificate)
    }

    suspend fun resetAllProgress() = withContext(ioDispatcher) {
        progressDao.clearLessonProgress()
        progressDao.clearDailyChallenges()
        progressDao.clearCourseProjectProgress()
        progressDao.clearCourseEnrollments()
        progressDao.clearDailyActivity()
        progressDao.clearCertificates()
        progressDao.clearAllAiChatHistory()
        progressDao.clearAiGeneratedQuizzes()
    }
}
