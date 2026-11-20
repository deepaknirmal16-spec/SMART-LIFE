package com.example.data.catalog

import com.example.i18n.LocalizedLessonContentRegistry
import com.example.i18n.LocalizedStrings
import com.example.model.AcademyCourse
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.DailyChallenge
import com.example.model.Lesson
import com.example.model.PopularCourse
import com.example.model.ProgrammingCourse
import com.example.model.SkillLevel
import com.example.model.Subject

object LearningCatalog {
    val subjects: List<Subject> = SubjectsAndCoursesCatalog.subjects

    val programmingCourses: List<ProgrammingCourse> = ProgrammingCoursesCatalog.courses

    val academyCourses: List<AcademyCourse> = AcademyCatalog.courses

    val allLessons: List<Lesson> =
        (PythonAndWebCoursesLessons.lessons +
            SystemsAndAppCoursesLessons.lessons +
            CoreStemLessons.lessons +
            LifeCareerLessons.lessons +
            AcademyExtensionLessons.lessons)
            .map { CoreAndAcademyQuizzes.enrich(it) }
            .map { ProgrammingFiveQuestionQuizzes.enrich(it) }
            .sortedWith(compareBy({ it.subjectId }, { it.courseId ?: "" }, { it.order }, { it.id }))

    val popularCourses: List<PopularCourse> = SubjectsAndCoursesCatalog.popularCourses

    val dailyChallenge: DailyChallenge
        get() = DailyChallengeCatalog.challengeForDay()

    fun dailyChallengeForDay(epochDay: Long = DailyChallengeCatalog.currentEpochDay()): DailyChallenge =
        DailyChallengeCatalog.challengeForDay(epochDay)

    private val subjectsById: Map<String, Subject> =
        subjects.associateBy { it.id }

    private val programmingCoursesById: Map<String, ProgrammingCourse> =
        programmingCourses.associateBy { it.id }

    private val academyCoursesById: Map<String, AcademyCourse> =
        academyCourses.associateBy { it.id }

    private val lessonsById: Map<String, Lesson> =
        allLessons.associateBy { it.id }

    private val lessonsByCourseId: Map<String, List<Lesson>> =
        allLessons.filter { it.courseId != null }
            .groupBy { it.courseId!! }
            .mapValues { (_, list) -> list.sortedBy { it.order } }

    private val lessonsBySubjectId: Map<String, List<Lesson>> =
        allLessons.groupBy { it.subjectId }

    private val lessonsByAcademyCourseId: Map<String, List<Lesson>> =
        academyCourses.associate { course ->
            course.id to AcademyCatalog.getLessonsForCourse(course.id, allLessons, level = null)
        }

    private val academyCourseByLessonId: Map<String, AcademyCourse?> =
        allLessons.associate { lesson ->
            lesson.id to AcademyCatalog.getCourseForLesson(lesson)
        }

    private val lessonSearchHaystackById: Map<String, String> =
        allLessons.associate { lesson ->
            val haystack = buildString {
                append(lesson.title.lowercase()).append('\u0000')
                append(lesson.summary.lowercase()).append('\u0000')
                lesson.keyTakeaways.forEach { append(it.lowercase()).append('\u0000') }
                lesson.realLifeApplications.forEach { append(it.lowercase()).append('\u0000') }
                lesson.sections.forEach { section ->
                    append(section.heading.lowercase()).append('\u0000')
                    append(section.explanation.lowercase()).append('\u0000')
                    section.codeExample?.let { append(it.lowercase()).append('\u0000') }
                }
                lesson.exercises.forEach { ex ->
                    append(ex.title.lowercase()).append('\u0000')
                    append(ex.prompt.lowercase()).append('\u0000')
                }
                lesson.courseId?.let { id ->
                    programmingCoursesById[id]?.title?.lowercase()?.let { append(it).append('\u0000') }
                }
                academyCourseByLessonId[lesson.id]?.title?.lowercase()?.let { append(it).append('\u0000') }
                append(lesson.subjectId.replace('_', ' ').lowercase())
            }
            lesson.id to haystack
        }

    private val programmingCourseHaystackById: Map<String, String> =
        programmingCourses.associate { course ->
            val haystack = buildString {
                append(course.title.lowercase()).append('\u0000')
                append(course.shortCode.lowercase()).append('\u0000')
                append(course.tagline.lowercase()).append('\u0000')
                append(course.overview.lowercase()).append('\u0000')
                append(course.finalProject.title.lowercase()).append('\u0000')
                lessonsByCourseId[course.id].orEmpty().forEach { lesson ->
                    append(lessonSearchHaystackById[lesson.id].orEmpty()).append('\u0000')
                }
            }
            course.id to haystack
        }

    private val academyCourseHaystackById: Map<String, String> =
        academyCourses.associate { course ->
            val haystack = buildString {
                append(course.title.lowercase()).append('\u0000')
                append(course.shortCode.lowercase()).append('\u0000')
                append(course.tagline.lowercase()).append('\u0000')
                append(course.introduction.lowercase()).append('\u0000')
                lessonsByAcademyCourseId[course.id].orEmpty().forEach { lesson ->
                    append(lessonSearchHaystackById[lesson.id].orEmpty()).append('\u0000')
                }
            }
            course.id to haystack
        }

    private val subjectStaticHaystackById: Map<String, String> =
        subjects.associate { subject ->
            val haystack = buildString {
                append(subject.category.id.replace('_', ' ').lowercase()).append('\u0000')
                append(subject.tagline.lowercase()).append('\u0000')
                append(subject.description.lowercase()).append('\u0000')
                append(subject.featuredCourseTitle.lowercase()).append('\u0000')
                if (subject.id == "programming") {
                    programmingCourses.forEach { pc ->
                        append(pc.title.lowercase()).append('\u0000')
                        append(pc.tagline.lowercase()).append('\u0000')
                    }
                }
                lessonsBySubjectId[subject.id].orEmpty().forEach { lesson ->
                    append(lessonSearchHaystackById[lesson.id].orEmpty()).append('\u0000')
                }
            }
            subject.id to haystack
        }

    private val recommendedByAudience: Map<AudienceGroup, List<Lesson>> =
        AudienceGroup.entries.associateWith { audience ->
            val prioritized = allLessons.filter { it.recommendedAudiences.contains(audience) }
            val prioritizedIds = prioritized.mapTo(HashSet(prioritized.size)) { it.id }
            val fallback = allLessons.filter { !prioritizedIds.contains(it.id) }
            (prioritized + fallback).take(6)
        }

    private val localizedLessonCache = java.util.concurrent.ConcurrentHashMap<String, Lesson>()

    fun getSubjectById(subjectId: String): Subject? =
        subjectsById[subjectId]

    fun getProgrammingCourseById(courseId: String): ProgrammingCourse? =
        programmingCoursesById[courseId]

    fun getAcademyCourseById(courseId: String): AcademyCourse? =
        academyCoursesById[courseId]

    fun getAcademyCourseForLesson(lesson: Lesson): AcademyCourse? =
        academyCourseByLessonId[lesson.id] ?: AcademyCatalog.getCourseForLesson(lesson)

    fun getLessonsForCourse(courseId: String, level: SkillLevel? = null): List<Lesson> {
        val list = lessonsByCourseId[courseId].orEmpty()
        return if (level == null) list else list.filter { it.level == level }
    }

    fun getLessonsForAcademyCourse(courseId: String, level: SkillLevel? = null): List<Lesson> {
        val list = lessonsByAcademyCourseId[courseId]
            ?: AcademyCatalog.getLessonsForCourse(courseId, allLessons, null)
        return if (level == null) list else list.filter { it.level == level }
    }

    fun getLessonsForSubject(subjectId: String, level: SkillLevel? = null): List<Lesson> {
        val list = lessonsBySubjectId[subjectId].orEmpty()
        return if (level == null) list else list.filter { it.level == level }
    }

    fun getLessonById(lessonId: String): Lesson? =
        lessonsById[lessonId]

    fun getLocalizedLesson(lessonId: String, language: AppLanguage): Lesson? {
        val base = lessonsById[lessonId] ?: return null
        if (language == AppLanguage.ENGLISH) return base
        val cacheKey = "${language.code}:$lessonId"
        return localizedLessonCache.getOrPut(cacheKey) {
            LocalizedLessonContentRegistry.localizeLesson(base, language)
        }
    }

    /**
     * Resolves ordered siblings for Next/Previous Lesson navigation in LessonDetailScreen.
     */
    fun getSiblingLessons(lesson: Lesson): List<Lesson> {
        lesson.courseId?.let { progId ->
            val progList = getLessonsForCourse(progId)
            if (progList.isNotEmpty()) return progList
        }
        getAcademyCourseForLesson(lesson)?.let { academy ->
            val academyList = getLessonsForAcademyCourse(academy.id)
            if (academyList.isNotEmpty()) return academyList
        }
        return getLessonsForSubject(lesson.subjectId)
    }

    fun filterProgrammingCourses(query: String): List<ProgrammingCourse> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return programmingCourses
        return programmingCourses.filter { course ->
            programmingCourseHaystackById[course.id]?.contains(normalized) == true
        }
    }

    fun filterAcademyCourses(query: String): List<AcademyCourse> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return academyCourses
        return academyCourses.filter { course ->
            academyCourseHaystackById[course.id]?.contains(normalized) == true
        }
    }

    fun filterSubjects(query: String, strings: LocalizedStrings): List<Subject> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return subjects
        return subjects.filter { subject ->
            val localizedName = strings.subjectTitle(subject.category).lowercase()
            localizedName.contains(normalized) ||
                subjectStaticHaystackById[subject.id]?.contains(normalized) == true
        }
    }

    fun filterLessons(
        query: String,
        audience: AudienceGroup = AudienceGroup.ALL_AGES,
        level: SkillLevel? = null,
        strings: LocalizedStrings
    ): List<Lesson> {
        val normalized = query.trim().lowercase()
        val isBlank = normalized.isBlank()
        return allLessons.filter { lesson ->
            val matchesLevel = level == null || lesson.level == level
            if (!matchesLevel) return@filter false
            val matchesAudience = audience == AudienceGroup.ALL_AGES ||
                lesson.recommendedAudiences.contains(audience) ||
                lesson.recommendedAudiences.contains(AudienceGroup.ALL_AGES)
            if (!matchesAudience) return@filter false
            if (isBlank) return@filter true

            val haystack = lessonSearchHaystackById[lesson.id].orEmpty()
            if (haystack.contains(normalized)) return@filter true
            val subject = subjectsById[lesson.subjectId]
            val localizedSubject = subject?.let { strings.subjectTitle(it.category).lowercase() }.orEmpty()
            localizedSubject.contains(normalized)
        }
    }

    fun recommendedLessonsFor(audience: AudienceGroup): List<Lesson> =
        recommendedByAudience[audience] ?: allLessons.take(6)
}
