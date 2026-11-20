package com.example

import android.content.Context
import android.speech.SpeechRecognizer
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
import com.example.ui.viewmodel.SmartLifeViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import android.os.Looper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceAiTeacherUnitTest {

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

    private class FakeGateway : AiTeacherGateway {
        override val connectionStatus: AiConnectionStatus = AiConnectionStatus.CONNECTED
        val requests = mutableListOf<AiTeacherRequest>()
        override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {
            requests.add(request)
            emit(AiTeacherStreamEvent.Chunk("Thinking..."))
            emit(AiTeacherStreamEvent.Completed("Reply(${request.responseLanguage.englishName}/${request.targetLevel.id}): ${request.prompt}"))
        }

        override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult =
            AiQuizGenerationResult.Error("Unused")
    }

    private class FakeVoice(
        var speechAvailable: Boolean = true,
        var ttsSupported: Set<AppLanguage> = setOf(AppLanguage.ENGLISH, AppLanguage.HINDI, AppLanguage.ODIA)
    ) : AiVoiceController {
        var lastListeningLang: AppLanguage? = null
        var recognitionCallbacks: VoiceRecognitionCallbacks? = null
        var spokenMessageId: Long? = null
        var spokenText: String? = null
        var spokenLanguage: AppLanguage? = null
        var ttsCallbacks: VoiceSynthesisCallbacks? = null
        var stopListeningCalls = 0
        var stopSpeakingCalls = 0

        override fun isSpeechRecognitionAvailable(): Boolean = speechAvailable
        override fun isTtsSupportedFor(language: AppLanguage): Boolean = ttsSupported.contains(language)
        override fun startListening(language: AppLanguage, callbacks: VoiceRecognitionCallbacks) {
            lastListeningLang = language
            recognitionCallbacks = callbacks
            callbacks.onReady()
        }

        override fun stopListening() {
            stopListeningCalls++
            recognitionCallbacks?.onError("Stopped", isCancelledByUser = true)
            recognitionCallbacks = null
        }

        override fun speak(messageId: Long?, text: String, language: AppLanguage, callbacks: VoiceSynthesisCallbacks) {
            spokenMessageId = messageId
            spokenText = text
            spokenLanguage = language
            ttsCallbacks = callbacks
            callbacks.onStart(messageId)
        }

        override fun stopSpeaking() {
            stopSpeakingCalls++
            ttsCallbacks?.onDone(spokenMessageId)
        }

        override fun attachCapabilityListener(callbacks: VoiceSynthesisCallbacks) {
            callbacks.onCapabilitiesUpdated(speechAvailable, ttsSupported)
        }

        override fun release() = Unit
    }

    @Test
    fun `speech helper supports English Hindi Odia markdown cleaning and error mapping`() {
        assertEquals("en-US", SpeechLanguageHelper.bcp47TagFor(AppLanguage.ENGLISH))
        assertEquals("hi-IN", SpeechLanguageHelper.bcp47TagFor(AppLanguage.HINDI))
        assertEquals("or-IN", SpeechLanguageHelper.bcp47TagFor(AppLanguage.ODIA))

        val cleaned = SpeechLanguageHelper.cleanTextForSpeech("### Loops\n**Repeat** `for x in y:`\n```python\nprint(x)\n```")
        assertFalse(cleaned.contains("###"))
        assertFalse(cleaned.contains("**"))
        assertFalse(cleaned.contains("```"))
        assertTrue(cleaned.contains("Loops"))

        assertTrue(SpeechLanguageHelper.mapSpeechErrorToMessage(SpeechRecognizer.ERROR_NETWORK, AppLanguage.ENGLISH).contains("Network"))
        assertTrue(SpeechLanguageHelper.mapSpeechErrorToMessage(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, AppLanguage.ODIA).contains("Odia"))
    }

    @Test
    fun `viewmodel voice pipeline transitions permission denial listening processing speaking stop and replay`() = runBlocking {
        val gateway = FakeGateway()
        val voice = FakeVoice()
        val vm = SmartLifeViewModel(
            repository = repository,
            aiGateway = gateway,
            aiVoiceController = voice
        )

        val collectorJob = launch { vm.uiState.collect() }
        kotlinx.coroutines.yield()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Permission denied sets clear message
        vm.onVoiceMicTapped(hasAudioPermission = false) {
            vm.onRecordAudioPermissionResult(granted = false, shouldShowRationale = true)
        }
        withTimeout(5_000) {
            while (vm.uiState.value.voiceErrorMessage?.contains("Microphone permission") != true) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(20)
            }
        }
        assertTrue(vm.uiState.value.voiceErrorMessage?.contains("Microphone permission") == true)
        assertEquals(VoiceTutorStatus.IDLE, vm.uiState.value.voiceStatus)

        // Mic tapped with permission -> LISTENING -> final transcript -> PROCESSING -> AI reply -> SPEAKING
        vm.onVoiceMicTapped(hasAudioPermission = true) {}
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(VoiceTutorStatus.LISTENING, vm.uiState.value.voiceStatus)
        assertEquals(AppLanguage.ENGLISH, voice.lastListeningLang)

        voice.recognitionCallbacks?.onPartialTranscript("Explain Python")
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals("Explain Python", vm.uiState.value.voicePartialTranscript)

        voice.recognitionCallbacks?.onFinalTranscript("Explain Python loops")
        withTimeout(5_000) {
            while (vm.uiState.value.voiceStatus != VoiceTutorStatus.SPEAKING || vm.uiState.value.aiChatMessages.size < 2) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(20)
            }
        }

        assertEquals(1, gateway.requests.size)
        assertEquals("Explain Python loops", gateway.requests.first().prompt)
        assertEquals(AppLanguage.ENGLISH, voice.spokenLanguage)

        val reply = vm.uiState.value.aiChatMessages.last { it.role == "model" }
        assertEquals(reply.id, vm.uiState.value.voiceSpeakingMessageId)

        // Stop speaking
        vm.stopVoiceSpeaking()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(VoiceTutorStatus.IDLE, vm.uiState.value.voiceStatus)
        assertNull(vm.uiState.value.voiceSpeakingMessageId)

        // Replay message
        vm.speakAiMessage(reply.id, reply.content)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(VoiceTutorStatus.SPEAKING, vm.uiState.value.voiceStatus)
        assertEquals(reply.id, vm.uiState.value.voiceSpeakingMessageId)

        // Switching language stops voice and updates target language for Hindi & Odia
        vm.setLanguage(AppLanguage.HINDI)
        withTimeout(5_000) {
            while (vm.uiState.value.language != AppLanguage.HINDI) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(20)
            }
        }
        assertEquals(VoiceTutorStatus.IDLE, vm.uiState.value.voiceStatus)
        vm.onVoiceMicTapped(hasAudioPermission = true) {}
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(AppLanguage.HINDI, voice.lastListeningLang)

        vm.setLanguage(AppLanguage.ODIA)
        withTimeout(5_000) {
            while (vm.uiState.value.language != AppLanguage.ODIA) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(20)
            }
        }
        vm.updateAiTargetLevel(SkillLevel.ADVANCED)
        vm.submitAiTeacherPrompt("Teach functions")
        withTimeout(5_000) {
            while (gateway.requests.size < 2) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(20)
            }
        }
        assertEquals(AppLanguage.ODIA, gateway.requests.last().responseLanguage)
        assertEquals(SkillLevel.ADVANCED, gateway.requests.last().targetLevel)

        collectorJob.cancel()
    }
}
