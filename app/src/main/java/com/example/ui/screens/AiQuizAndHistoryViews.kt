package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiConnectionStatus
import com.example.ai.GeneratedQuizPayload
import com.example.data.local.AiChatHistoryEntity
import com.example.model.SkillLevel
import com.example.ui.components.FreeLearningBadge
import com.example.ui.components.LessonRowCard
import com.example.ui.components.SkillLevelBadge
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.AiGeneratedQuizSummary
import com.example.ui.viewmodel.SmartLifeUiState
import kotlinx.coroutines.flow.StateFlow

private val SUGGESTED_QUIZ_TOPICS = listOf(
    "Python Variables & Loops",
    "Fractions & Percentages",
    "Photosynthesis",
    "English Tenses",
    "Personal Budgeting",
    "World Geography"
)

fun androidx.compose.foundation.lazy.LazyListScope.aiQuizGeneratorItems(
    uiState: SmartLifeUiState,
    onQuizTopicChange: (String) -> Unit,
    onQuizCountChange: (Int) -> Unit,
    onGenerateQuiz: (String?) -> Unit,
    onRecordQuizScore: (quizId: String, score: Int) -> Unit,
    onDismissQuiz: () -> Unit,
    liveQuizTopicFlow: StateFlow<String>? = null
) {
    val strings = uiState.strings

    item {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Quiz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "AI Quiz Generator",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Text(
                    text = "Generate an interactive multiple-choice quiz with explanations on any topic in ${uiState.language.nativeName} (${strings.levelTitle(uiState.aiTargetLevel)} level).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LiveQuizTopicInputAndChips(
                    topicFallback = uiState.aiQuizTopicDraft,
                    liveQuizTopicFlow = liveQuizTopicFlow,
                    onQuizTopicChange = onQuizTopicChange
                )
            }
        }
    }

    item {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Questions:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    listOf(3, 5).forEach { count ->
                        FilterChip(
                            selected = uiState.aiQuizQuestionCount == count,
                            onClick = { onQuizCountChange(count) },
                            label = { Text("$count Qs") },
                            modifier = Modifier.testTag("ai_quiz_count_$count")
                        )
                    }
                }

                LiveGenerateQuizButton(
                    topicFallback = uiState.aiQuizTopicDraft,
                    liveQuizTopicFlow = liveQuizTopicFlow,
                    questionCount = uiState.aiQuizQuestionCount,
                    isGenerating = uiState.aiQuizIsGenerating,
                    onGenerateQuiz = { onGenerateQuiz(null) }
                )

                if (uiState.aiConnectionStatus == AiConnectionStatus.NOT_CONNECTED) {
                    Text(
                        text = strings.aiIntegrationNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }

    uiState.activeGeneratedQuiz?.let { quiz ->
        item(key = "active_quiz_${quiz.id}") {
            InteractiveGeneratedQuizCard(
                quiz = quiz,
                correctLabel = strings.correctFeedback,
                incorrectLabel = strings.incorrectFeedback,
                onQuizFinished = { score -> onRecordQuizScore(quiz.id, score) },
                onDismiss = onDismissQuiz
            )
        }
    }
}

@Composable
private fun LiveQuizTopicInputAndChips(
    topicFallback: String,
    liveQuizTopicFlow: StateFlow<String>?,
    onQuizTopicChange: (String) -> Unit
) {
    val topicValue = if (liveQuizTopicFlow != null) {
        liveQuizTopicFlow.collectAsStateWithLifecycle().value
    } else {
        topicFallback
    }
    OutlinedTextField(
        value = topicValue,
        onValueChange = onQuizTopicChange,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_quiz_topic_input"),
        singleLine = true,
        placeholder = { Text("Enter any topic (e.g., Python Functions, Solar System)...") },
        shape = RoundedCornerShape(14.dp)
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SUGGESTED_QUIZ_TOPICS, key = { it }) { topic ->
            FilterChip(
                selected = topicValue == topic,
                onClick = { onQuizTopicChange(topic) },
                label = { Text(topic) }
            )
        }
    }
}

@Composable
private fun LiveGenerateQuizButton(
    topicFallback: String,
    liveQuizTopicFlow: StateFlow<String>?,
    questionCount: Int,
    isGenerating: Boolean,
    onGenerateQuiz: () -> Unit
) {
    val topicValue = if (liveQuizTopicFlow != null) {
        liveQuizTopicFlow.collectAsStateWithLifecycle().value
    } else {
        topicFallback
    }
    Button(
        onClick = onGenerateQuiz,
        enabled = topicValue.isNotBlank() && !isGenerating,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_generate_quiz_button")
    ) {
        if (isGenerating) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generating Quiz...")
        } else {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate $questionCount-Question Quiz")
        }
    }
}

@Composable
private fun InteractiveGeneratedQuizCard(
    quiz: GeneratedQuizPayload,
    correctLabel: String,
    incorrectLabel: String,
    onQuizFinished: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val semantic = LocalSmartLifeColors.current
    val selectedOptions = remember(quiz.id) { mutableStateMapOf<Int, Int>() }
    val revealedAnswers = remember(quiz.id) { mutableStateMapOf<Int, Boolean>() }
    var recordedFinalScore by rememberSaveable(quiz.id) { mutableIntStateOf(-1) }

    val answeredCount = revealedAnswers.count { it.value }
    val correctCount = quiz.questions.indices.count { idx ->
        revealedAnswers[idx] == true && selectedOptions[idx] == quiz.questions[idx].correctIndex
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_generated_quiz_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "$answeredCount / ${quiz.questions.size} checked • Score: $correctCount/${quiz.questions.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close quiz")
                }
            }

            quiz.questions.forEachIndexed { qIdx, question ->
                val chosen = selectedOptions[qIdx]
                val revealed = revealedAnswers[qIdx] == true
                val isCorrect = chosen == question.correctIndex

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Q${qIdx + 1}. ${question.prompt}",
                            style = MaterialTheme.typography.titleSmall
                        )

                        question.options.forEachIndexed { optIdx, option ->
                            val isSelected = chosen == optIdx
                            val isRightOpt = optIdx == question.correctIndex
                            val bgColor = when {
                                revealed && isRightOpt -> semantic.successContainer
                                revealed && isSelected && !isRightOpt -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                            Surface(
                                color = bgColor,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !revealed) {
                                        selectedOptions[qIdx] = optIdx
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${('A' + optIdx)}. $option",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (revealed && isRightOpt) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = semantic.success,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!revealed) {
                            OutlinedButton(
                                onClick = {
                                    if (chosen != null) {
                                        revealedAnswers[qIdx] = true
                                        val nowAnswered = revealedAnswers.count { it.value }
                                        if (nowAnswered == quiz.questions.size && recordedFinalScore == -1) {
                                            val totalScore = quiz.questions.indices.count { i ->
                                                selectedOptions[i] == quiz.questions[i].correctIndex
                                            }
                                            recordedFinalScore = totalScore
                                            onQuizFinished(totalScore)
                                        }
                                    }
                                },
                                enabled = chosen != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Check Answer")
                            }
                        } else {
                            Surface(
                                color = if (isCorrect) semantic.successContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isCorrect) correctLabel else incorrectLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (question.explanation.isNotBlank()) {
                                        Text(
                                            text = question.explanation,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiLearningHistorySection(
    uiState: SmartLifeUiState,
    onReplayQuestion: (AiChatHistoryEntity) -> Unit,
    onOpenSavedQuiz: (AiGeneratedQuizSummary) -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onClearAllHistory: () -> Unit
) {
    val strings = uiState.strings
    val hasAnyHistory = uiState.aiAskedQuestionsHistory.isNotEmpty() ||
        uiState.aiGeneratedQuizzes.isNotEmpty() ||
        uiState.bookmarkedLessons.isNotEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Learning History",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (uiState.aiAskedQuestionsHistory.isNotEmpty() || uiState.aiGeneratedQuizzes.isNotEmpty()) {
                TextButton(
                    onClick = onClearAllHistory,
                    modifier = Modifier.testTag("ai_clear_all_history_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear AI History")
                }
            }
        }

        if (!hasAnyHistory) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Questions you ask the AI Teacher, quizzes you generate, and lessons you bookmark appear here for quick review.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (uiState.aiAskedQuestionsHistory.isNotEmpty()) {
            Text(
                text = "Previously Asked Questions (${uiState.aiAskedQuestionsHistory.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            uiState.aiAskedQuestionsHistory.forEach { entry ->
                val level = SkillLevel.entries.firstOrNull { it.id == entry.levelId } ?: SkillLevel.BEGINNER
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onReplayQuestion(entry) }
                        .testTag("ai_history_question_${entry.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = entry.content,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SkillLevelBadge(level = level, strings = strings)
                                Text(
                                    text = "${entry.mode.uppercase()} • ${entry.languageCode.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = "Ask again",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (uiState.aiGeneratedQuizzes.isNotEmpty()) {
            Text(
                text = "Generated Quizzes (${uiState.aiGeneratedQuizzes.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            uiState.aiGeneratedQuizzes.forEach { quiz ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSavedQuiz(quiz) }
                        .testTag("ai_history_quiz_${quiz.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = quiz.topic, style = MaterialTheme.typography.titleMedium)
                            val scoreText = if (quiz.bestScore >= 0) {
                                "Best: ${quiz.bestScore}/${quiz.totalQuestions}"
                            } else {
                                "${quiz.totalQuestions} Questions"
                            }
                            Text(
                                text = "$scoreText • ${strings.levelTitle(quiz.level)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FreeLearningBadge(label = strings.takeQuiz)
                    }
                }
            }
        }

        if (uiState.bookmarkedLessons.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text(
                    text = "Saved Lessons (${uiState.bookmarkedLessons.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            uiState.bookmarkedLessons.forEach { lesson ->
                LessonRowCard(
                    lesson = lesson,
                    progress = uiState.progressByLessonId[lesson.id],
                    strings = strings,
                    onOpenLesson = { onOpenLesson(lesson.id) },
                    onToggleBookmark = { onToggleBookmark(lesson.id) }
                )
            }
        }
    }
}
