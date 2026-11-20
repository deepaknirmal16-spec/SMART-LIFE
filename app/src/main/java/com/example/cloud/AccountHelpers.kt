package com.example.cloud

import android.content.Context
import com.example.data.local.DailyActivityEntity
import com.example.data.local.LessonProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object NoOpAuthGateway : AuthGateway {
    override val authStateFlow: Flow<AuthUserSummary?> = flowOf(null)
    override fun currentUser(): AuthUserSummary? = null
    override suspend fun attemptAutoSignIn(context: Context): AuthActionResult = AuthActionResult.Cancelled
    override suspend fun signInWithGoogle(activityContext: Context): AuthActionResult =
        AuthActionResult.Error("Google Sign-In is only active when Firebase Auth is initialized on a device.")
    override suspend fun signOut(context: Context, onBeforeSignOut: suspend () -> Unit) {
        onBeforeSignOut()
    }
    override suspend fun deleteAuthUser(
        context: Context,
        onBeforeDelete: suspend (String) -> Result<Unit>
    ): Result<Unit> = Result.failure(IllegalStateException("No signed-in user."))
}

object AchievementCalculator {
    fun compute(
        completedLessonCount: Int,
        progressList: List<LessonProgressEntity>,
        completedProjectsCount: Int,
        activeStreakDays: Int,
        challengesAnsweredCount: Int,
        certificatesCount: Int,
        dailyActivities: List<DailyActivityEntity>
    ): List<LearningAchievement> {
        val perfectQuizCount = progressList.count {
            it.quizTotalQuestions > 0 && it.bestQuizScore == it.quizTotalQuestions
        }
        val totalMinutes = dailyActivities.sumOf { it.minutesStudied }

        return listOf(
            LearningAchievement(
                id = "ach_first_lesson",
                title = "First Step",
                description = "Complete your very first free lesson.",
                earned = completedLessonCount >= 1,
                progressLabel = "${completedLessonCount.coerceAtMost(1)}/1 lesson"
            ),
            LearningAchievement(
                id = "ach_five_lessons",
                title = "Curious Explorer",
                description = "Complete 5 lessons across any subjects.",
                earned = completedLessonCount >= 5,
                progressLabel = "${completedLessonCount.coerceAtMost(5)}/5 lessons"
            ),
            LearningAchievement(
                id = "ach_quiz_ace",
                title = "Quiz Ace",
                description = "Score 100% on any lesson practice quiz.",
                earned = perfectQuizCount >= 1,
                progressLabel = "${perfectQuizCount.coerceAtMost(1)}/1 perfect quiz"
            ),
            LearningAchievement(
                id = "ach_project_builder",
                title = "Hands-On Builder",
                description = "Complete a Programming Final Practice Project.",
                earned = completedProjectsCount >= 1,
                progressLabel = "${completedProjectsCount.coerceAtMost(1)}/1 project"
            ),
            LearningAchievement(
                id = "ach_streak_3",
                title = "Steady Learner",
                description = "Maintain a 3-day learning activity streak.",
                earned = activeStreakDays >= 3,
                progressLabel = "${activeStreakDays.coerceAtMost(3)}/3 days"
            ),
            LearningAchievement(
                id = "ach_daily_challenge",
                title = "Daily Challenger",
                description = "Answer a Daily Learning Challenge question.",
                earned = challengesAnsweredCount >= 1,
                progressLabel = "${challengesAnsweredCount.coerceAtMost(1)}/1 challenge"
            ),
            LearningAchievement(
                id = "ach_study_30m",
                title = "Focused Mind",
                description = "Log 30+ minutes of active learning time.",
                earned = totalMinutes >= 30,
                progressLabel = "${totalMinutes.coerceAtMost(30)}/30 min"
            ),
            LearningAchievement(
                id = "ach_graduate",
                title = "Academy Graduate",
                description = "Earn a Learning Academy completion certificate.",
                earned = certificatesCount >= 1,
                progressLabel = "${certificatesCount.coerceAtMost(1)}/1 certificate"
            )
        )
    }
}
