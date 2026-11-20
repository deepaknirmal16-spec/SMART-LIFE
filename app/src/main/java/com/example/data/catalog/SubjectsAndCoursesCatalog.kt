package com.example.data.catalog

import com.example.model.DailyChallenge
import com.example.model.PopularCourse
import com.example.model.QuizQuestion
import com.example.model.SkillLevel
import com.example.model.Subject
import com.example.model.SubjectCategory

object SubjectsAndCoursesCatalog {

    val subjects: List<Subject> = listOf(
        Subject(
            id = "programming",
            category = SubjectCategory.PROGRAMMING,
            tagline = "Logic, Python & building apps",
            description = "Start from zero with clear thinking patterns, variables, loops, and real mini-projects.",
            featuredCourseTitle = "Coding From Zero",
            accentIndex = 0
        ),
        Subject(
            id = "ai",
            category = SubjectCategory.AI,
            tagline = "How smart machines learn",
            description = "Understand Artificial Intelligence, prompts, safety, and everyday AI tools in plain language.",
            featuredCourseTitle = "AI Made Simple",
            accentIndex = 1
        ),
        Subject(
            id = "computers",
            category = SubjectCategory.COMPUTERS,
            tagline = "Files, internet & digital safety",
            description = "Master smartphones, typing, email, cloud storage, and staying safe from online scams.",
            featuredCourseTitle = "Digital Confidence",
            accentIndex = 2
        ),
        Subject(
            id = "mathematics",
            category = SubjectCategory.MATHEMATICS,
            tagline = "Numbers, percentages & geometry",
            description = "Build intuitive number sense for school exams, shopping discounts, loans, and data.",
            featuredCourseTitle = "Everyday & Exam Math",
            accentIndex = 3
        ),
        Subject(
            id = "science",
            category = SubjectCategory.SCIENCE,
            tagline = "Physics, biology & how nature works",
            description = "Explore electricity, human cells, water cycles, and space through vivid everyday examples.",
            featuredCourseTitle = "Curious World Science",
            accentIndex = 0
        ),
        Subject(
            id = "english",
            category = SubjectCategory.ENGLISH,
            tagline = "Speaking, reading & clear writing",
            description = "Practice everyday conversation, polite workplace emails, grammar basics, and reading fluency.",
            featuredCourseTitle = "Confident English",
            accentIndex = 1
        ),
        Subject(
            id = "indian_languages",
            category = SubjectCategory.INDIAN_LANGUAGES,
            tagline = "Scripts, roots & multilingual fluency",
            description = "Celebrate India's linguistic heritage across Hindi, Odia, Bengali, Tamil, Telugu, Marathi & more.",
            featuredCourseTitle = "Bhasha Sangam",
            accentIndex = 2
        ),
        Subject(
            id = "history",
            category = SubjectCategory.HISTORY,
            tagline = "Civilizations, freedom & heritage",
            description = "Trace ancient innovations, turning points in world history, and stories of resilience.",
            featuredCourseTitle = "Journeys Through Time",
            accentIndex = 3
        ),
        Subject(
            id = "geography",
            category = SubjectCategory.GEOGRAPHY,
            tagline = "Maps, climate, rivers & cultures",
            description = "Discover how mountains, monsoons, oceans, and cities shape human life across the globe.",
            featuredCourseTitle = "Our Living Planet",
            accentIndex = 0
        ),
        Subject(
            id = "business",
            category = SubjectCategory.BUSINESS,
            tagline = "Ideas, customers & small ventures",
            description = "Learn how value is created, pricing works, and small shops or startups grow sustainably.",
            featuredCourseTitle = "Entrepreneurship Basics",
            accentIndex = 1
        ),
        Subject(
            id = "career_development",
            category = SubjectCategory.CAREER_DEVELOPMENT,
            tagline = "Resumes, interviews & teamwork",
            description = "Prepare standout resumes, calm interview skills, time management, and workplace habits.",
            featuredCourseTitle = "Career Launchpad",
            accentIndex = 2
        ),
        Subject(
            id = "finance_education",
            category = SubjectCategory.FINANCE_EDUCATION,
            tagline = "Budgeting, saving & smart banking",
            description = "Understand UPI safety, family budgets, emergency funds, and how compound interest works.",
            featuredCourseTitle = "Money Wise For Life",
            accentIndex = 3
        ),
        Subject(
            id = "health_education",
            category = SubjectCategory.HEALTH_EDUCATION,
            tagline = "Nutrition, sleep, hygiene & wellness",
            description = "Learn practical preventive habits, balanced meals, hydration, stretching, and mental calm.",
            featuredCourseTitle = "Healthy Habits Guide",
            accentIndex = 0
        ),
        Subject(
            id = "cooking",
            category = SubjectCategory.COOKING,
            tagline = "Kitchen safety, spices & nourishing meals",
            description = "Cook wholesome beginner meals safely, balance flavors, and minimize kitchen food waste.",
            featuredCourseTitle = "First Kitchen Mastery",
            accentIndex = 1
        ),
        Subject(
            id = "creativity",
            category = SubjectCategory.CREATIVITY,
            tagline = "Drawing, storytelling & design",
            description = "Unlock sketching basics, color harmony, photography framing, and joyful creative expression.",
            featuredCourseTitle = "Everyday Creative Spark",
            accentIndex = 2
        ),
        Subject(
            id = "everyday_life_skills",
            category = SubjectCategory.EVERYDAY_LIFE_SKILLS,
            tagline = "First aid, planning & civic smarts",
            description = "Essential real-world skills: home safety, reading labels, public services, and calm problem solving.",
            featuredCourseTitle = "Smart Daily Living",
            accentIndex = 3
        )
    )

    val popularCourses: List<PopularCourse> = listOf(
        PopularCourse(
            id = "course_python_zero",
            subjectId = "programming",
            lessonId = "py_b1",
            title = "Python From Zero",
            subtitle = "Print, variables, loops & your first CLI tracker",
            level = SkillLevel.BEGINNER,
            estimatedMinutes = 8,
            courseId = "course_python"
        ),
        PopularCourse(
            id = "course_html_web_zero",
            subjectId = "programming",
            lessonId = "html_b1",
            title = "HTML & CSS Basics",
            subtitle = "Build colorful, mobile-friendly web pages",
            level = SkillLevel.BEGINNER,
            estimatedMinutes = 7,
            courseId = "course_html_css"
        ),
        PopularCourse(
            id = "course_ai_simple",
            subjectId = "ai",
            lessonId = "ai_1",
            title = "AI for Everyday Life",
            subtitle = "How AI learns patterns and helps humans",
            level = SkillLevel.BEGINNER,
            estimatedMinutes = 7
        ),
        PopularCourse(
            id = "course_digital_safety",
            subjectId = "computers",
            lessonId = "comp_1",
            title = "Digital & Scam Safety",
            subtitle = "Protect passwords, OTPs, and family devices",
            level = SkillLevel.BEGINNER,
            estimatedMinutes = 6
        ),
        PopularCourse(
            id = "course_money_wise",
            subjectId = "finance_education",
            lessonId = "fin_1",
            title = "50-30-20 Smart Budgeting",
            subtitle = "Plan monthly money calmly at any income",
            level = SkillLevel.BEGINNER,
            estimatedMinutes = 7
        ),
        PopularCourse(
            id = "course_english_speaking",
            subjectId = "english",
            lessonId = "eng_1",
            title = "Everyday English Confidence",
            subtitle = "Natural greetings, requests, and clarity",
            level = SkillLevel.BEGINNER,
            estimatedMinutes = 6
        )
    )

    val dailyChallenges: List<DailyChallenge> = listOf(
        DailyChallenge(
            id = "daily_challenge_safety",
            title = "Spot the Safe Digital Habit",
            subtitle = "2-minute practical challenge • All ages",
            subjectId = "computers",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q1",
                prompt = "You receive an urgent message claiming your bank account will close in 1 hour unless you share a 6-digit OTP. What should you do?",
                options = listOf(
                    "Share the OTP quickly so the account stays open",
                    "Never share the OTP; close the message and verify via your bank's official app or helpline",
                    "Forward the message to friends to check"
                ),
                correctIndex = 1,
                explanation = "Genuine banks and government services NEVER ask for your OTP, PIN, or password over phone calls, SMS links, or chat."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_math",
            title = "Smart Shopper Percentage Check",
            subtitle = "Real-life math in 60 seconds",
            subjectId = "mathematics",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q2",
                prompt = "A school bag costs Rs. 800 and has a 25% festival discount. What is the final price?",
                options = listOf(
                    "Rs. 600",
                    "Rs. 775",
                    "Rs. 650"
                ),
                correctIndex = 0,
                explanation = "25% means one-fourth (1/4). One-fourth of 800 is 200, so 800 - 200 = Rs. 600."
            )
        )
    )
}
