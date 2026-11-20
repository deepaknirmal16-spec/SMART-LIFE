package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.LearningCatalog
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.ui.components.FreeLearningBadge
import com.example.ui.components.LessonRowCard
import com.example.ui.components.LiveLearningSearchBar
import com.example.ui.components.SubjectGridCard
import com.example.ui.components.paletteForSubject
import com.example.ui.viewmodel.SmartLifeUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ExploreScreen(
    uiState: SmartLifeUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectAudience: (AudienceGroup) -> Unit,
    onSelectLevel: (SkillLevel?) -> Unit,
    onOpenSubject: (String) -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenAcademyCourse: (String) -> Unit = {},
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    liveSearchQueryFlow: StateFlow<String>? = null,
    modifier: Modifier = Modifier
) {
    val strings = uiState.strings
    val matchingCourses = uiState.filteredProgrammingCourses
    val matchingAcademyCourses = remember(uiState.academyCoursesWithProgress, uiState.filteredAcademyCourseIds) {
        uiState.academyCoursesWithProgress.filter { uiState.filteredAcademyCourseIds.contains(it.course.id) }
    }
    val subjectPairs = remember(uiState.filteredSubjects) { uiState.filteredSubjects.chunked(2) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("explore_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.exploreAllSubjects,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    FreeLearningBadge(label = strings.freeBadge)
                }
            }

            item {
                LiveLearningSearchBar(
                    queryFallback = uiState.searchQuery,
                    liveQueryFlow = liveSearchQueryFlow,
                    placeholder = strings.searchPlaceholder,
                    onQueryChange = onSearchQueryChange,
                    testTag = "explore_search_input"
                )
            }

            // Audience Filter
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.audienceLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AudienceGroup.entries, key = { it.id }) { audience ->
                            FilterChip(
                                selected = uiState.audience == audience,
                                onClick = { onSelectAudience(audience) },
                                label = { Text(strings.audienceTitle(audience)) }
                            )
                        }
                    }
                }
            }

            // Skill Level Filter
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedLevelFilter == null,
                            onClick = { onSelectLevel(null) },
                            label = { Text("All Levels") }
                        )
                    }
                    items(SkillLevel.entries, key = { it.id }) { level ->
                        FilterChip(
                            selected = uiState.selectedLevelFilter == level,
                            onClick = { onSelectLevel(level) },
                            label = { Text(strings.levelTitle(level)) },
                            modifier = Modifier.testTag("level_filter_${level.id}")
                        )
                    }
                }
            }

            // Learning Academy Library Shelf (12 Courses)
            if (matchingAcademyCourses.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.academyTitle} (${matchingAcademyCourses.size})",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.testTag("explore_academy_header")
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(matchingAcademyCourses, key = { "exp_acad_${it.course.id}" }) { summary ->
                            val palette = paletteForSubject(summary.course.accentIndex)
                            Card(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { onOpenAcademyCourse(summary.course.id) }
                                    .testTag("explore_academy_${summary.course.id}"),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = palette.container,
                                            contentColor = palette.content,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = summary.course.shortCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        FreeLearningBadge(label = strings.freeBadge)
                                    }
                                    Text(
                                        text = summary.localizedTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = summary.course.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${summary.completedLessons}/${summary.totalLessons} lessons • 3 levels",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Clickable Programming Courses Shelf
            if (matchingCourses.isNotEmpty()) {
                item {
                    Text(
                        text = "Programming Courses (${matchingCourses.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(matchingCourses, key = { it.id }) { course ->
                            val palette = paletteForSubject(course.accentIndex)
                            Card(
                                modifier = Modifier
                                    .width(205.dp)
                                    .clickable { onOpenCourse(course.id) }
                                    .testTag("explore_course_${course.id}"),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = palette.container,
                                            contentColor = palette.content,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = course.shortCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        FreeLearningBadge(label = strings.freeBadge)
                                    }
                                    Text(
                                        text = course.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = course.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Matching Subjects Grid
            if (uiState.filteredSubjects.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.exploreAllSubjects} (${uiState.filteredSubjects.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(subjectPairs, key = { pair -> "exp_row_${pair.first().subject.id}" }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SubjectGridCard(
                            summary = pair[0],
                            strings = strings,
                            onClick = { onOpenSubject(pair[0].subject.id) },
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            SubjectGridCard(
                                summary = pair[1],
                                strings = strings,
                                onClick = { onOpenSubject(pair[1].subject.id) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Filtered Lessons List
            item {
                Text(
                    text = "${strings.recommendedLessons} (${uiState.filteredLessons.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (uiState.filteredLessons.isEmpty() &&
                uiState.filteredSubjects.isEmpty() &&
                matchingCourses.isEmpty() &&
                matchingAcademyCourses.isEmpty()
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = strings.noResultsFound,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            } else {
                items(uiState.filteredLessons, key = { "exp_${it.id}" }) { lesson ->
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
