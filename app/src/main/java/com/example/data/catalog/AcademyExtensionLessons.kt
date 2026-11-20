package com.example.data.catalog

import com.example.model.AudienceGroup
import com.example.model.Lesson
import com.example.model.LessonDiagramType
import com.example.model.LessonSection
import com.example.model.PracticeExercise
import com.example.model.QuizQuestion
import com.example.model.SkillLevel

object AcademyExtensionLessons {
    val lessons: List<Lesson> = listOf(
        // ==================== ENGLISH SPEAKING (b2, b3, a1) ====================
        Lesson(
            id = "eng_b2",
            subjectId = "english",
            academyCourseId = "academy_english_speaking",
            order = 2,
            title = "Introducing Yourself & Talking About Daily Routines",
            summary = "Share your name, home town, hobbies, and daily schedule clearly using simple present tense.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Practice saying 3 short sentences aloud: My name is..., I live in..., I like...",
                AudienceGroup.ALL_AGES to "Short present-tense sentences help you introduce yourself smoothly anywhere."
            ),
            sections = listOf(
                LessonSection(
                    heading = "3-Step Self-Introduction",
                    explanation = "Start with a warm greeting ('Hello!'), give your name and role ('I am Meera, a student from Cuttack'), and share one interest ('I enjoy reading and coding').",
                    realWorldExample = "'Good morning! I am Ravi from Pune. I work in retail and I am learning Python in the evenings.'"
                ),
                LessonSection(
                    heading = "Simple Present for Habits",
                    explanation = "Use simple present verbs to describe daily routines: 'I wake up at 6 AM', 'She walks to school', 'We practice English together.'",
                    realWorldExample = "Notice we add '-s' for he/she/it: 'He studies math every evening.'"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "eng_b2_ex1",
                    title = "Try It: Build Your 3-Line Introduction",
                    prompt = "Fill in the pattern: 'Hello, my name is ___. I am from ___. Every day I ___.'",
                    hint = "Keep each sentence under 10 words and say it slowly aloud.",
                    sampleSolution = "Hello, my name is Ananya. I am from Bhubaneswar. Every day I study science and practice speaking English.",
                    explanation = "Clear pacing and short sentences sound far more confident than rushed long sentences."
                )
            ),
            realLifeApplications = listOf(
                "Introducing yourself on the first day of class, training, or community workshops.",
                "Greeting neighbors, doctors, or visitors comfortably in English."
            ),
            keyTakeaways = listOf(
                "Greeting + Name/Place + One Interest makes a warm introduction.",
                "Add -s/-es to regular verbs after he, she, or it in daily routines."
            ),
            diagramType = LessonDiagramType.ENGLISH_SENTENCE,
            quiz = listOf(
                QuizQuestion("eng_b2_q1", "Which sentence uses simple present tense correctly for a friend named Priya?", listOf("Priya study every morning.", "Priya studies every morning.", "Priya studying every morning."), 1, "With singular third-person subjects like Priya/she/he, regular verbs take -s/-es ('studies')."),
                QuizQuestion("eng_b2_q2", "What is the best order for a friendly 3-step self-introduction?", listOf("Greeting -> Name & background -> One interest or goal", "Only your phone number", "List every school subject since age 4"), 0, "A crisp 3-step intro is warm, memorable, and easy for listeners to follow."),
                QuizQuestion("eng_b2_q3", "How should you introduce your daily habit clearly?", listOf("Yesterday I waking up.", "I wake up at 6:30 AM and go for a walk.", "Wake up 6:30 morning me."), 1, "Subject + base verb ('I wake up...') expresses daily routine clearly."),
                QuizQuestion("eng_b2_q4", "Which phrase fits naturally at the start of an afternoon meeting?", listOf("Good afternoon, everyone!", "Good night, see you never!", "Give me name."), 0, "'Good afternoon, everyone!' is polite and natural between noon and evening."),
                QuizQuestion("eng_b2_q5", "Why are shorter sentences helpful when speaking a new language?", listOf("Listeners understand every word clearly and you feel calmer", "Grammar rules disappear", "Short sentences never use verbs"), 0, "Short, well-paced sentences boost clarity for both speaker and listener.")
            )
        ),
        Lesson(
            id = "eng_b3",
            subjectId = "english",
            academyCourseId = "academy_english_speaking",
            order = 3,
            title = "Asking Everyday Questions (Who, What, Where, When, How)",
            summary = "Ask clear questions at shops, train stations, banks, and classrooms using W-H question words.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.SENIOR_CITIZENS to "Starting with 'Excuse me, where is...' or 'How much does this cost?' works smoothly in shops and clinics."
            ),
            sections = listOf(
                LessonSection(
                    heading = "The 5 Helpful Question Starters",
                    explanation = "Put the question word first: Where (place), When (time), How much/many (price or count), What (thing), Who (person).",
                    realWorldExample = "'Where is the ticket counter?' • 'When does the bus leave?' • 'How much is one kilogram of apples?'"
                ),
                LessonSection(
                    heading = "Checking Understanding Politely",
                    explanation = "Never feel shy if someone speaks fast. Say: 'Could you please speak a little slower?' or 'Did you say platform 4?'",
                    realWorldExample = "Repeating key numbers back prevents travel or shopping mix-ups."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "eng_b3_ex1",
                    title = "Try It: Market & Travel Questions",
                    prompt = "Turn 'bus time?' and 'bag price?' into complete polite English questions.",
                    hint = "Start with 'Excuse me, when does...' and 'Excuse me, how much...'",
                    sampleSolution = "Excuse me, when does the bus arrive?\nExcuse me, how much does this bag cost?",
                    explanation = "Adding 'Excuse me' plus 'when/how much' makes everyday questions polite and unmistakable."
                )
            ),
            realLifeApplications = listOf(
                "Checking prices and expiry dates in shops or pharmacies.",
                "Asking for train platforms, bus timings, or clinic appointment rooms."
            ),
            keyTakeaways = listOf(
                "Where = place, When = time, How much = price/amount.",
                "Repeating a time or number back confirms you heard accurately."
            ),
            diagramType = LessonDiagramType.ENGLISH_SENTENCE,
            quiz = listOf(
                QuizQuestion("eng_b3_q1", "Which question asks about the price of a notebook?", listOf("Where does the notebook cost?", "How much does this notebook cost?", "Who is this notebook?"), 1, "'How much' asks about price or uncountable quantity."),
                QuizQuestion("eng_b3_q2", "What should you say if someone explains directions too quickly?", listOf("Walk away silently", "Could you please repeat that a bit slower?", "Stop talking"), 1, "Politely asking someone to slow down is clear, respectful communication."),
                QuizQuestion("eng_b3_q3", "Which starter word asks for a location or place?", listOf("When", "Where", "Why"), 1, "'Where' asks about a place (e.g., 'Where is the library?')."),
                QuizQuestion("eng_b3_q4", "Choose the clearest way to confirm a train arrival time:", listOf("You say time?", "Excuse me, when does the morning train arrive?", "Train arrived when tomorrow?"), 1, "'When does [subject] [verb]?' is grammatically complete and polite."),
                QuizQuestion("eng_b3_q5", "Why is it smart to repeat back numbers like 'Room 204, 10:30 AM?'", listOf("To confirm both people agree on the exact detail", "To confuse the receptionist", "To skip the appointment"), 0, "Confirming numbers prevents costly missed appointments or wrong turns.")
            )
        ),
        Lesson(
            id = "eng_a1",
            subjectId = "english",
            academyCourseId = "academy_english_speaking",
            order = 4,
            title = "Confident Presentations, Storytelling & Clear Opinions",
            summary = "Organize talks with a strong opening, 3 supporting points, transition words, and a memorable close.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.COLLEGE_STUDENTS to "Pause for 1 full second after key points—silence gives your audience time to absorb your idea!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Rule of Three + Transitions",
                    explanation = "Great speakers guide listeners using signposts: 'First...', 'For example...', 'Most importantly...', 'To summarize...'. Grouping ideas into three points keeps talks memorable.",
                    realWorldExample = "'Solar street lights help our village in three ways: first safety at night, second lower electricity bills, and third reliable power during storms.'"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "eng_a1_ex1",
                    title = "Try It: 30-Second Mini Pitch",
                    prompt = "Write a 3-sentence talk about why reading 15 minutes daily helps students, using 'First' and 'Finally'.",
                    hint = "Start with one clear claim sentence, then add two transition points.",
                    sampleSolution = "Reading 15 minutes daily transforms student focus. First, it builds vocabulary naturally without boring memorization. Finally, it calms the mind before sleep.",
                    explanation = "Signpost words act like road signs so listeners never lose your main idea."
                )
            ),
            realLifeApplications = listOf(
                "Presenting school/college projects or explaining ideas in team meetings.",
                "Sharing calm, persuasive feedback with community groups or customers."
            ),
            keyTakeaways = listOf(
                "Structure talks into Opening -> 3 Clear Points -> Summary.",
                "Use signpost transitions ('First', 'For example', 'In summary') and steady pauses."
            ),
            diagramType = LessonDiagramType.ENGLISH_SENTENCE,
            quiz = listOf(
                QuizQuestion("eng_a1_q1", "What do signpost words like 'First', 'For example', and 'In summary' do in a talk?", listOf("Help listeners follow the structure of your points effortlessly", "Make sentences harder to understand", "Replace all nouns"), 0, "Transition signposts organize ideas clearly for the audience."),
                QuizQuestion("eng_a1_q2", "Why is a brief 1-second pause helpful after an important sentence?", listOf("It lets the audience process your message and makes you sound poised", "It shows you forgot your name", "It ends the presentation immediately"), 0, "Intentional pauses improve clarity and project calm confidence."),
                QuizQuestion("eng_a1_q3", "How many main supporting points are ideal for a concise 3-minute talk?", listOf("15 unrelated points", "3 focused points", "0 points"), 1, "Three clear points are easy to remember and explain thoroughly."),
                QuizQuestion("eng_a1_q4", "Which closing line wraps up a presentation effectively?", listOf("Yeah that's it bye.", "To summarize, small daily reading habits build lifelong clarity—thank you for listening.", "Why are you still here?"), 1, "Restating your core takeaway and thanking listeners gives a strong finish."),
                QuizQuestion("eng_a1_q5", "When disagreeing politely in a meeting, which opener works best?", listOf("You are completely wrong.", "I see your point about cost; however, could we also look at long-term safety?", "No."), 1, "Acknowledging the other view before adding yours keeps teamwork constructive.")
            )
        ),

        // ==================== MATHEMATICS (b2, b3, a1) ====================
        Lesson(
            id = "math_b2",
            subjectId = "mathematics",
            academyCourseId = "academy_mathematics",
            order = 2,
            title = "Mental Math Shortcuts: Rounding, Making 10s & Shopping Totals",
            summary = "Add, subtract, and check grocery bills quickly in your head by breaking numbers into friendly tens and hundreds.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.ADULTS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Turn 48 + 25 into (48 + 2) + 23 = 50 + 23 = 73! Friendly tens make mental math fun."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Break Apart & Make Friendly Tens",
                    explanation = "Instead of counting fingers one by one, split numbers into tens and ones—or borrow 1 or 2 to round up, then adjust! Example: 198 + 47 = 200 + 47 - 2 = 245.",
                    realWorldExample = "Checking a Rs. 500 note at a vegetable stall: items Rs. 99 + Rs. 45 -> treat Rs. 99 as Rs. 100 - 1 = Rs. 144 total, change = Rs. 356."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "math_b2_ex1",
                    title = "Try It: Solve 297 + 135 Mentally",
                    prompt = "Use the 'Round to 300' shortcut to solve 297 + 135 without paper.",
                    hint = "Add 3 to 297 to make 300, then subtract 3 from 135.",
                    sampleSolution = "297 + 135 = (297 + 3) + (135 - 3) = 300 + 132 = 432",
                    explanation = "Compensating +3 on one side and -3 on the other keeps the sum exact while making addition effortless."
                )
            ),
            realLifeApplications = listOf(
                "Double-checking change at grocery shops, buses, and markets in seconds.",
                "Estimating monthly utility or school supply bills before checkout."
            ),
            keyTakeaways = listOf(
                "Add to one number and subtract the exact same amount from the other to keep sums equal.",
                "Split tens and ones (e.g., 46 + 32 = 40+30 + 6+2 = 78)."
            ),
            diagramType = LessonDiagramType.MATH_PERCENT_BAR,
            quiz = listOf(
                QuizQuestion("math_b2_q1", "Using the friendly hundred shortcut, what is 199 + 64?", listOf("263", "265", "253"), 0, "199 is 1 less than 200. 200 + 64 = 264, minus 1 = 263."),
                QuizQuestion("math_b2_q2", "You buy fruit for Rs. 75 and milk for Rs. 45. If you pay with Rs. 200, how much change should you receive?", listOf("Rs. 80", "Rs. 120", "Rs. 70"), 0, "75 + 45 = 120. 200 - 120 = Rs. 80 change."),
                QuizQuestion("math_b2_q3", "What is 48 + 37 by splitting tens and ones?", listOf("75", "85", "95"), 1, "40 + 30 = 70, and 8 + 7 = 15. 70 + 15 = 85."),
                QuizQuestion("math_b2_q4", "If one notebook costs Rs. 25, what is the cost of 4 notebooks?", listOf("Rs. 75", "Rs. 100", "Rs. 125"), 1, "25 × 2 = 50, doubled again = Rs. 100."),
                QuizQuestion("math_b2_q5", "Estimate 398 + 203 to the nearest hundred:", listOf("About 400", "About 600", "About 800"), 1, "398 is ~400 and 203 is ~200, so 400 + 200 = 600.")
            )
        ),
        Lesson(
            id = "math_b3",
            subjectId = "mathematics",
            academyCourseId = "academy_mathematics",
            order = 3,
            title = "Everyday Geometry: Perimeter, Area & Right Angles",
            summary = "Measure fencing around a garden (perimeter) vs tiles covering a floor (area) cleanly.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Perimeter walks around the OUTSIDE edge; Area fills the INSIDE space with unit squares!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Perimeter vs. Area Made Crystal Clear",
                    explanation = "For a rectangle of length L and width W: Perimeter = 2 × (L + W) (the boundary distance). Area = L × W (how much flat surface fits inside). A right angle measures 90 degrees like the corner of a book.",
                    realWorldExample = "A room 5 m long and 4 m wide needs 2×(5+4) = 18 m of wall border tape (perimeter) and 5×4 = 20 sq m of floor mat (area)."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "math_b3_ex1",
                    title = "Try It: Garden Fence & Soil Mat",
                    prompt = "A rectangular kitchen garden is 6 meters long and 3 meters wide. Find both its perimeter and its area.",
                    hint = "Perimeter = 6 + 3 + 6 + 3; Area = 6 × 3.",
                    sampleSolution = "Perimeter = 2 × (6 + 3) = 18 meters\nArea = 6 × 3 = 18 square meters",
                    explanation = "Always write meters (m) for length/perimeter and square meters (m²) for area."
                )
            ),
            realLifeApplications = listOf(
                "Estimating paint, floor tiles, or carpet size before buying home supplies.",
                "Measuring fencing rope or garden borders accurately without waste."
            ),
            keyTakeaways = listOf(
                "Perimeter = total outside edge distance.",
                "Area of rectangle = Length × Width (in square units)."
            ),
            diagramType = LessonDiagramType.MATH_PERCENT_BAR,
            quiz = listOf(
                QuizQuestion("math_b3_q1", "A rectangular table top is 4 feet long and 2 feet wide. What is its AREA?", listOf("6 sq ft", "8 sq ft", "12 sq ft"), 1, "Area = length × width = 4 × 2 = 8 square feet."),
                QuizQuestion("math_b3_q2", "What is the PERIMETER of a square playground whose each side is 10 meters?", listOf("40 meters", "100 meters", "20 meters"), 0, "A square has 4 equal sides: 4 × 10 = 40 meters around the outside."),
                QuizQuestion("math_b3_q3", "How many degrees are in a standard right angle (the corner of a rectangle)?", listOf("45°", "90°", "180°"), 1, "A right angle is always 90 degrees."),
                QuizQuestion("math_b3_q4", "When buying carpet to cover an entire bedroom floor, should you calculate area or perimeter?", listOf("Area", "Perimeter", "Only wall height"), 0, "Carpet covers the flat interior surface, which is measured by Area."),
                QuizQuestion("math_b3_q5", "If you double both length and width of a 2×3 rectangle (making it 4×6), what happens to the area?", listOf("It stays 6", "It grows 4 times larger (from 6 to 24)", "It becomes 10"), 1, "2×3 = 6, while 4×6 = 24—doubling both dimensions quadruples area!")
            )
        ),
        Lesson(
            id = "math_a1",
            subjectId = "mathematics",
            academyCourseId = "academy_mathematics",
            order = 4,
            title = "Probability, Averages & Reading Data Charts Wisely",
            summary = "Compare mean vs median, compute simple probability fractions, and avoid misleading graphs.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.COLLEGE_STUDENTS to "Check if a bar chart starts its Y-axis at 0—truncated axes can make tiny differences look huge!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Probability & Mean vs. Median",
                    explanation = "Probability = (favorable outcomes) ÷ (total possible outcomes), between 0 (impossible) and 1 (certain). Mean adds all values and divides by count; Median picks the middle value when sorted—protecting against extreme outliers.",
                    realWorldExample = "In scores [60, 70, 75, 80, 95], the middle value (Median) is 75, and the Mean average is 380 ÷ 5 = 76."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "math_a1_ex1",
                    title = "Try It: Bag of Marbles Probability",
                    prompt = "A bag has 3 green marbles and 7 blue marbles. What is the probability of picking a green marble at random?",
                    hint = "Total marbles = 3 + 7 = 10.",
                    sampleSolution = "3 / 10 (or 0.3, or 30%)",
                    explanation = "3 favorable green marbles divided by 10 total equally likely marbles equals 30%."
                )
            ),
            realLifeApplications = listOf(
                "Interpreting weather rain forecasts (e.g., 70% chance of showers).",
                "Checking news charts, salary averages, and exam performance honestly."
            ),
            keyTakeaways = listOf(
                "Probability always lies from 0 (0%) to 1 (100%).",
                "Median resists extreme outliers better than Mean."
            ),
            diagramType = LessonDiagramType.MATH_PERCENT_BAR,
            quiz = listOf(
                QuizQuestion("math_a1_q1", "A fair 6-sided dice is rolled once. What is the probability of rolling an even number (2, 4, or 6)?", listOf("1/6", "3/6 (which equals 1/2 or 50%)", "5/6"), 1, "There are 3 even sides out of 6 total equally likely sides, so 3/6 = 1/2."),
                QuizQuestion("math_a1_q2", "What is the MEDIAN of sorted test marks: 50, 65, 70, 88, 95?", listOf("65", "70", "95"), 1, "In an ordered list of 5 numbers, the 3rd (middle) value is 70."),
                QuizQuestion("math_a1_q3", "What is the MEAN average of 10, 20, 30?", listOf("20", "30", "60"), 0, "(10 + 20 + 30) ÷ 3 = 60 ÷ 3 = 20."),
                QuizQuestion("math_a1_q4", "Why can a bar chart whose vertical axis starts at 95 instead of 0 mislead readers?", listOf("It makes a small difference like 97 vs 99 look twice as big visually", "It hides horizontal labels", "It uses bright colors"), 0, "Truncated Y-axes exaggerate small differences visually unless clearly noted."),
                QuizQuestion("math_a1_q5", "If an event has probability 0.25, what is the probability it does NOT happen?", listOf("0.25", "0.75", "1.25"), 1, "Total probability is 1.0, so the complement is 1.0 - 0.25 = 0.75.")
            )
        ),

        // ==================== ARTIFICIAL INTELLIGENCE (Advanced) ====================
        Lesson(
            id = "ai_a1",
            subjectId = "ai",
            academyCourseId = "academy_artificial_intelligence",
            order = 3,
            title = "Responsible AI: Bias, Privacy & Critical Fact-Checking",
            summary = "Spot hidden dataset bias, protect sensitive personal information, and pair human judgment with AI.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.WORKING_PROFESSIONALS to "Never paste private customer records, passwords, or medical IDs into public AI prompts."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Why AI Outputs Reflect Training Data",
                    explanation = "If a dataset over-represents one region or accent, predictions may work poorly for underrepresented communities. Diverse data, clear verification, and privacy hygiene keep AI fair and safe.",
                    realWorldExample = "Testing speech recognition across Odia, Tamil, Hindi, and regional accents ensures fair voice access for everyone."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "ai_a1_ex1",
                    title = "Try It: Privacy Check Before Prompting",
                    prompt = "Rewrite this unsafe prompt safely: 'Draft an email to Anita at 98xxxx1234 regarding her account PIN 4521 overdue Rs. 5000.'",
                    hint = "Replace real phone numbers and PINs with generic placeholders.",
                    sampleSolution = "Draft a polite payment reminder email to [Customer Name] regarding invoice [#123] due this Friday.",
                    explanation = "Replacing real personal identifiers keeps confidential user data private."
                )
            ),
            realLifeApplications = listOf(
                "Protecting personal and workplace privacy when summarizing documents.",
                "Evaluating AI study summaries fairly against trusted textbooks."
            ),
            keyTakeaways = listOf(
                "Never enter OTPs, PINs, or private IDs into AI chats.",
                "Biased training data produces biased outputs unless audited."
            ),
            diagramType = LessonDiagramType.AI_PIPELINE,
            quiz = listOf(
                QuizQuestion("ai_a1_q1", "Which item should NEVER be typed into an AI prompt?", listOf("A math word problem", "A bank PIN, password, or Aadhaar/government ID number", "A Python loop question"), 1, "Keep sensitive personal, financial, and authentication secrets strictly out of prompts."),
                QuizQuestion("ai_a1_q2", "What is a major cause of unfair bias in an AI model?", listOf("Unbalanced or incomplete training data", "Clean typography", "Fast internet"), 0, "Models inherit gaps and prejudices present in the examples they learn from."),
                QuizQuestion("ai_a1_q3", "When an AI cites a historical date or book quote, what should you do?", listOf("Verify the date/quote from a primary or trusted source", "Assume citations cannot be invented", "Delete the textbook"), 0, "Generative models can invent plausible-sounding citations; checking ensures accuracy."),
                QuizQuestion("ai_a1_q4", "What does 'human-in-the-loop' mean?", listOf("A person reviews and takes final responsibility for AI-assisted decisions", "Replacing all teachers", "Running code in an infinite loop"), 0, "Human oversight catches errors, adds empathy, and preserves accountability."),
                QuizQuestion("ai_a1_q5", "How can teachers and students test whether an AI study explanation truly works?", listOf("Check accuracy, match age level, and try solving an independent practice problem", "Copy without reading", "Check only word count"), 0, "Solving independent problems confirms genuine comprehension.")
            )
        ),

        // ==================== COMPUTER SKILLS (Intermediate & Advanced) ====================
        Lesson(
            id = "comp_i1",
            subjectId = "computers",
            academyCourseId = "academy_computer_skills",
            order = 3,
            title = "Spreadsheets, Documents & Keyboard Shortcuts",
            summary = "Create clean household or study spreadsheets with SUM/AVERAGE formulas and save minutes with universal shortcuts.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Formulas like =SUM(B2:B6) recalculate automatically whenever you edit any number above!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Rows, Columns & Auto-Sum Formulas",
                    explanation = "Every cell has an address (Column letter + Row number, like B2). Start a formula with '=' such as =SUM(B2:B5) or =AVERAGE(C2:C5) so computers do the adding for you.",
                    realWorldExample = "Tracking monthly household groceries or student exam scores in a free spreadsheet.",
                    codeExample = "=SUM(B2:B5)\n=AVERAGE(B2:B5)",
                    codeOutput = "Automatically adds cells B2 through B5 and computes their average."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "comp_i1_ex1",
                    title = "Try It: Total Expense Formula",
                    prompt = "Your expenses are stored in cells C2, C3, C4, and C5. Write the spreadsheet formula to add all four.",
                    hint = "Start with '=' followed by SUM(start:end).",
                    sampleSolution = "=SUM(C2:C5)",
                    explanation = "The colon ':' selects every continuous cell from C2 down to C5."
                )
            ),
            realLifeApplications = listOf(
                "Managing family budgets, club attendance, or small shop inventory.",
                "Using Ctrl+C (Copy), Ctrl+V (Paste), Ctrl+Z (Undo), and Ctrl+F (Find) across apps."
            ),
            keyTakeaways = listOf(
                "Spreadsheet formulas always start with '='.",
                "Ctrl+Z (Undo) safely reverses accidental typing or deletions."
            ),
            diagramType = LessonDiagramType.DATA_TABLES,
            quiz = listOf(
                QuizQuestion("comp_i1_q1", "What character must start every spreadsheet formula like SUM or AVERAGE?", listOf("=", "#", "?"), 0, "Starting with '=' tells the spreadsheet to compute a formula rather than treat text literally."),
                QuizQuestion("comp_i1_q2", "Which keyboard shortcut quickly reverses your last accidental edit (Undo)?", listOf("Ctrl + Z", "Ctrl + Q", "Alt + F4"), 0, "Ctrl+Z (Cmd+Z on Mac) undoes the last action across nearly all editors."),
                QuizQuestion("comp_i1_q3", "What does the cell address 'B4' refer to?", listOf("Column B, Row 4", "Row B, Column 4", "Sheet 4"), 0, "Letters name vertical columns and numbers name horizontal rows."),
                QuizQuestion("comp_i1_q4", "Which shortcut helps you find a specific word inside a long document or webpage?", listOf("Ctrl + F", "Ctrl + X", "Ctrl + P"), 0, "Ctrl+F opens the Find search bar inside documents and browsers."),
                QuizQuestion("comp_i1_q5", "Why use =SUM(A2:A10) instead of adding numbers on a separate calculator and typing the total?", listOf("The formula updates automatically if any cell changes later", "It disables printing", "It changes font color"), 0, "Live formulas prevent stale totals whenever entries are updated.")
            )
        ),
        Lesson(
            id = "comp_a1",
            subjectId = "computers",
            academyCourseId = "academy_computer_skills",
            order = 4,
            title = "Device Privacy, Permissions & Calm Troubleshooting",
            summary = "Control app permissions wisely, spot fake browser pop-ups, and solve slow-device issues safely.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ADULTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.SENIOR_CITIZENS to "When a phone feels sluggish, closing unused tabs, updating system software, and checking storage resolves most issues."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Least-Privilege App Permissions & Safe Updates",
                    explanation = "A calculator app has no reason to request Contacts or Microphone access. Grant Camera/Location only 'While using the app' when needed, and install updates only from official app stores.",
                    realWorldExample = "Checking app permissions in Android Settings -> Privacy -> Permission Manager."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "comp_a1_ex1",
                    title = "Try It: Spot Suspicious Permissions",
                    prompt = "A simple flashlight app asks for SMS, Contacts, and Location permissions. What should you do?",
                    hint = "Think least privilege.",
                    sampleSolution = "Deny unnecessary permissions or uninstall it and use the built-in system flashlight toggle.",
                    explanation = "Apps should only request permissions essential for their core purpose."
                )
            ),
            realLifeApplications = listOf(
                "Auditing smartphone app permissions to protect family privacy.",
                "Freeing storage safely and restarting frozen devices cleanly."
            ),
            keyTakeaways = listOf(
                "Review app permissions—deny access that doesn't match the app's job.",
                "Ignore scary webpage pop-ups claiming 'Your device has 9 viruses—download cleaner now!'"
            ),
            diagramType = LessonDiagramType.COMPUTER_SAFETY,
            quiz = listOf(
                QuizQuestion("comp_a1_q1", "A browser pop-up flashes 'WARNING: 5 VIRUSES FOUND! Install CleanerApp.apk now!' What should you do?", listOf("Download it immediately", "Close the browser tab—it is a fake scare-ad trying to install malware", "Enter your bank password"), 1, "Websites cannot scan your phone for viruses; urgent scare pop-ups are classic scam ads."),
                QuizQuestion("comp_a1_q2", "Why should you choose 'While using the app' for GPS location on a maps app?", listOf("It protects privacy and battery when the map is closed", "It disables GPS permanently", "It deletes your photos"), 0, "Restricting background location saves battery and limits unnecessary tracking."),
                QuizQuestion("comp_a1_q3", "If an app freezes and stops responding, what is a safe first troubleshooting step?", listOf("Close/force-stop that app or restart the device", "Throw the charger away", "Share your password online"), 0, "Restarting clears stuck temporary memory safely."),
                QuizQuestion("comp_a1_q4", "Why are official OS and app security updates important?", listOf("They patch newly discovered security holes and fix bugs", "They erase all contacts", "They turn off Wi-Fi"), 0, "Security patches shield your device against known vulnerabilities."),
                QuizQuestion("comp_a1_q5", "What does 'storage almost full' often cause on a phone or PC?", listOf("Slow performance and inability to install updates or save photos", "Higher battery capacity", "Faster downloads"), 0, "Devices need free space for temporary caches and system updates.")
            )
        ),

        // ==================== SCIENCE (Intermediate & Advanced) ====================
        Lesson(
            id = "sci_i1",
            subjectId = "science",
            academyCourseId = "academy_science",
            order = 3,
            title = "Living Cells, Photosynthesis & Friendly Microbes",
            summary = "Understand how plants turn sunlight into food and how microscopic organisms support health and nature.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS, AudienceGroup.ALL_AGES),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Every loaf of bread and bowl of homemade curd (yogurt) relies on helpful friendly microbes!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Cells & Photosynthesis",
                    explanation = "All living things are built from tiny cells. Green leaves absorb sunlight with chlorophyll, combining water and carbon dioxide to make sugar energy and release fresh oxygen.",
                    realWorldExample = "Indoor plants near sunny windows, and Lactobacillus turning warm milk into yogurt overnight."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "sci_i1_ex1",
                    title = "Try It: Photosynthesis Inputs & Outputs",
                    prompt = "List the 3 main inputs a green plant needs for photosynthesis and the 2 outputs it produces.",
                    hint = "Think sunlight, air gas, root liquid -> food + breathable gas.",
                    sampleSolution = "Inputs: Sunlight, Water, Carbon Dioxide\nOutputs: Glucose (food energy) and Oxygen",
                    explanation = "Plants nourish ecosystems and replenish oxygen continuously."
                )
            ),
            realLifeApplications = listOf(
                "Caring for home gardens with proper sunlight and watering.",
                "Appreciating fermentation in yogurt, idli/dosa batter, and gut digestion."
            ),
            keyTakeaways = listOf(
                "Cells are the basic building blocks of life.",
                "Most microbes are helpful decomposers and food makers, not harmful germs."
            ),
            diagramType = LessonDiagramType.SCIENCE_CYCLE,
            quiz = listOf(
                QuizQuestion("sci_i1_q1", "Which gas do green plants release into the air during photosynthesis?", listOf("Oxygen", "Carbon monoxide", "Helium"), 0, "Plants convert water and CO2 into glucose and release oxygen."),
                QuizQuestion("sci_i1_q2", "What is the basic structural unit of all living organisms?", listOf("The cell", "The battery", "Sand"), 0, "From single-celled bacteria to oak trees and humans, life is built from cells."),
                QuizQuestion("sci_i1_q3", "How do helpful bacteria help make curd/yogurt at home?", listOf("They ferment milk sugars cleanly into mild lactic acid, thickening milk", "They freeze the pot", "They turn milk into plastic"), 0, "Helpful Lactobacillus microbes ferment warm milk safely into yogurt."),
                QuizQuestion("sci_i1_q4", "What green pigment inside leaves captures sunlight energy?", listOf("Chlorophyll", "Melanin", "Copper"), 0, "Chlorophyll absorbs light energy to power photosynthesis."),
                QuizQuestion("sci_i1_q5", "Why do decomposers like soil fungi and microbes matter in forests?", listOf("They recycle fallen leaves into rich nutrients for new plants", "They block rain", "They stop seeds sprouting"), 0, "Decomposers return essential minerals back into healthy topsoil.")
            )
        ),
        Lesson(
            id = "sci_a1",
            subjectId = "science",
            academyCourseId = "academy_science",
            order = 4,
            title = "Scientific Method, Energy Conservation & Renewable Power",
            summary = "Design fair controlled experiments and trace how solar, wind, and hydro convert nature's motion into electricity.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.TEENAGERS to "To test fertilizer fairly, keep sunlight and water identical for both pots and change ONLY the fertilizer!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Fair Tests & Conservation of Energy",
                    explanation = "In a controlled experiment, change just one independent variable at a time. Energy is never created from nothing or destroyed—solar panels transform sunlight energy into electrical current.",
                    realWorldExample = "Comparing rooftop solar panels vs fossil fuel turbines on energy conversion and emissions."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "sci_a1_ex1",
                    title = "Try It: Design a Fair Plant Test",
                    prompt = "You want to test if music helps bean sprouts grow. What must stay identical between the two groups of plants?",
                    hint = "Think soil, water, pot size, temperature, and light.",
                    sampleSolution = "Keep soil, water amount, sunlight hours, temperature, and seed type identical—change ONLY whether music plays.",
                    explanation = "Controlling extra variables isolates the real cause."
                )
            ),
            realLifeApplications = listOf(
                "Evaluating health or product claims skeptically by asking 'Was there a fair control test?'",
                "Understanding rooftop solar power and household LED energy savings."
            ),
            keyTakeaways = listOf(
                "Good experiments test one variable while holding others constant.",
                "Energy converts between forms (solar -> electrical -> light/heat)."
            ),
            diagramType = LessonDiagramType.SCIENCE_CYCLE,
            quiz = listOf(
                QuizQuestion("sci_a1_q1", "Why should a scientist change only ONE main factor at a time in a controlled experiment?", listOf("To know clearly which factor actually caused any observed difference", "To finish without measuring", "To waste seeds"), 0, "Changing multiple things at once makes it impossible to tell which variable caused the result."),
                QuizQuestion("sci_a1_q2", "What energy transformation occurs inside a rooftop solar photovoltaic panel?", listOf("Light (solar) energy -> Electrical energy", "Sound -> Nuclear", "Ice -> Magnetism"), 0, "Photovoltaic cells convert sunlight photons directly into electric current."),
                QuizQuestion("sci_a1_q3", "What does the Law of Conservation of Energy state?", listOf("Energy cannot be created or destroyed, only transformed between forms", "Batteries last forever without charging", "Hot objects never cool"), 0, "Total energy stays constant; it shifts from chemical/light/motion to electricity/heat."),
                QuizQuestion("sci_a1_q4", "Why do LED bulbs cut electricity bills compared to old filament bulbs?", listOf("LEDs turn much more electrical energy into light instead of wasted heat", "LEDs create extra voltage", "LEDs need no circuit"), 0, "High-efficiency LEDs waste very little energy as heat."),
                QuizQuestion("sci_a1_q5", "What makes a scientific hypothesis useful?", listOf("It can be tested and potentially proven wrong by observation or experiment", "It cannot be measured", "It relies purely on guesses"), 0, "Testability allows evidence to confirm or refine explanations.")
            )
        ),

        // ==================== HISTORY & GEOGRAPHY (Intermediate & Advanced) ====================
        Lesson(
            id = "hist_geo_i1",
            subjectId = "geography",
            academyCourseId = "academy_history_geography",
            order = 3,
            title = "Maps, Time Zones & Historical Trade Routes",
            summary = "Read latitude/longitude coordinates, calculate time differences, and trace how spice & silk routes linked cultures.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ALL_AGES),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Earth rotates 360° in 24 hours—so every 15° of longitude shifts solar time by 1 hour!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Coordinates, Time Zones & Cultural Exchange",
                    explanation = "Latitude lines run east-west (Equator = 0°); Longitude lines run north-south (Prime Meridian = 0°). Ancient maritime and Silk Road routes didn't just move silk and spices—they spread mathematics, paper, crops, and languages.",
                    realWorldExample = "India uses one unified standard time zone (IST, UTC+5:30) across the entire country for smooth rail and school schedules."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "hist_geo_i1_ex1",
                    title = "Try It: Latitude vs. Longitude Memory Trick",
                    prompt = "Explain a quick memory trick to never confuse Latitude and Longitude.",
                    hint = "Lat rhymes with 'flat' rungs on a ladder.",
                    sampleSolution = "Latitude lines sit 'flat' horizontally like ladder rungs measuring North/South; Longitude lines run 'long' top-to-bottom pole to pole.",
                    explanation = "Visual memory anchors make map reading effortless."
                )
            ),
            realLifeApplications = listOf(
                "Scheduling calls across international time zones (IST vs UTC/EST).",
                "Appreciating how tomatoes, potatoes, paper, and zero-digit numerals traveled globally."
            ),
            keyTakeaways = listOf(
                "Latitude = horizontal parallels (climate); Longitude = vertical meridians (time).",
                "Trade routes exchanged ideas, science, and foods across continents."
            ),
            diagramType = LessonDiagramType.HISTORY_GEO_MAP,
            quiz = listOf(
                QuizQuestion("hist_geo_i1_q1", "Which imaginary line is at 0° Latitude dividing Earth into Northern and Southern hemispheres?", listOf("The Equator", "The Prime Meridian", "Tropic of Capricorn"), 0, "The Equator sits at 0° latitude around Earth's middle."),
                QuizQuestion("hist_geo_i1_q2", "Approximately how many degrees of longitude correspond to 1 hour of Earth's rotation?", listOf("15 degrees", "90 degrees", "360 degrees"), 0, "360° ÷ 24 hours = 15° per hour."),
                QuizQuestion("hist_geo_i1_q3", "What else moved along historical Silk Road and Indian Ocean trade networks besides goods?", listOf("Mathematics, printing, crops, art, and medical knowledge", "Digital Bluetooth", "Airplane fuel"), 0, "Merchants and travelers shared ideas, numerals, scripts, and cuisines across regions."),
                QuizQuestion("hist_geo_i1_q4", "If it is 12:00 UTC in London, what time is it in India Standard Time (UTC+5:30)?", listOf("5:30 PM", "6:30 AM", "12:00 AM"), 0, "Adding 5 hours 30 minutes to 12:00 noon gives 5:30 PM IST."),
                QuizQuestion("hist_geo_i1_q5", "Which direction do regions near the Equator generally experience?", listOf("Warmer year-round sunlight compared to the poles", "Six months of darkness every week", "Zero rainfall everywhere"), 0, "Direct overhead sunlight near 0° latitude keeps equatorial regions warm.")
            )
        ),
        Lesson(
            id = "hist_geo_a1",
            subjectId = "history",
            academyCourseId = "academy_history_geography",
            order = 4,
            title = "Constitutional Rights, Global Cities & Sustainable Futures",
            summary = "See how modern democratic constitutions protect equal rights and how growing cities adapt to climate.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Understanding primary sources—speeches, laws, and maps—helps citizens evaluate current events thoughtfully."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Rights, Responsibilities & Urban Sustainability",
                    explanation = "After 20th-century independence movements, constitutional democracies guaranteed fundamental freedoms, universal adult voting, and independent courts. Today, cities combine public transit, urban trees, and rainwater harvesting to handle rising heat.",
                    realWorldExample = "Public libraries, free vaccinations, and clean bus networks are civic investments shaped by constitutional goals."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "hist_geo_a1_ex1",
                    title = "Try It: Primary vs. Secondary Source",
                    prompt = "Classify (A) a 1947 handwritten diary entry and (B) a 2024 school textbook chapter as Primary or Secondary source.",
                    hint = "Primary = created during the time event happened.",
                    sampleSolution = "(A) 1947 diary = Primary source; (B) 2024 textbook summarizing past events = Secondary source.",
                    explanation = "Historians cross-check multiple primary accounts for accurate history."
                )
            ),
            realLifeApplications = listOf(
                "Distinguishing first-hand evidence from later summaries in news and civic life.",
                "Supporting local water conservation, trees, and clean public spaces."
            ),
            keyTakeaways = listOf(
                "Constitutions balance fundamental rights with civic duties and rule of law.",
                "Trees, public transit, and permeable pavements cool cities sustainably."
            ),
            diagramType = LessonDiagramType.HISTORY_GEO_MAP,
            quiz = listOf(
                QuizQuestion("hist_geo_a1_q1", "What is a 'primary source' in historical research?", listOf("A first-hand record (diary, letter, photo, treaty) created at the time of an event", "Any anonymous rumor", "A fictional movie made 100 years later"), 0, "Primary sources provide direct evidence from participants or witnesses of an era."),
                QuizQuestion("hist_geo_a1_q2", "Why do independent courts matter in a constitutional democracy?", listOf("To apply laws fairly and protect citizens' fundamental rights", "To decide weather forecasts", "To print shopping coupons"), 0, "Independent courts ensure nobody—not even officials—stands above the constitution."),
                QuizQuestion("hist_geo_a1_q3", "How do urban street trees and parks help cities adapt to heatwaves?", listOf("Shade and moisture release lower surface and neighborhood temperatures", "They raise asphalt heat", "They consume rainwater pipes"), 0, "Urban canopy reduces the urban heat-island effect naturally."),
                QuizQuestion("hist_geo_a1_q4", "What does 'universal adult suffrage' mean?", listOf("All adult citizens have the equal right to vote regardless of wealth, gender, or background", "Only landowners vote", "Voting happens once a century"), 0, "Equal voting rights give every adult citizen a voice in governance."),
                QuizQuestion("hist_geo_a1_q5", "Why is rainwater harvesting practical in growing towns?", listOf("It captures monsoon rain to recharge local groundwater wells cleanly", "It increases street flooding", "It replaces drinking glasses"), 0, "Storing rooftop rainwater replenishes aquifers for dry summer months.")
            )
        ),

        // ==================== BUSINESS & ENTREPRENEURSHIP (Intermediate & Advanced) ====================
        Lesson(
            id = "bus_i1",
            subjectId = "business",
            academyCourseId = "academy_business_entrepreneurship",
            order = 2,
            title = "Customer Discovery, Fair Pricing & Break-Even Point",
            summary = "Validate ideas cheaply by talking to real users first and calculate how many sales cover fixed costs.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.ADULTS to "Test demand with a small batch of 10–20 customers before renting a costly storefront!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Break-Even Calculation",
                    explanation = "Suppose your stall table rent is Rs. 400 (Fixed Cost). Each juice cup sells for Rs. 30 and costs Rs. 10 in fruit (Rs. 20 margin per cup). You need 400 ÷ 20 = 20 cups to break even before profit begins!",
                    realWorldExample = "Pre-selling 15 neighborhood tiffin meals before buying commercial kitchen equipment."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "bus_i1_ex1",
                    title = "Try It: Break-Even Count",
                    prompt = "Fixed booth fee = Rs. 600. You earn Rs. 50 profit margin per handmade tote bag. How many bags must you sell to break even?",
                    hint = "Fixed cost ÷ profit margin per unit.",
                    sampleSolution = "600 ÷ 50 = 12 bags",
                    explanation = "From the 13th bag onward, every margin rupee becomes pure profit."
                )
            ),
            realLifeApplications = listOf(
                "Pricing crafts, tutoring hours, or homemade food sustainably.",
                "Avoiding risky upfront loans by testing tiny Minimum Viable Products."
            ),
            keyTakeaways = listOf(
                "Listen to real customer problems before building inventory.",
                "Break-Even Units = Fixed Costs ÷ (Selling Price − Variable Cost per unit)."
            ),
            diagramType = LessonDiagramType.BUSINESS_PROFIT,
            quiz = listOf(
                QuizQuestion("bus_i1_q1", "A craft table costs Rs. 500 to rent. Each candle sells for Rs. 75 and costs Rs. 25 to make (Rs. 50 margin). How many candles cover the rent?", listOf("5", "10", "20"), 1, "Rs. 500 fixed rent ÷ Rs. 50 margin per candle = 10 candles to break even."),
                QuizQuestion("bus_i1_q2", "What is the smartest first step before investing large savings into a new product?", listOf("Interview potential customers and test a small batch first", "Print 10,000 posters blindly", "Ignore competitors completely"), 0, "Small customer tests confirm real willingness to pay with minimal risk."),
                QuizQuestion("bus_i1_q3", "Which cost stays the same even if you sell zero items today?", listOf("Monthly shop rent (Fixed cost)", "Paper packaging per order", "Raw fruit per cup"), 0, "Rent is a fixed cost; ingredients/packaging per unit are variable costs."),
                QuizQuestion("bus_i1_q4", "Why can underpricing way below cost hurt a small business quickly?", listOf("Every extra sale actually loses more money", "Customers complain about savings", "Taxes drop to zero"), 0, "Sustainable pricing must cover both variable and fixed costs plus fair labor."),
                QuizQuestion("bus_i1_q5", "What does simple daily bookkeeping track best?", listOf("Every rupee received, every rupee spent, and unpaid customer dues", "Only social media likes", "Random guesses at year-end"), 0, "Consistent daily ledgers show true cash health immediately.")
            )
        ),
        Lesson(
            id = "bus_a1",
            subjectId = "business",
            academyCourseId = "academy_business_entrepreneurship",
            order = 3,
            title = "Cash Flow, Honest Marketing & Growing Sustainably",
            summary = "Keep business cash separate from personal money, build word-of-mouth trust, and scale quality steadily.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.WORKING_PROFESSIONALS to "Even profitable shops run out of cash if customers pay 60 days late while suppliers demand cash today."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Profit ≠ Cash Flow, Plus Honest Trust",
                    explanation = "Keep a separate business bank account and pay yourself a fixed modest salary. Clear, truthful product descriptions earn glowing word-of-mouth referrals that outlast flashy ads.",
                    realWorldExample = "Publishing real prices, clear return policies, and honest delivery times on a local business page."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "bus_a1_ex1",
                    title = "Try It: Fix a Cash Crunch",
                    prompt = "A bakery has Rs. 40,000 of unpaid credit bills owed by cafes, but needs Rs. 10,000 today for flour. Name two clean actions to fix cash flow.",
                    hint = "Think deposits and payment schedules.",
                    sampleSolution = "Ask commercial clients for 50% advance deposits and 7-day payment terms, and keep a 1-month working cash reserve.",
                    explanation = "Managing timing of incoming vs. outgoing cash keeps operations smooth."
                )
            ),
            realLifeApplications = listOf(
                "Separating family household money from shop or freelance income.",
                "Handling customer complaints politely to turn mistakes into lifelong loyalty."
            ),
            keyTakeaways = listOf(
                "Separate business and personal accounts from day one.",
                "Timing of cash coming in matters as much as total profit on paper."
            ),
            diagramType = LessonDiagramType.BUSINESS_PROFIT,
            quiz = listOf(
                QuizQuestion("bus_a1_q1", "Why should an entrepreneur separate business cash from personal family spending?", listOf("To see clearly whether the venture is truly profitable and protect household savings", "To make taxes confusing", "To lose receipts"), 0, "Separate accounts prevent accidentally spending working capital meant for stock or bills."),
                QuizQuestion("bus_a1_q2", "How can a business be profitable on paper yet struggle to pay electricity bills this week?", listOf("Customers bought on credit and haven't paid cash yet (cash-flow gap)", "It sold too many cash items", "Rent dropped"), 0, "Delayed receivables starve day-to-day cash even when sales look profitable."),
                QuizQuestion("bus_a1_q3", "What builds the strongest long-term reputation for a local service?", listOf("Consistent quality, transparent pricing, and fixing mistakes promptly", "Exaggerated false promises", "Hiding extra fees until checkout"), 0, "Trust drives repeat business and free referrals from happy customers."),
                QuizQuestion("bus_a1_q4", "When an unhappy customer reports a defective item politely, what is best?", listOf("Apologize sincerely and offer a quick replacement or refund", "Ignore their message", "Blame the customer publicly"), 0, "Swift fair service saves reputation and retains long-term goodwill."),
                QuizQuestion("bus_a1_q5", "What is a smart rule before expanding to a second branch?", listOf("Ensure the first branch runs smoothly with repeatable systems and steady reserves", "Spend every spare rupee immediately", "Stop tracking expenses"), 0, "Repeatable operations and cash buffers make scaling safe.")
            )
        ),

        // ==================== CAREER DEVELOPMENT (Intermediate & Advanced) ====================
        Lesson(
            id = "car_i1",
            subjectId = "career_development",
            academyCourseId = "academy_career_development",
            order = 2,
            title = "Teamwork, Active Listening & Workplace Communication",
            summary = "Collaborate smoothly across teams, run focused updates, and turn feedback into faster growth.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Active listening means summarizing what a teammate said before jumping into your own reply."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Reliability & Clear Updates",
                    explanation = "Great teammates flag delays early ('I need help finishing X by 4 PM so we stay on track') instead of staying silent until a deadline passes. Take notes in meetings and confirm action owners clearly.",
                    realWorldExample = "Ending a group project chat with: 'Action summary: Meera writes slides by Tue; Aman tests quiz by Wed.'"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "car_i1_ex1",
                    title = "Try It: Early Delay Message",
                    prompt = "You see at 11 AM that a report due at 3 PM needs 2 extra hours due to missing data. Draft a helpful 2-sentence update to your manager.",
                    hint = "Mention progress done, the blocker, and a proposed new time.",
                    sampleSolution = "Hi Priya, sections 1–3 of the monthly report are ready. Because final inventory numbers arrive at 2 PM, may I submit the complete file by 4:30 PM?",
                    explanation = "Proactive solutions-focused updates build instant professional trust."
                )
            ),
            realLifeApplications = listOf(
                "Coordinating college group projects, clinic shifts, or office teams calmly.",
                "Receiving constructive criticism without defensiveness."
            ),
            keyTakeaways = listOf(
                "Communicate blockers early along with a proposed next step.",
                "Write down owners and deadlines at the end of every discussion."
            ),
            diagramType = LessonDiagramType.CAREER_STAR,
            quiz = listOf(
                QuizQuestion("car_i1_q1", "What should you do as soon as you realize a deadline might slip by a few hours?", listOf("Inform your teammate/manager early with current progress and a realistic new time", "Wait until after the deadline and turn off your phone", "Blame someone else"), 0, "Early transparency lets teams adjust smoothly and proves reliability."),
                QuizQuestion("car_i1_q2", "What shows true 'active listening' in a team discussion?", listOf("Paraphrasing key points back and asking clarifying questions", "Checking social media while others speak", "Interrupting every sentence"), 0, "Confirming understanding prevents costly rework later."),
                QuizQuestion("car_i1_q3", "When someone gives polite constructive feedback on your draft, what helps most?", listOf("Thank them, note specific improvements, and revise calmly", "Take it as a personal insult", "Delete the project"), 0, "Feedback is free coaching that accelerates skill growth."),
                QuizQuestion("car_i1_q4", "Why end a team meeting with written action items?", listOf("So everyone knows exactly who owns what task and by when", "To make meetings three hours long", "To avoid doing tasks"), 0, "Written ownership prevents tasks from falling through the cracks."),
                QuizQuestion("car_i1_q5", "Which habit strengthens cross-team teamwork?", listOf("Sharing credit openly and helping colleagues when workloads spike", "Hoarding helpful documentation secretly", "Mocking beginners"), 0, "Generous collaboration makes you the teammate everyone wants on key projects.")
            )
        ),
        Lesson(
            id = "car_a1",
            subjectId = "career_development",
            academyCourseId = "academy_career_development",
            order = 3,
            title = "Portfolios, Calm Negotiation & Continuous Upskilling",
            summary = "Showcase tangible proof of work, prepare market research before offer talks, and plan a 90-day skill roadmap.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.WORKING_PROFESSIONALS to "Keep a 'Brag / Impact Log' updating 1 achievement per month so performance reviews take 10 minutes!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Show Proof of Work + Calm Research",
                    explanation = "Certificates and degrees open doors, but visible proof—a clean project sample, writing portfolio, or spreadsheet template—proves capability fast. Research typical pay bands and evaluate total growth (learning, commute, stability) alongside salary.",
                    realWorldExample = "Sharing a 2-page PDF case study of how you organized a community camp or built a working web page."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "car_a1_ex1",
                    title = "Try It: 90-Day Skill Plan",
                    prompt = "Pick one career role you admire and name 2 measurable projects you could build in 90 days using free resources.",
                    hint = "Example: Python data analyzer + polished README.",
                    sampleSolution = "Role: Junior Analyst -> Project 1: Clean 12-month expense tracker in Excel/SQL; Project 2: 1-page summary report with charts.",
                    explanation = "Concrete portfolio artifacts stand out far above generic skill lists."
                )
            ),
            realLifeApplications = listOf(
                "Preparing calmly for internship or job offer conversations.",
                "Tracking personal achievements all year for promotions or scholarships."
            ),
            keyTakeaways = listOf(
                "Real mini-projects demonstrate skills better than buzzwords.",
                "Base salary talks on fair market research and value delivered."
            ),
            diagramType = LessonDiagramType.CAREER_STAR,
            quiz = listOf(
                QuizQuestion("car_a1_q1", "Why is a small portfolio project valuable alongside a resume?", listOf("Employers can directly see real work you designed and completed", "It replaces needing a name on the resume", "It guarantees zero interviews"), 0, "Tangible artifacts provide undeniable proof of initiative and craft."),
                QuizQuestion("car_a1_q2", "What is a 'career impact log'?", listOf("A private running note of problems you solved, metrics improved, and positive feedback", "A list of coworker mistakes", "An empty calendar"), 0, "Keeping an ongoing log makes updating resumes and appraisal forms effortless."),
                QuizQuestion("car_a1_q3", "When evaluating a new job offer, what else matters besides monthly salary?", listOf("Learning opportunities, manager support, commute/hours, and health/stability benefits", "Only logo color", "Nothing else"), 0, "Holistic evaluation ensures sustainable growth and wellbeing."),
                QuizQuestion("car_a1_q4", "What is the best mindset during polite offer negotiation?", listOf("Collaborative and research-backed, asking clearly about flexibility in the range", "Hostile ultimatums", "Signing without reading terms"), 0, "Respectful, well-researched discussion keeps relationships positive."),
                QuizQuestion("car_a1_q5", "Why dedicate 30 minutes twice a week to upskilling?", listOf("Compounding learning keeps your skills relevant as tools evolve", "To forget existing habits", "To avoid finishing tasks"), 0, "Small steady study protects your long-term career adaptability.")
            )
        ),

        // ==================== FINANCIAL LITERACY (Advanced) ====================
        Lesson(
            id = "fin_a1",
            subjectId = "finance_education",
            academyCourseId = "academy_financial_literacy",
            order = 3,
            title = "Insurance Basics, Taxes & Safe Long-Term Diversification",
            summary = "Protect your household against large medical/income shocks and understand why spreading investments lowers risk.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.ADULTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Insurance transfers catastrophic risks (like hospital bills) that could otherwise wipe out years of savings."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Protect First, Diversify Second",
                    explanation = "Health insurance and term life insurance (for earners with dependents) shield families from huge unexpected costs. Keep investments diversified across safe bank deposits/bonds and long-term diversified index funds rather than risking everything on a 'get-rich-quick' tip.",
                    realWorldExample = "Checking policy exclusions, co-pays, and keeping tax-deductible receipts organized cleanly every quarter."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "fin_a1_ex1",
                    title = "Try It: Spot a Risky Money Pitch",
                    prompt = "An online message promises 'Guaranteed 30% profit EVERY month with zero risk!' What red flags do you spot?",
                    hint = "Compare 30% per month against real bank rates (~6–7% per year).",
                    sampleSolution = "Guaranteed ultra-high returns with 'zero risk' is the classic hallmark of a Ponzi or financial fraud scheme.",
                    explanation = "Higher potential return always carries higher risk or longer time horizons."
                )
            ),
            realLifeApplications = listOf(
                "Reviewing family health insurance coverage before emergencies strike.",
                "Avoiding WhatsApp/Telegram 'double-your-money' investment scams."
            ),
            keyTakeaways = listOf(
                "Insurance protects existing wealth; investing grows surplus money over years.",
                "Never put all savings into one asset or unverified scheme."
            ),
            diagramType = LessonDiagramType.FINANCE_BUDGET,
            quiz = listOf(
                QuizQuestion("fin_a1_q1", "Why should you be suspicious if someone promises 'guaranteed 25% return every month with zero risk'?", listOf("High guaranteed risk-free monthly returns do not exist—it signals fraud", "Banks hide free 300% yearly returns", "Math stops working above 10%"), 0, "Legitimate markets never guarantee huge risk-free monthly returns."),
                QuizQuestion("fin_a1_q2", "What is the primary purpose of health insurance?", listOf("To protect family savings from large unexpected hospital and treatment bills", "To replace daily groceries", "To double cash weekly"), 0, "Insurance cushions catastrophic medical expenses that exceed emergency savings."),
                QuizQuestion("fin_a1_q3", "What does 'diversification' mean in long-term saving and investing?", listOf("Spreading money across different assets so one bad year doesn't wipe everything out", "Putting 100% into a single tip", "Never saving"), 0, "Diversification reduces single-company or single-asset risk."),
                QuizQuestion("fin_a1_q4", "Why is 'term insurance' preferred for pure income protection?", listOf("It offers high affordable coverage purely for family protection if an earner passes away", "It forces expensive luxury fees", "It expires every 2 days"), 0, "Pure term coverage protects dependents at low cost without mixing complex fees."),
                QuizQuestion("fin_a1_q5", "When is the best time to organize tax and medical receipts?", listOf("Throughout the year in a labeled folder rather than rushing on deadline night", "Never keep receipts", "Only in 2040"), 0, "Steady organization avoids missed deductions and last-minute stress.")
            )
        ),

        // ==================== CREATIVE SKILLS (Intermediate & Advanced) ====================
        Lesson(
            id = "crea_i1",
            subjectId = "creativity",
            academyCourseId = "academy_creative_skills",
            order = 2,
            title = "Color Harmony, Rule of Thirds & Mobile Photography",
            summary = "Compose eye-catching phone photos and pick balanced 3-color palettes for posters or slides.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Turn on your phone camera's 3×3 grid lines and place eyes or landmarks near a grid intersection!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "60-30-10 Color Rule & Rule of Thirds",
                    explanation = "A balanced visual uses 60% calm background neutral, 30% supporting color, and 10% bright accent for buttons or headlines. In photography, wiping the lens and facing natural window light beats any filter.",
                    realWorldExample = "Placing a smiling person along the left third line with warm morning window light on their face."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "crea_i1_ex1",
                    title = "Try It: Build a 60-30-10 Palette",
                    prompt = "Choose 3 colors for a community science fair poster using the 60-30-10 ratio.",
                    hint = "Calm neutral + primary theme + one bright highlight.",
                    sampleSolution = "60% soft warm cream background, 30% deep forest teal headers, 10% warm amber callout badges.",
                    explanation = "Limiting bright accents to 10% makes important dates pop without tiring eyes."
                )
            ),
            realLifeApplications = listOf(
                "Capturing crisp family portraits or shop product photos with a basic smartphone.",
                "Making school science boards or business flyers look professionally balanced."
            ),
            keyTakeaways = listOf(
                "Clean lens + soft natural side light elevates every photo.",
                "Use the 60-30-10 rule for effortless color harmony."
            ),
            diagramType = LessonDiagramType.CREATIVE_SHAPES,
            quiz = listOf(
                QuizQuestion("crea_i1_q1", "In the 60-30-10 design color guideline, what gets the smallest 10% share?", listOf("Bright accent highlights and call-to-action buttons", "Background paper", "All body paragraphs"), 0, "Keeping vivid accents around 10% prevents visual overload and draws attention cleanly."),
                QuizQuestion("crea_i1_q2", "What is the Rule of Thirds in photography?", listOf("Dividing the frame with a 3×3 grid and placing key subjects along lines or intersections", "Taking 3 blurry photos", "Zooming in 300%"), 0, "Off-center grid placement feels dynamic and natural to human eyes."),
                QuizQuestion("crea_i1_q3", "What quick habit fixes 80% of hazy, cloudy smartphone photos?", listOf("Gently wiping fingerprints off the camera lens", "Shaking the phone", "Standing in pitch darkness"), 0, "Pocket smudges scatter light; wiping the lens restores instant sharpness."),
                QuizQuestion("crea_i1_q4", "Where should soft window light be relative to a portrait subject?", listOf("Facing or angled softly toward the subject's face, not behind them", "Directly behind them causing a dark silhouette", "Completely turned off"), 0, "Front/side natural light illuminates facial expressions warmly."),
                QuizQuestion("crea_i1_q5", "Why stick to 2 complementary fonts on a poster instead of 7 random fonts?", listOf("Consistent typography looks organized and effortless to scan", "Printers can't print 3 fonts", "Small text becomes invisible"), 0, "One display font for headings plus one clean body font keeps hierarchy crisp.")
            )
        ),
        Lesson(
            id = "crea_a1",
            subjectId = "creativity",
            academyCourseId = "academy_creative_skills",
            order = 3,
            title = "Visual Storytelling, Hierarchy & Creative Habits",
            summary = "Guide a viewer's eyes from headline to detail in 3 seconds and sustain a joyful weekly creative practice.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Visual hierarchy answers three instant viewer questions: What is this? Why care? What do I do next?"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Size, Contrast & Alignment Create Order",
                    explanation = "If everything on a flyer is huge and bold, nothing stands out. Make the main title 2× bigger than details, align edges cleanly on an invisible margin, and leave generous margins.",
                    realWorldExample = "Designing an inviting neighborhood reading-club poster readable from across a hallway."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "crea_a1_ex1",
                    title = "Try It: 3-Level Text Hierarchy",
                    prompt = "Organize 'Saturday Book Club', 'Every Saturday 5 PM at City Library', and 'Open to all ages • Bring any book' into 3 text levels.",
                    hint = "Headline > Subtitle/Time > Supporting note.",
                    sampleSolution = "Level 1 (Largest Bold): Saturday Book Club\nLevel 2 (Medium): Every Saturday 5 PM • City Library\nLevel 3 (Regular): Open to all ages — bring any book!",
                    explanation = "Clear size steps let passers-by grasp the event in two seconds."
                )
            ),
            realLifeApplications = listOf(
                "Creating clear slide decks, festival invites, and community event notices.",
                "Building a relaxing sketchbook or photo journal habit."
            ),
            keyTakeaways = listOf(
                "Contrast in size and weight creates instant visual order.",
                "Consistent creative practice beats waiting for rare 'inspiration'."
            ),
            diagramType = LessonDiagramType.CREATIVE_SHAPES,
            quiz = listOf(
                QuizQuestion("crea_a1_q1", "What does 'visual hierarchy' mean in graphic design or slides?", listOf("Arranging size, contrast, and spacing so the viewer reads the most important point first", "Making all text tiny 8pt gray", "Putting borders around every word"), 0, "Hierarchy directs attention intentionally from headline to detail."),
                QuizQuestion("crea_a1_q2", "Why align headings and paragraphs cleanly to a shared left edge?", listOf("Clean alignment gives viewers a calm, structured path to read", "Random zigzag placement reads faster", "Alignment hides text"), 0, "Aligned margins eliminate messy clutter and boost professionalism."),
                QuizQuestion("crea_a1_q3", "If every sentence on a slide is highlighted in bright red bold text, what happens?", listOf("Nothing stands out anymore", "Comprehension doubles", "White space increases"), 0, "Emphasis only works through contrast against calm supporting text."),
                QuizQuestion("crea_a1_q4", "What helps overcome 'blank page fear' when starting a creative project?", listOf("Make 3 rough 2-minute thumbnail sketches before picking one to refine", "Wait six months for perfection", "Throw away pencils"), 0, "Quick rough drafts lower pressure and spark fresh ideas."),
                QuizQuestion("crea_a1_q5", "Before publishing a poster, what accessibility check should you run?", listOf("Check that text color contrasts sharply against its background even in bright sunlight", "Use light yellow text on white paper", "Hide event dates"), 0, "High contrast ensures readability for all ages and vision levels.")
            )
        ),

        // ==================== EVERYDAY LIFE SKILLS (Intermediate & Advanced) ====================
        Lesson(
            id = "life_i1",
            subjectId = "everyday_life_skills",
            academyCourseId = "academy_everyday_life_skills",
            order = 4,
            title = "Time Planning, Government Forms & Utility Smarts",
            summary = "Organize weekly routines calmly, double-check official application forms, and read electric/water meters.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.ADULTS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "A 10-minute Sunday checklist prevents 90% of rushed Monday mornings!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Top-3 Priorities & Calm Paperwork",
                    explanation = "Instead of writing a 25-item impossible to-do list, pick your 'Must-Do Top 3' each morning. Keep scanned copies of IDs, address proofs, and receipts safely named by date and year so official applications take minutes.",
                    realWorldExample = "Filling scholarship, passport, or bank KYC forms accurately by verifying spelling against your primary ID."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "life_i1_ex1",
                    title = "Try It: Top-3 Daily Focus Plan",
                    prompt = "Pick 3 concrete tasks under 25 minutes each that would make tomorrow feel successful.",
                    hint = "Make each task specific—not 'study', but 'finish Math Lesson 2 + quiz'.",
                    sampleSolution = "1. Complete Math Percentages Lesson + 5Q test\n2. Pay electricity bill online\n3. Walk 20 minutes after dinner",
                    explanation = "Specific, small tasks overcome procrastination far better than vague goals."
                )
            ),
            realLifeApplications = listOf(
                "Preparing hassle-free school admissions, bank forms, and utility bill checks.",
                "Balancing work, study, chores, and rest without burnout."
            ),
            keyTakeaways = listOf(
                "Choose 3 concrete daily priorities instead of overwhelming lists.",
                "Always check name spelling and dates of birth consistently across official forms."
            ),
            diagramType = LessonDiagramType.LIFE_WELLNESS,
            quiz = listOf(
                QuizQuestion("life_i1_q1", "Why is picking 3 clear daily priorities better than a 20-item vague list?", listOf("Specific focus boosts completion and lowers overwhelm", "Because 4 tasks are illegal", "Lists never work"), 0, "Focusing on 3 top tasks creates momentum and clear daily wins."),
                QuizQuestion("life_i1_q2", "What should you always check before submitting an official scholarship or bank form?", listOf("That your name spelling and date of birth match your primary ID card letter-for-letter", "Leave required phone numbers blank", "Use nicknames"), 0, "Mismatched spellings cause long verification delays."),
                QuizQuestion("life_i1_q3", "Why compare this month's electricity bill units (kWh) with last month's?", listOf("To spot faulty appliances, meter errors, or ways to save energy", "Units never change", "To lower screen brightness"), 0, "Watching kWh units reveals real usage trends regardless of tariff changes."),
                QuizQuestion("life_i1_q4", "What is a smart habit right after paying any utility or hospital bill?", listOf("Save or photograph the receipt with the date in a labeled folder", "Toss all confirmation numbers immediately", "Pay three extra times"), 0, "Proof of payment solves billing disputes in seconds."),
                QuizQuestion("life_i1_q5", "How does the 2-minute rule beat clutter and procrastination?", listOf("If a tiny chore takes under 2 minutes (hanging keys, washing one cup), do it right away", "Ignore all small tasks for a month", "Set 50 alarms"), 0, "Clearing tiny tasks immediately keeps desks and minds calm.")
            )
        ),
        Lesson(
            id = "life_a1",
            subjectId = "everyday_life_skills",
            academyCourseId = "academy_everyday_life_skills",
            order = 5,
            title = "Home Emergency Readiness, Consumer Rights & Lifelong Learning",
            summary = "Build a family emergency kit, spot unfair fine print or warranties, and sustain lifelong curiosity.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ADULTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.SENIOR_CITIZENS to "Keep a printed wallet card with emergency contacts, blood group, and current medications."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Calm Preparedness & Smart Consumer Habits",
                    explanation = "Store a small flashlight, spare batteries, basic first-aid kit, bottled water, and copies of vital documents in one known place before storms or power cuts. Always keep GST/tax invoices for warranty claims and check cancellation policies before signing services.",
                    realWorldExample = "Using an official product invoice + warranty card to get a free repair instead of paying out of pocket."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "life_a1_ex1",
                    title = "Try It: 5-Item Family Emergency Card",
                    prompt = "List 5 essentials every household emergency pouch should contain.",
                    hint = "Light, water/first-aid, phone backup, contacts/IDs, medicines.",
                    sampleSolution = "1. LED flashlight 2. First-aid bandages & antiseptic 3. Printed emergency contacts + allergy list 4. Copies of key IDs 5. Essential daily medicines + spare power bank",
                    explanation = "Having essentials packed ahead removes panic during storms or outages."
                )
            ),
            realLifeApplications = listOf(
                "Handling cyclone/storm power outages safely with family readiness.",
                "Asserting consumer warranty rights politely with proper invoices."
            ),
            keyTakeaways = listOf(
                "Preparation before emergencies protects calm judgment when seconds count.",
                "Always read warranty, return, and auto-renewal terms before committing."
            ),
            diagramType = LessonDiagramType.LIFE_WELLNESS,
            quiz = listOf(
                QuizQuestion("life_a1_q1", "Why should families keep a printed sheet of emergency phone numbers and allergies?", listOf("Phone batteries can run flat or lock during an emergency", "Paper never tears", "It replaces ambulances"), 0, "Printed contacts work even if smartphones lose power or signal."),
                QuizQuestion("life_a1_q2", "What document protects your right to a free warranty repair on an appliance?", listOf("The dated purchase invoice/bill showing serial or model details", "An unsigned sticky note", "Throwing away the receipt"), 0, "Official purchase invoices verify the warranty start date."),
                QuizQuestion("life_a1_q3", "If you smell a strong cooking gas (LPG) leak in the kitchen, what must you NEVER do?", listOf("Turn on electric light switches or strike a match—open windows and turn off the regulator valve instead", "Open doors and windows", "Exit the room calmly"), 0, "Electric switch sparks can ignite leaked gas; ventilate and shut the cylinder valve."),
                QuizQuestion("life_a1_q4", "Before signing up for a free trial or service contract, what fine print matters most?", listOf("Cancellation deadline and whether charges auto-start afterward", "Only the logo color", "Author's favorite food"), 0, "Checking renewal and cancellation rules prevents surprise bills."),
                QuizQuestion("life_a1_q5", "Why keep learning practical new skills at every stage of life?", listOf("Curiosity keeps your mind sharp, adaptable, and independent at any age", "Only teenagers can learn", "Books stop working after age 30"), 0, "Lifelong learning strengthens confidence, health, and community connection.")
            )
        )
    )
}
