package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiConnectionStatus
import com.example.ai.AiQuizGenerationRequest
import com.example.ai.AiQuizGenerationResult
import com.example.ai.AiTeacherRequest
import com.example.ai.AiTeacherStreamEvent
import com.example.ai.AiTutorMode
import com.example.ai.PendingGeminiIntegrationGateway
import com.example.cloud.AchievementCalculator
import com.example.cloud.AuthActionResult
import com.example.cloud.AuthGateway
import com.example.cloud.AuthUserSummary
import com.example.cloud.CloudAccountSnapshot
import com.example.cloud.CloudSyncGateway
import com.example.cloud.ProfileValidation
import com.example.data.catalog.LearningCatalog
import com.example.data.local.AiChatHistoryEntity
import com.example.data.local.AiGeneratedQuizEntity
import com.example.data.local.LearningRepository
import com.example.data.local.SmartLifeDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.i18n.LocalizationRegistry
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.model.SubjectCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartLifeLearningTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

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
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking {
            val prefs = UserPreferencesDataStore(context)
            prefs.setLanguage(AppLanguage.ENGLISH)
            prefs.resetProfileSettings()
        }
    }

    @Test
    fun `catalog covers all 16 subjects and all 10 complete programming courses`() {
        val categories = LearningCatalog.subjects.map { it.category }.toSet()
        assertEquals(SubjectCategory.entries.toSet(), categories)
        assertEquals(16, LearningCatalog.subjects.size)

        val expectedTitles = listOf(
            "Python Programming",
            "Java Programming",
            "JavaScript",
            "HTML and CSS",
            "C Programming",
            "C++ Programming",
            "SQL and Databases",
            "Android App Development",
            "Web Development",
            "AI and Machine Learning"
        )
        assertEquals(expectedTitles, LearningCatalog.programmingCourses.map { it.title })

        LearningCatalog.programmingCourses.forEach { course ->
            val lessons = LearningCatalog.getLessonsForCourse(course.id)
            assertTrue("${course.title} needs Beginner lessons", lessons.any { it.level == SkillLevel.BEGINNER })
            assertTrue("${course.title} needs Intermediate lessons", lessons.any { it.level == SkillLevel.INTERMEDIATE })
            assertTrue("${course.title} needs Advanced lessons", lessons.any { it.level == SkillLevel.ADVANCED })
            assertTrue("${course.title} needs final project steps", course.finalProject.steps.isNotEmpty())
            assertTrue("${course.title} needs starter code", course.finalProject.starterCode.isNotBlank())

            lessons.forEach { lesson ->
                assertTrue("${lesson.id} needs coding example", lesson.sections.any { !it.codeExample.isNullOrBlank() })
                assertTrue("${lesson.id} needs practice exercise", lesson.exercises.isNotEmpty())
                assertTrue("${lesson.id} needs multiple-choice quiz", lesson.quiz.isNotEmpty())
            }
        }

        val pythonBeginnerCount = LearningCatalog.getLessonsForCourse("course_python", SkillLevel.BEGINNER).size
        val htmlBeginnerCount = LearningCatalog.getLessonsForCourse("course_html_css", SkillLevel.BEGINNER).size
        assertTrue("Python must have at least 3 beginner lessons", pythonBeginnerCount >= 3)
        assertTrue("HTML & CSS must have at least 3 beginner lessons", htmlBeginnerCount >= 3)
    }

    @Test
    fun `language registry translates UI for all core Indian languages and English`() {
        val requiredLanguages = listOf(
            AppLanguage.ENGLISH,
            AppLanguage.HINDI,
            AppLanguage.ODIA,
            AppLanguage.BENGALI,
            AppLanguage.TAMIL,
            AppLanguage.TELUGU,
            AppLanguage.MARATHI,
            AppLanguage.GUJARATI,
            AppLanguage.KANNADA,
            AppLanguage.MALAYALAM,
            AppLanguage.PUNJABI
        )
        requiredLanguages.forEach { lang ->
            val strings = LocalizationRegistry.stringsFor(lang)
            assertFalse(strings.searchPlaceholder.isBlank())
            assertFalse(strings.freeBadge.isBlank())
            assertFalse(strings.navHome.isBlank())
            assertFalse(strings.aiConnectedBadge.isBlank())
            assertFalse(strings.aiNotConnectedBadge.isBlank())
        }
        assertEquals("आज आप क्या सीखना चाहते हैं?", LocalizationRegistry.stringsFor(AppLanguage.HINDI).searchPlaceholder)
        assertEquals("ଆଜି ଆପଣ କ’ଣ ଶିଖିବାକୁ ଚାହୁଁଛନ୍ତି?", LocalizationRegistry.stringsFor(AppLanguage.ODIA).searchPlaceholder)
    }

    @Test
    fun `search filters subjects, programming courses, and lessons accurately`() {
        val strings = LocalizationRegistry.stringsFor(AppLanguage.ENGLISH)
        val financeMatches = LearningCatalog.filterSubjects("budget", strings)
        assertTrue(financeMatches.any { it.category == SubjectCategory.FINANCE_EDUCATION })

        val sqlCourseMatches = LearningCatalog.filterProgrammingCourses("JOIN")
        assertTrue(sqlCourseMatches.any { it.id == "course_sql" })

        val pythonLessons = LearningCatalog.filterLessons(
            query = "print",
            audience = AudienceGroup.CHILDREN,
            level = SkillLevel.BEGINNER,
            strings = strings
        )
        assertTrue(pythonLessons.any { it.id == "py_b1" })
    }

    @Test
    fun `room repository saves lessons, quiz scores, bookmarks, daily challenge, projects, and ai history locally`() = runBlocking {
        repository.recordQuizResult(lessonId = "py_b1", score = 2, totalQuestions = 2)
        repository.toggleLessonBookmark("py_b1")
        repository.recordDailyChallenge("daily_challenge_safety", isCorrect = true, xpReward = 25)
        repository.toggleCourseProjectCompleted(courseId = "course_python", projectId = "proj_python")

        repository.saveAiChatMessage(
            AiChatHistoryEntity(
                mode = AiTutorMode.PYTHON_TUTOR.id,
                subjectId = "programming",
                levelId = SkillLevel.BEGINNER.id,
                languageCode = AppLanguage.ENGLISH.code,
                role = "user",
                content = "How do Python lists work?"
            )
        )
        repository.saveAiGeneratedQuiz(
            AiGeneratedQuizEntity(
                id = "ai_quiz_1",
                topic = "Python Lists",
                subjectId = "programming",
                levelId = SkillLevel.BEGINNER.id,
                languageCode = AppLanguage.ENGLISH.code,
                questionsJson = """[{"id":"q1","prompt":"Pick list syntax","options":["[1,2]","(1,2)"],"correctIndex":0,"explanation":"Square brackets define lists."}]""",
                bestScore = -1,
                totalQuestions = 1
            )
        )
        repository.recordAiQuizScore("ai_quiz_1", 1)

        val progressList = repository.lessonProgressFlow.first()
        val pyB1 = progressList.first { it.lessonId == "py_b1" }
        assertTrue(pyB1.isCompleted)
        assertTrue(pyB1.isBookmarked)
        assertEquals(2, pyB1.bestQuizScore)

        val projectList = repository.courseProjectProgressFlow.first()
        assertTrue(projectList.first { it.projectId == "proj_python" }.isCompleted)

        val challengeRecords = repository.dailyChallengesFlow.first()
        assertEquals(25, challengeRecords.first().xpEarned)

        val askedQuestions = repository.askedQuestionsHistoryFlow.first()
        assertEquals("How do Python lists work?", askedQuestions.first().content)

        val savedQuizzes = repository.aiGeneratedQuizzesFlow.first()
        assertEquals(1, savedQuizzes.first { it.id == "ai_quiz_1" }.bestScore)

        repository.archiveActiveAiChat()
        assertTrue(repository.activeAiChatFlow.first().isEmpty())
        assertEquals(1, repository.askedQuestionsHistoryFlow.first().size)
    }

    @Test
    fun `ai teacher gateway stays honest and never simulates responses when disconnected`() = runBlocking {
        val gateway = PendingGeminiIntegrationGateway()
        assertEquals(AiConnectionStatus.NOT_CONNECTED, gateway.connectionStatus)

        val events = gateway.streamReply(
            AiTeacherRequest(
                prompt = "Explain Python loops",
                responseLanguage = AppLanguage.ODIA,
                audience = AudienceGroup.TEENAGERS,
                subjectId = "programming",
                targetLevel = SkillLevel.BEGINNER,
                mode = AiTutorMode.PYTHON_TUTOR
            )
        ).toList()
        assertEquals(1, events.size)
        val chatErr = events.first() as AiTeacherStreamEvent.Error
        assertTrue(chatErr.isNotConnected)
        assertTrue(chatErr.message.contains("not active", ignoreCase = true))

        val quizRes = gateway.generateQuiz(
            AiQuizGenerationRequest(
                topic = "Python Loops",
                questionCount = 3,
                responseLanguage = AppLanguage.ODIA,
                targetLevel = SkillLevel.BEGINNER,
                audience = AudienceGroup.TEENAGERS,
                subjectId = "programming"
            )
        )
        assertTrue(quizRes is AiQuizGenerationResult.Error)
        assertTrue((quizRes as AiQuizGenerationResult.Error).isNotConnected)
    }

    @Test
    fun `programming learning center and ai teacher studio work end to end`() {
        composeTestRule.waitForIdle()

        // Search for Python on Home and open Python Programming course
        composeTestRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("home_search_input"))
        composeTestRule.onNodeWithTag("home_search_input").performTextInput("Python")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("search_result_course_course_python"))
        composeTestRule.onNodeWithTag("search_result_course_course_python").performClick()
        composeTestRule.waitForIdle()

        // Verify Beginner/Intermediate/Advanced filter works and open py_b1
        composeTestRule.onNodeWithTag("course_level_beginner").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_card_py_b1").performClick()
        composeTestRule.waitForIdle()

        // Verify Practical Code Example and Practice Exercise solution reveal
        composeTestRule.onNodeWithTag("lesson_detail_list")
            .performScrollToNode(hasTestTag("exercise_solution_button_py_b1_ex1"))
        composeTestRule.onNodeWithTag("exercise_solution_button_py_b1_ex1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("exercise_solution_box_py_b1_ex1").assertIsDisplayed()

        // Launch quiz and verify answer feedback banner
        composeTestRule.onNodeWithTag("lesson_detail_list")
            .performScrollToNode(hasTestTag("start_quiz_button"))
        composeTestRule.onNodeWithTag("start_quiz_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quiz_option_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("quiz_check_answer_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quiz_feedback_banner").performScrollTo().assertIsDisplayed()

        // Return to CourseDetailScreen and mark Final Practice Project completed
        composeTestRule.onNodeWithTag("quiz_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("course_detail_list")
            .performScrollToNode(hasTestTag("toggle_project_complete_button"))
        composeTestRule.onNodeWithTag("toggle_project_complete_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithText("Project Completed (+30 XP)")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithTag("course_detail_list")
            .performScrollToNode(hasTestTag("toggle_project_complete_button"))
        composeTestRule.onNodeWithTag("toggle_project_complete_button")
            .assertTextContains("Project Completed (+30 XP)")

        // Switch preferred language inside CourseDetailScreen
        composeTestRule.onNodeWithTag("course_language_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_option_hi").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("course_back_button").performClick()
        composeTestRule.waitForIdle()

        // Open AI Teacher and verify Multilingual Status, Teaching Levels, Python Tutor, Quiz Generator & History
        composeTestRule.onNodeWithTag("nav_ai_teacher").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Gemini AI सक्रिय").fetchSemanticsNodes().isNotEmpty() ||
                composeTestRule.onAllNodesWithText("अभी सक्रिय नहीं है").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("ai_connection_status_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_level_intermediate").performClick()
        composeTestRule.waitForIdle()

        // Python Tutor Mode
        composeTestRule.onNodeWithTag("ai_mode_python").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("python_tutor_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_teacher_screen_list")
            .performScrollToNode(hasTestTag("open_python_course_shortcut"))
        composeTestRule.onNodeWithTag("open_python_course_shortcut").assertIsDisplayed()

        // Quiz Generator Mode
        composeTestRule.onNodeWithTag("ai_mode_quiz").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_quiz_topic_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_teacher_screen_list")
            .performScrollToNode(hasTestTag("ai_generate_quiz_button"))
        composeTestRule.onNodeWithTag("ai_quiz_count_5").performClick()
        composeTestRule.onNodeWithTag("ai_generate_quiz_button").assertIsDisplayed()

        // Learning History Mode
        composeTestRule.onNodeWithTag("ai_mode_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_mode_general").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_prompt_input").assertIsDisplayed()
    }

    @Test
    fun `learning academy covers all 12 courses, 3 levels, 5-question quizzes, and rotating daily challenges`() {
        assertEquals(12, LearningCatalog.academyCourses.size)
        LearningCatalog.academyCourses.forEach { course ->
            val lessons = LearningCatalog.getLessonsForAcademyCourse(course.id)
            assertTrue("${course.title} needs Beginner lessons", lessons.any { it.level == SkillLevel.BEGINNER })
            assertTrue("${course.title} needs Intermediate lessons", lessons.any { it.level == SkillLevel.INTERMEDIATE })
            assertTrue("${course.title} needs Advanced lessons", lessons.any { it.level == SkillLevel.ADVANCED })
            assertTrue("${course.title} needs course introduction", course.introduction.isNotBlank())
        }

        val pyBeginner = LearningCatalog.getLessonsForAcademyCourse("academy_python_programming", SkillLevel.BEGINNER).size
        val engBeginner = LearningCatalog.getLessonsForAcademyCourse("academy_english_speaking", SkillLevel.BEGINNER).size
        val mathBeginner = LearningCatalog.getLessonsForAcademyCourse("academy_mathematics", SkillLevel.BEGINNER).size
        assertTrue("Python needs >= 3 beginner lessons", pyBeginner >= 3)
        assertTrue("English needs >= 3 beginner lessons", engBeginner >= 3)
        assertTrue("Mathematics needs >= 3 beginner lessons", mathBeginner >= 3)

        LearningCatalog.allLessons.forEach { lesson ->
            assertEquals("${lesson.id} must have 5 quiz questions", 5, lesson.quiz.size)
            assertTrue("${lesson.id} must have real-life applications", lesson.resolvedRealLifeApplications().isNotEmpty())
            lesson.quiz.forEach { q ->
                assertTrue("${q.id} needs non-blank explanation", q.explanation.isNotBlank())
                assertTrue("${q.id} valid correctIndex", q.correctIndex in q.options.indices)
            }
        }

        // Verify Daily Challenge rotates across consecutive days
        val challengeIdsOverWeek = (20_000L until 20_007L)
            .map { com.example.data.catalog.DailyChallengeCatalog.challengeForDay(it).id }
            .toSet()
        assertEquals(7, challengeIdsOverWeek.size)

        // Verify Multilingual lesson & explanation support
        listOf(
            AppLanguage.HINDI,
            AppLanguage.ODIA,
            AppLanguage.BENGALI,
            AppLanguage.TAMIL,
            AppLanguage.TELUGU
        ).forEach { lang ->
            val pyLocalized = LearningCatalog.getLocalizedLesson("py_b1", lang)!!
            val mathLocalized = LearningCatalog.getLocalizedLesson("math_1", lang)!!
            assertFalse(pyLocalized.title == LearningCatalog.getLessonById("py_b1")!!.title)
            assertFalse(mathLocalized.quiz.first().explanation == LearningCatalog.getLessonById("math_1")!!.quiz.first().explanation)
        }
    }

    @Test
    fun `room repository saves academy enrollments, daily activity, certificates, and generates valid PDF`() = runBlocking {
        repository.enrollCourse("academy_english_speaking")
        repository.recordQuizResult("eng_1", score = 5, totalQuestions = 5)
        val cert = repository.issueCertificate(
            courseId = "academy_english_speaking",
            learnerName = "Asha Devi",
            courseTitle = "Practical English Communication",
            averageScorePercent = 96
        )

        val enrollments = repository.enrollmentsFlow.first()
        assertTrue(enrollments.any { it.courseId == "academy_english_speaking" })

        val dailyActivity = repository.dailyActivityFlow.first()
        assertTrue(dailyActivity.isNotEmpty())
        assertTrue(dailyActivity.first().quizzesCompleted >= 1)

        val certificates = repository.certificatesFlow.first()
        assertEquals("Asha Devi", certificates.first { it.courseId == "academy_english_speaking" }.learnerName)

        val pdfBytes = java.io.ByteArrayOutputStream()
        com.example.certificate.CertificatePdfGenerator.writeCertificatePdf(cert, pdfBytes)
        val header = String(pdfBytes.toByteArray(), 0, 4, Charsets.US_ASCII)
        assertEquals("%PDF", header)
        assertTrue(pdfBytes.size() > 1000)
    }

    @Test
    fun `academy course detail, next-prev lesson navigation, 5-question quiz, dashboard, and certificate notice work end to end`() {
        composeTestRule.waitForIdle()

        // Open English Speaking Academy course from Home
        composeTestRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("home_academy_shelf"))
        composeTestRule.onNodeWithTag("home_academy_shelf")
            .performScrollToNode(hasTestTag("home_academy_course_academy_english_speaking"))
        composeTestRule.onNodeWithTag("home_academy_course_academy_english_speaking").performClick()
        composeTestRule.waitForIdle()

        // Verify Course Intro, 3 Levels, Enroll toggle, and open eng_1
        composeTestRule.onNodeWithTag("academy_course_intro_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("academy_course_detail_list")
            .performScrollToNode(hasTestTag("academy_enroll_button"))
        val wasAlreadyEnrolled = composeTestRule.onAllNodesWithText("Enrolled").fetchSemanticsNodes().isNotEmpty()
        composeTestRule.onNodeWithTag("academy_enroll_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            val isNowEnrolled = composeTestRule.onAllNodesWithText("Enrolled").fetchSemanticsNodes().isNotEmpty()
            isNowEnrolled != wasAlreadyEnrolled
        }
        if (wasAlreadyEnrolled) {
            // Re-enroll so dashboard assertions below also see enrolled course state
            composeTestRule.onNodeWithTag("academy_enroll_button").performClick()
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithText("Enrolled").fetchSemanticsNodes().isNotEmpty()
            }
        }
        composeTestRule.onNodeWithTag("academy_course_detail_list")
            .performScrollToNode(hasTestTag("academy_level_filter_row"))
        composeTestRule.onNodeWithTag("academy_level_beginner").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("academy_course_detail_list")
            .performScrollToNode(hasTestTag("lesson_card_eng_1"))
        composeTestRule.onNodeWithTag("lesson_card_eng_1").performClick()
        composeTestRule.waitForIdle()

        // Verify Diagram, Real-Life Applications, and Next Lesson navigation
        composeTestRule.onNodeWithTag("lesson_detail_list")
            .performScrollToNode(hasTestTag("lesson_diagram_card"))
        composeTestRule.onNodeWithTag("lesson_diagram_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_detail_list")
            .performScrollToNode(hasTestTag("lesson_real_life_card"))
        composeTestRule.onNodeWithTag("lesson_real_life_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_detail_list")
            .performScrollToNode(hasTestTag("next_lesson_button"))
        composeTestRule.onNodeWithTag("next_lesson_button").performClick()
        composeTestRule.waitForIdle()

        // Verify Previous Lesson takes us back to Lesson 1 and open 5-question quiz
        composeTestRule.onNodeWithTag("lesson_detail_list")
            .performScrollToNode(hasTestTag("previous_lesson_button"))
        composeTestRule.onNodeWithTag("previous_lesson_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("lesson_detail_list")
            .performScrollToNode(hasTestTag("start_quiz_button"))
        composeTestRule.onNodeWithTag("start_quiz_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Question 1 of 5").fetchSemanticsNodes().let {
            assertTrue("Expected 5-question quiz header", it.isNotEmpty())
        }
        composeTestRule.onNodeWithTag("quiz_option_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("quiz_check_answer_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quiz_feedback_banner").performScrollTo().assertIsDisplayed()

        // Navigate back to Academy Course Detail and inspect Certificate non-accredited notice
        composeTestRule.onNodeWithTag("quiz_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("academy_course_detail_list")
            .performScrollToNode(hasTestTag("academy_certificate_button"))
        composeTestRule.onNodeWithTag("academy_certificate_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("certificate_non_accredited_notice").assertIsDisplayed()

        // Return and inspect Progress Dashboard in My Learning
        composeTestRule.onNodeWithTag("certificate_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("academy_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_my_learning").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("my_learning_screen_list")
            .performScrollToNode(hasTestTag("academy_progress_dashboard"))
        composeTestRule.onNodeWithTag("academy_progress_dashboard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("my_learning_screen_list")
            .performScrollToNode(hasTestTag("dashboard_continue_learning_button"))
        composeTestRule.onNodeWithTag("dashboard_continue_learning_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("my_learning_screen_list")
            .performScrollToNode(hasTestTag("dashboard_daily_activity_card"))
        composeTestRule.onNodeWithTag("dashboard_daily_activity_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("my_learning_screen_list")
            .performScrollToNode(hasTestTag("dashboard_certificates_section"))
        composeTestRule.onNodeWithTag("dashboard_certificates_section").assertIsDisplayed()
    }

    @Test
    fun `account screen, guest validation, privacy policy, and dashboard achievements work end to end`() {
        composeTestRule.waitForIdle()

        // Open Account screen from Home
        composeTestRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("home_open_account_button"))
        composeTestRule.onNodeWithTag("home_open_account_button").performClick()
        composeTestRule.waitForIdle()

        // Verify Guest badge, Google Sign-In CTA, and honest Email/Password Firebase setup guide
        composeTestRule.onNodeWithTag("auth_guest_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_google_signin_button"))
        composeTestRule.onNodeWithTag("auth_google_signin_button").assertIsDisplayed()

        // Verify Children stage requires Parental Consent checkbox
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_audience_children"))
        composeTestRule.onNodeWithTag("auth_audience_children").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_save_profile_button"))
        composeTestRule.onNodeWithTag("auth_save_profile_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_error_banner"))
        composeTestRule.onNodeWithTag("auth_error_banner").assertIsDisplayed()

        // Confirm parental consent, pick Intermediate + Programming, set name, and save
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_display_name_input"))
        composeTestRule.onNodeWithTag("auth_display_name_input").performTextClearance()
        composeTestRule.onNodeWithTag("auth_display_name_input").performTextInput("Meera")
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_level_intermediate"))
        composeTestRule.onNodeWithTag("auth_level_intermediate").performClick()
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_fav_subject_programming"))
        composeTestRule.onNodeWithTag("auth_fav_subject_programming").performClick()
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_parental_consent_checkbox"))
        composeTestRule.onNodeWithTag("auth_parental_consent_checkbox").performClick()
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_save_profile_button"))
        composeTestRule.onNodeWithTag("auth_save_profile_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Profile saved locally on this device (Guest Mode).")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Open Firebase setup guide & Privacy Policy screen
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_email_setup_card"))
        composeTestRule.onNodeWithTag("auth_email_setup_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_screen_list")
            .performScrollToNode(hasTestTag("auth_privacy_policy_button"))
        composeTestRule.onNodeWithTag("auth_privacy_policy_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("privacy_policy_list")
            .performScrollToNode(hasTestTag("privacy_delete_account_button"))
        composeTestRule.onNodeWithTag("privacy_delete_account_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("privacy_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_back_button").performClick()
        composeTestRule.waitForIdle()

        // Inspect Personal Dashboard welcome banner and Achievements section
        composeTestRule.onNodeWithTag("nav_my_learning").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_welcome_account_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("my_learning_screen_list")
            .performScrollToNode(hasTestTag("dashboard_achievements_section"))
        composeTestRule.onNodeWithTag("dashboard_achievements_section").assertIsDisplayed()

        // Inspect Profile screen account card
        composeTestRule.onNodeWithTag("nav_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_account_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_screen_list")
            .performScrollToNode(hasTestTag("profile_privacy_policy_button"))
        composeTestRule.onNodeWithTag("profile_privacy_policy_button").assertIsDisplayed()
    }
}
