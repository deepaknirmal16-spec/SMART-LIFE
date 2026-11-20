package com.example.model

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val isCoreIndian: Boolean
) {
    ENGLISH("en", "English", "English", false),
    HINDI("hi", "हिन्दी", "Hindi", true),
    ODIA("or", "ଓଡ଼ିଆ", "Odia", true),
    BENGALI("bn", "বাংলা", "Bengali", true),
    TAMIL("ta", "தமிழ்", "Tamil", true),
    TELUGU("te", "తెలుగు", "Telugu", true),
    MARATHI("mr", "मराठी", "Marathi", true),
    GUJARATI("gu", "ગુજરાતી", "Gujarati", true),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", true),
    MALAYALAM("ml", "മലയാളം", "Malayalam", true),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi", true),
    ASSAMESE("as", "অসমীয়া", "Assamese", false),
    URDU("ur", "اردو", "Urdu", false),
    SANSKRIT("sa", "संस्कृतम्", "Sanskrit", false),
    SPANISH("es", "Español", "Spanish", false),
    FRENCH("fr", "Français", "French", false),
    ARABIC("ar", "العربية", "Arabic", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class AudienceGroup(
    val id: String,
    val ageHint: String
) {
    ALL_AGES("all_ages", "Everyone"),
    CHILDREN("children", "Ages 6–12"),
    TEENAGERS("teenagers", "Ages 13–17"),
    COLLEGE_STUDENTS("college_students", "Ages 18–24"),
    ADULTS("adults", "Everyday Life"),
    WORKING_PROFESSIONALS("working_professionals", "Career & Skills"),
    SENIOR_CITIZENS("senior_citizens", "Ages 60+");

    companion object {
        fun fromId(id: String?): AudienceGroup =
            entries.firstOrNull { it.id == id } ?: ALL_AGES
    }
}

enum class SkillLevel(val id: String) {
    BEGINNER("beginner"),
    INTERMEDIATE("intermediate"),
    ADVANCED("advanced")
}

enum class ThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class SubjectCategory(val id: String) {
    PROGRAMMING("programming"),
    AI("ai"),
    COMPUTERS("computers"),
    MATHEMATICS("mathematics"),
    SCIENCE("science"),
    ENGLISH("english"),
    INDIAN_LANGUAGES("indian_languages"),
    HISTORY("history"),
    GEOGRAPHY("geography"),
    BUSINESS("business"),
    CAREER_DEVELOPMENT("career_development"),
    FINANCE_EDUCATION("finance_education"),
    HEALTH_EDUCATION("health_education"),
    COOKING("cooking"),
    CREATIVITY("creativity"),
    EVERYDAY_LIFE_SKILLS("everyday_life_skills")
}

data class Subject(
    val id: String,
    val category: SubjectCategory,
    val tagline: String,
    val description: String,
    val featuredCourseTitle: String,
    val accentIndex: Int
)

data class LessonSection(
    val heading: String,
    val explanation: String,
    val realWorldExample: String,
    val codeExample: String? = null,
    val codeOutput: String? = null
)

data class PracticeExercise(
    val id: String,
    val title: String,
    val prompt: String,
    val hint: String,
    val sampleSolution: String,
    val explanation: String
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class LessonDiagramType {
    PYTHON_FLOW,
    WEB_BOX_MODEL,
    DATA_TABLES,
    AI_PIPELINE,
    COMPUTER_SAFETY,
    ENGLISH_SENTENCE,
    MATH_PERCENT_BAR,
    SCIENCE_CYCLE,
    HISTORY_GEO_MAP,
    BUSINESS_PROFIT,
    CAREER_STAR,
    FINANCE_BUDGET,
    CREATIVE_SHAPES,
    LIFE_WELLNESS
}

data class AcademyCourse(
    val id: String,
    val order: Int,
    val title: String,
    val shortCode: String,
    val tagline: String,
    val introduction: String,
    val subjectIds: List<String>,
    val linkedProgrammingCourseId: String? = null,
    val accentIndex: Int,
    val diagramType: LessonDiagramType,
    val certificateTitle: String
)

data class Lesson(
    val id: String,
    val subjectId: String,
    val courseId: String? = null,
    val order: Int,
    val title: String,
    val summary: String,
    val level: SkillLevel,
    val durationMinutes: Int,
    val recommendedAudiences: List<AudienceGroup>,
    val ageGuidance: Map<AudienceGroup, String>,
    val sections: List<LessonSection>,
    val exercises: List<PracticeExercise> = emptyList(),
    val keyTakeaways: List<String>,
    val quiz: List<QuizQuestion>,
    val isPopularCourse: Boolean = false,
    val realLifeApplications: List<String> = emptyList(),
    val diagramType: LessonDiagramType? = null,
    val academyCourseId: String? = null
) {
    fun guidanceFor(audience: AudienceGroup): String {
        return ageGuidance[audience]
            ?: ageGuidance[AudienceGroup.ALL_AGES]
            ?: summary
    }

    fun resolvedRealLifeApplications(): List<String> {
        if (realLifeApplications.isNotEmpty()) return realLifeApplications
        return sections.map { it.realWorldExample }.filter { it.isNotBlank() }
    }

    fun resolvedDiagramType(): LessonDiagramType {
        diagramType?.let { return it }
        return when (subjectId) {
            "programming" -> when (courseId) {
                "course_html_css", "course_web" -> LessonDiagramType.WEB_BOX_MODEL
                "course_sql" -> LessonDiagramType.DATA_TABLES
                "course_ai_ml" -> LessonDiagramType.AI_PIPELINE
                else -> LessonDiagramType.PYTHON_FLOW
            }
            "ai" -> LessonDiagramType.AI_PIPELINE
            "computers" -> LessonDiagramType.COMPUTER_SAFETY
            "english", "indian_languages" -> LessonDiagramType.ENGLISH_SENTENCE
            "mathematics" -> LessonDiagramType.MATH_PERCENT_BAR
            "science" -> LessonDiagramType.SCIENCE_CYCLE
            "history", "geography" -> LessonDiagramType.HISTORY_GEO_MAP
            "business" -> LessonDiagramType.BUSINESS_PROFIT
            "career_development" -> LessonDiagramType.CAREER_STAR
            "finance_education" -> LessonDiagramType.FINANCE_BUDGET
            "creativity" -> LessonDiagramType.CREATIVE_SHAPES
            else -> LessonDiagramType.LIFE_WELLNESS
        }
    }
}

data class FinalPracticeProject(
    val id: String,
    val title: String,
    val goal: String,
    val difficulty: SkillLevel,
    val estimatedMinutes: Int,
    val steps: List<String>,
    val starterCode: String,
    val solutionHint: String
)

data class ProgrammingCourse(
    val id: String,
    val order: Int,
    val title: String,
    val shortCode: String,
    val tagline: String,
    val overview: String,
    val accentIndex: Int,
    val finalProject: FinalPracticeProject
)

data class PopularCourse(
    val id: String,
    val subjectId: String,
    val lessonId: String,
    val title: String,
    val subtitle: String,
    val level: SkillLevel,
    val estimatedMinutes: Int,
    val courseId: String? = null,
    val academyCourseId: String? = null
)

data class DailyChallenge(
    val id: String,
    val title: String,
    val subtitle: String,
    val subjectId: String,
    val xpReward: Int,
    val question: QuizQuestion
)
