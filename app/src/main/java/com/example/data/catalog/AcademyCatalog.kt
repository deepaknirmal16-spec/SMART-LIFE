package com.example.data.catalog

import com.example.model.AcademyCourse
import com.example.model.AppLanguage
import com.example.model.Lesson
import com.example.model.LessonDiagramType
import com.example.model.SkillLevel

object AcademyCatalog {
    val courses: List<AcademyCourse> = listOf(
        AcademyCourse(
            id = "academy_python_programming",
            order = 1,
            title = "Python and Programming",
            shortCode = "PY",
            tagline = "Code from zero—variables, decisions, loops, functions & files",
            introduction = "Welcome to your step-by-step coding foundation. You will start with friendly print() statements and variables, practice loops and reusable functions, and finish with safe file handling—plus unlock 10 deeper programming tracks.",
            subjectIds = listOf("programming"),
            linkedProgrammingCourseId = "course_python",
            accentIndex = 0,
            diagramType = LessonDiagramType.PYTHON_FLOW,
            certificateTitle = "Python & Programming Fundamentals"
        ),
        AcademyCourse(
            id = "academy_artificial_intelligence",
            order = 2,
            title = "Artificial Intelligence",
            shortCode = "AI",
            tagline = "How smart machines learn patterns, prompts & responsible AI",
            introduction = "Demystify Artificial Intelligence in plain, everyday terms. Discover how models learn from examples, master the 4-part prompt formula for better study help, and learn how to verify facts and spot AI bias safely.",
            subjectIds = listOf("ai"),
            linkedProgrammingCourseId = "course_ai_ml",
            accentIndex = 1,
            diagramType = LessonDiagramType.AI_PIPELINE,
            certificateTitle = "Artificial Intelligence Literacy"
        ),
        AcademyCourse(
            id = "academy_computer_skills",
            order = 3,
            title = "Computer Skills",
            shortCode = "PC",
            tagline = "Digital safety, files, spreadsheets & confident everyday tech",
            introduction = "Build calm confidence with phones and computers at any age. Learn how to block OTP scams, organize documents cleanly, create useful spreadsheets, and manage device privacy and backups.",
            subjectIds = listOf("computers"),
            accentIndex = 2,
            diagramType = LessonDiagramType.COMPUTER_SAFETY,
            certificateTitle = "Essential Computer & Digital Skills"
        ),
        AcademyCourse(
            id = "academy_english_speaking",
            order = 4,
            title = "English Speaking",
            shortCode = "ENG",
            tagline = "Natural greetings, daily speaking confidence, emails & presentations",
            introduction = "Speak and write English clearly without fear of mistakes. Begin with polite everyday requests, daily routines, and clear pronunciation, then advance to crisp workplace emails and persuasive speaking.",
            subjectIds = listOf("english"),
            accentIndex = 3,
            diagramType = LessonDiagramType.ENGLISH_SENTENCE,
            certificateTitle = "Practical English Communication"
        ),
        AcademyCourse(
            id = "academy_mathematics",
            order = 5,
            title = "Mathematics",
            shortCode = "MATH",
            tagline = "Percentages, everyday arithmetic, geometry, ratios & probability",
            introduction = "See numbers as practical tools rather than memorized formulas. Master quick mental math tricks, shopping percentages, real-world area and perimeter, recipe ratios, and chart interpretation.",
            subjectIds = listOf("mathematics"),
            accentIndex = 0,
            diagramType = LessonDiagramType.MATH_PERCENT_BAR,
            certificateTitle = "Practical & Conceptual Mathematics"
        ),
        AcademyCourse(
            id = "academy_science",
            order = 6,
            title = "Science",
            shortCode = "SCI",
            tagline = "Electricity, water cycle, living cells, energy & scientific inquiry",
            introduction = "Explore how the natural world works right around your home. Trace electric circuits, clouds and rain, living cells and nutrition, and learn how scientists test ideas fairly with evidence.",
            subjectIds = listOf("science"),
            accentIndex = 1,
            diagramType = LessonDiagramType.SCIENCE_CYCLE,
            certificateTitle = "Everyday & Conceptual Science"
        ),
        AcademyCourse(
            id = "academy_history_geography",
            order = 7,
            title = "History and Geography",
            shortCode = "H&G",
            tagline = "Ancient civilizations, monsoons, maps, trade & modern societies",
            introduction = "Connect people, places, and timelines across our planet. Journey from ancient river cities and seasonal monsoon winds to global trade, time zones, and sustainable modern communities.",
            subjectIds = listOf("history", "geography"),
            accentIndex = 2,
            diagramType = LessonDiagramType.HISTORY_GEO_MAP,
            certificateTitle = "World History & Geography Foundations"
        ),
        AcademyCourse(
            id = "academy_business_entrepreneurship",
            order = 8,
            title = "Business and Entrepreneurship",
            shortCode = "BIZ",
            tagline = "Customer problems, revenue vs profit, pricing & ethical growth",
            introduction = "Learn how honest businesses start small and grow sustainably. Separate revenue from real profit, test customer demand before spending big, keep clean records, and build trust that earns repeat customers.",
            subjectIds = listOf("business"),
            accentIndex = 3,
            diagramType = LessonDiagramType.BUSINESS_PROFIT,
            certificateTitle = "Business & Entrepreneurship Foundations"
        ),
        AcademyCourse(
            id = "academy_career_development",
            order = 9,
            title = "Career Development",
            shortCode = "JOB",
            tagline = "Resumes, STAR interviews, teamwork & long-term career growth",
            introduction = "Prepare for internships, first jobs, or career transitions with confidence. Turn everyday projects into impact-focused resumes, practice STAR interview stories, and build lasting workplace habits.",
            subjectIds = listOf("career_development"),
            accentIndex = 0,
            diagramType = LessonDiagramType.CAREER_STAR,
            certificateTitle = "Career Readiness & Professional Skills"
        ),
        AcademyCourse(
            id = "academy_financial_literacy",
            order = 10,
            title = "Financial Literacy",
            shortCode = "FIN",
            tagline = "50-30-20 budgeting, emergency funds, compounding, taxes & insurance",
            introduction = "Take calm control of personal and household money. Build a 50-30-20 budget, protect your family with an emergency buffer, harness compound growth, and understand insurance and taxes clearly.",
            subjectIds = listOf("finance_education"),
            accentIndex = 1,
            diagramType = LessonDiagramType.FINANCE_BUDGET,
            certificateTitle = "Personal Financial Literacy"
        ),
        AcademyCourse(
            id = "academy_creative_skills",
            order = 11,
            title = "Creative Skills",
            shortCode = "ART",
            tagline = "Basic shape sketching, color harmony, framing & visual design",
            introduction = "Unlock creative expression whether you are 8 or 80. Break tricky drawings into simple shapes, balance colors and typography naturally, compose better phone photos, and design clear posters.",
            subjectIds = listOf("creativity"),
            accentIndex = 2,
            diagramType = LessonDiagramType.CREATIVE_SHAPES,
            certificateTitle = "Creative Design & Visual Skills"
        ),
        AcademyCourse(
            id = "academy_everyday_life_skills",
            order = 12,
            title = "Everyday Life Skills",
            shortCode = "LIFE",
            tagline = "First aid, healthy nutrition, cooking safety, scripts & civic smarts",
            introduction = "Master practical skills every household needs: safe kitchen prep, balanced meals, calm first-aid steps, public forms, time management, and India's phonetic writing traditions.",
            subjectIds = listOf("everyday_life_skills", "health_education", "cooking", "indian_languages"),
            accentIndex = 3,
            diagramType = LessonDiagramType.LIFE_WELLNESS,
            certificateTitle = "Smart Everyday Life Mastery"
        )
    )

    private val coursesById: Map<String, AcademyCourse> = courses.associateBy { it.id }

    private val courseBySubjectId: Map<String, AcademyCourse> = buildMap {
        courses.forEach { course ->
            course.subjectIds.forEach { subjectId ->
                putIfAbsent(subjectId, course)
            }
        }
    }

    private val courseSearchHaystackById: Map<String, String> = courses.associate { course ->
        course.id to buildString {
            append(course.title.lowercase()).append('\u0000')
            append(course.tagline.lowercase()).append('\u0000')
            append(course.introduction.lowercase()).append('\u0000')
            append(course.shortCode.lowercase())
        }
    }

    fun getCourseById(courseId: String): AcademyCourse? =
        coursesById[courseId]

    fun getCourseForSubject(subjectId: String): AcademyCourse? =
        courseBySubjectId[subjectId]

    fun getCourseForLesson(lesson: Lesson): AcademyCourse? {
        lesson.academyCourseId?.let { id -> coursesById[id]?.let { return it } }
        if (lesson.courseId == "course_python") {
            return coursesById["academy_python_programming"]
        }
        return courseBySubjectId[lesson.subjectId]
    }

    fun getLessonsForCourse(courseId: String, allLessons: List<Lesson>, level: SkillLevel? = null): List<Lesson> {
        val course = coursesById[courseId] ?: return emptyList()
        val raw = allLessons.filter { lesson ->
            val belongsByExplicit = lesson.academyCourseId == courseId
            val belongsByPython = courseId == "academy_python_programming" && lesson.courseId == "course_python"
            val belongsBySubject = courseId != "academy_python_programming" &&
                course.subjectIds.contains(lesson.subjectId) &&
                lesson.courseId == null
            belongsByExplicit || belongsByPython || belongsBySubject
        }
        val filtered = if (level == null) raw else raw.filter { it.level == level }
        return filtered.sortedWith(
            compareBy<Lesson>(
                { it.level.ordinal },
                { it.subjectId },
                { it.order },
                { it.id }
            )
        )
    }

    fun filterCourses(query: String): List<AcademyCourse> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return courses
        return courses.filter { course ->
            courseSearchHaystackById[course.id]?.contains(normalized) == true
        }
    }

    fun localizedTitle(course: AcademyCourse, language: AppLanguage): String = when (language) {
        AppLanguage.HINDI -> when (course.id) {
            "academy_python_programming" -> "पायथन और प्रोग्रामिंग"
            "academy_artificial_intelligence" -> "आर्टिफिशियल इंटेलिजेंस (AI)"
            "academy_computer_skills" -> "कंप्यूटर कौशल"
            "academy_english_speaking" -> "अंग्रेज़ी बोलना"
            "academy_mathematics" -> "गणित"
            "academy_science" -> "विज्ञान"
            "academy_history_geography" -> "इतिहास और भूगोल"
            "academy_business_entrepreneurship" -> "व्यवसाय और उद्यमिता"
            "academy_career_development" -> "करियर विकास"
            "academy_financial_literacy" -> "वित्तीय साक्षरता"
            "academy_creative_skills" -> "रचनात्मक कौशल"
            "academy_everyday_life_skills" -> "दैनिक जीवन कौशल"
            else -> course.title
        }
        AppLanguage.ODIA -> when (course.id) {
            "academy_python_programming" -> "ପାଇଥନ୍ ଓ ପ୍ରୋଗ୍ରାମିଂ"
            "academy_artificial_intelligence" -> "କୃତ୍ରିମ ବୁଦ୍ଧିମତ୍ତା (AI)"
            "academy_computer_skills" -> "କମ୍ପ୍ୟୁଟର ଦକ୍ଷତା"
            "academy_english_speaking" -> "ଇଂରାଜୀ କଥାବାର୍ତ୍ତା"
            "academy_mathematics" -> "ଗଣିତ"
            "academy_science" -> "ବିଜ୍ଞାନ"
            "academy_history_geography" -> "ଇତିହାସ ଓ ଭୂଗୋଳ"
            "academy_business_entrepreneurship" -> "ବ୍ୟବସାୟ ଓ ଉଦ୍ୟମିତା"
            "academy_career_development" -> "କ୍ୟାରିଅର୍ ବିକାଶ"
            "academy_financial_literacy" -> "ଆର୍ଥିକ ସାକ୍ଷରତା"
            "academy_creative_skills" -> "ସୃଜନଶୀଳ କୌଶଳ"
            "academy_everyday_life_skills" -> "ଦୈନନ୍ଦିନ ଜୀବନ କୌଶଳ"
            else -> course.title
        }
        AppLanguage.BENGALI -> when (course.id) {
            "academy_python_programming" -> "পাইথন ও প্রোগ্রামিং"
            "academy_artificial_intelligence" -> "আর্টিফিশিয়াল ইন্টেলিজেন্স"
            "academy_computer_skills" -> "কম্পিউটার দক্ষতা"
            "academy_english_speaking" -> "ইংরেজি বলা"
            "academy_mathematics" -> "গণিত"
            "academy_science" -> "বিজ্ঞান"
            "academy_history_geography" -> "ইতিহাস ও ভূগোল"
            "academy_business_entrepreneurship" -> "ব্যবসা ও উদ্যোক্তা"
            "academy_career_development" -> "ক্যারিয়ার উন্নয়ন"
            "academy_financial_literacy" -> "আর্থিক সাক্ষরতা"
            "academy_creative_skills" -> "সৃজনশীল দক্ষতা"
            "academy_everyday_life_skills" -> "দৈনন্দিন জীবন দক্ষতা"
            else -> course.title
        }
        AppLanguage.TAMIL -> when (course.id) {
            "academy_python_programming" -> "பைதான் & நிரலாக்கம்"
            "academy_artificial_intelligence" -> "செயற்கை நுண்ணறிவு (AI)"
            "academy_computer_skills" -> "கணினி திறன்கள்"
            "academy_english_speaking" -> "ஆங்கிலம் பேசுதல்"
            "academy_mathematics" -> "கணிதம்"
            "academy_science" -> "அறிவியல்"
            "academy_history_geography" -> "வரலாறு & புவியியல்"
            "academy_business_entrepreneurship" -> "வணிகம் & தொழில்முனைவு"
            "academy_career_development" -> "தொழில் வளர்ச்சி"
            "academy_financial_literacy" -> "நிதி அறிவு"
            "academy_creative_skills" -> "படைப்பாற்றல் திறன்"
            "academy_everyday_life_skills" -> "அன்றாட வாழ்க்கைத் திறன்கள்"
            else -> course.title
        }
        AppLanguage.TELUGU -> when (course.id) {
            "academy_python_programming" -> "పైథాన్ & ప్రోగ్రామింగ్"
            "academy_artificial_intelligence" -> "కృత్రిమ మేధస్సు (AI)"
            "academy_computer_skills" -> "కంప్యూటర్ నైపుణ్యాలు"
            "academy_english_speaking" -> "ఇంగ్లీష్ మాట్లాడటం"
            "academy_mathematics" -> "గణితం"
            "academy_science" -> "సైన్స్"
            "academy_history_geography" -> "చరిత్ర & భూగోళశాస్త్రం"
            "academy_business_entrepreneurship" -> "వ్యాపారం & వ్యవస్థాపకత"
            "academy_career_development" -> "కెరీర్ అభివృద్ధి"
            "academy_financial_literacy" -> "ఆర్థిక అక్షరాస్యత"
            "academy_creative_skills" -> "సృజనాత్మక నైపుణ్యాలు"
            "academy_everyday_life_skills" -> "దైనందిన జీవన నైపుణ్యాలు"
            else -> course.title
        }
        else -> course.title
    }
}
