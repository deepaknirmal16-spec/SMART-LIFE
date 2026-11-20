package com.example.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.AppLanguage
import java.util.Locale
import java.util.UUID

private const val TAG = "AiVoiceManager"

enum class VoiceTutorStatus {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING
}

data class VoiceLanguageCapability(
    val language: AppLanguage,
    val localeTag: String,
    val isTtsSupported: Boolean
)

object SpeechLanguageHelper {
    fun bcp47TagFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> "en-US"
        AppLanguage.HINDI -> "hi-IN"
        AppLanguage.ODIA -> "or-IN"
        AppLanguage.BENGALI -> "bn-IN"
        AppLanguage.TAMIL -> "ta-IN"
        AppLanguage.TELUGU -> "te-IN"
        AppLanguage.MARATHI -> "mr-IN"
        AppLanguage.GUJARATI -> "gu-IN"
        AppLanguage.KANNADA -> "kn-IN"
        AppLanguage.MALAYALAM -> "ml-IN"
        AppLanguage.PUNJABI -> "pa-IN"
        AppLanguage.ASSAMESE -> "as-IN"
        AppLanguage.URDU -> "ur-IN"
        AppLanguage.SANSKRIT -> "sa-IN"
        AppLanguage.SPANISH -> "es-ES"
        AppLanguage.FRENCH -> "fr-FR"
        AppLanguage.ARABIC -> "ar-SA"
    }

    fun candidateLocalesFor(language: AppLanguage): List<Locale> {
        val primary = Locale.forLanguageTag(bcp47TagFor(language))
        val base = Locale.forLanguageTag(language.code)
        return when (language) {
            AppLanguage.ENGLISH -> listOf(
                Locale.US,
                Locale.forLanguageTag("en-IN"),
                Locale.UK,
                Locale.ENGLISH
            )
            else -> listOf(primary, base).distinct()
        }
    }

    fun cleanTextForSpeech(raw: String): String {
        return raw
            .replace(Regex("```[a-zA-Z0-9_-]*\\n?"), "\n")
            .replace("```", " ")
            .replace(Regex("`([^`]+)`"), "$1")
            .replace(Regex("^#{1,6}\\s*", RegexOption.MULTILINE), "")
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("\\*([^*]+)\\*"), "$1")
            .replace(Regex("__([^_]+)__"), "$1")
            .replace(Regex("^[•\\-*]\\s+", RegexOption.MULTILINE), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(3900)
    }

    fun mapSpeechErrorToMessage(errorCode: Int, language: AppLanguage): String = when (errorCode) {
        SpeechRecognizer.ERROR_AUDIO ->
            "Microphone audio could not be captured. Check that no other app is using the microphone and try again."
        SpeechRecognizer.ERROR_CLIENT ->
            "Voice listening stopped."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
            "Microphone permission is required to ask questions by voice."
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            "Network error during speech recognition. Check your internet connection or type your question below."
        SpeechRecognizer.ERROR_NO_MATCH ->
            "Could not catch any words clearly in ${language.nativeName}. Please tap the mic and speak again, or type your question."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
            "Speech recognizer is busy right now. Please wait a moment and tap the microphone again."
        SpeechRecognizer.ERROR_SERVER ->
            "Speech recognition service returned an error. Please try again or type your question."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
            "No speech detected. Tap the microphone when you are ready to speak."
        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
            "Speech recognition for ${language.nativeName} (${language.englishName}) is not installed on this device. Switch language or type your question."
        else ->
            "Voice recognition could not complete (code $errorCode). You can try again or type your question."
    }
}

interface VoiceRecognitionCallbacks {
    fun onReady()
    fun onPartialTranscript(text: String)
    fun onFinalTranscript(text: String)
    fun onError(message: String, isCancelledByUser: Boolean = false)
}

interface VoiceSynthesisCallbacks {
    fun onStart(messageId: Long?)
    fun onDone(messageId: Long?)
    fun onError(messageId: Long?, message: String)
    fun onCapabilitiesUpdated(speechAvailable: Boolean, ttsSupportedLanguages: Set<AppLanguage>)
}

interface AiVoiceController {
    fun isSpeechRecognitionAvailable(): Boolean
    fun isTtsSupportedFor(language: AppLanguage): Boolean
    fun startListening(language: AppLanguage, callbacks: VoiceRecognitionCallbacks)
    fun stopListening()
    fun speak(messageId: Long?, text: String, language: AppLanguage, callbacks: VoiceSynthesisCallbacks)
    fun stopSpeaking()
    fun attachCapabilityListener(callbacks: VoiceSynthesisCallbacks)
    fun prepareVoiceCapabilities() = Unit
    fun release()
}

object NoOpAiVoiceController : AiVoiceController {
    override fun isSpeechRecognitionAvailable(): Boolean = false
    override fun isTtsSupportedFor(language: AppLanguage): Boolean = false
    override fun startListening(language: AppLanguage, callbacks: VoiceRecognitionCallbacks) {
        callbacks.onError("Speech recognition is not available in this preview environment.")
    }

    override fun stopListening() = Unit
    override fun speak(messageId: Long?, text: String, language: AppLanguage, callbacks: VoiceSynthesisCallbacks) {
        callbacks.onError(messageId, "Text-to-speech is not available in this preview environment.")
    }

    override fun stopSpeaking() = Unit
    override fun attachCapabilityListener(callbacks: VoiceSynthesisCallbacks) = Unit
    override fun release() = Unit
}

/**
 * On-demand Android SpeechRecognizer + TextToSpeech controller.
 * Privacy guarantees:
 * - Only opens the microphone when startListening() is explicitly triggered by the user.
 * - Immediately closes/destroys the recognizer after utterance completion, stop, or dispose.
 * - Never writes or uploads raw audio recordings anywhere.
 */
class AndroidAiVoiceController(
    private val appContext: Context
) : AiVoiceController {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeRecognitionCallbacks: VoiceRecognitionCallbacks? = null
    private var isUserStoppingRecognizer: Boolean = false

    private var tts: TextToSpeech? = null
    private var isTtsInitialized: Boolean = false
    private var isTtsInitFailed: Boolean = false
    private var capabilityListener: VoiceSynthesisCallbacks? = null
    private var activeTtsCallbacks: VoiceSynthesisCallbacks? = null
    private val utteranceToMessageId = mutableMapOf<String, Long?>()
    private var currentUtteranceId: String? = null
    private var pendingSpeakRequest: PendingSpeakRequest? = null
    @Volatile
    private var speechAvailableCache: Boolean? = null

    private data class PendingSpeakRequest(
        val messageId: Long?,
        val text: String,
        val language: AppLanguage,
        val callbacks: VoiceSynthesisCallbacks
    )

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    override fun attachCapabilityListener(callbacks: VoiceSynthesisCallbacks) {
        capabilityListener = callbacks
    }

    override fun prepareVoiceCapabilities() {
        runOnMain {
            ensureTtsInitialized()
            notifyCapabilities()
        }
    }

    override fun isSpeechRecognitionAvailable(): Boolean {
        speechAvailableCache?.let { return it }
        return try {
            SpeechRecognizer.isRecognitionAvailable(appContext).also {
                speechAvailableCache = it
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to query SpeechRecognizer availability", e)
            false
        }
    }

    override fun isTtsSupportedFor(language: AppLanguage): Boolean {
        val engine = tts ?: return true
        if (!isTtsInitialized) return true
        return SpeechLanguageHelper.candidateLocalesFor(language).any { locale ->
            val res = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            res >= TextToSpeech.LANG_AVAILABLE
        }
    }

    private fun computeSupportedTtsLanguages(): Set<AppLanguage> {
        val engine = tts ?: return emptySet()
        if (!isTtsInitialized) return emptySet()
        return AppLanguage.entries.filter { lang ->
            SpeechLanguageHelper.candidateLocalesFor(lang).any { locale ->
                val res = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                res >= TextToSpeech.LANG_AVAILABLE
            }
        }.toSet()
    }

    private fun notifyCapabilities() {
        val listener = capabilityListener ?: return
        runOnMain {
            listener.onCapabilitiesUpdated(
                speechAvailable = isSpeechRecognitionAvailable(),
                ttsSupportedLanguages = computeSupportedTtsLanguages()
            )
        }
    }

    private fun ensureTtsInitialized() {
        if (tts != null || isTtsInitFailed) return
        try {
            tts = TextToSpeech(appContext) { status ->
                runOnMain {
                    if (status == TextToSpeech.SUCCESS) {
                        isTtsInitialized = true
                        isTtsInitFailed = false
                        installUtteranceListener()
                        notifyCapabilities()
                        pendingSpeakRequest?.let { pending ->
                            pendingSpeakRequest = null
                            performSpeak(pending.messageId, pending.text, pending.language, pending.callbacks)
                        }
                    } else {
                        isTtsInitialized = false
                        isTtsInitFailed = true
                        pendingSpeakRequest?.let { pending ->
                            pendingSpeakRequest = null
                            pending.callbacks.onError(
                                pending.messageId,
                                "Text-to-speech engine could not be initialized on this device."
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to construct TextToSpeech", e)
            isTtsInitFailed = true
        }
    }

    private fun installUtteranceListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val msgId = utteranceId?.let { utteranceToMessageId[it] }
                runOnMain {
                    activeTtsCallbacks?.onStart(msgId)
                }
            }

            override fun onDone(utteranceId: String?) {
                val msgId = utteranceId?.let { utteranceToMessageId.remove(it) }
                runOnMain {
                    if (currentUtteranceId == utteranceId) {
                        currentUtteranceId = null
                    }
                    activeTtsCallbacks?.onDone(msgId)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onError(utteranceId, TextToSpeech.ERROR)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                val msgId = utteranceId?.let { utteranceToMessageId.remove(it) }
                runOnMain {
                    if (currentUtteranceId == utteranceId) {
                        currentUtteranceId = null
                    }
                    activeTtsCallbacks?.onError(
                        msgId,
                        "Unable to play voice readout right now (error $errorCode)."
                    )
                }
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                val msgId = utteranceId?.let { utteranceToMessageId.remove(it) }
                runOnMain {
                    if (currentUtteranceId == utteranceId) {
                        currentUtteranceId = null
                    }
                    activeTtsCallbacks?.onDone(msgId)
                }
            }
        })
    }

    override fun startListening(language: AppLanguage, callbacks: VoiceRecognitionCallbacks) {
        runOnMain {
            if (!isSpeechRecognitionAvailable()) {
                callbacks.onError(
                    "Speech recognition is not available on this device. Please ensure Google Speech Services is enabled, or type your question."
                )
                return@runOnMain
            }

            // Ensure TTS is stopped before opening the microphone so TTS audio doesn't bleed into STT
            stopSpeakingInternal(notifyStop = true)
            destroyRecognizerInternal()

            isUserStoppingRecognizer = false
            activeRecognitionCallbacks = callbacks

            val recognizer = try {
                SpeechRecognizer.createSpeechRecognizer(appContext)
            } catch (e: Exception) {
                Log.e(TAG, "createSpeechRecognizer failed", e)
                callbacks.onError("Could not start speech recognition on this device. You can type your question instead.")
                return@runOnMain
            }
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    activeRecognitionCallbacks?.onReady()
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (partial.isNotEmpty()) {
                        activeRecognitionCallbacks?.onPartialTranscript(partial)
                    }
                }

                override fun onResults(results: Bundle?) {
                    val recognized = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    val cb = activeRecognitionCallbacks
                    destroyRecognizerInternal()
                    if (recognized.isNotEmpty()) {
                        cb?.onFinalTranscript(recognized)
                    } else {
                        cb?.onError(SpeechLanguageHelper.mapSpeechErrorToMessage(SpeechRecognizer.ERROR_NO_MATCH, language))
                    }
                }

                override fun onError(error: Int) {
                    val cancelledByUser = isUserStoppingRecognizer && error == SpeechRecognizer.ERROR_CLIENT
                    val cb = activeRecognitionCallbacks
                    destroyRecognizerInternal()
                    val message = SpeechLanguageHelper.mapSpeechErrorToMessage(error, language)
                    cb?.onError(message, isCancelledByUser = cancelledByUser)
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val localeTag = SpeechLanguageHelper.bcp47TagFor(language)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            }

            try {
                recognizer.startListening(intent)
                callbacks.onReady()
            } catch (e: Exception) {
                Log.e(TAG, "startListening failed", e)
                destroyRecognizerInternal()
                callbacks.onError("Could not start microphone listening (${e.localizedMessage ?: "unknown error"}). Please type your question.")
            }
        }
    }

    override fun stopListening() {
        runOnMain {
            isUserStoppingRecognizer = true
            val cb = activeRecognitionCallbacks
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping SpeechRecognizer", e)
            }
            destroyRecognizerInternal()
            cb?.onError("Listening stopped.", isCancelledByUser = true)
        }
    }

    private fun destroyRecognizerInternal() {
        activeRecognitionCallbacks = null
        try {
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error destroying SpeechRecognizer", e)
        }
        speechRecognizer = null
    }

    override fun speak(
        messageId: Long?,
        text: String,
        language: AppLanguage,
        callbacks: VoiceSynthesisCallbacks
    ) {
        val clean = SpeechLanguageHelper.cleanTextForSpeech(text)
        if (clean.isBlank()) return

        runOnMain {
            activeTtsCallbacks = callbacks
            capabilityListener = callbacks
            if (isTtsInitFailed) {
                callbacks.onError(
                    messageId,
                    "Text-to-speech is not available on this device. You can still read the full answer on screen."
                )
                return@runOnMain
            }
            if (!isTtsInitialized || tts == null) {
                pendingSpeakRequest = PendingSpeakRequest(messageId, clean, language, callbacks)
                ensureTtsInitialized()
                return@runOnMain
            }
            performSpeak(messageId, clean, language, callbacks)
        }
    }

    private fun performSpeak(
        messageId: Long?,
        cleanText: String,
        language: AppLanguage,
        callbacks: VoiceSynthesisCallbacks
    ) {
        val engine = tts ?: run {
            callbacks.onError(messageId, "Text-to-speech is not ready.")
            return
        }

        // Pick best matching locale on device for the selected language
        var chosenLocale: Locale? = null
        for (candidate in SpeechLanguageHelper.candidateLocalesFor(language)) {
            val avail = runCatching { engine.isLanguageAvailable(candidate) }
                .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (avail >= TextToSpeech.LANG_AVAILABLE) {
                chosenLocale = candidate
                break
            }
        }

        if (chosenLocale == null) {
            callbacks.onError(
                messageId,
                "Voice readout for ${language.nativeName} (${language.englishName}) is not installed on this device. Install speech data in Android Settings or switch to a supported voice language."
            )
            return
        }

        val setRes = runCatching { engine.setLanguage(chosenLocale) }
            .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (setRes < TextToSpeech.LANG_AVAILABLE) {
            callbacks.onError(
                messageId,
                "Text-to-speech voice for ${language.nativeName} is missing data on this device."
            )
            return
        }

        val utteranceId = "smartlife_tts_${UUID.randomUUID()}"
        utteranceToMessageId.clear()
        utteranceToMessageId[utteranceId] = messageId
        currentUtteranceId = utteranceId

        val queued = runCatching {
            engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (queued == TextToSpeech.SUCCESS) {
            callbacks.onStart(messageId)
        } else {
            utteranceToMessageId.remove(utteranceId)
            if (currentUtteranceId == utteranceId) currentUtteranceId = null
            callbacks.onError(
                messageId,
                "Could not start voice readout on this device."
            )
        }
    }

    override fun stopSpeaking() {
        runOnMain {
            stopSpeakingInternal(notifyStop = true)
        }
    }

    private fun stopSpeakingInternal(notifyStop: Boolean) {
        val prevId = currentUtteranceId?.let { utteranceToMessageId.remove(it) }
        currentUtteranceId = null
        pendingSpeakRequest = null
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TextToSpeech", e)
        }
        if (notifyStop) {
            activeTtsCallbacks?.onDone(prevId)
        }
    }

    override fun release() {
        runOnMain {
            destroyRecognizerInternal()
            stopSpeakingInternal(notifyStop = false)
            activeTtsCallbacks = null
            capabilityListener = null
            try {
                tts?.shutdown()
            } catch (e: Exception) {
                Log.w(TAG, "Error shutting down TextToSpeech", e)
            }
            tts = null
            isTtsInitialized = false
        }
    }
}
