package com.example.cloud

import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.model.ThemeMode

data class AuthUserSummary(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String? = null
)

enum class CloudSyncStatus {
    GUEST_LOCAL_ONLY,
    SYNCING,
    SYNCED,
    ERROR
}

data class CloudUserProfileData(
    val userId: String,
    val displayName: String,
    val preferredLanguage: AppLanguage,
    val learningLevel: SkillLevel,
    val audienceGroup: AudienceGroup,
    val favouriteSubjects: Set<String>,
    val parentalConsentConfirmed: Boolean,
    val largeTextEnabled: Boolean,
    val themeMode: ThemeMode,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class CloudLessonProgressRecord(
    val lessonId: String,
    val subjectId: String,
    val completed: Boolean,
    val bookmarked: Boolean,
    val bestQuizScore: Int,
    val quizTotalQuestions: Int,
    val lastOpenedAtMs: Long
)

data class CloudCourseEnrollmentRecord(
    val courseId: String,
    val enrolledAtMs: Long,
    val lastAccessedAtMs: Long
)

data class CloudDailyActivityRecord(
    val dateKey: String,
    val lessonsCompleted: Int,
    val quizzesCompleted: Int,
    val challengesCompleted: Int,
    val xpEarned: Int,
    val minutesStudied: Int
)

data class CloudCertificateRecord(
    val courseId: String,
    val certificateCode: String,
    val learnerName: String,
    val courseTitle: String,
    val averageScorePercent: Int,
    val issuedAtMs: Long
)

data class CloudAccountSnapshot(
    val profile: CloudUserProfileData?,
    val lessonProgress: List<CloudLessonProgressRecord>,
    val courseEnrollments: List<CloudCourseEnrollmentRecord>,
    val dailyActivity: List<CloudDailyActivityRecord>,
    val certificates: List<CloudCertificateRecord>
)

data class LearningAchievement(
    val id: String,
    val title: String,
    val description: String,
    val earned: Boolean,
    val progressLabel: String
)

object ProfileValidation {
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 40

    fun validateDisplayName(rawName: String): String? {
        val trimmed = rawName.trim()
        return when {
            trimmed.length < MIN_NAME_LENGTH -> "Display name must be at least $MIN_NAME_LENGTH characters."
            trimmed.length > MAX_NAME_LENGTH -> "Display name must be $MAX_NAME_LENGTH characters or fewer."
            else -> null
        }
    }

    fun validateChildSafetyConsent(
        audience: AudienceGroup,
        parentalConsentConfirmed: Boolean
    ): String? {
        return if (audience == AudienceGroup.CHILDREN && !parentalConsentConfirmed) {
            "Parent or guardian confirmation is required before saving a Children (Ages 6–12) profile."
        } else {
            null
        }
    }
}
