package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val subjectId: String,
    val isCompleted: Boolean = false,
    val isBookmarked: Boolean = false,
    val bestQuizScore: Int = 0,
    val quizTotalQuestions: Int = 0,
    val lastOpenedAt: Long = 0L,
    val completedAt: Long? = null
)

@Entity(tableName = "daily_challenge_progress")
data class DailyChallengeRecordEntity(
    @PrimaryKey val challengeId: String,
    val isCorrect: Boolean,
    val xpEarned: Int,
    val completedAt: Long
)

@Entity(tableName = "course_project_progress")
data class CourseProjectProgressEntity(
    @PrimaryKey val projectId: String,
    val courseId: String,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Entity(tableName = "ai_chat_history")
data class AiChatHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mode: String,
    val subjectId: String?,
    val levelId: String,
    val languageCode: String,
    val role: String,
    val content: String,
    val isError: Boolean = false,
    val inActiveChat: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_generated_quizzes")
data class AiGeneratedQuizEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val subjectId: String?,
    val levelId: String,
    val languageCode: String,
    val questionsJson: String,
    val bestScore: Int = -1,
    val totalQuestions: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "course_enrollments")
data class CourseEnrollmentEntity(
    @PrimaryKey val courseId: String,
    val enrolledAt: Long = System.currentTimeMillis(),
    val lastAccessedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_learning_activity")
data class DailyActivityEntity(
    @PrimaryKey val dateKey: String,
    val lessonsCompleted: Int = 0,
    val quizzesCompleted: Int = 0,
    val challengesCompleted: Int = 0,
    val xpEarned: Int = 0,
    val minutesStudied: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "course_certificates")
data class CertificateRecordEntity(
    @PrimaryKey val courseId: String,
    val certificateCode: String,
    val learnerName: String,
    val courseTitle: String,
    val averageScorePercent: Int,
    val issuedAt: Long = System.currentTimeMillis()
)
