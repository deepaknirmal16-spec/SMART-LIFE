package com.example.ai

import android.content.Context
import android.util.Log
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.QuizQuestion
import com.example.model.SkillLevel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "AiTeacherGateway"
private const val GEMINI_MODEL = "gemini-3.8-flash"
internal const val AI_FIRST_TOKEN_TIMEOUT_MS = 25_000L
internal const val AI_TIMEOUT_MS = 55_000L
private const val CHUNK_EMIT_INTERVAL_MS = 55L
private const val MAX_HISTORY_TURNS = 6
private const val MAX_HISTORY_CHARS_PER_TURN = 1_200
private const val MAX_CACHED_CHAT_MODELS = 12

private class AiFirstTokenTimeoutException : CancellationException("AI gateway did not return first token in time")

enum class AiConnectionStatus {
    NOT_CONNECTED,
    CONNECTED
}

enum class AiTutorMode(val id: String, val label: String) {
    GENERAL("general", "Ask Anything"),
    PYTHON_TUTOR("python", "Python Tutor"),
    QUIZ_GENERATOR("quiz", "Quiz Generator"),
    HISTORY("history", "History")
}

data class AiChatMessageInput(
    val role: String,
    val text: String
)

data class AiTeacherRequest(
    val prompt: String,
    val responseLanguage: AppLanguage,
    val audience: AudienceGroup,
    val subjectId: String?,
    val targetLevel: SkillLevel,
    val mode: AiTutorMode = AiTutorMode.GENERAL,
    val history: List<AiChatMessageInput> = emptyList()
)

sealed interface AiTeacherStreamEvent {
    data class Chunk(val partialText: String) : AiTeacherStreamEvent
    data class Completed(val fullText: String) : AiTeacherStreamEvent
    data class Error(val message: String, val isNotConnected: Boolean = false) : AiTeacherStreamEvent
}

data class AiQuizGenerationRequest(
    val topic: String,
    val questionCount: Int,
    val responseLanguage: AppLanguage,
    val targetLevel: SkillLevel,
    val audience: AudienceGroup,
    val subjectId: String?
)

data class GeneratedQuizPayload(
    val id: String,
    val title: String,
    val topic: String,
    val questions: List<QuizQuestion>
)

sealed interface AiQuizGenerationResult {
    data class Success(val quiz: GeneratedQuizPayload) : AiQuizGenerationResult
    data class Error(val message: String, val isNotConnected: Boolean = false) : AiQuizGenerationResult
}

data class PythonTutorMilestone(
    val stepNumber: Int,
    val title: String,
    val level: SkillLevel,
    val starterPrompt: String
)

object PythonTutorRoadmap {
    val steps = listOf(
        PythonTutorMilestone(
            stepNumber = 0,
            title = "Zero Start: Print & Variables",
            level = SkillLevel.BEGINNER,
            starterPrompt = "Teach me Python from absolute zero: how print() and variables work, with a real-life example and an easy exercise."
        ),
        PythonTutorMilestone(
            stepNumber = 1,
            title = "Decisions & Loops",
            level = SkillLevel.BEGINNER,
            starterPrompt = "Explain Python if/else conditions and for/while loops step by step with simple code examples and a practice exercise."
        ),
        PythonTutorMilestone(
            stepNumber = 2,
            title = "Functions & Lists",
            level = SkillLevel.BEGINNER,
            starterPrompt = "Teach me how to write reusable Python functions and store collections in lists, plus give me 1 exercise to solve."
        ),
        PythonTutorMilestone(
            stepNumber = 3,
            title = "Dictionaries & File Handling",
            level = SkillLevel.INTERMEDIATE,
            starterPrompt = "Explain Python dictionaries and reading/writing text files step by step with a practical mini-task."
        ),
        PythonTutorMilestone(
            stepNumber = 4,
            title = "Classes & Object-Oriented Python",
            level = SkillLevel.INTERMEDIATE,
            starterPrompt = "Teach Python classes, __init__, and objects using a real-world analogy and a coding exercise."
        ),
        PythonTutorMilestone(
            stepNumber = 5,
            title = "Algorithms, Error Handling & Clean Code",
            level = SkillLevel.ADVANCED,
            starterPrompt = "Teach advanced Python: exception handling, list comprehensions, and time complexity with a coding challenge."
        )
    )
}

interface AiTeacherGateway {
    val connectionStatus: AiConnectionStatus
    fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent>
    suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult
}

internal object AiErrorFormatter {
    fun formatChatError(error: Throwable): String {
        val chain = generateSequence(error) { it.cause }.toList()
        val msg = chain.mapNotNull { it.message }.joinToString(" | ")
        return when {
            chain.any { it is UnknownHostException || it is ConnectException } ->
                "Unable to reach AI Teacher. Check your internet connection (Wi-Fi or mobile data) and tap Send to try again."
            chain.any { it is SocketTimeoutException } ->
                "Connection to AI Teacher timed out while waiting for a response. Please check your network and try again."
            msg.contains("app check", ignoreCase = true) ||
                msg.contains("appcheck", ignoreCase = true) ||
                msg.contains("403") ->
                "Firebase App Check or AI authorization failed. Check your device date/time and internet connection, then try again."
            msg.contains("429") ||
                msg.contains("quota", ignoreCase = true) ||
                msg.contains("resource exhausted", ignoreCase = true) ->
                "AI Teacher is temporarily busy due to high traffic. Please wait a few seconds and try again."
            chain.any { it is IOException } ->
                "Network interruption during AI Teacher response. Please check your connection and try again."
            else -> {
                val detail = error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Unable to reach Gemini AI Teacher right now."
                "AI Teacher could not complete the request ($detail). No simulated response was shown."
            }
        }
    }
}

/**
 * Honest disconnected gateway used when Firebase AI Logic is not initialized or in isolated offline tests.
 * Never simulates fake AI responses.
 */
class PendingGeminiIntegrationGateway : AiTeacherGateway {
    override val connectionStatus: AiConnectionStatus = AiConnectionStatus.NOT_CONNECTED

    private fun inactiveMessage(language: AppLanguage): String =
        "Gemini AI functionality is not active yet because Firebase AI Logic is not connected on this device. No simulated responses are generated. (Selected language: ${language.nativeName})"

    override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {
        emit(
            AiTeacherStreamEvent.Error(
                message = inactiveMessage(request.responseLanguage),
                isNotConnected = true
            )
        )
    }

    override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult {
        return AiQuizGenerationResult.Error(
            message = inactiveMessage(request.responseLanguage),
            isNotConnected = true
        )
    }
}

/**
 * Production Gemini integration backed securely by Firebase AI Logic and App Check attestation.
 * Requires zero API keys in client code.
 */
class FirebaseAiTeacherGateway(
    private val appContext: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AiTeacherGateway {

    override val connectionStatus: AiConnectionStatus
        get() = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            AiConnectionStatus.CONNECTED
        } else {
            AiConnectionStatus.NOT_CONNECTED
        }

    private val chatModelCache = ConcurrentHashMap<String, GenerativeModel>()

    private fun buildSystemInstructionText(request: AiTeacherRequest): String {
        val levelLabel = when (request.targetLevel) {
            SkillLevel.BEGINNER -> "Beginner (explain simply from basics, avoid jargon)"
            SkillLevel.INTERMEDIATE -> "Intermediate (build practical skill with clear patterns)"
            SkillLevel.ADVANCED -> "Advanced (deep technical insight, edge cases, optimization)"
        }
        val subjectHint = if (request.mode == AiTutorMode.PYTHON_TUTOR) {
            "Dedicated Python Programming Tutor (Zero to Advanced mastery)"
        } else {
            request.subjectId?.replace('_', ' ') ?: "Any subject (Programming, Science, Math, English, History, Business, Technology, Everyday Life)"
        }

        return """
            You are SMART LIFE AI Teacher — a warm, patient, encouraging personal tutor whose mission is free education for everyone.

            TARGET CONTEXT:
            - Response Language: ${request.responseLanguage.nativeName} (${request.responseLanguage.englishName}, code ${request.responseLanguage.code}). Write your entire teaching explanation, headings, real-life example, exercise, and check-up question in ${request.responseLanguage.nativeName} (keep programming keywords and code snippets cleanly readable).
            - Teaching Level: $levelLabel
            - Learner Stage: ${request.audience.name.lowercase().replace('_', ' ')} (${request.audience.ageHint})
            - Focus Area: $subjectHint

            TEACHING STYLE (FOLLOW STRICTLY):
            1. Simple Language: Explain the core concept clearly so a learner at the chosen stage understands immediately.
            2. Step-by-Step: Break ideas into numbered, bite-sized steps.
            3. Real-Life Example: Connect the idea to an everyday real-world situation${if (request.mode == AiTutorMode.PYTHON_TUTOR || request.subjectId == "programming") " and include a short, runnable Python/code example with expected output" else ""}.
            4. Practical Exercise: Give 1 quick "Try It Yourself" exercise the learner can attempt right now.
            5. Check Understanding: End with 1–2 short questions to check the learner's understanding and invite them to reply.
        """.trimIndent()
    }

    private fun getOrCreateChatModel(instructionText: String): GenerativeModel {
        chatModelCache[instructionText]?.let { return it }
        if (chatModelCache.size >= MAX_CACHED_CHAT_MODELS) {
            chatModelCache.clear()
        }
        return chatModelCache.getOrPut(instructionText) {
            Firebase.ai.generativeModel(
                modelName = GEMINI_MODEL,
                systemInstruction = content { text(instructionText) }
            )
        }
    }

    private val quizSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Short descriptive title of the quiz"),
                "questions" to Schema.array(
                    description = "Multiple-choice questions",
                    items = Schema.obj(
                        properties = mapOf(
                            "prompt" to Schema.string(description = "Question prompt"),
                            "options" to Schema.array(
                                items = Schema.string(),
                                description = "Exactly 4 answer choices"
                            ),
                            "correctIndex" to Schema.integer(description = "Zero-based index of the correct option (0 to 3)"),
                            "explanation" to Schema.string(description = "Clear beginner-friendly explanation of the correct answer")
                        )
                    )
                )
            )
        )
    }

    private val quizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    override fun streamReply(request: AiTeacherRequest): Flow<AiTeacherStreamEvent> = flow {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            emit(
                AiTeacherStreamEvent.Error(
                    message = "AI functionality is not yet active on this build. Please verify Firebase connection.",
                    isNotConnected = true
                )
            )
            return@flow
        }

        val accumulated = StringBuilder()
        var timedOutWaitingForFirstToken = false
        try {
            val chatModel = getOrCreateChatModel(buildSystemInstructionText(request))
            val historyContents: List<Content> = request.history
                .takeLast(MAX_HISTORY_TURNS)
                .map { turn ->
                    content(role = if (turn.role == "user") "user" else "model") {
                        text(turn.text.take(MAX_HISTORY_CHARS_PER_TURN))
                    }
                }
            val chat = chatModel.startChat(history = historyContents)

            val hasFirstToken = AtomicBoolean(false)
            var lastUiEmitMs = 0L

            withTimeout(AI_TIMEOUT_MS) {
                coroutineScope {
                    val firstTokenWatchdog = launch {
                        delay(AI_FIRST_TOKEN_TIMEOUT_MS)
                        if (!hasFirstToken.get()) {
                            timedOutWaitingForFirstToken = true
                            throw AiFirstTokenTimeoutException()
                        }
                    }

                    try {
                        chat.sendMessageStream(request.prompt).collect { chunk ->
                            val piece = chunk.text.orEmpty()
                            if (piece.isNotEmpty()) {
                                if (hasFirstToken.compareAndSet(false, true)) {
                                    firstTokenWatchdog.cancel()
                                }
                                accumulated.append(piece)
                                val now = System.currentTimeMillis()
                                if (lastUiEmitMs == 0L || now - lastUiEmitMs >= CHUNK_EMIT_INTERVAL_MS) {
                                    lastUiEmitMs = now
                                    emit(AiTeacherStreamEvent.Chunk(accumulated.toString()))
                                }
                            }
                        }
                    } finally {
                        firstTokenWatchdog.cancel()
                    }
                }
            }

            val finalText = accumulated.toString().trim()
            if (finalText.isNotEmpty()) {
                emit(AiTeacherStreamEvent.Completed(finalText))
            } else {
                emit(AiTeacherStreamEvent.Error("Gemini returned an empty response. Please try rephrasing your question."))
            }
        } catch (e: AiFirstTokenTimeoutException) {
            Log.e(TAG, "Gemini AI timed out waiting for first token", e)
            emit(
                AiTeacherStreamEvent.Error(
                    "AI Teacher took too long to start responding (over ${AI_FIRST_TOKEN_TIMEOUT_MS / 1000}s). Please check your internet connection and tap Send to try again."
                )
            )
        } catch (e: TimeoutCancellationException) {
            if (timedOutWaitingForFirstToken) {
                emit(
                    AiTeacherStreamEvent.Error(
                        "AI Teacher took too long to start responding (over ${AI_FIRST_TOKEN_TIMEOUT_MS / 1000}s). Please check your internet connection and tap Send to try again."
                    )
                )
            } else {
                Log.e(TAG, "Gemini AI streaming timed out", e)
                emit(
                    AiTeacherStreamEvent.Error(
                        "AI Teacher request timed out after ${AI_TIMEOUT_MS / 1000} seconds. Please check your internet connection and try again."
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini AI streaming failed", e)
            emit(AiTeacherStreamEvent.Error(message = AiErrorFormatter.formatChatError(e)))
        }
    }.flowOn(ioDispatcher)

    override suspend fun generateQuiz(request: AiQuizGenerationRequest): AiQuizGenerationResult =
        withContext(ioDispatcher) {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                return@withContext AiQuizGenerationResult.Error(
                    message = "AI Quiz Generator is not active yet because Firebase AI Logic is not connected.",
                    isNotConnected = true
                )
            }

            try {
                val subjectLabel = request.subjectId?.replace('_', ' ') ?: "General Learning"
                val prompt = """
                    Create a ${request.questionCount}-question multiple-choice quiz on the topic: "${request.topic}".
                    Subject context: $subjectLabel
                    Difficulty level: ${request.targetLevel.id}
                    Learner age group: ${request.audience.ageHint}
                    Language: Write ALL prompts, options, title, and explanations in ${request.responseLanguage.nativeName} (${request.responseLanguage.englishName}).
                    Each question must have exactly 4 clear options, an accurate zero-based correctIndex (0-3), and a simple teaching explanation.
                """.trimIndent()

                val response = withTimeout(AI_TIMEOUT_MS) {
                    quizModel.generateContent(prompt)
                }
                val jsonString = response.text
                if (jsonString.isNullOrBlank()) {
                    return@withContext AiQuizGenerationResult.Error("Gemini returned an empty quiz response. Please try again.")
                }

                val json = JSONObject(jsonString)
                val title = json.optString("title", request.topic).ifBlank { request.topic }
                val questionsArr = json.getJSONArray("questions")
                val parsedQuestions = buildList {
                    for (i in 0 until questionsArr.length()) {
                        val obj = questionsArr.getJSONObject(i)
                        val qPrompt = obj.getString("prompt")
                        val optsArr = obj.getJSONArray("options")
                        val options = (0 until optsArr.length()).map { optsArr.getString(it) }
                        if (options.isEmpty()) continue
                        val rawIdx = obj.optInt("correctIndex", 0)
                        val safeIdx = rawIdx.coerceIn(0, options.lastIndex)
                        val explanation = obj.optString("explanation", "")
                        add(
                            QuizQuestion(
                                id = "ai_q_${UUID.randomUUID().toString().take(8)}_$i",
                                prompt = qPrompt,
                                options = options,
                                correctIndex = safeIdx,
                                explanation = explanation
                            )
                        )
                    }
                }

                if (parsedQuestions.isEmpty()) {
                    AiQuizGenerationResult.Error("Could not parse valid quiz questions from Gemini output.")
                } else {
                    AiQuizGenerationResult.Success(
                        GeneratedQuizPayload(
                            id = "ai_quiz_${UUID.randomUUID().toString().take(8)}",
                            title = title,
                            topic = request.topic,
                            questions = parsedQuestions
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini quiz generation timed out", e)
                AiQuizGenerationResult.Error("Quiz generation timed out after ${AI_TIMEOUT_MS / 1000} seconds. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini quiz generation failed", e)
                AiQuizGenerationResult.Error(
                    message = "Could not generate quiz (${e.localizedMessage ?: "connection error"}). Please try again."
                )
            }
        }
}
