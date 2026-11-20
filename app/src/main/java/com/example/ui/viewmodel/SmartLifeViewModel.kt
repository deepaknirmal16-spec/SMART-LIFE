package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessageInput
import com.example.ai.AiConnectionStatus
import com.example.ai.AiQuizGenerationRequest
import com.example.ai.AiQuizGenerationResult
import com.example.ai.AiTeacherGateway
import com.example.ai.AiTeacherRequest
import com.example.ai.AiTeacherStreamEvent
import com.example.ai.AiTutorMode
import com.example.ai.AiVoiceController
import com.example.ai.GeneratedQuizPayload
import com.example.ai.NoOpAiVoiceController
import com.example.ai.PendingGeminiIntegrationGateway
import com.example.ai.VoiceRecognitionCallbacks
import com.example.ai.VoiceSynthesisCallbacks
import com.example.ai.VoiceTutorStatus
import com.example.cloud.AchievementCalculator
import com.example.cloud.AuthActionResult
import com.example.cloud.AuthGateway
import com.example.cloud.AuthUserSummary
import com.example.cloud.CloudSyncGateway
import com.example.cloud.CloudSyncStatus
import com.example.cloud.FirestoreErrorHandler
import com.example.cloud.LearningAchievement
import com.example.cloud.NoOpAuthGateway
import com.example.cloud.NoOpCloudSyncGateway
import com.example.cloud.ProfileValidation
import com.example.data.catalog.AcademyCatalog
import com.example.data.catalog.DailyChallengeCatalog
import com.example.data.catalog.LearningCatalog
import com.example.data.local.AiChatHistoryEntity
import com.example.data.local.AiGeneratedQuizEntity
import com.example.data.local.CertificateRecordEntity
import com.example.data.local.CourseEnrollmentEntity
import com.example.data.local.CourseProjectProgressEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.DailyChallengeRecordEntity
import com.example.data.local.LearningRepository
import com.example.data.local.LessonProgressEntity
import com.example.data.local.UserPreferences
import com.example.i18n.EnglishStrings
import com.example.i18n.LocalizationRegistry
import com.example.i18n.LocalizedLessonContentRegistry
import com.example.i18n.LocalizedStrings
import com.example.model.AcademyCourse
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.DailyChallenge
import com.example.model.Lesson
import com.example.model.PopularCourse
import com.example.model.ProgrammingCourse
import com.example.model.QuizQuestion
import com.example.model.SkillLevel
import com.example.model.Subject
import com.example.model.ThemeMode
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.roundToInt

data class SubjectProgressSummary(
    val subject: Subject,
    val totalLessons: Int,
    val completedLessons: Int
) {
    val progressFraction: Float
        get() = if (totalLessons == 0) 0f else completedLessons.toFloat() / totalLessons.toFloat()
}

data class ProgrammingCourseProgressSummary(
    val course: ProgrammingCourse,
    val totalLessons: Int,
    val completedLessons: Int,
    val isProjectCompleted: Boolean
) {
    val totalSteps: Int get() = totalLessons + 1
    val completedSteps: Int get() = completedLessons + if (isProjectCompleted) 1 else 0
    val progressFraction: Float
        get() = if (totalSteps == 0) 0f else completedSteps.toFloat() / totalSteps.toFloat()
}

data class AcademyCourseProgressSummary(
    val course: AcademyCourse,
    val localizedTitle: String,
    val isEnrolled: Boolean,
    val lastAccessedAt: Long,
    val totalLessons: Int,
    val completedLessons: Int,
    val completedQuizzes: Int,
    val passedQuizzes: Int,
    val averageQuizPercent: Int,
    val certificateRecord: CertificateRecordEntity?
) {
    val progressFraction: Float
        get() = if (totalLessons == 0) 0f else completedLessons.toFloat() / totalLessons.toFloat()

    val isEligibleForCertificate: Boolean
        get() = totalLessons > 0 && completedLessons == totalLessons && passedQuizzes == totalLessons
}

data class AiGeneratedQuizSummary(
    val id: String,
    val topic: String,
    val level: SkillLevel,
    val languageCode: String,
    val bestScore: Int,
    val totalQuestions: Int,
    val createdAt: Long,
    val questions: List<QuizQuestion>
)

data class SmartLifeUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val strings: LocalizedStrings = EnglishStrings,
    val audience: AudienceGroup = AudienceGroup.ALL_AGES,
    val preferredLevel: SkillLevel = SkillLevel.BEGINNER,
    val favouriteSubjects: Set<String> = emptySet(),
    val parentalConsentConfirmed: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val largeTextEnabled: Boolean = false,
    val learnerName: String = "Learner",
    val authUser: AuthUserSummary? = null,
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.GUEST_LOCAL_ONLY,
    val isAccountBusy: Boolean = false,
    val accountFeedbackMessage: String? = null,
    val accountErrorMessage: String? = null,
    val requiresRecentLoginForDelete: Boolean = false,
    val achievements: List<LearningAchievement> = emptyList(),
    val searchQuery: String = "",
    val selectedLevelFilter: SkillLevel? = null,
    val isLanguageSheetOpen: Boolean = false,
    val subjectsWithProgress: List<SubjectProgressSummary> = emptyList(),
    val programmingCoursesWithProgress: List<ProgrammingCourseProgressSummary> = emptyList(),
    val academyCoursesWithProgress: List<AcademyCourseProgressSummary> = emptyList(),
    val enrolledAcademyCourses: List<AcademyCourseProgressSummary> = emptyList(),
    val filteredSubjects: List<SubjectProgressSummary> = emptyList(),
    val filteredProgrammingCourses: List<ProgrammingCourse> = LearningCatalog.programmingCourses,
    val filteredAcademyCourseIds: Set<String> = LearningCatalog.academyCourses.mapTo(LinkedHashSet()) { it.id },
    val filteredLessons: List<Lesson> = emptyList(),
    val popularCourses: List<PopularCourse> = LearningCatalog.popularCourses,
    val continueLearningLessons: List<Lesson> = emptyList(),
    val recommendedLessons: List<Lesson> = emptyList(),
    val bookmarkedLessons: List<Lesson> = emptyList(),
    val completedLessons: List<Lesson> = emptyList(),
    val progressByLessonId: Map<String, LessonProgressEntity> = emptyMap(),
    val completedProjectIds: Set<String> = emptySet(),
    val totalLessonsCount: Int = LearningCatalog.allLessons.size,
    val totalCompletedCount: Int = 0,
    val overallLearningPercent: Int = 0,
    val overallQuizAveragePercent: Int = 0,
    val totalXpEarned: Int = 0,
    val dailyChallenge: DailyChallenge = LearningCatalog.dailyChallenge,
    val dailyChallengeRecord: DailyChallengeRecordEntity? = null,
    val dailyActivityHistory: List<DailyActivityEntity> = emptyList(),
    val todayActivity: DailyActivityEntity? = null,
    val activeStreakDays: Int = 0,
    val earnedCertificates: List<CertificateRecordEntity> = emptyList(),
    val continueLearningTargetLessonId: String = "py_b1",
    val aiConnectionStatus: AiConnectionStatus = AiConnectionStatus.NOT_CONNECTED,
    val aiTutorMode: AiTutorMode = AiTutorMode.GENERAL,
    val aiDraftPrompt: String = "",
    val aiSelectedSubjectId: String? = null,
    val aiTargetLevel: SkillLevel = SkillLevel.BEGINNER,
    val aiChatMessages: List<AiChatHistoryEntity> = emptyList(),
    val aiAskedQuestionsHistory: List<AiChatHistoryEntity> = emptyList(),
    val aiGeneratedQuizzes: List<AiGeneratedQuizSummary> = emptyList(),
    val aiIsGenerating: Boolean = false,
    val aiStreamingText: String = "",
    val aiErrorMessage: String? = null,
    val aiQuizTopicDraft: String = "",
    val aiQuizQuestionCount: Int = 3,
    val aiQuizIsGenerating: Boolean = false,
    val activeGeneratedQuiz: GeneratedQuizPayload? = null,
    val voiceStatus: VoiceTutorStatus = VoiceTutorStatus.IDLE,
    val voicePartialTranscript: String = "",
    val voiceSpeakingMessageId: Long? = null,
    val voiceAutoSpeakEnabled: Boolean = true,
    val voiceSpeechRecognitionAvailable: Boolean = true,
    val voiceTtsSupportedLanguages: Set<AppLanguage> = emptySet(),
    val voiceErrorMessage: String? = null,
    val voicePermissionDeniedPermanently: Boolean = false
)

private data class LocalFilterState(
    val searchQuery: String = "",
    val selectedLevelFilter: SkillLevel? = null,
    val isLanguageSheetOpen: Boolean = false,
    val aiTutorMode: AiTutorMode = AiTutorMode.GENERAL,
    val aiDraftPrompt: String = "",
    val aiSelectedSubjectId: String? = null,
    val aiTargetLevel: SkillLevel = SkillLevel.BEGINNER,
    val aiIsGenerating: Boolean = false,
    val aiStreamingText: String = "",
    val aiErrorMessage: String? = null,
    val aiQuizTopicDraft: String = "",
    val aiQuizQuestionCount: Int = 3,
    val aiQuizIsGenerating: Boolean = false,
    val activeGeneratedQuiz: GeneratedQuizPayload? = null,
    val voiceStatus: VoiceTutorStatus = VoiceTutorStatus.IDLE,
    val voicePartialTranscript: String = "",
    val voiceSpeakingMessageId: Long? = null,
    val voiceAutoSpeakEnabled: Boolean = true,
    val voiceSpeechRecognitionAvailable: Boolean = true,
    val voiceTtsSupportedLanguages: Set<AppLanguage> = emptySet(),
    val voiceErrorMessage: String? = null,
    val voicePermissionDeniedPermanently: Boolean = false
)

private data class AccountLocalState(
    val authUser: AuthUserSummary? = null,
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.GUEST_LOCAL_ONLY,
    val isAccountBusy: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null,
    val requiresRecentLoginForDelete: Boolean = false
)

private data class AiHistorySnapshot(
    val activeChat: List<AiChatHistoryEntity> = emptyList(),
    val askedQuestions: List<AiChatHistoryEntity> = emptyList(),
    val generatedQuizzes: List<AiGeneratedQuizEntity> = emptyList()
)

private data class AcademySnapshot(
    val enrollments: List<CourseEnrollmentEntity> = emptyList(),
    val dailyActivity: List<DailyActivityEntity> = emptyList(),
    val certificates: List<CertificateRecordEntity> = emptyList()
)

private data class SearchCriteria(
    val query: String,
    val level: SkillLevel?
)

private data class LearningDerivedData(
    val strings: LocalizedStrings,
    val prefs: UserPreferences,
    val progressMap: Map<String, LessonProgressEntity>,
    val completedProjects: Set<String>,
    val subjectSummaries: List<SubjectProgressSummary>,
    val subjectSummaryById: Map<String, SubjectProgressSummary>,
    val programmingSummaries: List<ProgrammingCourseProgressSummary>,
    val academySummaries: List<AcademyCourseProgressSummary>,
    val enrolledAcademy: List<AcademyCourseProgressSummary>,
    val recentIncomplete: List<Lesson>,
    val recommendedLessons: List<Lesson>,
    val bookmarked: List<Lesson>,
    val completed: List<Lesson>,
    val totalLessons: Int,
    val overallPercent: Int,
    val overallQuizAvg: Int,
    val totalXpEarned: Int,
    val dailyChallenge: DailyChallenge,
    val challengeRecord: DailyChallengeRecordEntity?,
    val dailyActivity: List<DailyActivityEntity>,
    val todayActivity: DailyActivityEntity?,
    val streakDays: Int,
    val certificates: List<CertificateRecordEntity>,
    val continueTargetId: String,
    val achievements: List<LearningAchievement>
)

private data class SearchDerivedData(
    val filteredSubjectIds: List<String>,
    val filteredProgrammingCourses: List<ProgrammingCourse>,
    val filteredAcademyCourseIds: Set<String>,
    val filteredLessons: List<Lesson>
)

private data class QuizParseCacheEntry(
    val questionsJson: String,
    val questions: List<QuizQuestion>
)

class SmartLifeViewModel(
    private val repository: LearningRepository,
    private val aiGateway: AiTeacherGateway = PendingGeminiIntegrationGateway(),
    private val authGateway: AuthGateway = NoOpAuthGateway,
    private val cloudSyncGateway: CloudSyncGateway = NoOpCloudSyncGateway,
    private val aiVoiceController: AiVoiceController = NoOpAiVoiceController,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val searchDebounceMs: Long = 160L,
    private val cloudSyncDebounceMs: Long = 200L
) : ViewModel() {

    private val localFilterState = MutableStateFlow(LocalFilterState())
    private val _liveSearchQuery = MutableStateFlow("")
    val liveSearchQuery: StateFlow<String> = _liveSearchQuery.asStateFlow()

    private val _liveAiDraftPrompt = MutableStateFlow("")
    val liveAiDraftPrompt: StateFlow<String> = _liveAiDraftPrompt.asStateFlow()

    private val _liveAiQuizTopicDraft = MutableStateFlow("")
    val liveAiQuizTopicDraft: StateFlow<String> = _liveAiQuizTopicDraft.asStateFlow()

    private val _liveAiStreamingText = MutableStateFlow("")
    val liveAiStreamingText: StateFlow<String> = _liveAiStreamingText.asStateFlow()

    private val accountState = MutableStateFlow(
        AccountLocalState(
            authUser = authGateway.currentUser(),
            cloudSyncStatus = if (authGateway.currentUser() != null) {
                CloudSyncStatus.SYNCING
            } else {
                CloudSyncStatus.GUEST_LOCAL_ONLY
            }
        )
    )
    private var activeChatJob: Job? = null
    private var activeQuizJob: Job? = null
    private var activeCloudSyncJob: Job? = null
    private var searchDebounceJob: Job? = null
    private var profileSyncJob: Job? = null
    private val lessonSyncJobs = ConcurrentHashMap<String, Job>()
    private val isAiChatInFlight = AtomicBoolean(false)
    private val isAiQuizInFlight = AtomicBoolean(false)
    private val parsedQuizCache = ConcurrentHashMap<String, QuizParseCacheEntry>()
    private var lastSyncedUid: String? = null

    private val voiceSynthesisCallbacks = object : VoiceSynthesisCallbacks {
        override fun onStart(messageId: Long?) {
            localFilterState.value = localFilterState.value.copy(
                voiceStatus = VoiceTutorStatus.SPEAKING,
                voiceSpeakingMessageId = messageId,
                voiceErrorMessage = null
            )
        }

        override fun onDone(messageId: Long?) {
            val current = localFilterState.value
            if (current.voiceStatus == VoiceTutorStatus.SPEAKING || current.voiceSpeakingMessageId == messageId) {
                localFilterState.value = current.copy(
                    voiceStatus = VoiceTutorStatus.IDLE,
                    voiceSpeakingMessageId = null
                )
            }
        }

        override fun onError(messageId: Long?, message: String) {
            val current = localFilterState.value
            localFilterState.value = current.copy(
                voiceStatus = if (current.voiceStatus == VoiceTutorStatus.SPEAKING) VoiceTutorStatus.IDLE else current.voiceStatus,
                voiceSpeakingMessageId = null,
                voiceErrorMessage = message
            )
        }

        override fun onCapabilitiesUpdated(speechAvailable: Boolean, ttsSupportedLanguages: Set<AppLanguage>) {
            localFilterState.value = localFilterState.value.copy(
                voiceSpeechRecognitionAvailable = speechAvailable,
                voiceTtsSupportedLanguages = ttsSupportedLanguages
            )
        }
    }

    init {
        aiVoiceController.attachCapabilityListener(voiceSynthesisCallbacks)
        viewModelScope.launch {
            authGateway.authStateFlow.collect { user ->
                accountState.value = accountState.value.copy(
                    authUser = user,
                    cloudSyncStatus = if (user == null) {
                        CloudSyncStatus.GUEST_LOCAL_ONLY
                    } else {
                        accountState.value.cloudSyncStatus
                    }
                )
                if (user == null) {
                    activeCloudSyncJob?.cancel()
                    lastSyncedUid = null
                } else if (lastSyncedUid != user.uid) {
                    lastSyncedUid = user.uid
                    triggerInitialCloudSync(user)
                }
            }
        }
    }

    override fun onCleared() {
        searchDebounceJob?.cancel()
        profileSyncJob?.cancel()
        lessonSyncJobs.values.forEach { it.cancel() }
        lessonSyncJobs.clear()
        aiVoiceController.release()
        super.onCleared()
    }

    fun prepareVoiceCapabilities() {
        aiVoiceController.prepareVoiceCapabilities()
    }

    private fun triggerInitialCloudSync(user: AuthUserSummary) {
        activeCloudSyncJob?.cancel()
        activeCloudSyncJob = viewModelScope.launch {
            syncFromAndMergeWithCloud(user)
        }
    }

    private suspend fun syncFromAndMergeWithCloud(user: AuthUserSummary) {
        accountState.value = accountState.value.copy(
            cloudSyncStatus = CloudSyncStatus.SYNCING,
            errorMessage = null
        )
        val snapshotResult = cloudSyncGateway.fetchAccountSnapshot(user.uid)
        if (snapshotResult.isFailure) {
            accountState.value = accountState.value.copy(
                cloudSyncStatus = CloudSyncStatus.ERROR,
                errorMessage = FirestoreErrorHandler.formatUserFriendlyMessage(
                    snapshotResult.exceptionOrNull(),
                    "load your cloud profile and learning history"
                )
            )
            return
        }

        val cloud = snapshotResult.getOrThrow()
        val localPrefs = repository.userPreferencesFlow.first()
        var firstSyncFailure: Pair<Throwable?, String>? = null
        fun recordIfFailed(res: Result<Unit>, actionDesc: String) {
            if (res.isFailure && firstSyncFailure == null) {
                firstSyncFailure = res.exceptionOrNull() to actionDesc
            }
        }

        // 1. Profile sync: apply cloud profile if present; otherwise seed cloud from local/Google name
        if (cloud.profile != null) {
            repository.applyCloudProfilePreferences(
                learnerName = cloud.profile.displayName,
                language = cloud.profile.preferredLanguage,
                preferredLevel = cloud.profile.learningLevel,
                audience = cloud.profile.audienceGroup,
                favouriteSubjects = cloud.profile.favouriteSubjects,
                parentalConsentConfirmed = cloud.profile.parentalConsentConfirmed,
                largeTextEnabled = cloud.profile.largeTextEnabled,
                themeMode = cloud.profile.themeMode
            )
        } else {
            val seededName = if (localPrefs.learnerName == "Learner" && !user.displayName.isNullOrBlank()) {
                user.displayName.trim().take(40)
            } else {
                localPrefs.learnerName
            }
            val seededPrefs = localPrefs.copy(learnerName = seededName)
            if (seededName != localPrefs.learnerName) {
                repository.setLearnerName(seededName)
            }
            recordIfFailed(
                cloudSyncGateway.upsertUserProfile(user.uid, seededPrefs),
                "save your profile"
            )
        }

        // 2. Lesson Progress two-way merge
        val localProgressMap = repository.getAllLessonProgressOnce().associateBy { it.lessonId }
        val cloudProgressMap = cloud.lessonProgress.associateBy { it.lessonId }
        val allLessonIds = localProgressMap.keys + cloudProgressMap.keys
        for (lessonId in allLessonIds) {
            val local = localProgressMap[lessonId]
            val remote = cloudProgressMap[lessonId]
            when {
                local != null && remote == null -> recordIfFailed(
                    cloudSyncGateway.upsertLessonProgress(user.uid, local),
                    "sync lesson progress"
                )
                local == null && remote != null -> repository.upsertLessonProgressDirect(
                    LessonProgressEntity(
                        lessonId = remote.lessonId,
                        subjectId = remote.subjectId,
                        isCompleted = remote.completed,
                        isBookmarked = remote.bookmarked,
                        bestQuizScore = remote.bestQuizScore,
                        quizTotalQuestions = remote.quizTotalQuestions,
                        lastOpenedAt = remote.lastOpenedAtMs,
                        completedAt = if (remote.completed) remote.lastOpenedAtMs else null
                    )
                )
                local != null && remote != null -> {
                    val merged = local.copy(
                        isCompleted = local.isCompleted || remote.completed,
                        isBookmarked = local.isBookmarked || remote.bookmarked,
                        bestQuizScore = maxOf(local.bestQuizScore, remote.bestQuizScore),
                        quizTotalQuestions = maxOf(local.quizTotalQuestions, remote.quizTotalQuestions),
                        lastOpenedAt = maxOf(local.lastOpenedAt, remote.lastOpenedAtMs),
                        completedAt = local.completedAt ?: if (remote.completed) remote.lastOpenedAtMs else null
                    )
                    if (merged != local) {
                        repository.upsertLessonProgressDirect(merged)
                    }
                    if (merged.isCompleted != remote.completed ||
                        merged.isBookmarked != remote.bookmarked ||
                        merged.bestQuizScore != remote.bestQuizScore
                    ) {
                        recordIfFailed(
                            cloudSyncGateway.upsertLessonProgress(user.uid, merged),
                            "sync lesson progress"
                        )
                    }
                }
            }
        }

        // 3. Enrollments two-way merge
        val localEnrollMap = repository.getAllEnrollmentsOnce().associateBy { it.courseId }
        val cloudEnrollMap = cloud.courseEnrollments.associateBy { it.courseId }
        for (courseId in (localEnrollMap.keys + cloudEnrollMap.keys)) {
            val local = localEnrollMap[courseId]
            val remote = cloudEnrollMap[courseId]
            if (local != null && remote == null) {
                recordIfFailed(
                    cloudSyncGateway.upsertCourseEnrollment(user.uid, local),
                    "sync course enrollment"
                )
            } else if (local == null && remote != null) {
                repository.upsertEnrollmentDirect(
                    CourseEnrollmentEntity(
                        courseId = remote.courseId,
                        enrolledAt = remote.enrolledAtMs,
                        lastAccessedAt = remote.lastAccessedAtMs
                    )
                )
            } else if (local != null && remote != null && remote.lastAccessedAtMs > local.lastAccessedAt) {
                repository.upsertEnrollmentDirect(local.copy(lastAccessedAt = remote.lastAccessedAtMs))
            }
        }

        // 4. Daily activity two-way merge (take max counters per dateKey)
        val localActMap = repository.getAllDailyActivityOnce().associateBy { it.dateKey }
        val cloudActMap = cloud.dailyActivity.associateBy { it.dateKey }
        for (dateKey in (localActMap.keys + cloudActMap.keys)) {
            val local = localActMap[dateKey]
            val remote = cloudActMap[dateKey]
            when {
                local != null && remote == null -> recordIfFailed(
                    cloudSyncGateway.upsertDailyActivity(user.uid, local),
                    "sync daily activity"
                )
                local == null && remote != null -> repository.upsertDailyActivityDirect(
                    DailyActivityEntity(
                        dateKey = remote.dateKey,
                        lessonsCompleted = remote.lessonsCompleted,
                        quizzesCompleted = remote.quizzesCompleted,
                        challengesCompleted = remote.challengesCompleted,
                        xpEarned = remote.xpEarned,
                        minutesStudied = remote.minutesStudied
                    )
                )
                local != null && remote != null -> {
                    val merged = local.copy(
                        lessonsCompleted = maxOf(local.lessonsCompleted, remote.lessonsCompleted),
                        quizzesCompleted = maxOf(local.quizzesCompleted, remote.quizzesCompleted),
                        challengesCompleted = maxOf(local.challengesCompleted, remote.challengesCompleted),
                        xpEarned = maxOf(local.xpEarned, remote.xpEarned),
                        minutesStudied = maxOf(local.minutesStudied, remote.minutesStudied)
                    )
                    if (merged != local) repository.upsertDailyActivityDirect(merged)
                    if (merged.lessonsCompleted != remote.lessonsCompleted ||
                        merged.quizzesCompleted != remote.quizzesCompleted ||
                        merged.xpEarned != remote.xpEarned
                    ) {
                        recordIfFailed(
                            cloudSyncGateway.upsertDailyActivity(user.uid, merged),
                            "sync daily activity"
                        )
                    }
                }
            }
        }

        // 5. Certificates two-way merge
        val localCertMap = repository.getAllCertificatesOnce().associateBy { it.courseId }
        val cloudCertMap = cloud.certificates.associateBy { it.courseId }
        for (courseId in (localCertMap.keys + cloudCertMap.keys)) {
            val local = localCertMap[courseId]
            val remote = cloudCertMap[courseId]
            if (local != null && remote == null) {
                recordIfFailed(
                    cloudSyncGateway.upsertCertificate(user.uid, local),
                    "sync course certificates"
                )
            } else if (local == null && remote != null) {
                repository.upsertCertificateDirect(
                    CertificateRecordEntity(
                        courseId = remote.courseId,
                        certificateCode = remote.certificateCode,
                        learnerName = remote.learnerName,
                        courseTitle = remote.courseTitle,
                        averageScorePercent = remote.averageScorePercent,
                        issuedAt = remote.issuedAtMs
                    )
                )
            }
        }

        val failure = firstSyncFailure
        accountState.value = if (failure == null) {
            accountState.value.copy(
                cloudSyncStatus = CloudSyncStatus.SYNCED,
                errorMessage = null
            )
        } else {
            accountState.value.copy(
                cloudSyncStatus = CloudSyncStatus.ERROR,
                errorMessage = FirestoreErrorHandler.formatUserFriendlyMessage(failure.first, failure.second)
            )
        }
    }

    private fun handleCloudWriteResult(result: Result<Unit>, actionDescription: String) {
        if (result.isFailure) {
            accountState.value = accountState.value.copy(
                cloudSyncStatus = CloudSyncStatus.ERROR,
                errorMessage = FirestoreErrorHandler.formatUserFriendlyMessage(
                    result.exceptionOrNull(),
                    actionDescription
                )
            )
        } else {
            accountState.value = accountState.value.copy(
                cloudSyncStatus = CloudSyncStatus.SYNCED,
                errorMessage = null
            )
        }
    }

    private fun pushProfileIfSignedIn() {
        val uid = accountState.value.authUser?.uid ?: return
        profileSyncJob?.cancel()
        profileSyncJob = viewModelScope.launch {
            if (cloudSyncDebounceMs > 0L) {
                delay(cloudSyncDebounceMs)
            }
            val currentUid = accountState.value.authUser?.uid
            if (currentUid != uid) return@launch
            val prefs = repository.userPreferencesFlow.first()
            val res = cloudSyncGateway.upsertUserProfile(uid, prefs)
            handleCloudWriteResult(res, "save your profile")
        }
    }

    private fun syncLessonRecordIfSignedIn(lessonId: String) {
        val uid = accountState.value.authUser?.uid ?: return
        lessonSyncJobs.remove(lessonId)?.cancel()
        lessonSyncJobs[lessonId] = viewModelScope.launch {
            if (accountState.value.authUser?.uid != uid) return@launch
            repository.getLessonProgress(lessonId)?.let { entity ->
                val res = cloudSyncGateway.upsertLessonProgress(uid, entity)
                if (res.isFailure) {
                    handleCloudWriteResult(res, "save lesson progress")
                    return@launch
                }
            }
            LearningCatalog.getLessonById(lessonId)?.let { lesson ->
                LearningCatalog.getAcademyCourseForLesson(lesson)?.id?.let { courseId ->
                    repository.getCourseEnrollment(courseId)?.let { enroll ->
                        val enrollRes = cloudSyncGateway.upsertCourseEnrollment(uid, enroll)
                        if (enrollRes.isFailure) {
                            handleCloudWriteResult(enrollRes, "save course enrollment")
                            return@launch
                        }
                    }
                }
            }
            val todayKey = DailyChallengeCatalog.currentDateKey()
            repository.getDailyActivity(todayKey)?.let { act ->
                val actRes = cloudSyncGateway.upsertDailyActivity(uid, act)
                handleCloudWriteResult(actRes, "save daily learning activity")
            }
        }
    }

    private val aiHistoryFlow = combine(
        repository.activeAiChatFlow,
        repository.askedQuestionsHistoryFlow,
        repository.aiGeneratedQuizzesFlow.map { entities ->
            val currentIds = HashSet<String>(entities.size)
            val parsed = entities.mapNotNull { entity ->
                currentIds.add(entity.id)
                val cached = parsedQuizCache[entity.id]
                val questions = if (cached != null && cached.questionsJson == entity.questionsJson) {
                    cached.questions
                } else {
                    val decoded = deserializeQuizQuestions(entity.questionsJson)
                    parsedQuizCache[entity.id] = QuizParseCacheEntry(entity.questionsJson, decoded)
                    decoded
                }
                if (questions.isEmpty()) null else {
                    val level = SkillLevel.entries.firstOrNull { it.id == entity.levelId } ?: SkillLevel.BEGINNER
                    AiGeneratedQuizSummary(
                        id = entity.id,
                        topic = entity.topic,
                        level = level,
                        languageCode = entity.languageCode,
                        bestScore = entity.bestScore,
                        totalQuestions = entity.totalQuestions,
                        createdAt = entity.createdAt,
                        questions = questions
                    )
                }
            }
            if (parsedQuizCache.size > 64) {
                parsedQuizCache.keys.retainAll(currentIds)
            }
            parsed
        }.flowOn(backgroundDispatcher)
    ) { activeChat, askedQuestions, parsedQuizzes ->
        Triple(activeChat, askedQuestions, parsedQuizzes)
    }

    private val coreLearningFlow = combine(
        repository.userPreferencesFlow,
        repository.lessonProgressFlow,
        repository.dailyChallengesFlow,
        repository.courseProjectProgressFlow
    ) { prefs, progressList, challengeRecords, projectRecords ->
        CoreLearningSnapshot(prefs, progressList, challengeRecords, projectRecords)
    }

    private val academyFlow = combine(
        repository.enrollmentsFlow,
        repository.dailyActivityFlow,
        repository.certificatesFlow
    ) { enrollments, dailyActivity, certificates ->
        AcademySnapshot(enrollments, dailyActivity, certificates)
    }

    private val learningDerivedFlow = combine(
        coreLearningFlow,
        academyFlow
    ) { core, academy ->
        val prefs = core.prefs
        val progressList = core.progressList
        val challengeRecords = core.challengeRecords
        val projectRecords = core.projectRecords

        val strings = LocalizationRegistry.stringsFor(prefs.language)
        val progressMap = progressList.associateBy { it.lessonId }
        val completedProjects = projectRecords.filter { it.isCompleted }.mapTo(HashSet()) { it.projectId }
        val enrollmentsByCourseId = academy.enrollments.associateBy { it.courseId }
        val certificatesByCourseId = academy.certificates.associateBy { it.courseId }

        val subjectSummaries = LearningCatalog.subjects.map { subject ->
            val subjectLessons = LearningCatalog.getLessonsForSubject(subject.id)
            val completedInSubject = subjectLessons.count { progressMap[it.id]?.isCompleted == true }
            SubjectProgressSummary(
                subject = subject,
                totalLessons = subjectLessons.size,
                completedLessons = completedInSubject
            )
        }
        val subjectSummaryById = subjectSummaries.associateBy { it.subject.id }

        val programmingSummaries = LearningCatalog.programmingCourses.map { course ->
            val courseLessons = LearningCatalog.getLessonsForCourse(course.id)
            val completedInCourse = courseLessons.count { progressMap[it.id]?.isCompleted == true }
            ProgrammingCourseProgressSummary(
                course = course,
                totalLessons = courseLessons.size,
                completedLessons = completedInCourse,
                isProjectCompleted = completedProjects.contains(course.finalProject.id)
            )
        }

        val academySummaries = LearningCatalog.academyCourses.map { course ->
            val courseLessons = LearningCatalog.getLessonsForAcademyCourse(course.id)
            val completedInCourse = courseLessons.count { progressMap[it.id]?.isCompleted == true }
            val quizAttempts = courseLessons.mapNotNull { lesson ->
                val p = progressMap[lesson.id]
                if (p != null && p.quizTotalQuestions > 0) p else null
            }
            val passedCount = quizAttempts.count { it.bestQuizScore * 2 >= it.quizTotalQuestions }
            val avgQuizPct = if (quizAttempts.isEmpty()) 0 else {
                quizAttempts.map { (it.bestQuizScore * 100f) / it.quizTotalQuestions }.average().roundToInt()
            }
            val enrollment = enrollmentsByCourseId[course.id]
            val implicitEnrolled = completedInCourse > 0 || quizAttempts.isNotEmpty()
            AcademyCourseProgressSummary(
                course = course,
                localizedTitle = AcademyCatalog.localizedTitle(course, prefs.language),
                isEnrolled = enrollment != null || implicitEnrolled,
                lastAccessedAt = enrollment?.lastAccessedAt ?: 0L,
                totalLessons = courseLessons.size,
                completedLessons = completedInCourse,
                completedQuizzes = quizAttempts.size,
                passedQuizzes = passedCount,
                averageQuizPercent = avgQuizPct,
                certificateRecord = certificatesByCourseId[course.id]
            )
        }

        val enrolledAcademy = academySummaries
            .filter { it.isEnrolled }
            .sortedByDescending { it.lastAccessedAt }

        val recentIncomplete = progressList
            .filter { !it.isCompleted && it.lastOpenedAt > 0L }
            .sortedByDescending { it.lastOpenedAt }
            .mapNotNull { LearningCatalog.getLessonById(it.lessonId) }
            .take(4)

        val bookmarked = progressList
            .filter { it.isBookmarked }
            .mapNotNull { LearningCatalog.getLessonById(it.lessonId) }

        val completed = progressList
            .filter { it.isCompleted }
            .sortedByDescending { it.completedAt ?: it.lastOpenedAt }
            .mapNotNull { LearningCatalog.getLessonById(it.lessonId) }

        val allQuizAttempts = progressList.filter { it.quizTotalQuestions > 0 }
        val overallQuizAvg = if (allQuizAttempts.isEmpty()) 0 else {
            allQuizAttempts.map { (it.bestQuizScore * 100f) / it.quizTotalQuestions }.average().roundToInt()
        }
        val totalLessons = LearningCatalog.allLessons.size
        val overallPercent = if (totalLessons == 0) 0 else {
            ((completed.size * 100f) / totalLessons.toFloat()).roundToInt().coerceIn(0, 100)
        }

        val continueTargetId = recentIncomplete.firstOrNull()?.id
            ?: enrolledAcademy.firstOrNull()?.let { summary ->
                LearningCatalog.getLessonsForAcademyCourse(summary.course.id)
                    .firstOrNull { progressMap[it.id]?.isCompleted != true }?.id
            }
            ?: LearningCatalog.allLessons.firstOrNull { progressMap[it.id]?.isCompleted != true }?.id
            ?: LearningCatalog.allLessons.firstOrNull()?.id
            ?: "py_b1"

        val todayKey = DailyChallengeCatalog.currentDateKey()
        val todayActivity = academy.dailyActivity.firstOrNull { it.dateKey == todayKey }
        val streakDays = computeActiveStreak(academy.dailyActivity, DailyChallengeCatalog.currentEpochDay())

        val dailyChallenge = LocalizedLessonContentRegistry.localizeChallenge(
            LearningCatalog.dailyChallenge,
            prefs.language
        )
        val challengeRecord = challengeRecords.firstOrNull { it.challengeId == dailyChallenge.id }
        val lessonXp = completed.size * 20
        val challengeXp = challengeRecords.sumOf { it.xpEarned }
        val projectXp = completedProjects.size * 30

        val achievements = AchievementCalculator.compute(
            completedLessonCount = completed.size,
            progressList = progressList,
            completedProjectsCount = completedProjects.size,
            activeStreakDays = streakDays,
            challengesAnsweredCount = challengeRecords.size,
            certificatesCount = academy.certificates.size,
            dailyActivities = academy.dailyActivity
        )

        LearningDerivedData(
            strings = strings,
            prefs = prefs,
            progressMap = progressMap,
            completedProjects = completedProjects,
            subjectSummaries = subjectSummaries,
            subjectSummaryById = subjectSummaryById,
            programmingSummaries = programmingSummaries,
            academySummaries = academySummaries,
            enrolledAcademy = enrolledAcademy,
            recentIncomplete = recentIncomplete,
            recommendedLessons = LearningCatalog.recommendedLessonsFor(prefs.audience),
            bookmarked = bookmarked,
            completed = completed,
            totalLessons = totalLessons,
            overallPercent = overallPercent,
            overallQuizAvg = overallQuizAvg,
            totalXpEarned = lessonXp + challengeXp + projectXp,
            dailyChallenge = dailyChallenge,
            challengeRecord = challengeRecord,
            dailyActivity = academy.dailyActivity,
            todayActivity = todayActivity,
            streakDays = streakDays,
            certificates = academy.certificates,
            continueTargetId = continueTargetId,
            achievements = achievements
        )
    }.flowOn(backgroundDispatcher)

    private val searchDerivedFlow = combine(
        localFilterState.map { SearchCriteria(it.searchQuery, it.selectedLevelFilter) }.distinctUntilChanged(),
        repository.userPreferencesFlow.map { it.language to it.audience }.distinctUntilChanged()
    ) { criteria, (language, audience) ->
        val strings = LocalizationRegistry.stringsFor(language)
        val matchingSubjectIds = LearningCatalog.filterSubjects(criteria.query, strings).map { it.id }
        val matchingCourses = LearningCatalog.filterProgrammingCourses(criteria.query)
        val matchingAcademyIds = LearningCatalog.filterAcademyCourses(criteria.query).mapTo(LinkedHashSet()) { it.id }
        val matchingLessons = LearningCatalog.filterLessons(
            query = criteria.query,
            audience = audience,
            level = criteria.level,
            strings = strings
        )
        SearchDerivedData(
            filteredSubjectIds = matchingSubjectIds,
            filteredProgrammingCourses = matchingCourses,
            filteredAcademyCourseIds = matchingAcademyIds,
            filteredLessons = matchingLessons
        )
    }.flowOn(backgroundDispatcher)

    val uiState: StateFlow<SmartLifeUiState> = combine(
        learningDerivedFlow,
        searchDerivedFlow,
        aiHistoryFlow,
        localFilterState,
        accountState
    ) { derived: LearningDerivedData,
        searchDerived: SearchDerivedData,
        aiHistory: Triple<List<AiChatHistoryEntity>, List<AiChatHistoryEntity>, List<AiGeneratedQuizSummary>>,
        localState: LocalFilterState,
        acctState: AccountLocalState ->

        val prefs = derived.prefs
        val matchingSubjects = searchDerived.filteredSubjectIds.mapNotNull { derived.subjectSummaryById[it] }

        SmartLifeUiState(
            language = prefs.language,
            strings = derived.strings,
            audience = prefs.audience,
            preferredLevel = prefs.preferredLevel,
            favouriteSubjects = prefs.favouriteSubjects,
            parentalConsentConfirmed = prefs.parentalConsentConfirmed,
            themeMode = prefs.themeMode,
            largeTextEnabled = prefs.largeTextEnabled,
            learnerName = prefs.learnerName,
            authUser = acctState.authUser,
            cloudSyncStatus = acctState.cloudSyncStatus,
            isAccountBusy = acctState.isAccountBusy,
            accountFeedbackMessage = acctState.feedbackMessage,
            accountErrorMessage = acctState.errorMessage,
            requiresRecentLoginForDelete = acctState.requiresRecentLoginForDelete,
            achievements = derived.achievements,
            searchQuery = localState.searchQuery,
            selectedLevelFilter = localState.selectedLevelFilter,
            isLanguageSheetOpen = localState.isLanguageSheetOpen,
            subjectsWithProgress = derived.subjectSummaries,
            programmingCoursesWithProgress = derived.programmingSummaries,
            academyCoursesWithProgress = derived.academySummaries,
            enrolledAcademyCourses = derived.enrolledAcademy,
            filteredSubjects = matchingSubjects,
            filteredProgrammingCourses = searchDerived.filteredProgrammingCourses,
            filteredAcademyCourseIds = searchDerived.filteredAcademyCourseIds,
            filteredLessons = searchDerived.filteredLessons,
            popularCourses = LearningCatalog.popularCourses,
            continueLearningLessons = derived.recentIncomplete,
            recommendedLessons = derived.recommendedLessons,
            bookmarkedLessons = derived.bookmarked,
            completedLessons = derived.completed,
            progressByLessonId = derived.progressMap,
            completedProjectIds = derived.completedProjects,
            totalLessonsCount = derived.totalLessons,
            totalCompletedCount = derived.completed.size,
            overallLearningPercent = derived.overallPercent,
            overallQuizAveragePercent = derived.overallQuizAvg,
            totalXpEarned = derived.totalXpEarned,
            dailyChallenge = derived.dailyChallenge,
            dailyChallengeRecord = derived.challengeRecord,
            dailyActivityHistory = derived.dailyActivity,
            todayActivity = derived.todayActivity,
            activeStreakDays = derived.streakDays,
            earnedCertificates = derived.certificates,
            continueLearningTargetLessonId = derived.continueTargetId,
            aiConnectionStatus = aiGateway.connectionStatus,
            aiTutorMode = localState.aiTutorMode,
            aiDraftPrompt = localState.aiDraftPrompt,
            aiSelectedSubjectId = localState.aiSelectedSubjectId,
            aiTargetLevel = localState.aiTargetLevel,
            aiChatMessages = aiHistory.first,
            aiAskedQuestionsHistory = aiHistory.second,
            aiGeneratedQuizzes = aiHistory.third,
            aiIsGenerating = localState.aiIsGenerating,
            aiStreamingText = localState.aiStreamingText,
            aiErrorMessage = localState.aiErrorMessage,
            aiQuizTopicDraft = localState.aiQuizTopicDraft,
            aiQuizQuestionCount = localState.aiQuizQuestionCount,
            aiQuizIsGenerating = localState.aiQuizIsGenerating,
            activeGeneratedQuiz = localState.activeGeneratedQuiz,
            voiceStatus = localState.voiceStatus,
            voicePartialTranscript = localState.voicePartialTranscript,
            voiceSpeakingMessageId = localState.voiceSpeakingMessageId,
            voiceAutoSpeakEnabled = localState.voiceAutoSpeakEnabled,
            voiceSpeechRecognitionAvailable = localState.voiceSpeechRecognitionAvailable,
            voiceTtsSupportedLanguages = localState.voiceTtsSupportedLanguages,
            voiceErrorMessage = localState.voiceErrorMessage,
            voicePermissionDeniedPermanently = localState.voicePermissionDeniedPermanently
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SmartLifeUiState(aiConnectionStatus = aiGateway.connectionStatus)
    )

    private fun computeActiveStreak(history: List<DailyActivityEntity>, todayEpochDay: Long): Int {
        val activeKeys = history
            .filter { it.lessonsCompleted > 0 || it.quizzesCompleted > 0 || it.challengesCompleted > 0 }
            .map { it.dateKey }
            .toSet()
        if (activeKeys.isEmpty()) return 0
        var streak = 0
        var checkDay = todayEpochDay
        if (!activeKeys.contains(DailyChallengeCatalog.currentDateKey(checkDay))) {
            checkDay -= 1
        }
        while (activeKeys.contains(DailyChallengeCatalog.currentDateKey(checkDay))) {
            streak += 1
            checkDay -= 1
        }
        return streak
    }

    fun dismissAccountBanners() {
        accountState.value = accountState.value.copy(
            feedbackMessage = null,
            errorMessage = null,
            requiresRecentLoginForDelete = false
        )
    }

    fun signInWithGoogle(activityContext: Context) {
        if (accountState.value.isAccountBusy) return
        viewModelScope.launch {
            accountState.value = accountState.value.copy(
                isAccountBusy = true,
                feedbackMessage = null,
                errorMessage = null,
                requiresRecentLoginForDelete = false
            )
            when (val res = authGateway.signInWithGoogle(activityContext)) {
                is AuthActionResult.Success -> {
                    accountState.value = accountState.value.copy(
                        isAccountBusy = false,
                        authUser = res.user,
                        feedbackMessage = "Signed in as ${res.user.email ?: res.user.displayName ?: "Learner"}. Syncing your learning dashboard..."
                    )
                }
                is AuthActionResult.Cancelled -> {
                    accountState.value = accountState.value.copy(isAccountBusy = false)
                }
                is AuthActionResult.Error -> {
                    accountState.value = accountState.value.copy(
                        isAccountBusy = false,
                        errorMessage = res.message
                    )
                }
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            accountState.value = accountState.value.copy(
                isAccountBusy = true,
                feedbackMessage = null,
                errorMessage = null
            )
            authGateway.signOut(context) {
                activeCloudSyncJob?.cancel()
                lastSyncedUid = null
            }
            accountState.value = accountState.value.copy(
                isAccountBusy = false,
                authUser = null,
                cloudSyncStatus = CloudSyncStatus.GUEST_LOCAL_ONLY,
                feedbackMessage = "Signed out. You are now exploring in Guest Mode on this device."
            )
        }
    }

    fun syncNow() {
        val user = accountState.value.authUser ?: return
        triggerInitialCloudSync(user)
    }

    fun deleteAccountAndData(context: Context) {
        if (accountState.value.isAccountBusy) return
        val user = accountState.value.authUser
        if (user == null) {
            viewModelScope.launch {
                repository.resetAllProgress()
                repository.resetProfileSettings()
                accountState.value = accountState.value.copy(
                    feedbackMessage = "Local guest progress and profile settings deleted from this device."
                )
            }
            return
        }

        viewModelScope.launch {
            accountState.value = accountState.value.copy(
                isAccountBusy = true,
                feedbackMessage = null,
                errorMessage = null,
                requiresRecentLoginForDelete = false
            )
            activeCloudSyncJob?.cancel()
            val result = authGateway.deleteAuthUser(context) { uid ->
                cloudSyncGateway.deleteAllCloudUserData(uid)
            }
            if (result.isSuccess) {
                lastSyncedUid = null
                repository.resetAllProgress()
                repository.resetProfileSettings()
                accountState.value = AccountLocalState(
                    authUser = null,
                    cloudSyncStatus = CloudSyncStatus.GUEST_LOCAL_ONLY,
                    isAccountBusy = false,
                    feedbackMessage = "Your SMART LIFE cloud account and learning data have been permanently deleted."
                )
            } else {
                val ex = result.exceptionOrNull()
                val needsReauth = ex is FirebaseAuthRecentLoginRequiredException
                accountState.value = accountState.value.copy(
                    isAccountBusy = false,
                    requiresRecentLoginForDelete = needsReauth,
                    errorMessage = if (needsReauth) {
                        "For security, please sign in with Google again before permanently deleting your account."
                    } else {
                        "Unable to delete account: ${ex?.message ?: "Please check your internet connection."}"
                    }
                )
            }
        }
    }

    fun saveValidatedAccountProfile(
        displayName: String,
        preferredLevel: SkillLevel,
        audience: AudienceGroup,
        favouriteSubjects: Set<String>,
        parentalConsentConfirmed: Boolean
    ): Boolean {
        val nameErr = ProfileValidation.validateDisplayName(displayName)
        if (nameErr != null) {
            accountState.value = accountState.value.copy(
                errorMessage = nameErr,
                feedbackMessage = null
            )
            return false
        }
        val consentErr = ProfileValidation.validateChildSafetyConsent(audience, parentalConsentConfirmed)
        if (consentErr != null) {
            accountState.value = accountState.value.copy(
                errorMessage = consentErr,
                feedbackMessage = null
            )
            return false
        }

        viewModelScope.launch {
            val currentPrefs = repository.userPreferencesFlow.first()
            repository.applyCloudProfilePreferences(
                learnerName = displayName.trim(),
                language = currentPrefs.language,
                preferredLevel = preferredLevel,
                audience = audience,
                favouriteSubjects = favouriteSubjects.take(16).toSet(),
                parentalConsentConfirmed = if (audience == AudienceGroup.CHILDREN) parentalConsentConfirmed else false,
                largeTextEnabled = currentPrefs.largeTextEnabled,
                themeMode = currentPrefs.themeMode
            )
            val signedInUid = accountState.value.authUser?.uid
            if (signedInUid != null) {
                val updatedPrefs = repository.userPreferencesFlow.first()
                val syncRes = cloudSyncGateway.upsertUserProfile(signedInUid, updatedPrefs)
                accountState.value = if (syncRes.isSuccess) {
                    accountState.value.copy(
                        cloudSyncStatus = CloudSyncStatus.SYNCED,
                        feedbackMessage = "Profile saved and synced to your personal account.",
                        errorMessage = null
                    )
                } else {
                    accountState.value.copy(
                        cloudSyncStatus = CloudSyncStatus.ERROR,
                        feedbackMessage = "Saved on this device.",
                        errorMessage = FirestoreErrorHandler.formatUserFriendlyMessage(
                            syncRes.exceptionOrNull(),
                            "save your profile"
                        )
                    )
                }
            } else {
                accountState.value = accountState.value.copy(
                    feedbackMessage = "Profile saved locally on this device (Guest Mode).",
                    errorMessage = null
                )
            }
        }
        return true
    }

    fun setLanguage(language: AppLanguage) {
        stopAllVoiceActivity()
        localFilterState.value = localFilterState.value.copy(
            isLanguageSheetOpen = false,
            voiceErrorMessage = null
        )
        viewModelScope.launch {
            repository.setLanguage(language)
            pushProfileIfSignedIn()
        }
    }

    fun openLanguageSheet() {
        localFilterState.value = localFilterState.value.copy(isLanguageSheetOpen = true)
    }

    fun closeLanguageSheet() {
        localFilterState.value = localFilterState.value.copy(isLanguageSheetOpen = false)
    }

    fun setAudience(audience: AudienceGroup) {
        viewModelScope.launch {
            repository.setAudience(audience)
            pushProfileIfSignedIn()
        }
    }

    fun setPreferredLevel(level: SkillLevel) {
        viewModelScope.launch {
            repository.setPreferredLevel(level)
            pushProfileIfSignedIn()
        }
    }

    fun toggleFavouriteSubject(subjectId: String) {
        viewModelScope.launch {
            repository.toggleFavouriteSubject(subjectId)
            pushProfileIfSignedIn()
        }
    }

    fun setParentalConsentConfirmed(confirmed: Boolean) {
        viewModelScope.launch {
            repository.setParentalConsentConfirmed(confirmed)
            pushProfileIfSignedIn()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
            pushProfileIfSignedIn()
        }
    }

    fun toggleQuickTheme() {
        val current = uiState.value.themeMode
        val next = when (current) {
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
        setThemeMode(next)
    }

    fun setLargeTextEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setLargeTextEnabled(enabled)
            pushProfileIfSignedIn()
        }
    }

    fun setLearnerName(name: String) {
        val err = ProfileValidation.validateDisplayName(name)
        if (err != null) {
            accountState.value = accountState.value.copy(errorMessage = err, feedbackMessage = null)
            return
        }
        viewModelScope.launch {
            repository.setLearnerName(name)
            pushProfileIfSignedIn()
            accountState.value = accountState.value.copy(
                feedbackMessage = "Display name updated.",
                errorMessage = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val prev = _liveSearchQuery.value
        _liveSearchQuery.value = query
        searchDebounceJob?.cancel()
        if (searchDebounceMs <= 0L || query.isBlank() || abs(query.length - prev.length) > 1) {
            if (localFilterState.value.searchQuery != query) {
                localFilterState.value = localFilterState.value.copy(searchQuery = query)
            }
        } else {
            searchDebounceJob = viewModelScope.launch {
                delay(searchDebounceMs)
                if (localFilterState.value.searchQuery != query) {
                    localFilterState.value = localFilterState.value.copy(searchQuery = query)
                }
            }
        }
    }

    fun selectLevelFilter(level: SkillLevel?) {
        localFilterState.value = localFilterState.value.copy(selectedLevelFilter = level)
    }

    fun toggleAcademyEnrollment(courseId: String) {
        viewModelScope.launch {
            repository.toggleEnrollment(courseId)
            val uid = accountState.value.authUser?.uid ?: return@launch
            val enroll = repository.getCourseEnrollment(courseId)
            val res = if (enroll != null) {
                cloudSyncGateway.upsertCourseEnrollment(uid, enroll)
            } else {
                cloudSyncGateway.deleteCourseEnrollment(uid, courseId)
            }
            handleCloudWriteResult(res, "update course enrollment")
        }
    }

    fun claimCertificate(courseId: String) {
        val state = uiState.value
        val summary = state.academyCoursesWithProgress.firstOrNull { it.course.id == courseId } ?: return
        if (!summary.isEligibleForCertificate) return
        viewModelScope.launch {
            val cert = repository.issueCertificate(
                courseId = courseId,
                learnerName = state.learnerName,
                courseTitle = summary.course.certificateTitle,
                averageScorePercent = summary.averageQuizPercent
            )
            accountState.value.authUser?.uid?.let { uid ->
                val res = cloudSyncGateway.upsertCertificate(uid, cert)
                handleCloudWriteResult(res, "save course certificate")
            }
        }
    }

    private suspend fun checkAndAutoIssueCertificate(lessonId: String) {
        val lesson = LearningCatalog.getLessonById(lessonId) ?: return
        val academyCourse = LearningCatalog.getAcademyCourseForLesson(lesson) ?: return
        val courseLessons = LearningCatalog.getLessonsForAcademyCourse(academyCourse.id)
        if (courseLessons.isEmpty()) return

        val progressMap = repository.lessonProgressFlow.first().associateBy { it.lessonId }
        val completedCount = courseLessons.count { progressMap[it.id]?.isCompleted == true }
        val quizAttempts = courseLessons.mapNotNull { l ->
            val p = progressMap[l.id]
            if (p != null && p.quizTotalQuestions > 0) p else null
        }
        val passedCount = quizAttempts.count { it.bestQuizScore * 2 >= it.quizTotalQuestions }
        if (completedCount == courseLessons.size && passedCount == courseLessons.size) {
            val avgPct = if (quizAttempts.isEmpty()) 100 else {
                quizAttempts.map { (it.bestQuizScore * 100f) / it.quizTotalQuestions }.average().roundToInt()
            }
            val learner = repository.userPreferencesFlow.first().learnerName
            val cert = repository.issueCertificate(
                courseId = academyCourse.id,
                learnerName = learner,
                courseTitle = academyCourse.certificateTitle,
                averageScorePercent = avgPct
            )
            accountState.value.authUser?.uid?.let { uid ->
                val res = cloudSyncGateway.upsertCertificate(uid, cert)
                handleCloudWriteResult(res, "save course certificate")
            }
        }
    }

    fun markLessonOpened(lessonId: String) {
        viewModelScope.launch {
            repository.markLessonOpened(lessonId)
            syncLessonRecordIfSignedIn(lessonId)
        }
    }

    fun toggleLessonCompleted(lessonId: String) {
        viewModelScope.launch {
            repository.toggleLessonCompleted(lessonId)
            checkAndAutoIssueCertificate(lessonId)
            syncLessonRecordIfSignedIn(lessonId)
        }
    }

    fun toggleLessonBookmark(lessonId: String) {
        viewModelScope.launch {
            repository.toggleLessonBookmark(lessonId)
            syncLessonRecordIfSignedIn(lessonId)
        }
    }

    fun recordQuizResult(lessonId: String, score: Int, totalQuestions: Int) {
        viewModelScope.launch {
            repository.recordQuizResult(lessonId, score, totalQuestions)
            checkAndAutoIssueCertificate(lessonId)
            syncLessonRecordIfSignedIn(lessonId)
        }
    }

    fun toggleCourseProjectCompleted(courseId: String, projectId: String) {
        viewModelScope.launch {
            repository.toggleCourseProjectCompleted(courseId, projectId)
            val uid = accountState.value.authUser?.uid ?: return@launch
            val todayKey = DailyChallengeCatalog.currentDateKey()
            repository.getDailyActivity(todayKey)?.let { act ->
                val res = cloudSyncGateway.upsertDailyActivity(uid, act)
                handleCloudWriteResult(res, "save project activity")
            }
        }
    }

    fun submitDailyChallengeAnswer(selectedIndex: Int) {
        val challenge = uiState.value.dailyChallenge
        val isCorrect = selectedIndex == challenge.question.correctIndex
        viewModelScope.launch {
            repository.recordDailyChallenge(
                challengeId = challenge.id,
                isCorrect = isCorrect,
                xpReward = challenge.xpReward
            )
            val uid = accountState.value.authUser?.uid ?: return@launch
            val todayKey = DailyChallengeCatalog.currentDateKey()
            repository.getDailyActivity(todayKey)?.let { act ->
                val res = cloudSyncGateway.upsertDailyActivity(uid, act)
                handleCloudWriteResult(res, "save daily challenge activity")
            }
        }
    }

    fun prepareAiTutorForLesson(lessonId: String, autoSubmit: Boolean = true) {
        val state = uiState.value
        val lesson = LearningCatalog.getLocalizedLesson(lessonId, state.language)
            ?: LearningCatalog.getLessonById(lessonId)
            ?: return
        val mode = if (lesson.courseId == "course_python" || lesson.subjectId == "programming") {
            AiTutorMode.PYTHON_TUTOR
        } else {
            AiTutorMode.GENERAL
        }
        val prompt = "Teach me step by step about '${lesson.title}' in ${state.language.englishName} (${state.language.nativeName}). Include a simple real-life example and one practice question."
        if (!autoSubmit || !isAiChatInFlight.get()) {
            _liveAiDraftPrompt.value = prompt
            localFilterState.value = localFilterState.value.copy(
                aiTutorMode = mode,
                aiSelectedSubjectId = lesson.subjectId,
                aiTargetLevel = lesson.level,
                aiDraftPrompt = if (_liveAiDraftPrompt.subscriptionCount.value == 0) prompt else localFilterState.value.aiDraftPrompt,
                aiErrorMessage = null
            )
        }
        if (autoSubmit && !isAiChatInFlight.get()) {
            submitAiTeacherPrompt(prompt)
        }
    }

    fun prepareAiTutorForAcademyCourse(courseId: String) {
        val course = LearningCatalog.getAcademyCourseById(courseId) ?: return
        val subjectId = course.subjectIds.firstOrNull()
        val mode = if (courseId == "academy_python_programming") AiTutorMode.PYTHON_TUTOR else AiTutorMode.GENERAL
        val prompt = "I am starting the course '${course.title}'. Give me a friendly overview and 1 beginner warm-up exercise."
        if (!isAiChatInFlight.get()) {
            _liveAiDraftPrompt.value = prompt
            localFilterState.value = localFilterState.value.copy(
                aiTutorMode = mode,
                aiSelectedSubjectId = subjectId,
                aiTargetLevel = uiState.value.preferredLevel,
                aiDraftPrompt = if (_liveAiDraftPrompt.subscriptionCount.value == 0) prompt else localFilterState.value.aiDraftPrompt,
                aiErrorMessage = null
            )
            submitAiTeacherPrompt(prompt)
        }
    }

    fun selectAiTutorMode(mode: AiTutorMode) {
        localFilterState.value = localFilterState.value.copy(
            aiTutorMode = mode,
            aiErrorMessage = null
        )
    }

    fun updateAiDraftPrompt(prompt: String) {
        _liveAiDraftPrompt.value = prompt
        if (_liveAiDraftPrompt.subscriptionCount.value == 0) {
            localFilterState.value = localFilterState.value.copy(aiDraftPrompt = prompt)
        }
    }

    fun updateAiSelectedSubject(subjectId: String?) {
        localFilterState.value = localFilterState.value.copy(aiSelectedSubjectId = subjectId)
    }

    fun updateAiTargetLevel(level: SkillLevel) {
        localFilterState.value = localFilterState.value.copy(aiTargetLevel = level)
    }

    fun updateAiQuizTopic(topic: String) {
        _liveAiQuizTopicDraft.value = topic
        if (_liveAiQuizTopicDraft.subscriptionCount.value == 0) {
            localFilterState.value = localFilterState.value.copy(aiQuizTopicDraft = topic)
        }
    }

    fun updateAiQuizQuestionCount(count: Int) {
        localFilterState.value = localFilterState.value.copy(aiQuizQuestionCount = count.coerceIn(3, 5))
    }

    fun dismissAiError() {
        localFilterState.value = localFilterState.value.copy(aiErrorMessage = null)
    }

    fun onVoiceMicTapped(
        hasAudioPermission: Boolean,
        onRequestPermission: () -> Unit
    ) {
        val current = localFilterState.value
        if (current.voiceStatus == VoiceTutorStatus.LISTENING) {
            stopVoiceListening()
            return
        }
        if (current.voiceStatus == VoiceTutorStatus.SPEAKING) {
            stopVoiceSpeaking()
        }
        if (!hasAudioPermission) {
            onRequestPermission()
            return
        }
        if (!aiVoiceController.isSpeechRecognitionAvailable()) {
            localFilterState.value = localFilterState.value.copy(
                voiceStatus = VoiceTutorStatus.IDLE,
                voiceSpeechRecognitionAvailable = false,
                voiceErrorMessage = "Speech recognition is not available on this device. Enable Google Speech Services in Android Settings or type your question below."
            )
            return
        }
        startVoiceListening(uiState.value.language)
    }

    fun onRecordAudioPermissionResult(granted: Boolean, shouldShowRationale: Boolean) {
        if (granted) {
            localFilterState.value = localFilterState.value.copy(
                voicePermissionDeniedPermanently = false,
                voiceErrorMessage = null
            )
            onVoiceMicTapped(hasAudioPermission = true, onRequestPermission = {})
        } else {
            localFilterState.value = localFilterState.value.copy(
                voiceStatus = VoiceTutorStatus.IDLE,
                voicePartialTranscript = "",
                voicePermissionDeniedPermanently = !shouldShowRationale,
                voiceErrorMessage = "Microphone permission is needed to ask questions by voice. SMART LIFE only listens after you tap the microphone and never stores voice recordings."
            )
        }
    }

    private fun startVoiceListening(language: AppLanguage) {
        localFilterState.value = localFilterState.value.copy(
            voiceStatus = VoiceTutorStatus.LISTENING,
            voicePartialTranscript = "",
            voiceErrorMessage = null,
            voicePermissionDeniedPermanently = false,
            voiceSpeechRecognitionAvailable = true
        )
        aiVoiceController.startListening(
            language = language,
            callbacks = object : VoiceRecognitionCallbacks {
                override fun onReady() {
                    if (localFilterState.value.voiceStatus == VoiceTutorStatus.IDLE) {
                        localFilterState.value = localFilterState.value.copy(
                            voiceStatus = VoiceTutorStatus.LISTENING
                        )
                    }
                }

                override fun onPartialTranscript(text: String) {
                    localFilterState.value = localFilterState.value.copy(
                        voicePartialTranscript = text
                    )
                }

                override fun onFinalTranscript(text: String) {
                    val trimmed = text.trim()
                    if (trimmed.isEmpty()) {
                        localFilterState.value = localFilterState.value.copy(
                            voiceStatus = VoiceTutorStatus.IDLE,
                            voicePartialTranscript = ""
                        )
                        return
                    }
                    localFilterState.value = localFilterState.value.copy(
                        voiceStatus = VoiceTutorStatus.PROCESSING,
                        voicePartialTranscript = ""
                    )
                    submitAiTeacherPrompt(overridePrompt = trimmed, fromVoice = true)
                }

                override fun onError(message: String, isCancelledByUser: Boolean) {
                    localFilterState.value = localFilterState.value.copy(
                        voiceStatus = VoiceTutorStatus.IDLE,
                        voicePartialTranscript = "",
                        voiceErrorMessage = if (isCancelledByUser) null else message
                    )
                }
            }
        )
    }

    fun stopVoiceListening() {
        aiVoiceController.stopListening()
        localFilterState.value = localFilterState.value.copy(
            voiceStatus = VoiceTutorStatus.IDLE,
            voicePartialTranscript = ""
        )
    }

    fun speakAiMessage(messageId: Long?, text: String, language: AppLanguage = uiState.value.language) {
        val current = localFilterState.value
        if (current.voiceStatus == VoiceTutorStatus.SPEAKING && current.voiceSpeakingMessageId == messageId) {
            stopVoiceSpeaking()
            return
        }
        if (current.voiceStatus == VoiceTutorStatus.LISTENING) {
            aiVoiceController.stopListening()
        }
        localFilterState.value = localFilterState.value.copy(
            voiceErrorMessage = null,
            voicePartialTranscript = ""
        )
        aiVoiceController.speak(
            messageId = messageId,
            text = text,
            language = language,
            callbacks = voiceSynthesisCallbacks
        )
    }

    fun stopVoiceSpeaking() {
        aiVoiceController.stopSpeaking()
        localFilterState.value = localFilterState.value.copy(
            voiceStatus = if (localFilterState.value.voiceStatus == VoiceTutorStatus.SPEAKING) {
                VoiceTutorStatus.IDLE
            } else {
                localFilterState.value.voiceStatus
            },
            voiceSpeakingMessageId = null
        )
    }

    fun stopAllVoiceActivity() {
        val status = localFilterState.value.voiceStatus
        if (status == VoiceTutorStatus.LISTENING) {
            aiVoiceController.stopListening()
        }
        if (status == VoiceTutorStatus.SPEAKING) {
            aiVoiceController.stopSpeaking()
        }
        if (status != VoiceTutorStatus.IDLE) {
            localFilterState.value = localFilterState.value.copy(
                voiceStatus = VoiceTutorStatus.IDLE,
                voicePartialTranscript = "",
                voiceSpeakingMessageId = null
            )
        }
    }

    fun toggleVoiceAutoSpeak() {
        val next = !localFilterState.value.voiceAutoSpeakEnabled
        if (!next && localFilterState.value.voiceStatus == VoiceTutorStatus.SPEAKING) {
            aiVoiceController.stopSpeaking()
        }
        localFilterState.value = localFilterState.value.copy(
            voiceAutoSpeakEnabled = next,
            voiceStatus = if (!next && localFilterState.value.voiceStatus == VoiceTutorStatus.SPEAKING) {
                VoiceTutorStatus.IDLE
            } else {
                localFilterState.value.voiceStatus
            },
            voiceSpeakingMessageId = if (!next) null else localFilterState.value.voiceSpeakingMessageId
        )
    }

    fun dismissVoiceError() {
        localFilterState.value = localFilterState.value.copy(
            voiceErrorMessage = null,
            voicePermissionDeniedPermanently = false
        )
    }

    fun cancelAiTeacherRequest() {
        activeChatJob?.cancel()
        isAiChatInFlight.set(false)
        _liveAiStreamingText.value = ""
        localFilterState.value = localFilterState.value.copy(
            aiIsGenerating = false,
            aiStreamingText = "",
            voiceStatus = if (localFilterState.value.voiceStatus == VoiceTutorStatus.PROCESSING) {
                VoiceTutorStatus.IDLE
            } else {
                localFilterState.value.voiceStatus
            }
        )
    }

    fun submitAiTeacherPrompt(overridePrompt: String? = null, fromVoice: Boolean = false) {
        val state = uiState.value
        val rawPrompt = overridePrompt ?: _liveAiDraftPrompt.value.ifBlank { state.aiDraftPrompt }
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty()) return
        if (!isAiChatInFlight.compareAndSet(false, true)) return

        val effectiveMode = if (state.aiTutorMode == AiTutorMode.QUIZ_GENERATOR || state.aiTutorMode == AiTutorMode.HISTORY) {
            AiTutorMode.GENERAL
        } else {
            state.aiTutorMode
        }

        val request = AiTeacherRequest(
            prompt = prompt,
            responseLanguage = state.language,
            audience = state.audience,
            subjectId = if (effectiveMode == AiTutorMode.PYTHON_TUTOR) "programming" else state.aiSelectedSubjectId,
            targetLevel = state.aiTargetLevel,
            mode = effectiveMode,
            history = state.aiChatMessages
                .filter { !it.isError }
                .map { AiChatMessageInput(role = it.role, text = it.content) }
        )

        if (overridePrompt == null) {
            _liveAiDraftPrompt.value = ""
        }
        _liveAiStreamingText.value = ""
        localFilterState.value = localFilterState.value.copy(
            aiTutorMode = effectiveMode,
            aiDraftPrompt = if (overridePrompt == null) "" else localFilterState.value.aiDraftPrompt,
            aiIsGenerating = true,
            aiStreamingText = "",
            aiErrorMessage = null,
            voiceStatus = if (fromVoice) VoiceTutorStatus.PROCESSING else localFilterState.value.voiceStatus
        )

        activeChatJob = viewModelScope.launch {
            try {
                repository.saveAiChatMessage(
                    AiChatHistoryEntity(
                        mode = effectiveMode.id,
                        subjectId = request.subjectId,
                        levelId = request.targetLevel.id,
                        languageCode = request.responseLanguage.code,
                        role = "user",
                        content = prompt,
                        isError = false,
                        inActiveChat = true
                    )
                )

                aiGateway.streamReply(request).collect { event ->
                    when (event) {
                        is AiTeacherStreamEvent.Chunk -> {
                            _liveAiStreamingText.value = event.partialText
                            if (_liveAiStreamingText.subscriptionCount.value == 0) {
                                localFilterState.value = localFilterState.value.copy(
                                    aiStreamingText = event.partialText
                                )
                            }
                        }
                        is AiTeacherStreamEvent.Completed -> {
                            val savedMessageId = repository.saveAiChatMessage(
                                AiChatHistoryEntity(
                                    mode = effectiveMode.id,
                                    subjectId = request.subjectId,
                                    levelId = request.targetLevel.id,
                                    languageCode = request.responseLanguage.code,
                                    role = "model",
                                    content = event.fullText,
                                    isError = false,
                                    inActiveChat = true
                                )
                            )
                            val shouldSpeak = (fromVoice || localFilterState.value.voiceAutoSpeakEnabled) &&
                                aiVoiceController !is NoOpAiVoiceController
                            _liveAiStreamingText.value = ""
                            localFilterState.value = localFilterState.value.copy(
                                aiIsGenerating = false,
                                aiStreamingText = "",
                                voiceStatus = if (!shouldSpeak && localFilterState.value.voiceStatus == VoiceTutorStatus.PROCESSING) {
                                    VoiceTutorStatus.IDLE
                                } else {
                                    localFilterState.value.voiceStatus
                                }
                            )
                            if (shouldSpeak) {
                                speakAiMessage(
                                    messageId = savedMessageId,
                                    text = event.fullText,
                                    language = request.responseLanguage
                                )
                            }
                        }
                        is AiTeacherStreamEvent.Error -> {
                            _liveAiStreamingText.value = ""
                            localFilterState.value = localFilterState.value.copy(
                                aiIsGenerating = false,
                                aiStreamingText = "",
                                aiErrorMessage = event.message,
                                voiceStatus = if (localFilterState.value.voiceStatus == VoiceTutorStatus.PROCESSING) {
                                    VoiceTutorStatus.IDLE
                                } else {
                                    localFilterState.value.voiceStatus
                                }
                            )
                        }
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _liveAiStreamingText.value = ""
                localFilterState.value = localFilterState.value.copy(
                    aiIsGenerating = false,
                    aiStreamingText = "",
                    aiErrorMessage = e.message ?: "Unable to reach AI Teacher right now. Please try again.",
                    voiceStatus = if (localFilterState.value.voiceStatus == VoiceTutorStatus.PROCESSING) {
                        VoiceTutorStatus.IDLE
                    } else {
                        localFilterState.value.voiceStatus
                    }
                )
            } finally {
                _liveAiStreamingText.value = ""
                isAiChatInFlight.set(false)
                if (localFilterState.value.aiIsGenerating) {
                    localFilterState.value = localFilterState.value.copy(
                        aiIsGenerating = false,
                        aiStreamingText = ""
                    )
                }
            }
        }
    }

    fun clearAiChat() {
        activeChatJob?.cancel()
        isAiChatInFlight.set(false)
        _liveAiStreamingText.value = ""
        stopAllVoiceActivity()
        viewModelScope.launch {
            repository.archiveActiveAiChat()
            localFilterState.value = localFilterState.value.copy(
                aiIsGenerating = false,
                aiStreamingText = "",
                aiErrorMessage = null
            )
        }
    }

    fun clearAllAiHistory() {
        activeChatJob?.cancel()
        activeQuizJob?.cancel()
        isAiChatInFlight.set(false)
        isAiQuizInFlight.set(false)
        _liveAiStreamingText.value = ""
        stopAllVoiceActivity()
        viewModelScope.launch {
            repository.clearAllAiHistory()
            localFilterState.value = localFilterState.value.copy(
                aiIsGenerating = false,
                aiStreamingText = "",
                aiErrorMessage = null,
                aiQuizIsGenerating = false,
                activeGeneratedQuiz = null
            )
        }
    }

    fun generateAiQuiz(overrideTopic: String? = null) {
        val state = uiState.value
        val rawTopic = overrideTopic ?: _liveAiQuizTopicDraft.value.ifBlank { state.aiQuizTopicDraft }
        val topic = rawTopic.trim()
        if (topic.isEmpty()) return
        if (!isAiQuizInFlight.compareAndSet(false, true)) return

        val request = AiQuizGenerationRequest(
            topic = topic,
            questionCount = state.aiQuizQuestionCount,
            responseLanguage = state.language,
            targetLevel = state.aiTargetLevel,
            audience = state.audience,
            subjectId = state.aiSelectedSubjectId
        )

        _liveAiQuizTopicDraft.value = topic
        localFilterState.value = localFilterState.value.copy(
            aiTutorMode = AiTutorMode.QUIZ_GENERATOR,
            aiQuizTopicDraft = topic,
            aiQuizIsGenerating = true,
            aiErrorMessage = null
        )

        activeQuizJob = viewModelScope.launch {
            try {
                when (val result = aiGateway.generateQuiz(request)) {
                    is AiQuizGenerationResult.Success -> {
                        val payload = result.quiz
                        repository.saveAiGeneratedQuiz(
                            AiGeneratedQuizEntity(
                                id = payload.id,
                                topic = payload.title,
                                subjectId = request.subjectId,
                                levelId = request.targetLevel.id,
                                languageCode = request.responseLanguage.code,
                                questionsJson = serializeQuizQuestions(payload.questions),
                                bestScore = -1,
                                totalQuestions = payload.questions.size
                            )
                        )
                        localFilterState.value = localFilterState.value.copy(
                            aiQuizIsGenerating = false,
                            activeGeneratedQuiz = payload
                        )
                    }
                    is AiQuizGenerationResult.Error -> {
                        localFilterState.value = localFilterState.value.copy(
                            aiQuizIsGenerating = false,
                            aiErrorMessage = result.message
                        )
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                localFilterState.value = localFilterState.value.copy(
                    aiQuizIsGenerating = false,
                    aiErrorMessage = e.message ?: "Unable to generate quiz right now. Please try again."
                )
            } finally {
                isAiQuizInFlight.set(false)
                if (localFilterState.value.aiQuizIsGenerating) {
                    localFilterState.value = localFilterState.value.copy(aiQuizIsGenerating = false)
                }
            }
        }
    }

    fun openSavedAiQuiz(summary: AiGeneratedQuizSummary) {
        _liveAiQuizTopicDraft.value = summary.topic
        localFilterState.value = localFilterState.value.copy(
            aiTutorMode = AiTutorMode.QUIZ_GENERATOR,
            aiQuizTopicDraft = summary.topic,
            activeGeneratedQuiz = GeneratedQuizPayload(
                id = summary.id,
                title = summary.topic,
                topic = summary.topic,
                questions = summary.questions
            ),
            aiErrorMessage = null
        )
    }

    fun recordGeneratedAiQuizScore(quizId: String, score: Int) {
        viewModelScope.launch {
            repository.recordAiQuizScore(quizId, score)
        }
    }

    fun dismissActiveGeneratedQuiz() {
        localFilterState.value = localFilterState.value.copy(activeGeneratedQuiz = null)
    }

    fun replayAskedQuestion(entry: AiChatHistoryEntity) {
        val targetMode = if (entry.mode == AiTutorMode.PYTHON_TUTOR.id) {
            AiTutorMode.PYTHON_TUTOR
        } else {
            AiTutorMode.GENERAL
        }
        val level = SkillLevel.entries.firstOrNull { it.id == entry.levelId } ?: SkillLevel.BEGINNER
        _liveAiDraftPrompt.value = entry.content
        localFilterState.value = localFilterState.value.copy(
            aiTutorMode = targetMode,
            aiSelectedSubjectId = entry.subjectId,
            aiTargetLevel = level,
            aiDraftPrompt = entry.content,
            aiErrorMessage = null
        )
    }

    fun resetLocalProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    private fun serializeQuizQuestions(questions: List<QuizQuestion>): String {
        val arr = JSONArray()
        questions.forEach { q ->
            val obj = JSONObject().apply {
                put("id", q.id)
                put("prompt", q.prompt)
                put("options", JSONArray(q.options))
                put("correctIndex", q.correctIndex)
                put("explanation", q.explanation)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserializeQuizQuestions(jsonString: String): List<QuizQuestion> {
        return try {
            val arr = JSONArray(jsonString)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.getJSONObject(idx)
                val optsArr = obj.getJSONArray("options")
                val options = (0 until optsArr.length()).map { optsArr.getString(it) }
                if (options.isEmpty()) return@mapNotNull null
                QuizQuestion(
                    id = obj.optString("id", "saved_q_$idx"),
                    prompt = obj.getString("prompt"),
                    options = options,
                    correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex),
                    explanation = obj.optString("explanation", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    class Factory(
        private val repository: LearningRepository,
        private val aiGateway: AiTeacherGateway = PendingGeminiIntegrationGateway(),
        private val authGateway: AuthGateway = NoOpAuthGateway,
        private val cloudSyncGateway: CloudSyncGateway = NoOpCloudSyncGateway,
        private val aiVoiceController: AiVoiceController = NoOpAiVoiceController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SmartLifeViewModel(
                repository = repository,
                aiGateway = aiGateway,
                authGateway = authGateway,
                cloudSyncGateway = cloudSyncGateway,
                aiVoiceController = aiVoiceController
            ) as T
        }
    }
}

private data class CoreLearningSnapshot(
    val prefs: UserPreferences,
    val progressList: List<LessonProgressEntity>,
    val challengeRecords: List<DailyChallengeRecordEntity>,
    val projectRecords: List<CourseProjectProgressEntity>
)
