package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.os.Looper
import android.speech.SpeechRecognizer
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiConnectionStatus
import com.example.ai.AiQuizGenerationRequest
import com.example.ai.AiQuizGenerationResult
import com.example.ai.AiTeacherGateway
import com.example.ai.AiTeacherRequest
import com.example.ai.AiTeacherStreamEvent
import com.example.ai.AiVoiceController
import com.example.ai.SpeechLanguageHelper
import com.example.ai.VoiceRecognitionCallbacks
import com.example.ai.VoiceSynthesisCallbacks
import com.example.ai.VoiceTutorStatus
import com.example.data.local.LearningRepository
import com.example.data.local.SmartLifeDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.model.AppLanguage
import com.example.model.SkillLevel
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.theme.SmartLifeTheme
import com.example.ui.viewmodel.SmartLifeViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class VoiceAiTeacherTest {

    @get:Rule
    val composeRule = createComposeRule()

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
        Shadows.shadowOf(appContext as Application).denyPermissions(Manifest.permission.RECORD_AUDIO)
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

    private class FakeAiTeacherGateway : AiTeacherGateway {
        override val connectionStatus: AiConnectionStatus = AiConnectionStatus.CONNECTED
        val receivedRequests = mutableListOf<AiTeacherRequest>()

        override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {
            receivedRequests.add(request)
            emit(AiTeacherStreamEvent.Chunk("Let's learn "))
            emit(
                AiTeacherStreamEvent.Completed(
                    "Answer in ${request.responseLanguage.englishName} (${request.targetLevel.id}): ${request.prompt}"
                )
            )
        }

        override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult {
            return AiQuizGenerationResult.Error("Not used in voice test")
        }
    }

    private class FakeAiVoiceController(
        var speechAvailable: Boolean = true,
        var ttsLanguages: Set<AppLanguage> = setOf(AppLanguage.ENGLISH, AppLanguage.HINDI, AppLanguage.ODIA)
    ) : AiVoiceController {
        var capabilityListener: VoiceSynthesisCallbacks? = null
        var lastListeningLanguage: AppLanguage? = null
        var lastRecognitionCallbacks: VoiceRecognitionCallbacks? = null
        var lastSpokenMessageId: Long? = null
        var lastSpokenText: String? = null
        var lastSpokenLanguage: AppLanguage? = null
        var lastTtsCallbacks: VoiceSynthesisCallbacks? = null
        var stopListeningCount: Int = 0
        var stopSpeakingCount: Int = 0
        var released: Boolean = false

        override fun isSpeechRecognitionAvailable(): Boolean = speechAvailable

        override fun isTtsSupportedFor(language: AppLanguage): Boolean = ttsLanguages.contains(language)

        override fun startListening(language: AppLanguage, callbacks: VoiceRecognitionCallbacks) {
            lastListeningLanguage = language
            lastRecognitionCallbacks = callbacks
            callbacks.onReady()
        }

        override fun stopListening() {
            stopListeningCount++
            lastRecognitionCallbacks?.onError("Listening stopped.", isCancelledByUser = true)
            lastRecognitionCallbacks = null
        }

        override fun speak(
            messageId: Long?,
            text: String,
            language: AppLanguage,
            callbacks: VoiceSynthesisCallbacks
        ) {
            lastSpokenMessageId = messageId
            lastSpokenText = text
            lastSpokenLanguage = language
            lastTtsCallbacks = callbacks
            callbacks.onStart(messageId)
        }

        override fun stopSpeaking() {
            stopSpeakingCount++
            val prevId = lastSpokenMessageId
            lastTtsCallbacks?.onDone(prevId)
        }

        override fun attachCapabilityListener(callbacks: VoiceSynthesisCallbacks) {
            capabilityListener = callbacks
            callbacks.onCapabilitiesUpdated(speechAvailable, ttsLanguages)
        }

        override fun release() {
            released = true
        }
    }

    @Test
    fun `speech helper maps English Hindi Odia locales cleans markdown and formats errors`() {
        assertEquals("en-US", SpeechLanguageHelper.bcp47TagFor(AppLanguage.ENGLISH))
        assertEquals("hi-IN", SpeechLanguageHelper.bcp47TagFor(AppLanguage.HINDI))
        assertEquals("or-IN", SpeechLanguageHelper.bcp47TagFor(AppLanguage.ODIA))

        val raw = "## Loops in Python\n**For loops** repeat steps:\n```python\nfor i in range(3):\n    print(i)\n```\n- Easy to read"
        val cleaned = SpeechLanguageHelper.cleanTextForSpeech(raw)
        assertFalse(cleaned.contains("##"))
        assertFalse(cleaned.contains("```"))
        assertFalse(cleaned.contains("**"))
        assertTrue(cleaned.contains("Loops in Python"))
        assertTrue(cleaned.contains("For loops repeat steps"))

        assertTrue(
            SpeechLanguageHelper.mapSpeechErrorToMessage(SpeechRecognizer.ERROR_NETWORK, AppLanguage.ENGLISH)
                .contains("Network", ignoreCase = true)
        )
        assertTrue(
            SpeechLanguageHelper.mapSpeechErrorToMessage(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, AppLanguage.ODIA)
                .contains("Odia", ignoreCase = true)
        )
        assertTrue(
            SpeechLanguageHelper.mapSpeechErrorToMessage(SpeechRecognizer.ERROR_NO_MATCH, AppLanguage.HINDI)
                .contains("हिन्दी")
        )
    }

    @Test
    fun `voice permission denial shows helpful message and grant enables speech to AI Teacher and TTS readout`() {
        val fakeGateway = FakeAiTeacherGateway()
        val fakeVoice = FakeAiVoiceController()
        val viewModel = SmartLifeViewModel(
            repository = repository,
            aiGateway = fakeGateway,
            aiVoiceController = fakeVoice
        )

        var permissionRequestedCount = 0

        composeRule.setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
            SmartLifeTheme {
                AiTeacherScreen(
                    uiState = uiState,
                    onOpenLanguageSelector = viewModel::openLanguageSheet,
                    onSelectMode = viewModel::selectAiTutorMode,
                    onPromptChange = viewModel::updateAiDraftPrompt,
                    onSelectSubject = viewModel::updateAiSelectedSubject,
                    onSelectLevel = viewModel::updateAiTargetLevel,
                    onSubmitPrompt = { viewModel.submitAiTeacherPrompt() },
                    onAskQuickPrompt = { viewModel.submitAiTeacherPrompt(it) },
                    onClearChat = viewModel::clearAiChat,
                    onClearAllHistory = viewModel::clearAllAiHistory,
                    onDismissError = viewModel::dismissAiError,
                    onQuizTopicChange = viewModel::updateAiQuizTopic,
                    onQuizCountChange = viewModel::updateAiQuizQuestionCount,
                    onGenerateQuiz = { viewModel.generateAiQuiz(it) },
                    onRecordQuizScore = viewModel::recordGeneratedAiQuizScore,
                    onOpenSavedQuiz = viewModel::openSavedAiQuiz,
                    onDismissQuiz = viewModel::dismissActiveGeneratedQuiz,
                    onReplayHistoryQuestion = viewModel::replayAskedQuestion,
                    onOpenLesson = {},
                    onToggleBookmark = {},
                    onOpenPythonCourse = {},
                    onBrowseFreeLessons = {},
                    onMicTapped = { hasPerm, requestPerm ->
                        if (!hasPerm) {
                            permissionRequestedCount++
                            viewModel.onVoiceMicTapped(false) {
                                // Simulate user denying permission first
                                viewModel.onRecordAudioPermissionResult(granted = false, shouldShowRationale = true)
                            }
                        } else {
                            viewModel.onVoiceMicTapped(true, requestPerm)
                        }
                    },
                    onPermissionResult = viewModel::onRecordAudioPermissionResult,
                    onStopListening = viewModel::stopVoiceListening,
                    onSpeakMessage = { msgId, text -> viewModel.speakAiMessage(msgId, text) },
                    onStopSpeaking = viewModel::stopVoiceSpeaking,
                    onToggleAutoSpeak = viewModel::toggleVoiceAutoSpeak,
                    onDismissVoiceError = viewModel::dismissVoiceError,
                    onStopAllVoice = viewModel::stopAllVoiceActivity
                )
            }
        }

        // 1. Tap mic without permission -> shows permission guidance error banner
        composeRule.onNodeWithTag("ai_voice_mic_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, permissionRequestedCount)
        composeRule.onNodeWithTag("ai_voice_error_banner").assertIsDisplayed()

        // 2. Grant permission and tap mic -> transitions to LISTENING
        Shadows.shadowOf(appContext as Application).grantPermissions(Manifest.permission.RECORD_AUDIO)
        composeRule.onNodeWithTag("ai_voice_mic_button").performClick()
        composeRule.waitForIdle()

        assertEquals(VoiceTutorStatus.LISTENING, viewModel.uiState.value.voiceStatus)
        assertEquals(AppLanguage.ENGLISH, fakeVoice.lastListeningLanguage)
        composeRule.onNodeWithTag("ai_voice_status_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_voice_stop_button").assertIsDisplayed()

        // 3. Partial transcript displays live feedback
        composeRule.runOnUiThread {
            fakeVoice.lastRecognitionCallbacks?.onPartialTranscript("What is gravity")
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("What is gravity").fetchSemanticsNodes().let {
            assertTrue(it.isNotEmpty())
        }

        // 4. Final transcript submits to AI Teacher and automatically starts TTS speaking
        composeRule.runOnUiThread {
            fakeVoice.lastRecognitionCallbacks?.onFinalTranscript("Explain gravity simply")
        }
        try {
            composeRule.waitUntil(timeoutMillis = 5_000) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.voiceStatus == VoiceTutorStatus.SPEAKING &&
                    viewModel.uiState.value.aiChatMessages.size >= 2
            }
        } catch (e: Throwable) {
            val s = viewModel.uiState.value
            throw AssertionError(
                "Timed out waiting for SPEAKING + 2 chat messages. " +
                    "voiceStatus=${s.voiceStatus}, aiIsGenerating=${s.aiIsGenerating}, " +
                    "aiErrorMessage=${s.aiErrorMessage}, voiceErrorMessage=${s.voiceErrorMessage}, " +
                    "messages=${s.aiChatMessages.size}, requests=${fakeGateway.receivedRequests.size}",
                e
            )
        }

        assertEquals(1, fakeGateway.receivedRequests.size)
        assertEquals("Explain gravity simply", fakeGateway.receivedRequests.first().prompt)
        assertEquals(AppLanguage.ENGLISH, fakeVoice.lastSpokenLanguage)
        assertTrue(fakeVoice.lastSpokenText?.contains("Explain gravity simply") == true)

        val aiMessage = viewModel.uiState.value.aiChatMessages.last { it.role == "model" }
        composeRule.onNodeWithTag("chat_stop_speak_button_${aiMessage.id}").assertIsDisplayed()

        // 5. Stop button stops speaking cleanly
        composeRule.onNodeWithTag("chat_stop_speak_button_${aiMessage.id}").performClick()
        composeRule.waitForIdle()
        assertEquals(VoiceTutorStatus.IDLE, viewModel.uiState.value.voiceStatus)
        assertNull(viewModel.uiState.value.voiceSpeakingMessageId)

        // 6. Replay speaker button speaks that exact answer again
        composeRule.onNodeWithTag("chat_speak_button_${aiMessage.id}").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(VoiceTutorStatus.SPEAKING, viewModel.uiState.value.voiceStatus)
        assertEquals(aiMessage.id, viewModel.uiState.value.voiceSpeakingMessageId)

        // Stop via banner Stop button
        composeRule.onNodeWithTag("ai_voice_stop_button").performClick()
        composeRule.waitForIdle()
        assertEquals(VoiceTutorStatus.IDLE, viewModel.uiState.value.voiceStatus)
    }

    @Test
    fun `language switch sets Hindi and Odia voice targets and typing works when STT is unavailable`() {
        val fakeGateway = FakeAiTeacherGateway()
        val fakeVoice = FakeAiVoiceController(speechAvailable = false)
        val viewModel = SmartLifeViewModel(
            repository = repository,
            aiGateway = fakeGateway,
            aiVoiceController = fakeVoice
        )

        Shadows.shadowOf(appContext as Application).grantPermissions(Manifest.permission.RECORD_AUDIO)

        composeRule.setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
            SmartLifeTheme {
                AiTeacherScreen(
                    uiState = uiState,
                    onOpenLanguageSelector = viewModel::openLanguageSheet,
                    onSelectMode = viewModel::selectAiTutorMode,
                    onPromptChange = viewModel::updateAiDraftPrompt,
                    onSelectSubject = viewModel::updateAiSelectedSubject,
                    onSelectLevel = viewModel::updateAiTargetLevel,
                    onSubmitPrompt = { viewModel.submitAiTeacherPrompt() },
                    onAskQuickPrompt = { viewModel.submitAiTeacherPrompt(it) },
                    onClearChat = viewModel::clearAiChat,
                    onClearAllHistory = viewModel::clearAllAiHistory,
                    onDismissError = viewModel::dismissAiError,
                    onQuizTopicChange = viewModel::updateAiQuizTopic,
                    onQuizCountChange = viewModel::updateAiQuizQuestionCount,
                    onGenerateQuiz = { viewModel.generateAiQuiz(it) },
                    onRecordQuizScore = viewModel::recordGeneratedAiQuizScore,
                    onOpenSavedQuiz = viewModel::openSavedAiQuiz,
                    onDismissQuiz = viewModel::dismissActiveGeneratedQuiz,
                    onReplayHistoryQuestion = viewModel::replayAskedQuestion,
                    onOpenLesson = {},
                    onToggleBookmark = {},
                    onOpenPythonCourse = {},
                    onBrowseFreeLessons = {},
                    onMicTapped = viewModel::onVoiceMicTapped,
                    onPermissionResult = viewModel::onRecordAudioPermissionResult,
                    onStopListening = viewModel::stopVoiceListening,
                    onSpeakMessage = { msgId, text -> viewModel.speakAiMessage(msgId, text) },
                    onStopSpeaking = viewModel::stopVoiceSpeaking,
                    onToggleAutoSpeak = viewModel::toggleVoiceAutoSpeak,
                    onDismissVoiceError = viewModel::dismissVoiceError,
                    onStopAllVoice = viewModel::stopAllVoiceActivity
                )
                if (uiState.isLanguageSheetOpen) {
                    LanguageSelectorSheet(
                        selectedLanguage = uiState.language,
                        strings = uiState.strings,
                        ttsSupportedLanguages = uiState.voiceTtsSupportedLanguages,
                        speechRecognitionAvailable = uiState.voiceSpeechRecognitionAvailable,
                        onSelectLanguage = viewModel::setLanguage,
                        onDismiss = viewModel::closeLanguageSheet
                    )
                }
            }
        }

        // 1. Speech recognition unavailable banner is shown and tapping mic shows graceful error
        composeRule.onNodeWithTag("ai_voice_unavailable_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_voice_mic_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_voice_error_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_voice_error_dismiss_button").performClick()
        composeRule.waitForIdle()

        // 2. Switch language to Hindi and select Intermediate level via UI
        composeRule.onNodeWithTag("ai_language_chip").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            composeRule.onAllNodesWithTag("language_option_hi").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("language_option_hi").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            viewModel.uiState.value.language == AppLanguage.HINDI
        }

        composeRule.onNodeWithTag("ai_level_intermediate").performClick()
        composeRule.waitForIdle()

        // 3. Typing question still works seamlessly alongside voice features
        composeRule.onNodeWithTag("ai_prompt_input").performTextInput("Teach Python functions")
        composeRule.onNodeWithTag("ai_submit_prompt_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            fakeGateway.receivedRequests.isNotEmpty()
        }

        val sent = fakeGateway.receivedRequests.last()
        assertEquals("Teach Python functions", sent.prompt)
        assertEquals(AppLanguage.HINDI, sent.responseLanguage)
        assertEquals(SkillLevel.INTERMEDIATE, sent.targetLevel)

        // 4. Enable speech recognition and switch to Odia -> recognizer uses Odia
        fakeVoice.speechAvailable = true
        composeRule.onNodeWithTag("ai_level_voice_row")
            .performScrollToNode(hasTestTag("ai_voice_language_chip"))
        composeRule.onNodeWithTag("ai_voice_language_chip").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            composeRule.onAllNodesWithTag("language_option_or").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("language_option_or").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            viewModel.uiState.value.language == AppLanguage.ODIA
        }

        composeRule.onNodeWithTag("ai_voice_mic_button").performClick()
        composeRule.waitForIdle()
        assertEquals(VoiceTutorStatus.LISTENING, viewModel.uiState.value.voiceStatus)
        assertEquals(AppLanguage.ODIA, fakeVoice.lastListeningLanguage)
    }
}
