package com.example.data.catalog

import com.example.model.DailyChallenge
import com.example.model.QuizQuestion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object DailyChallengeCatalog {
    val challenges: List<DailyChallenge> = listOf(
        DailyChallenge(
            id = "daily_challenge_safety",
            title = "Spot the Safe Digital Habit",
            subtitle = "2-minute practical challenge • Computers",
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
            subtitle = "Real-life math in 60 seconds • Mathematics",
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
        ),
        DailyChallenge(
            id = "daily_challenge_python",
            title = "Predict the Python Loop Output",
            subtitle = "Coding logic • Python & Programming",
            subjectId = "programming",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q3",
                prompt = "What does total equal after running:\ntotal = 0\nfor n in [5, 10, 15]:\n    total += n",
                options = listOf("15", "30", "51015"),
                correctIndex = 1,
                explanation = "The loop adds 5 + 10 + 15 one by one into total, giving 30."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_english",
            title = "Polite Workplace English",
            subtitle = "Communication clarity • English Speaking",
            subjectId = "english",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q4",
                prompt = "Which sentence is the clearest, most polite way to ask a colleague to review a document?",
                options = listOf(
                    "Check this file fast.",
                    "Could you please review this draft by 4 PM and share any suggestions?",
                    "File review do now."
                ),
                correctIndex = 1,
                explanation = "'Could you please...' paired with a clear timeframe sounds respectful and specific."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_ai",
            title = "Using AI Wisely for Study",
            subtitle = "Critical thinking • Artificial Intelligence",
            subjectId = "ai",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q5",
                prompt = "When an AI tutor gives you medicine dosage or legal advice, what is the smartest action?",
                options = listOf(
                    "Follow it immediately without checking",
                    "Verify it with a licensed doctor, official guideline, or trusted textbook",
                    "Assume fluent sentences are always 100% factual"
                ),
                correctIndex = 1,
                explanation = "AI models predict likely words rather than verifying real-world safety—always double-check critical decisions."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_science",
            title = "Everyday Kitchen Science",
            subtitle = "Curious world • Science",
            subjectId = "science",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q6",
                prompt = "Why do water droplets appear on the outside of an ice-cold steel glass on a warm humid day?",
                options = listOf(
                    "Water leaks through solid steel",
                    "Invisible water vapor in warm air cools and condenses into liquid droplets",
                    "The ice melts upward over the rim"
                ),
                correctIndex = 1,
                explanation = "Cooling humid air causes invisible water vapor to condense into liquid water droplets—just like cloud formation!"
            )
        ),
        DailyChallenge(
            id = "daily_challenge_finance",
            title = "Needs vs. Wants Budget Check",
            subtitle = "Smart money • Financial Literacy",
            subjectId = "finance_education",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q7",
                prompt = "Under the 50-30-20 budgeting guideline, which category does an emergency fund contribution belong to?",
                options = listOf(
                    "20% Savings & Debt Protection",
                    "30% Entertainment & Wants",
                    "Optional impulse spending"
                ),
                correctIndex = 0,
                explanation = "Building a 3-month emergency buffer sits inside the 20% savings bucket to protect your household from surprise bills."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_business",
            title = "Small Shop Profit Calculation",
            subtitle = "Entrepreneur mindset • Business",
            subjectId = "business",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q8",
                prompt = "A homemade juice stall collects Rs. 3,000 in sales, spends Rs. 1,600 on fruit/cups, and Rs. 400 on transport. What is the real profit?",
                options = listOf("Rs. 1,400", "Rs. 1,000", "Rs. 3,000"),
                correctIndex = 1,
                explanation = "Profit = Revenue (3,000) minus ALL expenses (1,600 + 400 = 2,000), leaving Rs. 1,000."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_geography",
            title = "Understanding Seasonal Monsoons",
            subtitle = "Earth & climate • Geography",
            subjectId = "geography",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q9",
                prompt = "Why do coastal hills like the Western Ghats receive heavy rain during summer monsoons?",
                options = listOf(
                    "Warm moist ocean winds rise up the mountain slopes, cool, and condense into rain",
                    "Ocean tides push clouds underground",
                    "Mountain rocks generate salt water"
                ),
                correctIndex = 0,
                explanation = "Rising moist air cools at higher elevation, turning water vapor rapidly into heavy rainfall."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_history",
            title = "Lessons from Ancient Towns",
            subtitle = "Human heritage • History",
            subjectId = "history",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q10",
                prompt = "What engineering feature made Indus Valley cities like Mohenjo-daro famous 4,500 years ago?",
                options = listOf(
                    "Planned street grids and covered brick drainage systems",
                    "Underground electric subways",
                    "Concrete skyscrapers"
                ),
                correctIndex = 0,
                explanation = "Indus Valley town planners built straight streets, wells, granaries, and covered brick drains for public sanitation."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_career",
            title = "STAR Interview Storytelling",
            subtitle = "Workplace readiness • Career Development",
            subjectId = "career_development",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q11",
                prompt = "In the STAR interview answer format (Situation, Task, Action, Result), which part proves the impact you created?",
                options = listOf("Result", "Only repeating the job title", "Leaving out what you personally did"),
                correctIndex = 0,
                explanation = "Sharing the measurable Result (e.g., 'cut checkout wait time by half') makes your contribution memorable."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_creativity",
            title = "Clean Design Principle",
            subtitle = "Visual thinking • Creative Skills",
            subjectId = "creativity",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q12",
                prompt = "Why do designers leave open 'negative space' (breathing room) around a poster title?",
                options = listOf(
                    "It guides the reader's eye clearly to the main message",
                    "It hides important dates",
                    "It uses up ink"
                ),
                correctIndex = 0,
                explanation = "Empty breathing room reduces visual clutter and makes headlines effortless to read."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_health",
            title = "Balanced Daily Wellness",
            subtitle = "Healthy living • Health Education",
            subjectId = "health_education",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q13",
                prompt = "According to balanced meal guidelines, roughly how much of a lunch plate works best filled with vegetables or salad?",
                options = listOf("About half the plate (50%)", "Zero vegetables", "100% sugar"),
                correctIndex = 0,
                explanation = "Filling half your plate with vegetables alongside protein (dal, beans, eggs) and whole grains supports steady energy."
            )
        ),
        DailyChallenge(
            id = "daily_challenge_firstaid",
            title = "Calm First-Aid Action",
            subtitle = "Practical readiness • Everyday Life Skills",
            subjectId = "everyday_life_skills",
            xpReward = 25,
            question = QuizQuestion(
                id = "dc_q14",
                prompt = "If someone gets a minor steam burn in the kitchen, what is the safest first step?",
                options = listOf(
                    "Hold the burn under cool running water for 10–20 minutes",
                    "Apply butter or toothpaste immediately",
                    "Burst blisters with a needle"
                ),
                correctIndex = 0,
                explanation = "Cool running water gently pulls heat from the tissue without trapping bacteria or heat like butter/toothpaste."
            )
        )
    )

    fun currentEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
        val offset = TimeZone.getDefault().getOffset(nowMillis).toLong()
        return (nowMillis + offset) / 86_400_000L
    }

    fun currentDateKey(epochDay: Long = currentEpochDay()): String {
        val utc = TimeZone.getTimeZone("UTC")
        val cal = Calendar.getInstance(utc, Locale.US).apply {
            timeInMillis = epochDay * 86_400_000L
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = utc
        }.format(cal.time)
    }

    fun challengeForDay(epochDay: Long = currentEpochDay()): DailyChallenge {
        val index = (((epochDay % challenges.size) + challenges.size) % challenges.size).toInt()
        return challenges[index]
    }
}
