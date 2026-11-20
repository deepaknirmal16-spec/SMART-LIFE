package com.example.data.catalog

import com.example.model.AudienceGroup
import com.example.model.Lesson
import com.example.model.LessonSection
import com.example.model.QuizQuestion
import com.example.model.SkillLevel

object LifeCareerLessons {
    val lessons: List<Lesson> = listOf(
        // GEOGRAPHY
        Lesson(
            id = "geo_1",
            subjectId = "geography",
            order = 1,
            title = "Understanding Monsoons, Seasons & Latitude",
            summary = "Learn how Earth's tilt and ocean winds bring seasonal rains and shape crops around the world.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 6,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Geography connects climate directly to the food on your plate and the clothes in your wardrobe."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Why Monsoons Arrive Every Year",
                    explanation = "Land heats up faster than the ocean in summer. Warm air rises over land, drawing moist, rain-filled winds inward from cooler seas—creating seasonal monsoons vital for farming and groundwater.",
                    realWorldExample = "Mountains like the Western Ghats lift incoming moist air upward, cooling it into heavy coastal rainfall."
                )
            ),
            keyTakeaways = listOf(
                "Seasonal winds move between warm land and cooler oceans.",
                "Mountains and latitude shape rainfall and local agriculture."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "geo_1_q1",
                    prompt = "What draws moist ocean winds onto land during a summer monsoon?",
                    options = listOf(
                        "Warm air rising over faster-heating land",
                        "Ocean waves pushing airplanes",
                        "Snow melting in Antarctica"
                    ),
                    correctIndex = 0,
                    explanation = "Heating land creates low pressure as warm air rises, pulling cooler, moisture-rich sea air inward."
                )
            )
        ),

        // BUSINESS
        Lesson(
            id = "bus_1",
            subjectId = "business",
            order = 1,
            title = "Solving Real Problems: How Every Business Starts",
            summary = "Understand customer needs, honest pricing, and profit vs. revenue with a neighborhood example.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ADULTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.TEENAGERS to "Starting a small weekend tutoring circle or handmade craft stall teaches every core business principle!",
                AudienceGroup.ALL_AGES to "Good businesses succeed by making someone's life genuinely easier or better."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Revenue Is Not Profit",
                    explanation = "If you sell homemade snacks for Rs. 2,000 in a day, that total money collected is Revenue. After subtracting Rs. 1,300 spent on ingredients, gas, and packaging, the remaining Rs. 700 is Profit.",
                    realWorldExample = "Tracking all hidden costs—like delivery fuel or electricity—keeps small shops healthy."
                )
            ),
            keyTakeaways = listOf(
                "Revenue = total sales; Profit = Revenue minus all expenses.",
                "Happy repeat customers are the strongest marketing engine."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "bus_1_q1",
                    prompt = "If a tea stall sells Rs. 1,500 worth of tea and spends Rs. 900 on milk, tea leaves, cups, and fuel, what is the profit?",
                    options = listOf("Rs. 2,400", "Rs. 600", "Rs. 1,500"),
                    correctIndex = 1,
                    explanation = "Profit equals total sales (Rs. 1,500) minus total costs (Rs. 900), which is Rs. 600."
                )
            )
        ),

        // CAREER DEVELOPMENT
        Lesson(
            id = "car_1",
            subjectId = "career_development",
            order = 1,
            title = "Building a Clear Resume & Interview Confidence",
            summary = "Show your real skills clearly—even if you are applying for your very first job or internship.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.COLLEGE_STUDENTS to "Class projects, volunteering, and helping family shops count as real responsibility—describe what you achieved!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Show Impact, Not Just Duties",
                    explanation = "Instead of writing 'Helped in library', write 'Organized 400+ books by topic and reduced checkout wait time'. Action verbs + real numbers stand out.",
                    realWorldExample = "In interviews, use STAR: Situation, Task, Action you took, and Result."
                )
            ),
            keyTakeaways = listOf(
                "Keep your resume clean, honest, and easy to scan in 20 seconds.",
                "Prepare 2–3 real stories showing teamwork or problem solving."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "car_1_q1",
                    prompt = "Which bullet point is stronger on a resume?",
                    options = listOf(
                        "Did various computer work",
                        "Created monthly inventory spreadsheets that cut stock errors by half",
                        "Hardworking person"
                    ),
                    correctIndex = 1,
                    explanation = "Specific actions paired with measurable results prove your capability."
                )
            )
        ),

        // FINANCE EDUCATION
        Lesson(
            id = "fin_1",
            subjectId = "finance_education",
            order = 1,
            title = "The 50-30-20 Budget & Emergency Fund",
            summary = "Organize monthly income calmly for household needs, personal goals, and rainy-day protection.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.ADULTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(
                AudienceGroup.COLLEGE_STUDENTS to "Even with a small monthly allowance, saving 10–20% first builds lifelong peace of mind.",
                AudienceGroup.SENIOR_CITIZENS to "Focus on predictable monthly essentials, keeping an easily accessible medical emergency reserve."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Needs, Wants, and Savings",
                    explanation = "A simple starting guideline: ~50% for essential Needs (food, rent, utilities, school), ~30% for flexible Wants (outings, hobbies), and ~20% for Savings & Debt freedom.",
                    realWorldExample = "Pay your savings jar first on payday before casual spending starts."
                ),
                LessonSection(
                    heading = "Why an Emergency Fund Comes First",
                    explanation = "Life brings surprise repairs or clinic bills. Keeping 3 months of essential expenses in a safe, separate savings account prevents high-interest borrowing.",
                    realWorldExample = "Even setting aside Rs. 500 a week grows into Rs. 26,000 in a single year."
                )
            ),
            keyTakeaways = listOf(
                "Separate essential Needs from optional Wants.",
                "Build a safe emergency fund before chasing risky returns."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "fin_1_q1",
                    prompt = "What is the main purpose of an emergency fund?",
                    options = listOf(
                        "Buying the newest luxury phone on sale",
                        "Covering unexpected medical or repair costs without falling into high-interest debt",
                        "Spending extra money every weekend"
                    ),
                    correctIndex = 1,
                    explanation = "An emergency buffer protects your family from stressful borrowing when surprises happen."
                )
            ),
            isPopularCourse = true
        ),
        Lesson(
            id = "fin_2",
            subjectId = "finance_education",
            order = 2,
            title = "Compound Interest: Time Is Your Superpower",
            summary = "See why starting small early beats starting big late—and why loan interest works the same way in reverse.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Compound growth earns returns on past returns—like a rolling snowball growing faster every year."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Simple vs. Compound Growth",
                    explanation = "Simple interest pays only on your original amount. Compound interest adds earned interest back into the balance, so next year's interest calculates on a bigger base.",
                    realWorldExample = "Caution: Credit card unpaid balances also compound fast—always clear full bills on time."
                )
            ),
            keyTakeaways = listOf(
                "Time multiplies patient compounding.",
                "Avoid high-interest debt where compounding works against you."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "fin_2_q1",
                    prompt = "How does compound interest differ from simple interest?",
                    options = listOf(
                        "It earns interest on both the original money and previously earned interest",
                        "It never changes year to year",
                        "It only applies to paper cash"
                    ),
                    correctIndex = 0,
                    explanation = "Compounding reinvests earned interest so growth accelerates over time."
                )
            )
        ),

        // HEALTH EDUCATION
        Lesson(
            id = "hlth_1",
            subjectId = "health_education",
            order = 1,
            title = "Balanced Plate, Hydration & Restful Sleep",
            summary = "Simple, science-backed daily wellness habits for energy at any age.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 6,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.SENIOR_CITIZENS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Think of colorful fruits and veggies as superhero fuel that helps your brain concentrate!",
                AudienceGroup.SENIOR_CITIZENS to "Gentle daily walking, steady hydration, and fiber-rich home meals keep joints and digestion happy."
            ),
            sections = listOf(
                LessonSection(
                    heading = "The Half-Plate Vegetable Rule",
                    explanation = "Fill roughly half your plate with seasonal vegetables or salad, a quarter with whole grains (millets, brown rice, whole wheat), and a quarter with protein (dal, beans, paneer, eggs, fish).",
                    realWorldExample = "Dim bright phone screens 45 minutes before bed so natural sleep hormones work smoothly."
                )
            ),
            keyTakeaways = listOf(
                "Balanced meals combine fiber, protein, and slow-energy grains.",
                "Regular sleep (7–9 hours) repairs memory and immunity."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "hlth_1_q1",
                    prompt = "Which evening habit supports deeper, more restful sleep?",
                    options = listOf(
                        "Drinking strong coffee right before bed",
                        "Lowering bright screen time 45 minutes before sleeping",
                        "Skipping water all day"
                    ),
                    correctIndex = 1,
                    explanation = "Reducing bright blue light before bed signals your brain to release natural melatonin."
                )
            )
        ),

        // COOKING
        Lesson(
            id = "cook_1",
            subjectId = "cooking",
            order = 1,
            title = "Kitchen Safety, Knife Grip & Flavor Balance",
            summary = "Cook wholesome meals safely from day one using smart prep and spice timing.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.COLLEGE_STUDENTS to "Cooking simple dal, khichdi, or stir-fries saves huge money and boosts energy during exams!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Prep Before Heat (Mise en Place)",
                    explanation = "Wash, chop, and measure ingredients before lighting the stove so nothing burns while you search for salt or spices. Tuck fingertips inward like a 'claw' when slicing.",
                    realWorldExample = "Add delicate spices near the end on low flame so their aroma blooms without turning bitter."
                )
            ),
            keyTakeaways = listOf(
                "Prep ingredients first before turning on the stove.",
                "Point pan handles inward away from the stove edge."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "cook_1_q1",
                    prompt = "Why should pot and pan handles point inward toward the stove rather than sticking out?",
                    options = listOf(
                        "To stop anyone from accidentally bumping hot pans off the stove",
                        "To make water boil colder",
                        "To sharpen knives"
                    ),
                    correctIndex = 0,
                    explanation = "Turning handles inward prevents accidental spills and burns while moving around the kitchen."
                )
            )
        ),

        // CREATIVITY
        Lesson(
            id = "crea_1",
            subjectId = "creativity",
            order = 1,
            title = "Seeing Shapes & Colors: Sketching Without Fear",
            summary = "Anyone can draw and design! Learn how breaking objects into circles, boxes, and contrast unlocks art.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 6,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Every cute animal or rocket starts with simple circles, triangles, and rectangles!",
                AudienceGroup.SENIOR_CITIZENS to "Sketching 10 minutes a day is relaxing mindfulness that sharpens observation."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Draw Big Shapes First, Details Last",
                    explanation = "Artists rarely start by drawing an eye or leaf vein. Lightly sketch the big outer shapes—a cylinder for a mug, a sphere for an apple—then add details and shading.",
                    realWorldExample = "In photography or poster design, leave breathing room (negative space) around your main subject so the eye rests comfortably."
                )
            ),
            keyTakeaways = listOf(
                "Start lightly with simple geometric shapes before adding details.",
                "Contrast and breathing room make visuals easy to enjoy."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "crea_1_q1",
                    prompt = "What is the best first step when sketching an unfamiliar object?",
                    options = listOf(
                        "Lightly map out the large basic shapes first",
                        "Press as hard as possible on tiny details immediately",
                        "Never look at the object"
                    ),
                    correctIndex = 0,
                    explanation = "Starting with light basic shapes keeps proportions balanced before committing to dark outlines."
                )
            )
        ),

        // EVERYDAY LIFE SKILLS
        Lesson(
            id = "life_1",
            subjectId = "everyday_life_skills",
            order = 1,
            title = "Essential First Aid, Medicine Labels & Calm Habits",
            summary = "Know how to clean minor scrapes safely, read expiry dates, and handle small household emergencies calmly.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Knowing emergency numbers and basic first-aid steps helps you protect family and neighbors calmly."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Cool Water for Minor Burns, Clean Soap for Scrapes",
                    explanation = "For a minor kitchen burn, hold the area under cool (not ice-cold) running water for 10–20 minutes—never apply toothpaste or butter, which traps heat. For minor cuts, rinse gently with clean water and mild soap before applying a clean bandage.",
                    realWorldExample = "Always check medicine expiry dates and keep an updated card with local emergency numbers + family allergies."
                )
            ),
            keyTakeaways = listOf(
                "Use cool running water—not toothpaste or butter—for minor burns.",
                "Always read dosage and expiry dates before taking medicine."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "life_1_q1",
                    prompt = "What is the safest immediate first aid for a minor kitchen burn on a finger?",
                    options = listOf(
                        "Hold under cool running water for 10–20 minutes",
                        "Apply toothpaste or cooking butter",
                        "Wrap tightly in dirty cloth"
                    ),
                    correctIndex = 0,
                    explanation = "Cool running water draws heat out gently and lowers skin damage; creams or toothpaste trap heat."
                )
            )
        )
    )
}
