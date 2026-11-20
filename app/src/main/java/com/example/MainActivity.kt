package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ai.AndroidAiVoiceController
import com.example.ai.FirebaseAiTeacherGateway
import com.example.ai.configureAppCheck
import com.example.cloud.FirebaseAuthManager
import com.example.cloud.FirestoreSyncRepository
import com.example.data.local.LearningRepository
import com.example.data.local.SmartLifeDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.navigation.AcademyCourseDetailRoute
import com.example.ui.navigation.AiTeacherRoute
import com.example.ui.navigation.AuthRoute
import com.example.ui.navigation.BottomNavTab
import com.example.ui.navigation.CertificateRoute
import com.example.ui.navigation.CourseDetailRoute
import com.example.ui.navigation.ExploreRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LessonDetailRoute
import com.example.ui.navigation.MyLearningRoute
import com.example.ui.navigation.PrivacyPolicyRoute
import com.example.ui.navigation.ProfileRoute
import com.example.ui.navigation.QuizRoute
import com.example.ui.navigation.SubjectDetailRoute
import com.example.ui.screens.AcademyCourseDetailScreen
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CertificateScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.MyLearningScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.theme.SmartLifeTheme
import com.example.ui.viewmodel.SmartLifeUiState
import com.example.ui.viewmodel.SmartLifeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val appContext = LocalContext.current.applicationContext
            val repository = remember(appContext) {
                val database = SmartLifeDatabase.getInstance(appContext)
                val prefs = UserPreferencesDataStore(appContext)
                LearningRepository(database.learningProgressDao(), prefs)
            }
            val aiGateway = remember(appContext) {
                FirebaseAiTeacherGateway(appContext)
            }
            val authGateway = remember(appContext) {
                FirebaseAuthManager(appContext)
            }
            val cloudSyncGateway = remember(appContext) {
                FirestoreSyncRepository(appContext)
            }
            val aiVoiceController = remember(appContext) {
                AndroidAiVoiceController(appContext)
            }
            val viewModel: SmartLifeViewModel = viewModel(
                factory = SmartLifeViewModel.Factory(
                    repository = repository,
                    aiGateway = aiGateway,
                    authGateway = authGateway,
                    cloudSyncGateway = cloudSyncGateway,
                    aiVoiceController = aiVoiceController
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            SmartLifeTheme(
                themeMode = uiState.themeMode,
                largeTextEnabled = uiState.largeTextEnabled
            ) {
                SmartLifeApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavTabMeta(
    val tab: BottomNavTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun SmartLifeApp(
    uiState: SmartLifeUiState,
    viewModel: SmartLifeViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val strings = uiState.strings

    val topLevelTabs = remember(strings) {
        listOf(
            NavTabMeta(BottomNavTab.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTabMeta(BottomNavTab.EXPLORE, strings.navExplore, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
            NavTabMeta(BottomNavTab.AI_TEACHER, strings.navAiTeacher, Icons.Filled.Psychology, Icons.Outlined.Psychology, "nav_ai_teacher"),
            NavTabMeta(BottomNavTab.MY_LEARNING, strings.navMyLearning, Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, "nav_my_learning"),
            NavTabMeta(BottomNavTab.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    val openLanguageSelector = remember(viewModel) {
        {
            viewModel.prepareVoiceCapabilities()
            viewModel.openLanguageSheet()
        }
    }

    val isTopLevelDestination = destination == null ||
        destination.hasRoute<HomeRoute>() ||
        destination.hasRoute<ExploreRoute>() ||
        destination.hasRoute<AiTeacherRoute>() ||
        destination.hasRoute<MyLearningRoute>() ||
        destination.hasRoute<ProfileRoute>()

    fun navigateTopLevel(tab: BottomNavTab) {
        val buildOptions: androidx.navigation.NavOptionsBuilder.() -> Unit = {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
        when (tab) {
            BottomNavTab.HOME -> navController.navigate(HomeRoute, buildOptions)
            BottomNavTab.EXPLORE -> navController.navigate(ExploreRoute, buildOptions)
            BottomNavTab.AI_TEACHER -> navController.navigate(AiTeacherRoute, buildOptions)
            BottomNavTab.MY_LEARNING -> navController.navigate(MyLearningRoute, buildOptions)
            BottomNavTab.PROFILE -> navController.navigate(ProfileRoute, buildOptions)
        }
    }

    fun isTabSelected(tab: BottomNavTab): Boolean = when (tab) {
        BottomNavTab.HOME -> destination?.hasRoute<HomeRoute>() == true
        BottomNavTab.EXPLORE -> destination?.hasRoute<ExploreRoute>() == true
        BottomNavTab.AI_TEACHER -> destination?.hasRoute<AiTeacherRoute>() == true
        BottomNavTab.MY_LEARNING -> destination?.hasRoute<MyLearningRoute>() == true
        BottomNavTab.PROFILE -> destination?.hasRoute<ProfileRoute>() == true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevelDestination && !useNavigationRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelTabs.forEach { item ->
                            val selected = isTabSelected(item.tab)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (isTopLevelDestination && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelTabs.forEach { item ->
                            val selected = isTabSelected(item.tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(text = item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    composable<HomeRoute> {
                        HomeScreen(
                            uiState = uiState,
                            onOpenLanguageSelector = openLanguageSelector,
                            onToggleTheme = viewModel::toggleQuickTheme,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectAudience = viewModel::setAudience,
                            onOpenAiTeacher = { navigateTopLevel(BottomNavTab.AI_TEACHER) },
                            onOpenExplore = { navigateTopLevel(BottomNavTab.EXPLORE) },
                            onOpenSubject = { subjectId ->
                                navController.navigate(SubjectDetailRoute(subjectId))
                            },
                            onOpenCourse = { courseId ->
                                navController.navigate(CourseDetailRoute(courseId))
                            },
                            onOpenAcademyCourse = { courseId ->
                                navController.navigate(AcademyCourseDetailRoute(courseId))
                            },
                            onOpenLesson = { lessonId ->
                                navController.navigate(LessonDetailRoute(lessonId))
                            },
                            onToggleBookmark = viewModel::toggleLessonBookmark,
                            onSubmitDailyChallenge = viewModel::submitDailyChallengeAnswer,
                            onOpenAccount = { navController.navigate(AuthRoute) },
                            liveSearchQueryFlow = viewModel.liveSearchQuery
                        )
                    }

                    composable<ExploreRoute> {
                        ExploreScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectAudience = viewModel::setAudience,
                            onSelectLevel = viewModel::selectLevelFilter,
                            onOpenSubject = { subjectId ->
                                navController.navigate(SubjectDetailRoute(subjectId))
                            },
                            onOpenCourse = { courseId ->
                                navController.navigate(CourseDetailRoute(courseId))
                            },
                            onOpenAcademyCourse = { courseId ->
                                navController.navigate(AcademyCourseDetailRoute(courseId))
                            },
                            onOpenLesson = { lessonId ->
                                navController.navigate(LessonDetailRoute(lessonId))
                            },
                            onToggleBookmark = viewModel::toggleLessonBookmark,
                            liveSearchQueryFlow = viewModel.liveSearchQuery
                        )
                    }

                    composable<AiTeacherRoute> {
                        AiTeacherScreen(
                            uiState = uiState,
                            onOpenLanguageSelector = openLanguageSelector,
                            onSelectMode = viewModel::selectAiTutorMode,
                            onPromptChange = viewModel::updateAiDraftPrompt,
                            onSelectSubject = viewModel::updateAiSelectedSubject,
                            onSelectLevel = viewModel::updateAiTargetLevel,
                            onSubmitPrompt = { viewModel.submitAiTeacherPrompt() },
                            onAskQuickPrompt = { quickPrompt ->
                                viewModel.submitAiTeacherPrompt(quickPrompt)
                            },
                            onClearChat = viewModel::clearAiChat,
                            onClearAllHistory = viewModel::clearAllAiHistory,
                            onDismissError = viewModel::dismissAiError,
                            onQuizTopicChange = viewModel::updateAiQuizTopic,
                            onQuizCountChange = viewModel::updateAiQuizQuestionCount,
                            onGenerateQuiz = { topic -> viewModel.generateAiQuiz(topic) },
                            onRecordQuizScore = viewModel::recordGeneratedAiQuizScore,
                            onOpenSavedQuiz = viewModel::openSavedAiQuiz,
                            onDismissQuiz = viewModel::dismissActiveGeneratedQuiz,
                            onReplayHistoryQuestion = viewModel::replayAskedQuestion,
                            onOpenLesson = { lessonId ->
                                navController.navigate(LessonDetailRoute(lessonId))
                            },
                            onToggleBookmark = viewModel::toggleLessonBookmark,
                            onOpenPythonCourse = {
                                navController.navigate(CourseDetailRoute("course_python"))
                            },
                            onBrowseFreeLessons = { navigateTopLevel(BottomNavTab.EXPLORE) },
                            onMicTapped = viewModel::onVoiceMicTapped,
                            onPermissionResult = viewModel::onRecordAudioPermissionResult,
                            onStopListening = viewModel::stopVoiceListening,
                            onSpeakMessage = { msgId, text -> viewModel.speakAiMessage(msgId, text) },
                            onStopSpeaking = viewModel::stopVoiceSpeaking,
                            onToggleAutoSpeak = viewModel::toggleVoiceAutoSpeak,
                            onDismissVoiceError = viewModel::dismissVoiceError,
                            onStopAllVoice = viewModel::stopAllVoiceActivity,
                            liveDraftPromptFlow = viewModel.liveAiDraftPrompt,
                            liveStreamingTextFlow = viewModel.liveAiStreamingText,
                            liveQuizTopicFlow = viewModel.liveAiQuizTopicDraft,
                            onCancelGeneration = viewModel::cancelAiTeacherRequest,
                            onPrepareVoiceCapabilities = viewModel::prepareVoiceCapabilities
                        )
                    }

                    composable<MyLearningRoute> {
                        MyLearningScreen(
                            uiState = uiState,
                            onOpenLesson = { lessonId ->
                                navController.navigate(LessonDetailRoute(lessonId))
                            },
                            onToggleBookmark = viewModel::toggleLessonBookmark,
                            onOpenExplore = { navigateTopLevel(BottomNavTab.EXPLORE) },
                            onOpenAcademyCourse = { courseId ->
                                navController.navigate(AcademyCourseDetailRoute(courseId))
                            },
                            onOpenCertificate = { courseId ->
                                navController.navigate(CertificateRoute(courseId))
                            },
                            onOpenAuthScreen = { navController.navigate(AuthRoute) },
                            onDismissError = viewModel::dismissAccountBanners
                        )
                    }

                    composable<ProfileRoute> {
                        ProfileScreen(
                            uiState = uiState,
                            onLearnerNameSave = viewModel::setLearnerName,
                            onOpenLanguageSelector = openLanguageSelector,
                            onSelectPreferredLevel = viewModel::setPreferredLevel,
                            onToggleFavouriteSubject = viewModel::toggleFavouriteSubject,
                            onSelectAudience = viewModel::setAudience,
                            onToggleParentalConsent = viewModel::setParentalConsentConfirmed,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onToggleLargeText = viewModel::setLargeTextEnabled,
                            onResetProgress = viewModel::resetLocalProgress,
                            onOpenAuthScreen = { navController.navigate(AuthRoute) },
                            onSignOut = viewModel::signOut,
                            onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) },
                            onDismissBanners = viewModel::dismissAccountBanners
                        )
                    }

                    composable<AuthRoute> {
                        AuthScreen(
                            uiState = uiState,
                            onNavigateBack = { navController.popBackStack() },
                            onSignInWithGoogle = viewModel::signInWithGoogle,
                            onSignOut = viewModel::signOut,
                            onSyncNow = viewModel::syncNow,
                            onSaveProfile = viewModel::saveValidatedAccountProfile,
                            onOpenLanguageSelector = openLanguageSelector,
                            onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) },
                            onDismissBanners = viewModel::dismissAccountBanners
                        )
                    }

                    composable<PrivacyPolicyRoute> {
                        PrivacyPolicyScreen(
                            uiState = uiState,
                            onNavigateBack = { navController.popBackStack() },
                            onDeleteAccountAndData = viewModel::deleteAccountAndData,
                            onReauthenticateForDelete = viewModel::signInWithGoogle
                        )
                    }

                    composable<SubjectDetailRoute> { entry ->
                        val route = entry.toRoute<SubjectDetailRoute>()
                        SubjectDetailScreen(
                            subjectId = route.subjectId,
                            uiState = uiState,
                            onNavigateBack = { navController.popBackStack() },
                            onOpenLanguageSelector = openLanguageSelector,
                            onOpenCourse = { courseId ->
                                navController.navigate(CourseDetailRoute(courseId))
                            },
                            onOpenLesson = { lessonId ->
                                navController.navigate(LessonDetailRoute(lessonId))
                            },
                            onToggleBookmark = viewModel::toggleLessonBookmark
                        )
                    }

                    composable<CourseDetailRoute> { entry ->
                        val route = entry.toRoute<CourseDetailRoute>()
                        CourseDetailScreen(
                            courseId = route.courseId,
                            uiState = uiState,
                            onNavigateBack = { navController.popBackStack() },
                            onOpenLanguageSelector = openLanguageSelector,
                            onOpenLesson = { lessonId ->
                                navController.navigate(LessonDetailRoute(lessonId))
                            },
                            onToggleBookmark = viewModel::toggleLessonBookmark,
                            onToggleProjectCompleted = viewModel::toggleCourseProjectCompleted
                        )
                    }

                    composable<AcademyCourseDetailRoute> { entry ->
                        val route = entry.toRoute<AcademyCourseDetailRoute>()
                        AcademyCourseDetailScreen(
                            courseId = route.courseId,
                            uiState = uiState,
                            onNavigateBack = { navController.popBackStack() },
                            onOpenLanguageSelector = openLanguageSelector,
                            onToggleEnrollment = viewModel::toggleAcademyEnrollment,
                            onOpenLesson = { lessonId ->
                                navController.navigate(LessonDetailRoute(lessonId))
                            },
                            onToggleBookmark = viewModel::toggleLessonBookmark,
                            onAskAiTeacherForCourse = { academyCourseId ->
                                viewModel.prepareAiTutorForAcademyCourse(academyCourseId)
                                navigateTopLevel(BottomNavTab.AI_TEACHER)
                            },
                            onOpenProgrammingCourse = { progId ->
                                navController.navigate(CourseDetailRoute(progId))
                            },
                            onOpenCertificate = { academyCourseId ->
                                navController.navigate(CertificateRoute(academyCourseId))
                            }
                        )
                    }

                    composable<CertificateRoute> { entry ->
                        val route = entry.toRoute<CertificateRoute>()
                        CertificateScreen(
                            courseId = route.courseId,
                            uiState = uiState,
                            onClaimCertificate = viewModel::claimCertificate,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<LessonDetailRoute> { entry ->
                        val route = entry.toRoute<LessonDetailRoute>()
                        LessonDetailScreen(
                            lessonId = route.lessonId,
                            uiState = uiState,
                            onLessonOpened = viewModel::markLessonOpened,
                            onToggleComplete = viewModel::toggleLessonCompleted,
                            onToggleBookmark = viewModel::toggleLessonBookmark,
                            onStartQuiz = { lessonId ->
                                navController.navigate(QuizRoute(lessonId))
                            },
                            onOpenLesson = { nextLessonId ->
                                navController.navigate(LessonDetailRoute(nextLessonId)) {
                                    popUpTo<LessonDetailRoute> { inclusive = true }
                                }
                            },
                            onAskAiTeacherForLesson = { lessonId ->
                                viewModel.prepareAiTutorForLesson(lessonId)
                                navigateTopLevel(BottomNavTab.AI_TEACHER)
                            },
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<QuizRoute> { entry ->
                        val route = entry.toRoute<QuizRoute>()
                        QuizScreen(
                            lessonId = route.lessonId,
                            uiState = uiState,
                            onQuizCompleted = viewModel::recordQuizResult,
                            onOpenLesson = { nextLessonId ->
                                navController.navigate(LessonDetailRoute(nextLessonId)) {
                                    popUpTo<LessonDetailRoute> { inclusive = true }
                                }
                            },
                            onOpenCertificate = { academyCourseId ->
                                navController.navigate(CertificateRoute(academyCourseId))
                            },
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    if (uiState.isLanguageSheetOpen) {
        LanguageSelectorSheet(
            selectedLanguage = uiState.language,
            strings = strings,
            ttsSupportedLanguages = uiState.voiceTtsSupportedLanguages,
            speechRecognitionAvailable = uiState.voiceSpeechRecognitionAvailable,
            onSelectLanguage = viewModel::setLanguage,
            onDismiss = viewModel::closeLanguageSheet
        )
    }
}
