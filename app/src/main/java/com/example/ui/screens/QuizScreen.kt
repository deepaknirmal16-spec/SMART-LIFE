package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.LearningCatalog
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    lessonId: String,
    uiState: SmartLifeUiState,
    onQuizCompleted: (lessonId: String, score: Int, total: Int) -> Unit,
    onOpenLesson: (String) -> Unit = {},
    onOpenCertificate: (String) -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val lesson = LearningCatalog.getLocalizedLesson(lessonId, uiState.language)
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current

    if (lesson == null || lesson.quiz.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = strings.noResultsFound)
        }
        return
    }

    val questions = lesson.quiz
    val siblings = LearningCatalog.getSiblingLessons(lesson)
    val siblingIndex = siblings.indexOfFirst { it.id == lessonId }
    val nextLesson = if (siblingIndex in 0 until siblings.lastIndex) siblings[siblingIndex + 1] else null
    val academyCourse = LearningCatalog.getAcademyCourseForLesson(lesson)
    val academySummary = academyCourse?.let { ac ->
        uiState.academyCoursesWithProgress.firstOrNull { it.course.id == ac.id }
    }

    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOptionIndex by rememberSaveable { mutableIntStateOf(-1) }
    var answerChecked by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var quizFinished by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = strings.practiceTestLabel, maxLines = 1) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("quiz_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_navigate_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!quizFinished) {
                    val currentQuestion = questions[currentIndex]
                    val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()

                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )

                    Text(
                        text = "Question ${currentIndex + 1} of ${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = currentQuestion.prompt,
                                style = MaterialTheme.typography.headlineSmall
                            )

                            currentQuestion.options.forEachIndexed { index, optionText ->
                                val isSelected = selectedOptionIndex == index
                                val isCorrectOption = index == currentQuestion.correctIndex

                                val containerColor = when {
                                    answerChecked && isCorrectOption -> semantic.successContainer
                                    answerChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !answerChecked) {
                                            selectedOptionIndex = index
                                        }
                                        .testTag("quiz_option_$index"),
                                    color = containerColor,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (answerChecked && isCorrectOption) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = semantic.success
                                            )
                                        } else if (answerChecked && isSelected && !isCorrectOption) {
                                            Icon(
                                                imageVector = Icons.Filled.Cancel,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = answerChecked) {
                        val isCorrect = selectedOptionIndex == currentQuestion.correctIndex
                        val correctText = currentQuestion.options.getOrNull(currentQuestion.correctIndex).orEmpty()
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_feedback_banner"),
                            shape = MaterialTheme.shapes.medium,
                            color = if (isCorrect) semantic.successContainer else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isCorrect) strings.correctFeedback else strings.incorrectFeedback,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) semantic.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = if (isCorrect) strings.whyCorrectLabel else strings.whyIncorrectLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCorrect) semantic.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                if (!isCorrect && correctText.isNotEmpty()) {
                                    Text(
                                        text = "Correct answer: $correctText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Text(
                                    text = currentQuestion.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isCorrect) semantic.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    if (!answerChecked) {
                        Button(
                            onClick = {
                                if (selectedOptionIndex >= 0) {
                                    answerChecked = true
                                    if (selectedOptionIndex == currentQuestion.correctIndex) {
                                        score += 1
                                    }
                                }
                            },
                            enabled = selectedOptionIndex >= 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quiz_check_answer_button")
                        ) {
                            Text(text = strings.checkAnswer)
                        }
                    } else {
                        val isLast = currentIndex == questions.lastIndex
                        Button(
                            onClick = {
                                if (!isLast) {
                                    currentIndex += 1
                                    selectedOptionIndex = -1
                                    answerChecked = false
                                } else {
                                    quizFinished = true
                                    onQuizCompleted(lessonId, score, questions.size)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quiz_next_button")
                        ) {
                            Text(text = if (isLast) strings.finishQuiz else strings.nextQuestion)
                        }
                    }
                } else {
                    val percentage = if (questions.isEmpty()) 0 else (score * 100) / questions.size
                    val passed = questions.isNotEmpty() && score * 2 >= questions.size
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_result_card"),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = strings.quizScoreTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "$score / ${questions.size} ($percentage%)",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (passed) {
                                    "Passed! Lesson marked complete and your daily activity updated."
                                } else {
                                    "Review the lesson explanations and retry to earn 50%+ and unlock your certificate."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        currentIndex = 0
                                        selectedOptionIndex = -1
                                        answerChecked = false
                                        score = 0
                                        quizFinished = false
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry")
                                }
                                Button(
                                    onClick = onNavigateBack,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Done")
                                }
                            }

                            if (nextLesson != null) {
                                Button(
                                    onClick = { onOpenLesson(nextLesson.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_next_lesson_button")
                                ) {
                                    Text("${strings.nextLesson}: ${nextLesson.title}")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                            }

                            if (academySummary != null && (academySummary.isEligibleForCertificate || academySummary.certificateRecord != null)) {
                                OutlinedButton(
                                    onClick = { onOpenCertificate(academySummary.course.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_view_certificate_button")
                                ) {
                                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = strings.viewCertificateLabel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
