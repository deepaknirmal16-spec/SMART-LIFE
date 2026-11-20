package com.example.data.catalog

import com.example.model.AudienceGroup
import com.example.model.Lesson
import com.example.model.LessonSection
import com.example.model.QuizQuestion
import com.example.model.SkillLevel

object CoreStemLessons {
    val lessons: List<Lesson> = listOf(
        // AI
        Lesson(
            id = "ai_1",
            subjectId = "ai",
            order = 1,
            title = "How Artificial Intelligence Works (In Plain Words)",
            summary = "Understand pattern learning, helpful AI uses, and why checking AI facts always matters.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.SENIOR_CITIZENS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "AI learns like practicing flashcards—the more good examples it sees, the better it recognizes patterns.",
                AudienceGroup.SENIOR_CITIZENS to "Think of AI as a fast digital assistant that spots patterns in text or photos, though humans stay in charge.",
                AudienceGroup.ALL_AGES to "AI predicts helpful answers from patterns, so human judgment and verification remain essential."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Pattern Learning vs. Memorizing Rules",
                    explanation = "Traditional programs follow rigid rules written by humans. Machine Learning shows a computer thousands of examples—like photos of leaves or spoken words—so it learns patterns on its own.",
                    realWorldExample = "Voice typing on your phone recognizes your spoken words in Hindi, Odia, or English because it trained on millions of voice samples."
                ),
                LessonSection(
                    heading = "Verify Important Facts",
                    explanation = "AI language models generate fluent sentences by predicting likely words. They are wonderful study partners, but can occasionally sound confident while making a mistake.",
                    realWorldExample = "Use AI to brainstorm study outlines, then cross-check medical, legal, or exam dates with trusted textbooks or doctors."
                )
            ),
            keyTakeaways = listOf(
                "AI learns patterns from examples rather than thinking like a human.",
                "Clear prompts produce much clearer explanations.",
                "Always double-check critical health, financial, or exam facts."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ai_1_q1",
                    prompt = "What is the smartest habit when using AI for schoolwork or health questions?",
                    options = listOf(
                        "Believe everything blindly without reading",
                        "Verify important facts with trusted textbooks, teachers, or professionals",
                        "Share private bank PINs with the chat"
                    ),
                    correctIndex = 1,
                    explanation = "AI tools are great helpers, but verifying key facts keeps your learning accurate and safe."
                )
            ),
            isPopularCourse = true
        ),
        Lesson(
            id = "ai_2",
            subjectId = "ai",
            order = 2,
            title = "Writing Clear Prompts: Getting Better Explanations",
            summary = "Master the 4-part prompt formula: Role, Goal, Level, and Language.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.WORKING_PROFESSIONALS to "Structured prompts save hours when summarizing reports or drafting polite client replies.",
                AudienceGroup.ALL_AGES to "Specific context turns vague answers into tailored tutoring."
            ),
            sections = listOf(
                LessonSection(
                    heading = "The 4-Part Learning Prompt",
                    explanation = "Instead of typing 'photosynthesis', try: 'Explain photosynthesis to a 12-year-old using a kitchen cooking analogy, in simple Bengali, with 3 quiz questions.'",
                    realWorldExample = "Adding your language, age level, and desired example type makes explanations immediately practical."
                )
            ),
            keyTakeaways = listOf(
                "Tell the tool who you are learning for (beginner, child, exam prep).",
                "Ask for real-life examples and a quick check-up question."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ai_2_q1",
                    prompt = "Which prompt gets the clearest beginner explanation?",
                    options = listOf(
                        "Explain compound interest using a Rs. 1,000 savings example for a beginner",
                        "Finance",
                        "Tell me everything about money"
                    ),
                    correctIndex = 0,
                    explanation = "Specifying the exact topic, beginner level, and concrete example produces clear, focused help."
                )
            )
        ),

        // COMPUTERS
        Lesson(
            id = "comp_1",
            subjectId = "computers",
            order = 1,
            title = "Digital & Online Safety: Passwords, OTPs, and Scams",
            summary = "Protect your phone, bank account, and family photos using simple everyday security habits.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 6,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.SENIOR_CITIZENS, AudienceGroup.ADULTS, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.SENIOR_CITIZENS to "Never feel rushed by scary phone calls—legitimate banks never demand urgent OTPs over the phone.",
                AudienceGroup.CHILDREN to "Ask a parent or teacher before downloading unknown apps or clicking prize pop-ups.",
                AudienceGroup.ALL_AGES to "A few calm habits block 99% of common online scams."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Guard Your OTPs and PINs Like House Keys",
                    explanation = "An OTP (One-Time Password) proves YOU approved an action. Anyone asking you to read out an OTP or install a 'screen-share support app' is trying to take control.",
                    realWorldExample = "Even if someone claims to be from your bank or electricity office, hang up and dial the official number printed on your bill or card."
                ),
                LessonSection(
                    heading = "Strong, Memorable Passphrases",
                    explanation = "Avoid '123456' or your birthday. Combine three unrelated words and a number—like 'MangoRiver!48'—so it's easy to recall and hard to guess.",
                    realWorldExample = "Turn on 2-step verification on your email account so a thief cannot enter with just a password."
                )
            ),
            keyTakeaways = listOf(
                "Never share OTPs, UPI PINs, or passwords with anyone.",
                "Pause before clicking urgent links promising prizes or threatening account blocks.",
                "Use unique passphrases and keep device updates on."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "comp_1_q1",
                    prompt = "Which password is safest and easiest to remember?",
                    options = listOf(
                        "12345678",
                        "BlueTrain#72Garden",
                        "password"
                    ),
                    correctIndex = 1,
                    explanation = "Combining multiple unrelated words with symbols and numbers creates a strong passphrase that is tough for attackers to crack."
                )
            ),
            isPopularCourse = true
        ),
        Lesson(
            id = "comp_2",
            subjectId = "computers",
            order = 2,
            title = "Files, Folders & Cloud Backups Made Easy",
            summary = "Organize documents cleanly so important certificates and photos never get lost.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 6,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.SENIOR_CITIZENS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Think of folders like labeled drawers in a study cabinet—one drawer for School, one for Bills, one for Photos."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Naming Files Clearly",
                    explanation = "Instead of leaving files named 'IMG_2049.pdf', rename them '2026_Electricity_Bill.pdf' or 'Resume_Ananya.pdf' so search finds them in one second.",
                    realWorldExample = "Keep important IDs and school certificates backed up in encrypted cloud storage as well as on your device."
                )
            ),
            keyTakeaways = listOf(
                "Clear file names save hours of searching.",
                "Keeping two copies (device + trusted cloud backup) protects memories and records."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "comp_2_q1",
                    prompt = "Why is naming a file 'Math_Notes_Ch1.pdf' better than 'Document1.pdf'?",
                    options = listOf(
                        "It makes the screen brighter",
                        "You can find it instantly later by searching",
                        "It deletes old viruses"
                    ),
                    correctIndex = 1,
                    explanation = "Descriptive filenames make browsing and searching effortless months later."
                )
            )
        ),

        // MATHEMATICS
        Lesson(
            id = "math_1",
            subjectId = "mathematics",
            order = 1,
            title = "Percentages Without Memorizing Formulas",
            summary = "Calculate discounts, tax, exam marks, and interest mentally using simple 10% and 1% building blocks.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "'Percent' literally means 'per 100'—just like 100 paise make 1 rupee!",
                AudienceGroup.ALL_AGES to "Once you can find 10% by shifting one decimal place, you can solve almost any everyday percentage."
            ),
            sections = listOf(
                LessonSection(
                    heading = "The 10% Trick",
                    explanation = "To find 10% of any number, divide by 10 (just drop the last zero or shift the decimal left one step). 10% of 450 is 45. Need 20%? Double 45 to get 90!",
                    realWorldExample = "A Rs. 600 jacket with 15% off: 10% is 60, half of that (5%) is 30. Together 15% = 90, so you pay 600 - 90 = Rs. 510."
                )
            ),
            keyTakeaways = listOf(
                "Percent means out of 100.",
                "Find 10% first, then halve for 5% or double for 20%."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "math_1_q1",
                    prompt = "What is 15% of 200?",
                    options = listOf("20", "30", "40"),
                    correctIndex = 1,
                    explanation = "10% of 200 is 20, and 5% is half of 20 (which is 10). 20 + 10 = 30!"
                )
            )
        ),
        Lesson(
            id = "math_2",
            subjectId = "mathematics",
            order = 2,
            title = "Fractions, Ratios & Proportions in Daily Life",
            summary = "Scale cooking recipes, split bills fairly, and understand speed or maps with confidence.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Ratios simply compare two quantities side by side—like 2 cups of water for every 1 cup of rice."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Scaling Up or Down",
                    explanation = "If a recipe for 2 people needs 1.5 cups of flour, for 6 people (3 times more people) multiply by 3 to get 4.5 cups.",
                    realWorldExample = "Maps, paint mixing, and dosage measurements all keep the same ratio as sizes change."
                )
            ),
            keyTakeaways = listOf(
                "Multiply or divide both sides of a ratio by the same number to keep balance."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "math_2_q1",
                    prompt = "A lemonade recipe uses 2 lemons for 4 glasses. How many lemons do you need for 12 glasses?",
                    options = listOf("4 lemons", "6 lemons", "8 lemons"),
                    correctIndex = 1,
                    explanation = "12 glasses is 3 times 4 glasses, so multiply 2 lemons by 3 = 6 lemons."
                )
            )
        ),

        // SCIENCE
        Lesson(
            id = "sci_1",
            subjectId = "science",
            order = 1,
            title = "How Electricity Lights Up Your Home",
            summary = "Understand current, circuits, conductors, and safe home electrical habits clearly.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Imagine tiny electric marbles marching around a closed loop track—when you flip a switch, you open or close the bridge!",
                AudienceGroup.ALL_AGES to "Closed loops carry current safely inside insulated wires."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Closed Circuits & Conductors",
                    explanation = "Electricity only flows when there is a complete path from source to bulb and back. Metals like copper let electricity pass easily (conductors), while rubber and plastic block it (insulators) to keep hands safe.",
                    realWorldExample = "That is why copper sits inside a charger cable while flexible plastic wraps the outside."
                )
            ),
            keyTakeaways = listOf(
                "Current needs a closed loop (circuit) to flow.",
                "Conductors carry electricity; insulators protect us from shocks."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "sci_1_q1",
                    prompt = "Why are electrical wires wrapped in plastic or rubber?",
                    options = listOf(
                        "Plastic is an insulator that keeps electricity safely inside the wire",
                        "Plastic makes electricity taste sweet",
                        "Rubber increases voltage"
                    ),
                    correctIndex = 0,
                    explanation = "Insulators like plastic and rubber block electric flow, protecting people from accidental shock."
                )
            )
        ),
        Lesson(
            id = "sci_2",
            subjectId = "science",
            order = 2,
            title = "The Water Cycle & Why Rain Happens",
            summary = "Follow a drop of ocean water as it becomes cloud vapor, mountain rain, and river flow.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 6,
            recommendedAudiences = listOf(AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS, AudienceGroup.ALL_AGES),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Watch steam rise from a warm pan and form droplets on a cool lid—that's the water cycle right in your kitchen!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Evaporation, Condensation, Precipitation",
                    explanation = "Sunlight warms ocean and river water into invisible vapor (evaporation). High in the cool sky, vapor turns back into tiny droplets forming clouds (condensation), then falls as rain or snow (precipitation).",
                    realWorldExample = "Water droplets forming on the outside of an ice-cold glass in summer are condensation from humid air."
                )
            ),
            keyTakeaways = listOf(
                "Sun energy drives evaporation; cool upper air triggers condensation into clouds."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "sci_2_q1",
                    prompt = "When water vapor cools high in the sky to form clouds, what is that step called?",
                    options = listOf("Condensation", "Evaporation", "Magnetism"),
                    correctIndex = 0,
                    explanation = "Condensation turns invisible water vapor back into liquid droplets or ice crystals forming clouds."
                )
            )
        ),

        // ENGLISH
        Lesson(
            id = "eng_1",
            subjectId = "english",
            order = 1,
            title = "Everyday English Conversations & Polite Requests",
            summary = "Speak naturally at school, clinics, shops, and workplaces using friendly phrasing.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 6,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Clear, polite short sentences beat complicated big words every single time."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Polite Magic Words: Could, Would, Please",
                    explanation = "Instead of sounding demanding ('Give me the receipt'), add 'Could you please' or 'Would you mind'. It immediately sounds warm and respectful.",
                    realWorldExample = "'Excuse me, could you please guide me to platform 3?' or 'Could you repeat that slowly, please?'"
                )
            ),
            keyTakeaways = listOf(
                "Use 'Could you please...' for kind, natural requests.",
                "Asking someone to speak slowly shows confidence, not weakness."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "eng_1_q1",
                    prompt = "Which sentence sounds polite and clear when asking for directions?",
                    options = listOf(
                        "Tell me bus stop now.",
                        "Excuse me, could you please tell me where the bus stop is?",
                        "Bus stop where."
                    ),
                    correctIndex = 1,
                    explanation = "Starting with 'Excuse me' and 'Could you please' is courteous and universally understood."
                )
            ),
            isPopularCourse = true
        ),
        Lesson(
            id = "eng_2",
            subjectId = "english",
            order = 2,
            title = "Writing Clear Emails & Messages Without Stress",
            summary = "Structure crisp messages with a clear subject line, main point first, and polite sign-off.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.COLLEGE_STUDENTS to "Great for emailing professors, internship mentors, or scholarship desks."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Subject + Purpose + Action",
                    explanation = "Busy readers scan quickly. State your topic in the subject line ('Leave Request: Nov 20'), say hello, give the main point in 2 sentences, and end cleanly.",
                    realWorldExample = "'Subject: Scholarship Form Question — Dear Sir/Madam, Could you confirm the submission deadline? Thank you, Rohan.'"
                )
            ),
            keyTakeaways = listOf(
                "Put the purpose in the first two lines.",
                "Always review names and attachments before pressing Send."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "eng_2_q1",
                    prompt = "What makes an email subject line helpful?",
                    options = listOf(
                        "Leaving it completely blank",
                        "Clearly stating the topic and date or action needed",
                        "Writing 'HELLO' in all capital letters"
                    ),
                    correctIndex = 1,
                    explanation = "A concise, informative subject line helps the reader understand priority right away."
                )
            )
        ),

        // INDIAN LANGUAGES
        Lesson(
            id = "ind_1",
            subjectId = "indian_languages",
            order = 1,
            title = "How Indian Scripts Work: Phonetic Beauty",
            summary = "Discover why Devanagari, Odia, Bengali, Tamil, Telugu, and Gurmukhi match spoken sounds so faithfully.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Try switching Smart Life's language selector to see real scripts in action across India!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "One Sound, One Symbol (Abugida)",
                    explanation = "Unlike English where 'tough' and 'though' sound completely different despite similar spelling, most Indian Brahmi-family scripts write exactly what you pronounce. Every consonant carries an inherent 'a' sound unless modified by a vowel mark (matra).",
                    realWorldExample = "In Hindi क + आ = का (ka + aa = kaa); in Odia କ + ଆ = କା; in Bengali ক + আ = কা."
                )
            ),
            keyTakeaways = listOf(
                "Most Indian scripts follow systematic phonetic sound tables (Vowels first, Consonants by mouth position).",
                "Learning one Indian script makes picking up neighboring scripts much easier."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ind_1_q1",
                    prompt = "Why are most Indian scripts considered phonetic?",
                    options = listOf(
                        "Words are written consistently to match how they sound",
                        "They contain no vowels",
                        "They only exist in audio"
                    ),
                    correctIndex = 0,
                    explanation = "Symbols map systematically to throat, palate, and lip sounds, making reading predictable once you learn the letters."
                )
            )
        ),

        // HISTORY
        Lesson(
            id = "hist_1",
            subjectId = "history",
            order = 1,
            title = "How Ancient River Civilizations Built Cities",
            summary = "Explore the Indus Valley, Mesopotamia, and Nile civilizations—granaries, drainage, and trade.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Over 4,500 years ago, children in Harappa played with clay toy carts while engineers built brick street drains!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Why Early Cities Grew Beside Rivers",
                    explanation = "Rivers brought fresh drinking water, fertile soil after floods for farming, and natural water highways for trading grain and pottery.",
                    realWorldExample = "Indus Valley cities like Mohenjo-daro and Dholavira featured straight grid streets, standardized bricks, and covered drainage systems."
                )
            ),
            keyTakeaways = listOf(
                "Rivers supported farming surpluses, which allowed specialized crafts and town planning.",
                "Indus Valley urban sanitation was ahead of its time."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "hist_1_q1",
                    prompt = "Why did major ancient civilizations develop along river valleys?",
                    options = listOf(
                        "Fertile soil, water for crops, and easy boat transport",
                        "Rivers made Wi-Fi faster",
                        "Mountains had too much sunlight"
                    ),
                    correctIndex = 0,
                    explanation = "Reliable water and fertile river silt allowed stable agriculture and growing communities."
                )
            )
        )
    )
}
