package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningProgressDao {

    @Query("SELECT * FROM lesson_progress ORDER BY lastOpenedAt DESC")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM daily_challenge_progress")
    fun observeDailyChallenges(): Flow<List<DailyChallengeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(record: DailyChallengeRecordEntity)

    @Query("SELECT * FROM course_project_progress")
    fun observeCourseProjectProgress(): Flow<List<CourseProjectProgressEntity>>

    @Query("SELECT * FROM course_project_progress WHERE projectId = :projectId LIMIT 1")
    suspend fun getCourseProjectProgress(projectId: String): CourseProjectProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourseProjectProgress(progress: CourseProjectProgressEntity)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM daily_challenge_progress")
    suspend fun clearDailyChallenges()

    @Query("DELETE FROM course_project_progress")
    suspend fun clearCourseProjectProgress()

    @Query("SELECT * FROM ai_chat_history WHERE inActiveChat = 1 ORDER BY createdAt ASC, id ASC")
    fun observeActiveAiChat(): Flow<List<AiChatHistoryEntity>>

    @Query("SELECT * FROM ai_chat_history WHERE role = 'user' ORDER BY createdAt DESC LIMIT 50")
    fun observeAskedQuestionsHistory(): Flow<List<AiChatHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiChatMessage(message: AiChatHistoryEntity): Long

    @Query("UPDATE ai_chat_history SET inActiveChat = 0 WHERE inActiveChat = 1")
    suspend fun archiveActiveAiChat()

    @Query("DELETE FROM ai_chat_history")
    suspend fun clearAllAiChatHistory()

    @Query("SELECT * FROM ai_generated_quizzes ORDER BY createdAt DESC LIMIT 30")
    fun observeAiGeneratedQuizzes(): Flow<List<AiGeneratedQuizEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiGeneratedQuiz(quiz: AiGeneratedQuizEntity)

    @Query("UPDATE ai_generated_quizzes SET bestScore = MAX(bestScore, :score) WHERE id = :quizId")
    suspend fun updateAiQuizBestScore(quizId: String, score: Int)

    @Query("DELETE FROM ai_generated_quizzes")
    suspend fun clearAiGeneratedQuizzes()

    @Query("SELECT * FROM course_enrollments ORDER BY lastAccessedAt DESC")
    fun observeCourseEnrollments(): Flow<List<CourseEnrollmentEntity>>

    @Query("SELECT * FROM course_enrollments WHERE courseId = :courseId LIMIT 1")
    suspend fun getCourseEnrollment(courseId: String): CourseEnrollmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourseEnrollment(enrollment: CourseEnrollmentEntity)

    @Query("DELETE FROM course_enrollments WHERE courseId = :courseId")
    suspend fun deleteCourseEnrollment(courseId: String)

    @Query("DELETE FROM course_enrollments")
    suspend fun clearCourseEnrollments()

    @Query("SELECT * FROM daily_learning_activity ORDER BY dateKey DESC LIMIT 30")
    fun observeDailyActivity(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_learning_activity WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyActivity(dateKey: String): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Query("DELETE FROM daily_learning_activity")
    suspend fun clearDailyActivity()

    @Query("SELECT * FROM course_certificates ORDER BY issuedAt DESC")
    fun observeCertificates(): Flow<List<CertificateRecordEntity>>

    @Query("SELECT * FROM course_certificates WHERE courseId = :courseId LIMIT 1")
    suspend fun getCertificate(courseId: String): CertificateRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertificate(certificate: CertificateRecordEntity)

    @Query("DELETE FROM course_certificates")
    suspend fun clearCertificates()
}
