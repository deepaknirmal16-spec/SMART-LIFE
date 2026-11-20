package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiConnectionStatus
import com.example.ai.AiQuizGenerationRequest
import com.example.ai.AiQuizGenerationResult
import com.example.ai.AiTeacherGateway
import com.example.ai.AiTeacherRequest
import com.example.ai.AiTeacherStreamEvent
import com.example.ai.AiTutorMode
import com.example.ai.GeneratedQuizPayload
import com.example.cloud.AuthActionResult
import com.example.cloud.AuthGateway
import com.example.cloud.AuthUserSummary
import com.example.cloud.CloudAccountSnapshot
import com.example.cloud.CloudSyncGateway
import com.example.data.catalog.AcademyCatalog
import com.example.data.catalog.LearningCatalog
import com.example.data.local.CertificateRecordEntity
import com.example.data.local.CourseEnrollmentEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.LearningRepository
import com.example.data.local.LessonProgressEntity
import com.example.data.local.SmartLifeDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesDataStore
import com.example.i18n.LocalizationRegistry
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.QuizQuestion
import com.example.model.SkillLevel
import com.example.ui.viewmodel.SmartLifeViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PerformanceOptimizationTest {

    private lateinit var appContext: Context
    private lateinit var database: SmartLifeDatabase
    private lateinit var repository: LearningRepository

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(appContext, SmartLifeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LearningRepository(
            progressDao = database.learningProgressDao(),
            preferencesDataStore = UserPreferencesDataStore(appContext)
        )
        runBlocking {
            repository.setLanguage(AppLanguage.ENGLISH)
            repository.clearAllAiHistory()
        }
    }

    @After
    fun tearDown() {
        database.close()
        runBlocking {
            val prefs = UserPreferencesDataStore(appContext)
            prefs.setLanguage(AppLanguage.ENGLISH)
            prefs.resetProfileSettings()
        }
    }

    private fun pumpUntil(timeoutMs: Long = 5_000L, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            if (condition()) return
            Thread.sleep(20)
        }
    }

    @Test
    fun `duplicate AI chat prompts are blocked while request is in flight and cancel resets cleanly`() {
        val firstGate = CompletableDeferred<Unit>()
        val requestCount = AtomicInteger(0)

        val controlledGateway = object : AiTeacherGateway {
            override val connectionStatus: AiConnectionStatus = AiConnectionStatus.CONNECTED

            override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {
                val callNum = requestCount.incrementAndGet()
                emit(AiTeacherStreamEvent.Chunk("Thinking #$callNum..."))
                if (callNum == 1) {
                    firstGate.await()
                }
                emit(AiTeacherStreamEvent.Completed("Done #$callNum: ${request.prompt}"))
            }

            override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult =
                AiQuizGenerationResult.Error("Unused")
        }

        val vm = SmartLifeViewModel(
            repository = repository,
            aiGateway = controlledGateway,
            backgroundDispatcher = Dispatchers.Default,
            searchDebounceMs = 80L,
            cloudSyncDebounceMs = 80L
        )
        val collectorJob = CoroutineScope(Dispatchers.Main.immediate).launch {
            vm.uiState.collect {}
        }
        try {
            vm.submitAiTeacherPrompt("First question about Python")
            pumpUntil { vm.uiState.value.aiIsGenerating && requestCount.get() == 1 }
            assertTrue(vm.uiState.value.aiIsGenerating)

            // Rapid duplicate calls while first request is still running must be dropped.
            vm.submitAiTeacherPrompt("Duplicate second question")
            vm.submitAiTeacherPrompt("Duplicate third question")
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60))
            Thread.sleep(40)
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals(1, requestCount.get())

            // User cancels slow request -> spinner clears and next request is allowed.
            vm.cancelAiTeacherRequest()
            pumpUntil { !vm.uiState.value.aiIsGenerating }
            assertFalse(vm.uiState.value.aiIsGenerating)

            vm.submitAiTeacherPrompt("Fresh retry question")
            pumpUntil { vm.uiState.value.aiChatMessages.any { it.role == "model" && it.content.contains("Fresh retry question") } }
            assertEquals(2, requestCount.get())
            assertFalse(vm.uiState.value.aiIsGenerating)
        } finally {
            collectorJob.cancel()
        }
    }

    @Test
    fun `duplicate AI quiz requests are ignored while quiz generation is running`() {
        val gate = CompletableDeferred<Unit>()
        val quizCalls = AtomicInteger(0)

        val controlledGateway = object : AiTeacherGateway {
            override val connectionStatus: AiConnectionStatus = AiConnectionStatus.CONNECTED
            override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {}
            override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult {
                val count = quizCalls.incrementAndGet()
                gate.await()
                return AiQuizGenerationResult.Success(
                    GeneratedQuizPayload(
                        id = "quiz_$count",
                        title = request.topic,
                        topic = request.topic,
                        questions = listOf(
                            QuizQuestion(
                                id = "q1",
                                prompt = "Sample Q?",
                                options = listOf("A", "B", "C", "D"),
                                correctIndex = 0,
                                explanation = "A is right."
                            )
                        )
                    )
                )
            }
        }

        val vm = SmartLifeViewModel(repository = repository, aiGateway = controlledGateway)
        val collectorJob = CoroutineScope(Dispatchers.Main.immediate).launch {
            vm.uiState.collect {}
        }
        try {
            vm.generateAiQuiz("Python Loops")
            pumpUntil { vm.uiState.value.aiQuizIsGenerating && quizCalls.get() == 1 }

            vm.generateAiQuiz("Python Dictionaries")
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60))
            Thread.sleep(40)
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals(1, quizCalls.get())

            gate.complete(Unit)
            pumpUntil { !vm.uiState.value.aiQuizIsGenerating && vm.uiState.value.activeGeneratedQuiz != null }
            assertEquals("Python Loops", vm.uiState.value.activeGeneratedQuiz?.title)
        } finally {
            collectorJob.cancel()
        }
    }

    @Test
    fun `AI error formatter produces clear actionable messages and ViewModel resets loading state on throw`() {
        val networkMsg = com.example.ai.AiErrorFormatter.formatChatError(UnknownHostException("generativelanguage.googleapis.com"))
        val timeoutMsg = com.example.ai.AiErrorFormatter.formatChatError(SocketTimeoutException("Read timed out"))
        val appCheckMsg = com.example.ai.AiErrorFormatter.formatChatError(RuntimeException("HTTP 403 AppCheck token rejected"))
        val quotaMsg = com.example.ai.AiErrorFormatter.formatChatError(RuntimeException("429 Resource exhausted quota exceeded"))
        val ioMsg = com.example.ai.AiErrorFormatter.formatChatError(IOException("Connection reset by peer"))

        assertTrue(networkMsg.contains("internet connection", ignoreCase = true))
        assertTrue(timeoutMsg.contains("timed out", ignoreCase = true))
        assertTrue(appCheckMsg.contains("App Check", ignoreCase = true))
        assertTrue(quotaMsg.contains("busy", ignoreCase = true))
        assertTrue(ioMsg.contains("Network interruption", ignoreCase = true))

        val throwingGateway = object : AiTeacherGateway {
            override val connectionStatus: AiConnectionStatus = AiConnectionStatus.CONNECTED
            override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {
                throw SocketTimeoutException("Simulated timeout")
            }
            override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult =
                AiQuizGenerationResult.Error("Simulated failure")
        }

        val vm = SmartLifeViewModel(repository = repository, aiGateway = throwingGateway)
        val collectorJob = CoroutineScope(Dispatchers.Main.immediate).launch {
            vm.uiState.collect {}
        }
        try {
            vm.submitAiTeacherPrompt("Explain variables")
            pumpUntil { !vm.uiState.value.aiIsGenerating && vm.uiState.value.aiErrorMessage != null }
            assertFalse(vm.uiState.value.aiIsGenerating)
            assertTrue(vm.uiState.value.aiErrorMessage?.contains("Simulated timeout", ignoreCase = true) == true)
        } finally {
            collectorJob.cancel()
        }
    }

    @Test
    fun `search query debounces single character typing while liveSearchQuery updates immediately`() {
        val vm = SmartLifeViewModel(
            repository = repository,
            searchDebounceMs = 180L
        )
        val uiJob = CoroutineScope(Dispatchers.Main.immediate).launch {
            vm.uiState.collect {}
        }
        try {
            vm.updateSearchQuery("P")
            assertEquals("P", vm.liveSearchQuery.value)
            assertEquals("", vm.uiState.value.searchQuery)

            vm.updateSearchQuery("Py")
            assertEquals("Py", vm.liveSearchQuery.value)

            // Wait past debounce window -> filtered uiState updates cleanly
            pumpUntil(timeoutMs = 2_000L) { vm.uiState.value.searchQuery == "Py" }
            assertEquals("Py", vm.uiState.value.searchQuery)
            assertTrue(vm.uiState.value.filteredProgrammingCourses.any { it.id == "course_python" })

            // Clearing search commits immediately with zero debounce lag
            vm.updateSearchQuery("")
            assertEquals("", vm.liveSearchQuery.value)
            pumpUntil(timeoutMs = 1_000L) { vm.uiState.value.searchQuery == "" }
            assertEquals(LearningCatalog.programmingCourses.size, vm.uiState.value.filteredProgrammingCourses.size)
        } finally {
            uiJob.cancel()
        }
    }

    @Test
    fun `live AI draft prompt isolates typing from uiState while submitting full draft`() {
        val capturedPrompt = AtomicReference<String?>(null)
        val gateway = object : AiTeacherGateway {
            override val connectionStatus: AiConnectionStatus = AiConnectionStatus.CONNECTED
            override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {
                capturedPrompt.set(request.prompt)
                emit(AiTeacherStreamEvent.Completed("Reply for ${request.prompt}"))
            }
            override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult =
                AiQuizGenerationResult.Error("Unused")
        }

        val vm = SmartLifeViewModel(repository = repository, aiGateway = gateway)
        val mainScope = CoroutineScope(Dispatchers.Main.immediate)
        val uiJob = mainScope.launch { vm.uiState.collect {} }
        val subscribed = AtomicBoolean(false)
        val draftJob = mainScope.launch {
            vm.liveAiDraftPrompt.collect {
                subscribed.set(true)
            }
        }
        try {
            pumpUntil(timeoutMs = 2_000L) { subscribed.get() }
            assertTrue(subscribed.get())

            vm.selectAiTutorMode(AiTutorMode.GENERAL)
            vm.updateAiDraftPrompt("Explain binary search")
            assertEquals("Explain binary search", vm.liveAiDraftPrompt.value)
            // Because liveAiDraftPrompt has an active subscriber, main uiState is not churned on every keystroke.
            assertEquals("", vm.uiState.value.aiDraftPrompt)

            vm.submitAiTeacherPrompt()
            pumpUntil(timeoutMs = 3_000L) { capturedPrompt.get() != null }
            assertEquals("Explain binary search", capturedPrompt.get())
            assertEquals("", vm.liveAiDraftPrompt.value)
        } finally {
            draftJob.cancel()
            uiJob.cancel()
        }
    }

    @Test
    fun `learning catalog and academy indexed lookups and localized lesson cache remain accurate`() {
        assertEquals(16, LearningCatalog.subjects.size)
        assertEquals(10, LearningCatalog.programmingCourses.size)
        assertEquals(12, LearningCatalog.academyCourses.size)

        val python = LearningCatalog.getProgrammingCourseById("course_python")
        assertNotNull(python)
        assertTrue(LearningCatalog.getLessonsForCourse("course_python").isNotEmpty())

        val firstAcademy = AcademyCatalog.courses.first()
        assertEquals(firstAcademy.id, LearningCatalog.getAcademyCourseById(firstAcademy.id)?.id)
        val academyLessons = LearningCatalog.getLessonsForAcademyCourse(firstAcademy.id)
        assertTrue(academyLessons.isNotEmpty())
        assertEquals(firstAcademy.id, LearningCatalog.getAcademyCourseForLesson(academyLessons.first())?.id)

        val enLessonA = LearningCatalog.getLocalizedLesson("py_b1", AppLanguage.ENGLISH)
        val enLessonB = LearningCatalog.getLocalizedLesson("py_b1", AppLanguage.ENGLISH)
        assertNotNull(enLessonA)
        assertSame(enLessonA, enLessonB)

        val hiLesson = LearningCatalog.getLocalizedLesson("py_b1", AppLanguage.HINDI)
        val orLesson = LearningCatalog.getLocalizedLesson("py_b1", AppLanguage.ODIA)
        assertNotNull(hiLesson)
        assertNotNull(orLesson)

        val filtered = LearningCatalog.filterLessons(
            query = "Python",
            audience = AudienceGroup.ALL_AGES,
            level = SkillLevel.BEGINNER,
            strings = LocalizationRegistry.stringsFor(AppLanguage.ENGLISH)
        )
        assertTrue(filtered.isNotEmpty())
    }

    @Test
    fun `profile updates coalesce rapid edits into a single cloud upsert`() {
        val user = AuthUserSummary(uid = "uid_perf_1", displayName = "Perf User", email = "perf@example.com")
        val fakeAuth = object : AuthGateway {
            private val flowState = MutableStateFlow<AuthUserSummary?>(user)
            override val authStateFlow: Flow<AuthUserSummary?> = flowState
            override fun currentUser(): AuthUserSummary? = flowState.value
            override suspend fun attemptAutoSignIn(context: Context): AuthActionResult = AuthActionResult.Success(user)
            override suspend fun signInWithGoogle(activityContext: Context): AuthActionResult = AuthActionResult.Success(user)
            override suspend fun signOut(context: Context, onBeforeSignOut: suspend () -> Unit) {
                flowState.value = null
            }
            override suspend fun deleteAuthUser(context: Context, onBeforeDelete: suspend (String) -> Result<Unit>): Result<Unit> =
                Result.success(Unit)
        }

        val profileUpserts = AtomicInteger(0)
        val fakeCloud = object : CloudSyncGateway {
            override suspend fun fetchAccountSnapshot(uid: String): Result<CloudAccountSnapshot> =
                Result.success(
                    CloudAccountSnapshot(
                        profile = null,
                        lessonProgress = emptyList(),
                        courseEnrollments = emptyList(),
                        dailyActivity = emptyList(),
                        certificates = emptyList()
                    )
                )
            override suspend fun upsertUserProfile(uid: String, prefs: UserPreferences): Result<Unit> {
                profileUpserts.incrementAndGet()
                return Result.success(Unit)
            }
            override suspend fun upsertLessonProgress(uid: String, progress: LessonProgressEntity): Result<Unit> =
                Result.success(Unit)
            override suspend fun upsertCourseEnrollment(uid: String, enrollment: CourseEnrollmentEntity): Result<Unit> =
                Result.success(Unit)
            override suspend fun deleteCourseEnrollment(uid: String, courseId: String): Result<Unit> =
                Result.success(Unit)
            override suspend fun upsertDailyActivity(uid: String, activity: DailyActivityEntity): Result<Unit> =
                Result.success(Unit)
            override suspend fun upsertCertificate(uid: String, certificate: CertificateRecordEntity): Result<Unit> =
                Result.success(Unit)
            override suspend fun deleteAllCloudUserData(uid: String): Result<Unit> =
                Result.success(Unit)
        }

        val vm = SmartLifeViewModel(
            repository = repository,
            authGateway = fakeAuth,
            cloudSyncGateway = fakeCloud,
            cloudSyncDebounceMs = 160L
        )
        val uiJob = CoroutineScope(Dispatchers.Main.immediate).launch {
            vm.uiState.collect {}
        }
        try {
            // Wait for initial sync seeding profile upsert to finish
            pumpUntil { profileUpserts.get() >= 1 }
            val baseline = profileUpserts.get()

            // Burst of 3 rapid preference toggles should coalesce into 1 cloud write.
            vm.setPreferredLevel(SkillLevel.INTERMEDIATE)
            vm.setAudience(AudienceGroup.COLLEGE_STUDENTS)
            vm.setPreferredLevel(SkillLevel.ADVANCED)

            pumpUntil(timeoutMs = 2_000L) { profileUpserts.get() > baseline }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(250))
            Thread.sleep(50)
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals(baseline + 1, profileUpserts.get())
        } finally {
            uiJob.cancel()
        }
    }
}
