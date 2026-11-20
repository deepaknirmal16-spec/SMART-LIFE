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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cloud.CloudSyncStatus
import com.example.data.catalog.DailyChallengeCatalog
import com.example.data.catalog.LearningCatalog
import com.example.ui.components.FreeLearningBadge
import com.example.ui.components.LessonRowCard
import com.example.ui.components.paletteForSubject
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState

@Composable
fun MyLearningScreen(
    uiState: SmartLifeUiState,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenExplore: () -> Unit,
    onOpenAcademyCourse: (String) -> Unit = {},
    onOpenCertificate: (String) -> Unit = {},
    onOpenAuthScreen: () -> Unit = {},
    onDismissError: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current
    val overallProgress = if (uiState.totalLessonsCount == 0) {
        0f
    } else {
        uiState.totalCompletedCount.toFloat() / uiState.totalLessonsCount.toFloat()
    }
    val todayStats = uiState.todayActivity

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("my_learning_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.navMyLearning,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    FreeLearningBadge(label = strings.freeBadge)
                }
            }

            // Personalized Welcome & Account Sync Banner
            item {
                val signedIn = uiState.authUser != null
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_welcome_account_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (signedIn) Icons.Filled.CloudDone else Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Column {
                                Text(
                                    text = "${strings.welcomeBackPrefix} ${uiState.learnerName}!",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        !signedIn -> "Guest Mode • Progress saved on this device"
                                        uiState.cloudSyncStatus == CloudSyncStatus.SYNCED -> "Synced across devices • ${uiState.authUser?.email.orEmpty()}"
                                        uiState.cloudSyncStatus == CloudSyncStatus.SYNCING -> "Syncing progress to Cloud Firestore..."
                                        else -> "Signed in • ${strings.levelTitle(uiState.preferredLevel)}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAuthScreen,
                            modifier = Modifier.testTag("dashboard_account_cta_button")
                        ) {
                            Text(if (signedIn) "Account" else "Sign In", maxLines = 1)
                        }
                    }
                }
            }

            if (uiState.accountErrorMessage != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = uiState.accountErrorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissError) {
                                Text("OK")
                            }
                        }
                    }
                }
            }

            // Progress Dashboard Card (Enrolled, Completed, Quiz Avg, Learning %, Continue Learning CTA)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("academy_progress_dashboard"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.learningPercentageLabel}: ${uiState.overallLearningPercent}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${uiState.totalCompletedCount}/${uiState.totalLessonsCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPill(
                                icon = Icons.Filled.School,
                                label = "${uiState.enrolledAcademyCourses.size} Enrolled",
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                icon = Icons.Filled.Quiz,
                                label = "${strings.quizScoresLabel}: ${uiState.overallQuizAveragePercent}%",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPill(
                                icon = Icons.Filled.EmojiEvents,
                                label = "${uiState.totalXpEarned} XP",
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                icon = Icons.Filled.Bookmark,
                                label = "${uiState.bookmarkedLessons.size} Saved",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = { onOpenLesson(uiState.continueLearningTargetLessonId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_continue_learning_button")
                        ) {
                            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = strings.continueLearning)
                        }
                    }
                }
            }

            // Daily Learning Activity Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_daily_activity_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = strings.dailyActivityLabel,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Surface(
                                color = semantic.highlightContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${uiState.activeStreakDays}d streak",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = semantic.onHighlightContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "Today: ${todayStats?.lessonsCompleted ?: 0} lessons • ${todayStats?.quizzesCompleted ?: 0} quizzes • ${todayStats?.xpEarned ?: 0} XP • ${todayStats?.minutesStudied ?: 0} min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // 7-Day Activity Dots
                        val todayEpoch = remember { DailyChallengeCatalog.currentEpochDay() }
                        val activityByDate = remember(uiState.dailyActivityHistory) {
                            uiState.dailyActivityHistory.associateBy { it.dateKey }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (offset in 6 downTo 0) {
                                val key = DailyChallengeCatalog.currentDateKey(todayEpoch - offset)
                                val entry = activityByDate[key]
                                val hasActivity = entry != null &&
                                    (entry.lessonsCompleted > 0 || entry.quizzesCompleted > 0 || entry.challengesCompleted > 0)
                                Surface(
                                    color = if (hasActivity) semantic.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (offset == 0) "Today" else key.takeLast(2),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (hasActivity) semantic.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (hasActivity) "${entry!!.xpEarned}" else "–",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (hasActivity) semantic.success else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Achievements Section
            item {
                val earnedCount = remember(uiState.achievements) {
                    uiState.achievements.count { it.earned }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${strings.achievementsLabel} ($earnedCount/${uiState.achievements.size})",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.testTag("dashboard_achievements_section")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.achievements, key = { it.id }) { ach ->
                            Card(
                                modifier = Modifier
                                    .width(190.dp)
                                    .testTag("achievement_card_${ach.id}"),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (ach.earned) {
                                        semantic.highlightContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (ach.earned) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = if (ach.earned) semantic.onHighlightContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = ach.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = ach.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (ach.earned) "Unlocked" else ach.progressLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ach.earned) semantic.success else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Enrolled Academy Courses Section
            item {
                Text(
                    text = "${strings.enrolledCoursesLabel} (${uiState.enrolledAcademyCourses.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("dashboard_enrolled_courses_section")
                )
            }
            if (uiState.enrolledAcademyCourses.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Enroll in any of the 12 free Learning Academy courses to track scores and earn PDF certificates.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = onOpenExplore) {
                                Text(text = strings.academyTitle)
                            }
                        }
                    }
                }
            } else {
                items(uiState.enrolledAcademyCourses, key = { "enrolled_${it.course.id}" }) { summary ->
                    val palette = paletteForSubject(summary.course.accentIndex)
                    val pct = (summary.progressFraction * 100).toInt()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAcademyCourse(summary.course.id) }
                            .testTag("dashboard_enrolled_course_${summary.course.id}"),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = palette.container,
                                        contentColor = palette.content,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = summary.course.shortCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = summary.localizedTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${summary.completedLessons}/${summary.totalLessons} lessons ($pct%) • ${strings.quizScoresLabel}: ${summary.averageQuizPercent}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (summary.certificateRecord != null || summary.isEligibleForCertificate) {
                                    OutlinedButton(onClick = { onOpenCertificate(summary.course.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.WorkspacePremium,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Cert", maxLines = 1)
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { summary.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }

            // Completion Certificates Section
            item {
                Text(
                    text = "${strings.certificatesLabel} (${uiState.earnedCertificates.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("dashboard_certificates_section")
                )
            }
            if (uiState.earnedCertificates.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Complete all lessons and 5-question quizzes in any Academy course to unlock a downloadable PDF certificate.",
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
            } else {
                items(uiState.earnedCertificates, key = { "cert_${it.courseId}" }) { cert ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCertificate(cert.courseId) }
                            .testTag("dashboard_cert_${cert.courseId}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = semantic.successContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = null,
                                tint = semantic.success,
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cert.courseTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = semantic.onSuccessContainer
                                )
                                Text(
                                    text = "Quiz Avg: ${cert.averageScorePercent}% • ID: ${cert.certificateCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.onSuccessContainer
                                )
                            }
                            OutlinedButton(onClick = { onOpenCertificate(cert.courseId) }) {
                                Text(text = strings.viewCertificateLabel, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (uiState.continueLearningLessons.isEmpty() &&
                uiState.bookmarkedLessons.isEmpty() &&
                uiState.completedLessons.isEmpty() &&
                uiState.completedProjectIds.isEmpty()
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Your personal study space is ready",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Open any free lesson, bookmark favorites, or take a quiz—everything saves automatically on your device.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onOpenExplore) {
                                Text(text = strings.exploreAllSubjects)
                            }
                        }
                    }
                }
            }

            if (uiState.continueLearningLessons.isNotEmpty()) {
                item {
                    Text(
                        text = strings.continueLearning,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(uiState.continueLearningLessons, key = { "cont_${it.id}" }) { lesson ->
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

            if (uiState.bookmarkedLessons.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Bookmarks",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(uiState.bookmarkedLessons, key = { "bm_${it.id}" }) { lesson ->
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

            if (uiState.completedLessons.isNotEmpty()) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = semantic.success
                        )
                        Text(
                            text = strings.completedLabel,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
                items(uiState.completedLessons, key = { "done_${it.id}" }) { lesson ->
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

@Composable
private fun StatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
