package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.LearningCatalog
import com.example.model.SkillLevel
import com.example.ui.components.FreeLearningBadge
import com.example.ui.components.LessonRowCard
import com.example.ui.components.iconForSubject
import com.example.ui.components.paletteForSubject
import com.example.ui.viewmodel.SmartLifeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectId: String,
    uiState: SmartLifeUiState,
    onNavigateBack: () -> Unit,
    onOpenLanguageSelector: () -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val subject = remember(subjectId) { LearningCatalog.getSubjectById(subjectId) }
    val strings = uiState.strings
    var selectedLevel by rememberSaveable { mutableStateOf<SkillLevel?>(null) }

    if (subject == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = strings.noResultsFound)
        }
        return
    }

    val subjectTitle = strings.subjectTitle(subject.category)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = subjectTitle) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("subject_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_navigate_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenLanguageSelector,
                        modifier = Modifier.testTag("subject_language_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = stringResource(id = R.string.cd_language_selector)
                        )
                    }
                    FreeLearningBadge(
                        label = strings.freeBadge,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (subjectId == "programming") {
            ProgrammingCenterContent(
                uiState = uiState,
                onOpenCourse = onOpenCourse,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            val allSubjectLessons = remember(subjectId) { LearningCatalog.getLessonsForSubject(subjectId) }
            val visibleLessons = remember(allSubjectLessons, selectedLevel) {
                allSubjectLessons.filter { selectedLevel == null || it.level == selectedLevel }
            }
            val completedCount = remember(allSubjectLessons, uiState.progressByLessonId) {
                allSubjectLessons.count { uiState.progressByLessonId[it.id]?.isCompleted == true }
            }
            val progressFraction = if (allSubjectLessons.isEmpty()) 0f else completedCount.toFloat() / allSubjectLessons.size.toFloat()
            val palette = paletteForSubject(subject.accentIndex)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .testTag("subject_detail_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = palette.container)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = iconForSubject(subject.category),
                                            contentDescription = subjectTitle,
                                            tint = palette.content,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = subject.featuredCourseTitle,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = palette.content
                                        )
                                        Text(
                                            text = "$completedCount / ${allSubjectLessons.size} ${strings.completedLabel}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.content.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Text(
                                    text = subject.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.content
                                )
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = palette.content,
                                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                                )
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedLevel == null,
                                    onClick = { selectedLevel = null },
                                    label = { Text("All (${allSubjectLessons.size})") }
                                )
                            }
                            items(SkillLevel.entries, key = { it.id }) { level ->
                                val count = allSubjectLessons.count { it.level == level }
                                if (count > 0) {
                                    FilterChip(
                                        selected = selectedLevel == level,
                                        onClick = { selectedLevel = level },
                                        label = { Text("${strings.levelTitle(level)} ($count)") }
                                    )
                                }
                            }
                        }
                    }

                    items(visibleLessons, key = { it.id }) { lesson ->
                        val localized = remember(lesson.id, uiState.language) {
                            LearningCatalog.getLocalizedLesson(lesson.id, uiState.language) ?: lesson
                        }
                        LessonRowCard(
                            lesson = localized,
                            progress = uiState.progressByLessonId[lesson.id],
                            strings = strings,
                            onOpenLesson = { onOpenLesson(lesson.id) },
                            onToggleBookmark = { onToggleBookmark(lesson.id) }
                        )
                    }
                }
            }
        }
    }
}
