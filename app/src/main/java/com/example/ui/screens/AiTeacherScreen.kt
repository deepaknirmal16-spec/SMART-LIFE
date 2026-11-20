package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AiConnectionStatus
import com.example.ai.AiTutorMode
import com.example.ai.PythonTutorRoadmap
import com.example.ai.VoiceTutorStatus
import com.example.data.catalog.LearningCatalog
import com.example.data.local.AiChatHistoryEntity
import com.example.model.AppLanguage
import com.example.model.SkillLevel
import com.example.ui.components.FreeLearningBadge
import com.example.ui.components.SampledResourceImage
import com.example.ui.components.SkillLevelBadge
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState
import kotlinx.coroutines.flow.StateFlow

private val GENERAL_QUICK_PROMPTS = listOf(
    "Explain Python loops with a real-life example",
    "Teach me fractions step by step",
    "Explain how photosynthesis works simply",
    "Teach me English polite conversation",
    "Explain profit, loss, and budgeting"
)

private val PYTHON_QUICK_PROMPTS = listOf(
    "Start Python from zero with print() and variables",
    "Debug & explain Python if-else vs loops",
    "Teach Python functions with a simple exercise",
    "Quiz me on Python lists and dictionaries"
)

@Composable
fun AiTeacherScreen(
    uiState: SmartLifeUiState,
    onOpenLanguageSelector: () -> Unit,
    onSelectMode: (AiTutorMode) -> Unit,
    onPromptChange: (String) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onSelectLevel: (SkillLevel) -> Unit,
    onSubmitPrompt: () -> Unit,
    onAskQuickPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onClearAllHistory: () -> Unit,
    onDismissError: () -> Unit,
    onQuizTopicChange: (String) -> Unit,
    onQuizCountChange: (Int) -> Unit,
    onGenerateQuiz: (String?) -> Unit,
    onRecordQuizScore: (quizId: String, score: Int) -> Unit,
    onOpenSavedQuiz: (com.example.ui.viewmodel.AiGeneratedQuizSummary) -> Unit,
    onDismissQuiz: () -> Unit,
    onReplayHistoryQuestion: (AiChatHistoryEntity) -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenPythonCourse: () -> Unit,
    onBrowseFreeLessons: () -> Unit,
    onMicTapped: (hasAudioPermission: Boolean, onRequestPermission: () -> Unit) -> Unit = { _, _ -> },
    onPermissionResult: (granted: Boolean, shouldShowRationale: Boolean) -> Unit = { _, _ -> },
    onStopListening: () -> Unit = {},
    onSpeakMessage: (messageId: Long?, text: String) -> Unit = { _, _ -> },
    onStopSpeaking: () -> Unit = {},
    onToggleAutoSpeak: () -> Unit = {},
    onDismissVoiceError: () -> Unit = {},
    onStopAllVoice: () -> Unit = {},
    liveDraftPromptFlow: StateFlow<String>? = null,
    liveStreamingTextFlow: StateFlow<String>? = null,
    liveQuizTopicFlow: StateFlow<String>? = null,
    onCancelGeneration: () -> Unit = {},
    onPrepareVoiceCapabilities: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current
    val listState = rememberLazyListState()
    val isConnected = uiState.aiConnectionStatus == AiConnectionStatus.CONNECTED
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        onPrepareVoiceCapabilities()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val activity = context.findActivity()
        val shouldShowRationale = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.RECORD_AUDIO
        )
        onPermissionResult(granted, shouldShowRationale)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                onStopAllVoice()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onStopAllVoice()
        }
    }

    LaunchedEffect(uiState.aiChatMessages.size, uiState.aiIsGenerating) {
        if (uiState.aiTutorMode == AiTutorMode.GENERAL || uiState.aiTutorMode == AiTutorMode.PYTHON_TUTOR) {
            val totalItems = listState.layoutInfo.totalItemsCount
            if (totalItems > 0 && (uiState.aiChatMessages.isNotEmpty() || uiState.aiIsGenerating)) {
                listState.animateScrollToItem(totalItems - 1)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            // Compact Header Controls (Status, Language, Clear Chat, Level, Modes)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SampledResourceImage(
                                resId = R.drawable.img_ai_teacher_emblem,
                                contentDescription = stringResource(id = R.string.cd_ai_teacher_emblem),
                                targetWidthDp = 40.dp,
                                targetHeightDp = 40.dp,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = strings.aiTeacherTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = if (isConnected) {
                                        semantic.successContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("ai_connection_status_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isConnected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                            contentDescription = null,
                                            tint = if (isConnected) semantic.success else MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isConnected) strings.aiConnectedBadge else strings.aiNotConnectedBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenLanguageSelector)
                                    .testTag("ai_language_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Language,
                                        contentDescription = stringResource(id = R.string.cd_language_selector),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = uiState.language.nativeName,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            if (uiState.aiChatMessages.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = onClearChat,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("ai_clear_chat_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = strings.aiClearChatLabel,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.aiClearChatLabel,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }

                    // Mode Switcher: Ask Anything | Python Tutor | Quiz Generator | History
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AiTutorMode.entries, key = { it.id }) { mode ->
                            val icon = when (mode) {
                                AiTutorMode.GENERAL -> Icons.Filled.Psychology
                                AiTutorMode.PYTHON_TUTOR -> Icons.Filled.Code
                                AiTutorMode.QUIZ_GENERATOR -> Icons.Filled.Quiz
                                AiTutorMode.HISTORY -> Icons.Filled.History
                            }
                            FilterChip(
                                selected = uiState.aiTutorMode == mode,
                                onClick = { onSelectMode(mode) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("ai_mode_${mode.id}")
                            )
                        }
                    }
                }
            }
            HorizontalDivider()

            // Main Scrollable Workspace
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("ai_teacher_screen_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Teaching Level Selector & Voice Auto-Read Controls (single compact row)
                if (uiState.aiTutorMode != AiTutorMode.HISTORY) {
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("ai_level_voice_row")
                        ) {
                            items(SkillLevel.entries, key = { it.id }) { level ->
                                FilterChip(
                                    selected = uiState.aiTargetLevel == level,
                                    onClick = { onSelectLevel(level) },
                                    label = { Text(strings.levelTitle(level)) },
                                    modifier = Modifier.testTag("ai_level_${level.id}")
                                )
                            }
                            if (uiState.aiTutorMode == AiTutorMode.GENERAL || uiState.aiTutorMode == AiTutorMode.PYTHON_TUTOR) {
                                item {
                                    FilterChip(
                                        selected = uiState.voiceAutoSpeakEnabled,
                                        onClick = onToggleAutoSpeak,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (uiState.voiceAutoSpeakEnabled) {
                                                    Icons.AutoMirrored.Filled.VolumeUp
                                                } else {
                                                    Icons.AutoMirrored.Filled.VolumeOff
                                                },
                                                contentDescription = stringResource(id = R.string.cd_auto_speak_toggle),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                if (uiState.voiceAutoSpeakEnabled) {
                                                    "Auto-Speak: On"
                                                } else {
                                                    "Auto-Speak: Off"
                                                }
                                            )
                                        },
                                        modifier = Modifier.testTag("ai_voice_autospeak_chip")
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = false,
                                        onClick = onOpenLanguageSelector,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Mic,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text("Voice: ${uiState.language.nativeName} (EN/HI/OR+)")
                                        },
                                        modifier = Modifier.testTag("ai_voice_language_chip")
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isConnected) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_inactive_notice_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = strings.aiIntegrationNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                uiState.aiErrorMessage?.let { errorMsg ->
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_error_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = errorMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = onDismissError) {
                                        Text("Dismiss")
                                    }
                                    TextButton(onClick = onBrowseFreeLessons) {
                                        Text(strings.exploreAllSubjects)
                                    }
                                }
                            }
                        }
                    }
                }

                when (uiState.aiTutorMode) {
                    AiTutorMode.QUIZ_GENERATOR -> {
                        aiQuizGeneratorItems(
                            uiState = uiState,
                            liveQuizTopicFlow = liveQuizTopicFlow,
                            onQuizTopicChange = onQuizTopicChange,
                            onQuizCountChange = onQuizCountChange,
                            onGenerateQuiz = onGenerateQuiz,
                            onRecordQuizScore = onRecordQuizScore,
                            onDismissQuiz = onDismissQuiz
                        )
                    }

                    AiTutorMode.HISTORY -> {
                        item {
                            AiLearningHistorySection(
                                uiState = uiState,
                                onReplayQuestion = onReplayHistoryQuestion,
                                onOpenSavedQuiz = onOpenSavedQuiz,
                                onOpenLesson = onOpenLesson,
                                onToggleBookmark = onToggleBookmark,
                                onClearAllHistory = onClearAllHistory
                            )
                        }
                    }

                    AiTutorMode.GENERAL, AiTutorMode.PYTHON_TUTOR -> {
                        // Mode-specific context header: Subject chips or Python Zero-to-Advanced Roadmap
                        if (uiState.aiTutorMode == AiTutorMode.PYTHON_TUTOR) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("python_tutor_panel"),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Python Tutor (Zero to Advanced)",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            FreeLearningBadge(label = strings.freeBadge)
                                        }
                                        Text(
                                            text = "Pick any milestone below or paste Python code to learn step by step with exercises:",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(PythonTutorRoadmap.steps, key = { it.stepNumber }) { step ->
                                                Card(
                                                    modifier = Modifier
                                                        .width(205.dp)
                                                        .clickable(enabled = !uiState.aiIsGenerating) {
                                                            onSelectLevel(step.level)
                                                            onAskQuickPrompt(step.starterPrompt)
                                                        }
                                                        .testTag("python_tutor_step_${step.stepNumber}"),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        SkillLevelBadge(level = step.level, strings = strings)
                                                        Text(
                                                            text = step.title,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            maxLines = 2
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                OutlinedButton(
                                    onClick = onOpenPythonCourse,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("open_python_course_shortcut")
                                ) {
                                    Text("Open Full Python Course & Final Project")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        } else {
                            // Subject Picker for Ask Anything
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = uiState.aiSelectedSubjectId == null,
                                            onClick = { onSelectSubject(null) },
                                            label = { Text("Any Subject") }
                                        )
                                    }
                                    items(LearningCatalog.subjects, key = { it.id }) { subject ->
                                        FilterChip(
                                            selected = uiState.aiSelectedSubjectId == subject.id,
                                            onClick = { onSelectSubject(subject.id) },
                                            label = { Text(strings.subjectTitle(subject.category)) }
                                        )
                                    }
                                }
                            }
                        }

                        // Helpful voice availability notice when speech recognition is unavailable
                        if (!uiState.voiceSpeechRecognitionAvailable) {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_voice_unavailable_banner")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Speech recognition service is unavailable on this device. You can type your questions normally and still listen to answers if text-to-speech is enabled.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Teaching Style Welcome Card & Quick Prompts when chat is empty
                        if (uiState.aiChatMessages.isEmpty() && !uiState.aiIsGenerating) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary
                                            )
                                            Text(
                                                text = strings.aiIntegrationReadyTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                        Text(
                                            text = "How I teach (${strings.levelTitle(uiState.aiTargetLevel)} • ${uiState.language.nativeName}):\n• Simple everyday language\n• Step-by-step guidance\n• Real-life examples & coding demos\n• Hands-on exercises + check-up questions",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        val prompts = if (uiState.aiTutorMode == AiTutorMode.PYTHON_TUTOR) {
                                            PYTHON_QUICK_PROMPTS
                                        } else {
                                            GENERAL_QUICK_PROMPTS
                                        }
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(prompts, key = { it }) { suggestion ->
                                                FilterChip(
                                                    selected = false,
                                                    onClick = { onPromptChange(suggestion) },
                                                    label = { Text(suggestion) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Chat History Bubbles
                        items(uiState.aiChatMessages, key = { it.id }) { msg ->
                            ChatBubble(
                                message = msg,
                                isSpeakingThisMessage = uiState.voiceStatus == VoiceTutorStatus.SPEAKING &&
                                    uiState.voiceSpeakingMessageId == msg.id,
                                onSpeakMessage = { onSpeakMessage(msg.id, msg.content) },
                                onStopSpeaking = onStopSpeaking,
                                onQuizThisTopic = {
                                    val topicSnippet = msg.content.lines().firstOrNull()?.take(60) ?: "This Topic"
                                    onGenerateQuiz(topicSnippet)
                                }
                            )
                        }

                        // Streaming Bubble while Gemini replies
                        if (uiState.aiIsGenerating) {
                            item(key = "streaming_tutor_bubble") {
                                LiveStreamingTutorBubble(
                                    streamingFallback = uiState.aiStreamingText,
                                    liveStreamingTextFlow = liveStreamingTextFlow,
                                    onCancelGeneration = onCancelGeneration
                                )
                            }
                        }
                    }
                }
            }

            // Voice Status & Error Feedback Banners (pinned above composer in chat modes)
            if (uiState.aiTutorMode == AiTutorMode.GENERAL || uiState.aiTutorMode == AiTutorMode.PYTHON_TUTOR) {
                AnimatedVisibility(visible = uiState.voiceStatus != VoiceTutorStatus.IDLE) {
                    VoiceStatusBanner(
                        status = uiState.voiceStatus,
                        languageName = uiState.language.nativeName,
                        partialTranscript = uiState.voicePartialTranscript,
                        onStop = {
                            if (uiState.voiceStatus == VoiceTutorStatus.LISTENING) {
                                onStopListening()
                            } else {
                                onStopSpeaking()
                            }
                        }
                    )
                }

                uiState.voiceErrorMessage?.let { voiceError ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("ai_voice_error_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = voiceError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = onDismissVoiceError,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ai_voice_error_dismiss_button")
                                ) {
                                    Text("Dismiss")
                                }
                                if (uiState.voicePermissionDeniedPermanently) {
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                val intent = Intent(
                                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                    Uri.fromParts("package", context.packageName, null)
                                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                context.startActivity(intent)
                                            }
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("ai_voice_open_settings_button")
                                    ) {
                                        Text("Open Settings")
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Message Composer (typing + on-demand microphone button)
                LiveAiMessageComposer(
                    draftFallback = uiState.aiDraftPrompt,
                    liveDraftPromptFlow = liveDraftPromptFlow,
                    tutorMode = uiState.aiTutorMode,
                    language = uiState.language,
                    promptHint = strings.aiPromptHint,
                    submitDescription = strings.aiSubmitButton,
                    voiceStatus = uiState.voiceStatus,
                    isGenerating = uiState.aiIsGenerating,
                    onPromptChange = onPromptChange,
                    onSubmitPrompt = onSubmitPrompt,
                    onStopListening = onStopListening,
                    onRequestMic = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        onMicTapped(hasPermission) {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LiveAiMessageComposer(
    draftFallback: String,
    liveDraftPromptFlow: StateFlow<String>?,
    tutorMode: AiTutorMode,
    language: AppLanguage,
    promptHint: String,
    submitDescription: String,
    voiceStatus: VoiceTutorStatus,
    isGenerating: Boolean,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: () -> Unit,
    onStopListening: () -> Unit,
    onRequestMic: () -> Unit
) {
    val draftPrompt = if (liveDraftPromptFlow != null) {
        liveDraftPromptFlow.collectAsStateWithLifecycle().value
    } else {
        draftFallback
    }
    val isListening = voiceStatus == VoiceTutorStatus.LISTENING

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draftPrompt,
                onValueChange = onPromptChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input"),
                minLines = 1,
                maxLines = 4,
                placeholder = {
                    Text(
                        text = if (tutorMode == AiTutorMode.PYTHON_TUTOR) {
                            "Ask or tap mic in ${language.nativeName}..."
                        } else {
                            promptHint
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                shape = RoundedCornerShape(18.dp)
            )
            FilledTonalIconButton(
                onClick = {
                    if (isListening) onStopListening() else onRequestMic()
                },
                enabled = !isGenerating,
                colors = if (isListening) {
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                } else {
                    IconButtonDefaults.filledTonalIconButtonColors()
                },
                modifier = Modifier
                    .size(50.dp)
                    .testTag("ai_voice_mic_button")
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = stringResource(
                        id = if (isListening) R.string.cd_voice_stop else R.string.cd_voice_mic
                    )
                )
            }
            FilledIconButton(
                onClick = onSubmitPrompt,
                enabled = draftPrompt.isNotBlank() && !isGenerating,
                modifier = Modifier
                    .size(50.dp)
                    .testTag("ai_submit_prompt_button")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = submitDescription
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceStatusBanner(
    status: VoiceTutorStatus,
    languageName: String,
    partialTranscript: String,
    onStop: () -> Unit
) {
    val containerColor = when (status) {
        VoiceTutorStatus.LISTENING -> MaterialTheme.colorScheme.primaryContainer
        VoiceTutorStatus.PROCESSING -> MaterialTheme.colorScheme.secondaryContainer
        VoiceTutorStatus.SPEAKING -> MaterialTheme.colorScheme.tertiaryContainer
        VoiceTutorStatus.IDLE -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when (status) {
        VoiceTutorStatus.LISTENING -> MaterialTheme.colorScheme.onPrimaryContainer
        VoiceTutorStatus.PROCESSING -> MaterialTheme.colorScheme.onSecondaryContainer
        VoiceTutorStatus.SPEAKING -> MaterialTheme.colorScheme.onTertiaryContainer
        VoiceTutorStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("ai_voice_status_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (status) {
                VoiceTutorStatus.LISTENING -> Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
                VoiceTutorStatus.PROCESSING -> CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = contentColor
                )
                VoiceTutorStatus.SPEAKING -> Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
                VoiceTutorStatus.IDLE -> Unit
            }

            Column(modifier = Modifier.weight(1f)) {
                val title = when (status) {
                    VoiceTutorStatus.LISTENING -> "Listening in $languageName..."
                    VoiceTutorStatus.PROCESSING -> "Processing your speech..."
                    VoiceTutorStatus.SPEAKING -> "AI Teacher is speaking ($languageName)..."
                    VoiceTutorStatus.IDLE -> ""
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold
                )
                if (status == VoiceTutorStatus.LISTENING) {
                    Text(
                        text = partialTranscript.ifBlank {
                            "Speak clearly now. Audio is never saved or stored."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (status == VoiceTutorStatus.LISTENING || status == VoiceTutorStatus.SPEAKING) {
                FilledTonalButton(
                    onClick = onStop,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai_voice_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = stringResource(id = R.string.cd_voice_stop),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop")
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: AiChatHistoryEntity,
    isSpeakingThisMessage: Boolean,
    onSpeakMessage: () -> Unit,
    onStopSpeaking: () -> Unit,
    onQuizThisTopic: () -> Unit
) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .widthIn(max = 620.dp)
                .testTag(if (isUser) "chat_user_bubble_${message.id}" else "chat_model_bubble_${message.id}")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isUser) "You" else "AI Teacher",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (!isUser && !message.isError) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSpeakingThisMessage) {
                            FilledTonalButton(
                                onClick = onStopSpeaking,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chat_stop_speak_button_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = stringResource(id = R.string.cd_stop_speaking),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Stop", style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSpeakMessage,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chat_speak_button_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = stringResource(id = R.string.cd_speak_answer),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        TextButton(
                            onClick = onQuizThisTopic,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quiz Me on This", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveStreamingTutorBubble(
    streamingFallback: String,
    liveStreamingTextFlow: StateFlow<String>?,
    onCancelGeneration: () -> Unit
) {
    val streamingText = if (liveStreamingTextFlow != null) {
        liveStreamingTextFlow.collectAsStateWithLifecycle().value
    } else {
        streamingFallback
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier
                .widthIn(max = 620.dp)
                .testTag("chat_streaming_bubble")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Text(
                            text = "AI Teacher is teaching...",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(
                        onClick = onCancelGeneration,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("ai_cancel_generation_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "Stop generating",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Stop", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (streamingText.isNotBlank()) {
                    Text(
                        text = streamingText,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
