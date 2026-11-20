package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.AcademyCatalog
import com.example.data.catalog.LearningCatalog
import com.example.model.AudienceGroup
import com.example.ui.components.FreeLearningBadge
import com.example.ui.components.LessonRowCard
import com.example.ui.components.LiveLearningSearchBar
import com.example.ui.components.SampledResourceImage
import com.example.ui.components.SkillLevelBadge
import com.example.ui.components.SmartLifeTopHeader
import com.example.ui.components.SubjectGridCard
import com.example.ui.components.iconForSubject
import com.example.ui.components.paletteForSubject
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HomeScreen(
    uiState: SmartLifeUiState,
    onOpenLanguageSelector: () -> Unit,
    onToggleTheme: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectAudience: (AudienceGroup) -> Unit,
    onOpenAiTeacher: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenSubject: (String) -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenAcademyCourse: (String) -> Unit = {},
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSubmitDailyChallenge: (Int) -> Unit,
    onOpenAccount: () -> Unit = {},
    liveSearchQueryFlow: StateFlow<String>? = null,
    modifier: Modifier = Modifier
) {
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current
    var selectedChallengeOption by rememberSaveable(uiState.dailyChallenge.id) { mutableIntStateOf(-1) }
    val subjectPairs = remember(uiState.subjectsWithProgress) {
        uiState.subjectsWithProgress.chunked(2)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Logo + Language + Theme Top Header
            item {
                SmartLifeTopHeader(
                    strings = strings,
                    selectedLanguage = uiState.language,
                    themeMode = uiState.themeMode,
                    onOpenLanguageSelector = onOpenLanguageSelector,
                    onToggleTheme = onToggleTheme
                )
            }

            // 2. Hero Welcome Card + Free Forever Guarantee
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp)
                        ) {
                            SampledResourceImage(
                                resId = R.drawable.img_smart_life_hero,
                                contentDescription = stringResource(id = R.string.cd_hero_banner),
                                targetWidthDp = 400.dp,
                                targetHeightDp = 156.dp,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.scrim.copy(alpha = 0.08f),
                                                MaterialTheme.colorScheme.scrim.copy(alpha = 0.52f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FreeLearningBadge(label = strings.freeForeverTag)
                            }
                            Text(
                                text = "${strings.welcomeBackPrefix} ${uiState.learnerName}!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (uiState.authUser != null) {
                                        "${strings.signedInBadge} • ${strings.levelTitle(uiState.preferredLevel)}"
                                    } else {
                                        "${strings.guestModeBadge} • Sign in to sync progress"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = onOpenAccount,
                                    modifier = Modifier.testTag("home_open_account_button")
                                ) {
                                    Text(
                                        text = if (uiState.authUser != null) "Account" else "Sign In",
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                text = strings.welcomeMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(AudienceGroup.entries, key = { it.id }) { audience ->
                                    FilterChip(
                                        selected = uiState.audience == audience,
                                        onClick = { onSelectAudience(audience) },
                                        label = {
                                            Text(
                                                text = strings.audienceTitle(audience),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        modifier = Modifier.testTag("home_audience_chip_${audience.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Search Bar: What do you want to learn today?
            item {
                LiveLearningSearchBar(
                    queryFallback = uiState.searchQuery,
                    liveQueryFlow = liveSearchQueryFlow,
                    placeholder = strings.searchPlaceholder,
                    onQueryChange = onSearchQueryChange,
                    testTag = "home_search_input"
                )
            }

            // Live inline search results on Home when searching
            if (uiState.searchQuery.isNotBlank()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${strings.exploreAllSubjects} (${uiState.filteredSubjects.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (uiState.filteredSubjects.isEmpty() && uiState.filteredLessons.isEmpty()) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = strings.noResultsFound,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            uiState.filteredSubjects.take(4).forEach { summary ->
                                key("search_subj_${summary.subject.id}") {
                                    val palette = paletteForSubject(summary.subject.accentIndex)
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenSubject(summary.subject.id) }
                                            .testTag("search_result_subject_${summary.subject.id}"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(palette.container),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconForSubject(summary.subject.category),
                                                    contentDescription = null,
                                                    tint = palette.content
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = strings.subjectTitle(summary.subject.category),
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = summary.subject.tagline,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            FreeLearningBadge(label = strings.freeBadge)
                                        }
                                    }
                                }
                            }
                            uiState.filteredProgrammingCourses.take(3).forEach { course ->
                                key("search_course_${course.id}") {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenCourse(course.id) }
                                            .testTag("search_result_course_${course.id}"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = course.shortCode,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = course.title,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = course.tagline,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            FreeLearningBadge(label = strings.freeBadge)
                                        }
                                    }
                                }
                            }
                            val matchingAcademy = remember(uiState.academyCoursesWithProgress, uiState.filteredAcademyCourseIds) {
                                uiState.academyCoursesWithProgress
                                    .filter { uiState.filteredAcademyCourseIds.contains(it.course.id) }
                                    .map { it.course }
                            }
                            matchingAcademy.take(3).forEach { academyCourse ->
                                key("search_acad_${academyCourse.id}") {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenAcademyCourse(academyCourse.id) }
                                            .testTag("search_result_academy_${academyCourse.id}"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = academyCourse.shortCode,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = AcademyCatalog.localizedTitle(academyCourse, uiState.language),
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = "${strings.academyTitle} • ${academyCourse.tagline}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            FreeLearningBadge(label = strings.freeBadge)
                                        }
                                    }
                                }
                            }
                            uiState.filteredLessons.take(3).forEach { lesson ->
                                key("search_lesson_${lesson.id}") {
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

            // 4. AI Teacher CTA Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_ai_teacher_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SampledResourceImage(
                            resId = R.drawable.img_ai_teacher_emblem,
                            contentDescription = stringResource(id = R.string.cd_ai_teacher_emblem),
                            targetWidthDp = 64.dp,
                            targetHeightDp = 64.dp,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.aiTeacherTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Text(
                                text = strings.aiTeacherSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Button(
                                onClick = onOpenAiTeacher,
                                modifier = Modifier.testTag("home_ai_teacher_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = strings.askAiTeacherCta)
                            }
                        }
                    }
                }
            }

            // 5. Continue Learning Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.continueLearning,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    if (uiState.continueLearningLessons.isEmpty()) {
                        val starterLesson = remember { LearningCatalog.allLessons.first() }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = starterLesson.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${starterLesson.durationMinutes} min • ${strings.freeBadge}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Button(
                                    onClick = { onOpenLesson(starterLesson.id) },
                                    modifier = Modifier.testTag("continue_starter_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = strings.startLesson)
                                }
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(uiState.continueLearningLessons, key = { it.id }) { lesson ->
                                Card(
                                    modifier = Modifier
                                        .width(260.dp)
                                        .clickable { onOpenLesson(lesson.id) },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SkillLevelBadge(level = lesson.level, strings = strings)
                                        Text(
                                            text = lesson.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${lesson.durationMinutes} min • ${strings.freeBadge}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Daily Learning Challenge
            item {
                val challenge = uiState.dailyChallenge
                val challengeRecord = uiState.dailyChallengeRecord
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_challenge_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            SampledResourceImage(
                                resId = R.drawable.img_daily_challenge,
                                contentDescription = stringResource(id = R.string.cd_daily_challenge),
                                targetWidthDp = 400.dp,
                                targetHeightDp = 110.dp,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                color = semantic.highlightContainer,
                                contentColor = semantic.onHighlightContainer,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${strings.dailyChallenge} • +${challenge.xpReward} XP",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = challenge.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = challenge.question.prompt,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            challenge.question.options.forEachIndexed { index, option ->
                                val isSelected = selectedChallengeOption == index
                                val answered = challengeRecord != null
                                val isCorrectOption = index == challenge.question.correctIndex
                                val bgColor = when {
                                    answered && isCorrectOption -> semantic.successContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !answered) {
                                            selectedChallengeOption = index
                                            onSubmitDailyChallenge(index)
                                        }
                                        .testTag("daily_challenge_option_$index"),
                                    color = bgColor,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (answered && isCorrectOption) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = semantic.success
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(visible = challengeRecord != null) {
                                challengeRecord?.let { record ->
                                    Surface(
                                        color = if (record.isCorrect) semantic.successContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (record.isCorrect) strings.correctFeedback else strings.incorrectFeedback,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = challenge.question.explanation,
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

            // 7. Popular Courses
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.popularCourses,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.popularCourses, key = { it.id }) { course ->
                            val subject = remember(course.subjectId) {
                                LearningCatalog.getSubjectById(course.subjectId)
                            }
                            val palette = paletteForSubject(subject?.accentIndex ?: 0)
                            Card(
                                modifier = Modifier
                                    .width(240.dp)
                                    .clickable {
                                        if (course.courseId != null) {
                                            onOpenCourse(course.courseId)
                                        } else {
                                            onOpenLesson(course.lessonId)
                                        }
                                    }
                                    .testTag("popular_course_${course.id}"),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                                        if (subject != null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(palette.container),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconForSubject(subject.category),
                                                    contentDescription = null,
                                                    tint = palette.content,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        FreeLearningBadge(label = strings.freeBadge)
                                    }
                                    Text(
                                        text = course.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = course.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        SkillLevelBadge(level = course.level, strings = strings)
                                        Text(
                                            text = "${course.estimatedMinutes} min",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Programming Center (10 Tracks)",
                            style = MaterialTheme.typography.titleLarge
                        )
                        TextButton(
                            onClick = { onOpenSubject("programming") },
                            modifier = Modifier.testTag("home_open_programming_center")
                        ) {
                            Text("All 10")
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.programmingCoursesWithProgress, key = { it.course.id }) { summary ->
                            val palette = paletteForSubject(summary.course.accentIndex)
                            Card(
                                modifier = Modifier
                                    .width(190.dp)
                                    .clickable { onOpenCourse(summary.course.id) }
                                    .testTag("home_prog_course_${summary.course.id}"),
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
                                        text = summary.course.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${summary.completedSteps}/${summary.totalSteps} steps",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.academyTitle} (${uiState.academyCoursesWithProgress.size})",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = strings.academySubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onOpenExplore,
                            modifier = Modifier.testTag("home_open_academy_all")
                        ) {
                            Text(text = strings.navExplore)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    LazyRow(
                        modifier = Modifier.testTag("home_academy_shelf"),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.academyCoursesWithProgress, key = { it.course.id }) { summary ->
                            val palette = paletteForSubject(summary.course.accentIndex)
                            Card(
                                modifier = Modifier
                                    .width(210.dp)
                                    .clickable { onOpenAcademyCourse(summary.course.id) }
                                    .testTag("home_academy_course_${summary.course.id}"),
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

            // 8. Explore All Subjects (All 16 subjects in 2-column rows)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.exploreAllSubjects,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    TextButton(
                        onClick = onOpenExplore,
                        modifier = Modifier.testTag("view_all_subjects_button")
                    ) {
                        Text(text = strings.navExplore)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            items(subjectPairs, key = { pair -> "home_subj_row_${pair.first().subject.id}" }) { pair ->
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

            // 9. Recommended Lessons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.recommendedLessons,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = strings.audienceTitle(uiState.audience),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(onClick = onOpenExplore) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = strings.navExplore)
                    }
                }
            }

            items(uiState.recommendedLessons, key = { "rec_${it.id}" }) { lesson ->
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
