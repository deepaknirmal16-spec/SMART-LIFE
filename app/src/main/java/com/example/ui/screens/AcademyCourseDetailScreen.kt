package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.example.model.SkillLevel
import com.example.ui.components.FreeLearningBadge
import com.example.ui.components.LessonDiagramCard
import com.example.ui.components.LessonRowCard
import com.example.ui.components.paletteForSubject
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyCourseDetailScreen(
    courseId: String,
    uiState: SmartLifeUiState,
    onNavigateBack: () -> Unit,
    onOpenLanguageSelector: () -> Unit,
    onToggleEnrollment: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onAskAiTeacherForCourse: (String) -> Unit,
    onOpenProgrammingCourse: (String) -> Unit,
    onOpenCertificate: (String) -> Unit
) {
    val summary = uiState.academyCoursesWithProgress.firstOrNull { it.course.id == courseId }
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current
    var selectedLevel by rememberSaveable { mutableStateOf<SkillLevel?>(null) }

    if (summary == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = strings.noResultsFound)
        }
        return
    }

    val course = summary.course
    val allLessons = LearningCatalog.getLessonsForAcademyCourse(courseId)
    val visibleLessons = allLessons.filter { selectedLevel == null || it.level == selectedLevel }
    val palette = paletteForSubject(course.accentIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = summary.localizedTitle, maxLines = 1) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("academy_back_button")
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
                        modifier = Modifier.testTag("academy_language_button")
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
                    .testTag("academy_course_detail_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Header + Course Introduction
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
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    contentColor = palette.content,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = course.shortCode,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = summary.localizedTitle,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = palette.content
                                    )
                                    Text(
                                        text = "${summary.completedLessons}/${summary.totalLessons} lessons • ${summary.passedQuizzes}/${summary.totalLessons} quizzes passed",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.content.copy(alpha = 0.88f)
                                    )
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("academy_course_intro_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.School,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = strings.courseIntroLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = course.introduction,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { summary.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = palette.content,
                                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                            )
                        }
                    }
                }

                // Primary Actions Row: Enroll + AI Teacher
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onToggleEnrollment(courseId) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("academy_enroll_button")
                        ) {
                            Icon(
                                imageVector = if (summary.isEnrolled) Icons.Filled.CheckCircle else Icons.Filled.BookmarkAdded,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (summary.isEnrolled) strings.enrolledLabel else strings.enrollFree
                            )
                        }
                        OutlinedButton(
                            onClick = { onAskAiTeacherForCourse(courseId) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("academy_ask_ai_button")
                        ) {
                            Icon(imageVector = Icons.Filled.Psychology, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = strings.askAiAboutLesson)
                        }
                    }
                }

                // Linked Programming Track Shortcut (if applicable)
                course.linkedProgrammingCourseId?.let { progId ->
                    item {
                        OutlinedButton(
                            onClick = { onOpenProgrammingCourse(progId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("academy_open_prog_button")
                        ) {
                            Icon(imageVector = Icons.Filled.Code, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Open Coding Track & Final Practice Project")
                        }
                    }
                }

                // Visual Concept Diagram
                item {
                    LessonDiagramCard(
                        diagramType = course.diagramType,
                        headerLabel = strings.visualConceptDiagramLabel,
                        conceptTitle = summary.localizedTitle
                    )
                }

                // Level Filter Chips (All, Beginner, Intermediate, Advanced)
                item {
                    LazyRow(
                        modifier = Modifier.testTag("academy_level_filter_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedLevel == null,
                                onClick = { selectedLevel = null },
                                label = { Text("All (${allLessons.size})") },
                                modifier = Modifier.testTag("academy_level_all")
                            )
                        }
                        items(SkillLevel.entries, key = { it.id }) { level ->
                            val count = allLessons.count { it.level == level }
                            FilterChip(
                                selected = selectedLevel == level,
                                onClick = { selectedLevel = level },
                                label = { Text("${strings.levelTitle(level)} ($count)") },
                                modifier = Modifier.testTag("academy_level_${level.id}")
                            )
                        }
                    }
                }

                // Numbered Lessons List
                itemsIndexed(visibleLessons, key = { _, l -> "acad_${l.id}" }) { index, baseLesson ->
                    val localized = LearningCatalog.getLocalizedLesson(baseLesson.id, uiState.language) ?: baseLesson
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Lesson ${index + 1} • ${strings.levelTitle(localized.level)} • ${localized.quiz.size} Quiz Qs",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LessonRowCard(
                            lesson = localized,
                            progress = uiState.progressByLessonId[localized.id],
                            strings = strings,
                            onOpenLesson = { onOpenLesson(localized.id) },
                            onToggleBookmark = { onToggleBookmark(localized.id) }
                        )
                    }
                }

                // Certificate Milestone Card + CTA
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("academy_certificate_card"),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (summary.isEligibleForCertificate) {
                                semantic.successContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            }
                        )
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
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (summary.isEligibleForCertificate) semantic.success else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = strings.certificateHeadline,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (summary.isEligibleForCertificate) {
                                    "Congratulations! You completed all lessons & quizzes (Avg: ${summary.averageQuizPercent}%). Your downloadable PDF certificate is ready."
                                } else {
                                    "Finish all ${summary.totalLessons} lessons and pass each 5-question practice quiz (50%+) to unlock your free downloadable PDF completion certificate."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = strings.certificateDisclaimerShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { onOpenCertificate(courseId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("academy_certificate_button")
                    ) {
                        Icon(imageVector = Icons.Filled.WorkspacePremium, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = strings.viewCertificateLabel)
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
