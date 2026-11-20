package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ExploreRoute

@Serializable
object AiTeacherRoute

@Serializable
object MyLearningRoute

@Serializable
object ProfileRoute

@Serializable
data class SubjectDetailRoute(val subjectId: String)

@Serializable
data class CourseDetailRoute(val courseId: String)

@Serializable
data class AcademyCourseDetailRoute(val courseId: String)

@Serializable
data class CertificateRoute(val courseId: String)

@Serializable
data class LessonDetailRoute(val lessonId: String)

@Serializable
data class QuizRoute(val lessonId: String)

@Serializable
object AuthRoute

@Serializable
object PrivacyPolicyRoute

enum class BottomNavTab {
    HOME,
    EXPLORE,
    AI_TEACHER,
    MY_LEARNING,
    PROFILE
}
