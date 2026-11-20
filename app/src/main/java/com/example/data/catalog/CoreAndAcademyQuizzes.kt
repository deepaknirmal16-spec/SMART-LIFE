package com.example.data.catalog

import com.example.model.Lesson
import com.example.model.QuizQuestion

object CoreAndAcademyQuizzes {
    fun enrich(lesson: Lesson): Lesson {
        val extra = extrasByLessonId[lesson.id] ?: return lesson
        val combined = (lesson.quiz + extra).take(5)
        return lesson.copy(quiz = combined)
    }

    private fun q(
        id: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) = QuizQuestion(id = id, prompt = prompt, options = options, correctIndex = correctIndex, explanation = explanation)

    private val extrasByLessonId: Map<String, List<QuizQuestion>> = mapOf(
        "ai_1" to listOf(
            q("ai_1_q2", "How does Machine Learning differ from traditional rule-based software?", listOf("It learns patterns from many labeled examples rather than fixed if/else rules", "It runs without electricity", "It requires human handwriting on every chip"), 0, "Machine learning adjusts internal patterns from examples instead of relying solely on hand-coded rules."),
            q("ai_1_q3", "How does an AI language model build its sentences?", listOf("By predicting likely next words/tokens based on learned patterns", "By searching your personal wallet", "By asking neighbors"), 0, "Language models predict probable sequences of words, which is why human fact-checking still matters."),
            q("ai_1_q4", "Which everyday smartphone tool uses AI pattern recognition?", listOf("Voice-to-text typing in Hindi, Odia, or English", "A solid wooden ruler", "A glass cup"), 0, "Speech recognition models turn sound waves into typed words across languages."),
            q("ai_1_q5", "Why should you review AI-generated exam notes alongside a textbook?", listOf("Because fluent AI wording can still contain factual mistakes", "Because textbooks hate learning", "To double memory usage"), 0, "Cross-checking guarantees you build knowledge on verified facts.")
        ),
        "ai_2" to listOf(
            q("ai_2_q2", "Which 4 elements make the structured learning prompt formula?", listOf("Role, Goal, Level, and Language", "Font, Color, Size, and Price", "Monday, Tuesday, Water, Sky"), 0, "Specifying Role, Goal, Level, and Language focuses explanations to fit you."),
            q("ai_2_q3", "Why mention your age or skill stage (e.g., 'explain to a 12-year-old') in a prompt?", listOf("So the tutor chooses familiar analogies instead of jargon", "To erase grammar", "To shorten screen battery"), 0, "Audience framing adapts vocabulary and examples to your exact stage."),
            q("ai_2_q4", "What follow-up request turns passive reading into active learning?", listOf("'Give me 3 practice questions to test my understanding'", "'Stop explaining forever'", "'Repeat my name 50 times'"), 0, "Practicing questions confirms you can apply the concept independently."),
            q("ai_2_q5", "If an AI answer is too long or confusing, what is the best next prompt?", listOf("'Explain that same idea in 4 bullet points with an everyday kitchen analogy'", "Close learning permanently", "Type random letters"), 0, "Refining length and requesting concrete analogies quickly clarifies confusing concepts.")
        ),
        "comp_1" to listOf(
            q("comp_1_q2", "What should you do if a caller claims your UPI or bank wallet is blocked and asks you to install a remote screen-sharing app?", listOf("Hang up immediately—never install remote control apps for strangers", "Install it quickly", "Read out your ATM PIN"), 0, "Scammers use screen-sharing apps to watch OTPs and drain accounts."),
            q("comp_1_q3", "Why turn on 2-step verification (2FA) on your email account?", listOf("So a thief cannot enter with only a stolen password", "To delete old emails", "To slow Wi-Fi"), 0, "Two-step verification requires a second proof beyond just the password."),
            q("comp_1_q4", "What is a common warning sign of a phishing SMS or email?", listOf("Urgent threats ('Account closes in 1 hour!') paired with an unfamiliar clickable link", "A calm textbook chapter", "Your saved calculator history"), 0, "Urgency + suspicious short links try to panic users into typing credentials."),
            q("comp_1_q5", "If unsure whether a bank alert is genuine, how should you verify it?", listOf("Open the official banking app directly or call the helpline printed on your card", "Click the SMS link right away", "Share your OTP with friends"), 0, "Independent verification through official channels defeats fake caller IDs and SMS spoofing.")
        ),
        "comp_2" to listOf(
            q("comp_2_q2", "Why organize documents into topic folders like 'School', 'Health', and 'Bills'?", listOf("To locate any record calmly in seconds without endless scrolling", "To shrink paper size", "To turn off notifications"), 0, "Clean folder hierarchies work like labeled drawers in a cabinet."),
            q("comp_2_q3", "What does keeping a cloud backup protect against?", listOf("Losing irreplaceable photos or certificates if a phone is lost or broken", "Forgetting how to breathe", "Screen scratches"), 0, "A second copy off-device protects vital memories and IDs from hardware failure."),
            q("comp_2_q4", "Which file name helps most one year later?", listOf("2026_05_Science_Assignment_Final.pdf", "doc_new_final_123.pdf", "IMG_0091.pdf"), 0, "Date + topic + status makes searching effortless months later."),
            q("comp_2_q5", "What file format is best for sharing a clean resume or certificate that keeps layout unchanged on every screen?", listOf("PDF (.pdf)", "Raw sound file (.wav)", "Temporary shortcut"), 0, "PDF preserves fonts, margins, and seals consistently across phones and computers.")
        ),
        "math_1" to listOf(
            q("math_1_q2", "How do you quickly find 10% of 350 mentally?", listOf("Shift one decimal place left -> 35", "Divide by 2 -> 175", "Multiply by 10 -> 3,500"), 0, "10% equals dividing by 10, which turns 350 into 35."),
            q("math_1_q3", "A Rs. 500 shirt has a 20% discount. How much money do you save?", listOf("Rs. 100", "Rs. 50", "Rs. 200"), 0, "10% of 500 is 50, so 20% is double that: Rs. 100 savings."),
            q("math_1_q4", "What fraction is equivalent to 50%?", listOf("1/2 (half)", "1/4 (one quarter)", "1/10 (one tenth)"), 0, "50 out of 100 reduces cleanly to 1/2."),
            q("math_1_q5", "If 10% of a bill is Rs. 40, what is 5% of that same bill?", listOf("Rs. 20", "Rs. 80", "Rs. 4"), 0, "5% is always half of 10%, so half of 40 is Rs. 20.")
        ),
        "math_2" to listOf(
            q("math_2_q2", "If 3 notebooks cost Rs. 90, how much do 5 notebooks cost at the same rate?", listOf("Rs. 150", "Rs. 120", "Rs. 180"), 0, "One notebook costs 90 ÷ 3 = Rs. 30, so 5 × 30 = Rs. 150."),
            q("math_2_q3", "Which ratio is equivalent to 2 : 3?", listOf("6 : 9", "4 : 9", "2 : 6"), 0, "Multiplying both parts of 2 : 3 by 3 preserves the ratio: 6 : 9."),
            q("math_2_q4", "A bus travels 120 km in 2 hours at steady speed. How far does it travel in 5 hours?", listOf("300 km", "240 km", "180 km"), 0, "Speed = 60 km/h, so 60 × 5 = 300 km."),
            q("math_2_q5", "How do you simplify the fraction 6/8 to simplest form?", listOf("Divide top and bottom by 2 -> 3/4", "Subtract 2 -> 4/6", "Multiply by 2 -> 12/16"), 0, "Dividing numerator and denominator by their common factor 2 gives 3/4.")
        ),
        "sci_1" to listOf(
            q("sci_1_q2", "What happens to a simple bulb circuit when you flip a wall switch OFF?", listOf("It opens a tiny gap in the loop, stopping current flow immediately", "The copper turns into wood", "Voltage doubles"), 0, "Current requires an unbroken closed loop; opening a switch breaks the path."),
            q("sci_1_q3", "Which material is a good electrical conductor commonly used inside home wiring?", listOf("Copper", "Dry wood", "Rubber"), 0, "Metals like copper allow electric charges to move freely."),
            q("sci_1_q4", "Why must you NEVER touch electrical switches or plugs with wet hands?", listOf("Impure water conducts electricity, creating shock danger", "Water stops bulbs forever", "Switches dissolve"), 0, "Moisture lowers skin resistance and can allow dangerous current flow."),
            q("sci_1_q5", "Name the three essential parts of a working flashlight circuit:", listOf("Power source (battery), conductive wire path, and load (bulb/LED)", "Magnet, glue, and paper", "Glass, sand, and shadow"), 0, "Current flows from battery through wires and LED and returns to the battery.")
        ),
        "sci_2" to listOf(
            q("sci_2_q2", "What drives ocean and lake water to rise into the sky as invisible vapor?", listOf("Heat energy from the Sun (evaporation)", "Tree roots pushing air down", "Moonlight magnets"), 0, "Solar heat turns surface liquid water into rising water vapor."),
            q("sci_2_q3", "When cloud droplets become too heavy to stay floating in updrafts, what happens?", listOf("Precipitation (rain, snow, or hail falls back to Earth)", "Oceans freeze completely", "Clouds vanish into metal"), 0, "Gravity pulls heavy droplets down as precipitation."),
            q("sci_2_q4", "What happens to rainwater soaking gently into soil and forest floors?", listOf("It recharges underground aquifers and feeds springs and wells", "It disappears from Earth permanently", "It turns to plastic"), 0, "Soil and vegetation slow runoff so water refills precious groundwater."),
            q("sci_2_q5", "Why do coastal towns often feel more humid than dry inland deserts?", listOf("Continuous evaporation from nearby warm oceans adds water vapor to air", "Clouds avoid beaches", "Salt stops sunlight"), 0, "Nearby oceans supply abundant atmospheric moisture.")
        ),
        "eng_1" to listOf(
            q("eng_1_q2", "Which reply is warmest when thanking a shopkeeper who helped you?", listOf("Thank you very much for your help!", "Done.", "Okay go."), 0, "Adding 'very much for your help' sounds genuinely appreciative."),
            q("eng_1_q3", "How can you politely interrupt someone at a help desk?", listOf("Excuse me, may I ask a quick question?", "Hey listen!", "Speak louder now!"), 0, "'Excuse me, may I ask...' shows respect for the listener's attention."),
            q("eng_1_q4", "Choose the clearest request at a pharmacy:", listOf("Could you please explain how often to take this medicine?", "Medicine how?", "Tell fast."), 0, "'Could you please explain...' makes the exact question clear and polite."),
            q("eng_1_q5", "When someone says 'Thank you for waiting', what is a natural reply?", listOf("You're welcome! / No problem at all.", "Never mind bad.", "Goodbye forever."), 0, "'You're welcome' or 'No problem' keeps conversation friendly.")
        ),
        "eng_2" to listOf(
            q("eng_2_q2", "Where should the main request appear inside a short professional email?", listOf("Right inside the first 1–2 sentences after a brief greeting", "Buried on line 40", "Nowhere"), 0, "Putting the purpose first respects busy readers' time."),
            q("eng_2_q3", "Which sign-off fits a formal email to a teacher or hiring manager?", listOf("Sincerely / Best regards, [Your Name]", "Yo, bye!", "Sent nothing"), 0, "'Best regards' or 'Sincerely' followed by your name closes politely."),
            q("eng_2_q4", "What quick 10-second check prevents the most common email mistake?", listOf("Checking that mentioned files are attached and the recipient's name is spelled right", "Writing in ALL CAPS", "Deleting the subject"), 0, "Missing attachments and misspelled names are easy to catch with one quick scan."),
            q("eng_2_q5", "Why avoid writing entire emails in ALL CAPITAL LETTERS?", listOf("All-caps text feels like shouting and is harder to read", "Computers cannot print capitals", "Caps erase spaces"), 0, "Normal sentence case is calmer, friendlier, and easier to scan.")
        ),
        "ind_1" to listOf(
            q("ind_1_q2", "In Devanagari, Odia, Bengali, and Telugu scripts, what does a consonant carry by default unless modified?", listOf("An inherent short 'a' vowel sound", "Silent punctuation", "A number 9"), 0, "Brahmi-derived abugida scripts pair each base consonant with an inherent 'a' vowel."),
            q("ind_1_q3", "What is a 'matra' (vowel sign) used for in Indian scripts?", listOf("Modifying a consonant's default vowel sound (e.g., ka -> ki or kaa)", "Deleting sentences", "Drawing borders"), 0, "Vowel marks attach cleanly above, below, or beside consonants to shift the vowel sound."),
            q("ind_1_q4", "How are consonants typically ordered in classic Indian varnmaala charts?", listOf("By where the sound forms in the mouth (throat, palate, retroflex, teeth, lips)", "Randomly by word frequency", "From longest stroke to shortest"), 0, "Indian linguists arranged letters scientifically by vocal articulation!"),
            q("ind_1_q5", "Why is it helpful to switch SMART LIFE's language selector when practicing another Indian language?", listOf("Seeing real native script labels connects spoken vocabulary to visual reading", "It hides all courses", "It locks the keyboard"), 0, "Everyday UI familiarity builds quick sight-recognition of native scripts.")
        ),
        "hist_1" to listOf(
            q("hist_1_q2", "What common engineering strength stood out in Mohenjo-daro and Dholavira?", listOf("Straight street grids, baked bricks, public baths, and covered drains", "Petrol highways", "Plastic pipelines"), 0, "Indus Valley cities planned water supply and urban sanitation thousands of years ago."),
            q("hist_1_q3", "How did granaries help ancient river settlements survive bad harvests?", listOf("By storing surplus grain safely for dry seasons or floods", "By turning grain into bronze", "By floating houses"), 0, "Grain storage stabilized food supplies and supported non-farming artisans."),
            q("hist_1_q4", "What evidence shows Indus Valley merchants traded across long distances?", listOf("Standardized stone weights and carved seals found as far away as Mesopotamia", "Paper credit cards", "Steam locomotives"), 0, "Matching seals and uniform weights prove organized regional and maritime commerce."),
            q("hist_1_q5", "What happens when a river deposits rich silt across floodplains?", listOf("Soil becomes far more fertile for growing wheat, barley, and rice", "All crops stop growing", "Ocean salinity rises"), 0, "Annual silt replenished soil nutrients naturally for early farmers.")
        ),
        "geo_1" to listOf(
            q("geo_1_q2", "Why does land warm up faster than deep oceans under the same summer sun?", listOf("Soil/rock heats quickly near the surface while water circulates and stores more heat", "Oceans block gravity", "Clouds freeze sand"), 0, "Water has high heat capacity and mixes heat downward, creating thermal contrasts with land."),
            q("geo_1_q3", "What happens as warm moist monsoon winds are forced upward over mountain slopes?", listOf("They cool, condense into clouds, and drop heavy rain on the windward side", "They turn into lava", "Sunlight stops"), 0, "Orographic lift cools humid air rapidly, producing abundant coastal rainfall."),
            q("geo_1_q4", "Why do farmers time major sowing schedules closely around monsoon arrival?", listOf("Seasonal rains supply moisture for germination, ponds, and irrigation canals", "Because tractors need ice", "Crops dislike rain"), 0, "Timely monsoon rain directly sustains rain-fed agriculture and reservoirs."),
            q("geo_1_q5", "What causes Earth's four seasons across the year?", listOf("Earth's tilted axis (~23.5°) as it orbits the Sun", "Earth moving into another galaxy every June", "Oceans changing shape"), 0, "Axial tilt changes sunlight angle and day length across hemispheres through the year.")
        ),
        "bus_1" to listOf(
            q("bus_1_q2", "What turns an idea into a genuine business?", listOf("Solving a real customer problem at a price people willingly pay above costs", "Printing business cards only", "Copying a logo"), 0, "Customer value + sustainable margins form the core of every lasting venture."),
            q("bus_1_q3", "Why do repeat customers lower marketing effort dramatically?", listOf("Satisfied customers come back and recommend you to friends for free", "They never pay", "They hide your shop"), 0, "Word-of-mouth trust from happy buyers is the healthiest growth engine."),
            q("bus_1_q4", "If revenue is Rs. 5,000 and expenses are Rs. 5,200, what is the financial result?", listOf("A loss of Rs. 200", "A profit of Rs. 5,000", "Break-even"), 0, "When total expenses exceed revenue, the venture operates at a loss."),
            q("bus_1_q5", "Which habit helps small shopkeepers catch hidden leaks early?", listOf("Recording even tiny daily costs like delivery fuel, bags, and spoilage", "Ignoring electricity bills", "Mixing personal cash"), 0, "Small overlooked expenses quietly erase thin profit margins unless tracked.")
        ),
        "car_1" to listOf(
            q("car_1_q2", "How long does a busy recruiter typically scan a first-page resume initially?", listOf("Around 15–30 seconds—so clean headings and bullet impact matter", "4 hours", "Only the last page"), 0, "Scannable formatting and measurable bullet points make your strengths shine immediately."),
            q("car_1_q3", "Can school projects, club coordination, or volunteering go on a fresher's resume?", listOf("Yes—as long as you explain clearly what problem you solved and the result", "No, leave the page empty", "Only hobbies like watching TV"), 0, "Demonstrated initiative in projects or volunteering shows real reliability and skill."),
            q("car_1_q4", "In the STAR interview method, what does the 'A' stand for?", listOf("Action—the specific steps YOU took to solve the task", "Argument", "Accident"), 0, "Interviewers want to hear clearly what action you personally performed."),
            q("car_1_q5", "What is a smart question to ask an interviewer at the end of an interview?", listOf("'What would success look like in the first 90 days in this role?'", "'When do holidays start on day one?'", "Say nothing and walk out"), 0, "Thoughtful questions prove genuine curiosity about contributing well.")
        ),
        "fin_1" to listOf(
            q("fin_1_q2", "Under the 50-30-20 guideline, which item is an essential 'Need'?", listOf("Groceries, rent, basic utilities, and children's school fees", "Impulse flash-sale gadgets", "Weekly luxury dining"), 0, "Needs cover essentials required for safe daily living and livelihood."),
            q("fin_1_q3", "How many months of essential expenses is a calm starter Emergency Fund goal?", listOf("3 to 6 months of essential household costs", "Zero rupees", "100 years"), 0, "3–6 months of essentials cushions medical surprises or brief income gaps."),
            q("fin_1_q4", "What does 'paying yourself first' mean on payday?", listOf("Moving your planned savings amount into a separate account before casual spending begins", "Buying gifts on credit", "Skipping rent"), 0, "Automating or prioritizing savings first ensures goals don't wait for leftovers."),
            q("fin_1_q5", "Where does an Emergency Fund belong?", listOf("In a safe, easily accessible savings account—not locked in risky bets", "In a friend's unrecorded pocket", "In speculative tips"), 0, "Liquidity and safety matter most when an unexpected emergency strikes tonight.")
        ),
        "fin_2" to listOf(
            q("fin_2_q2", "Why does starting small savings at age 20 beat saving double the monthly amount starting at 40?", listOf("Extra decades let compound returns multiply earlier deposits repeatedly", "Math stops after age 35", "Banks double accounts randomly"), 0, "Time is the exponent in compounding—early years create huge momentum."),
            q("fin_2_q3", "When can compounding work AGAINST your family?", listOf("On unpaid credit card bills or high-interest loans where interest keeps adding to interest", "In a piggy bank", "On free library cards"), 0, "High-interest revolving debt compounds rapidly—paying full statements on time saves thousands."),
            q("fin_2_q4", "If you invest Rs. 1,000 at 10% compounded yearly, how much do you have after 2 years?", listOf("Rs. 1,210 (Rs. 1,100 after Year 1, then +10% of 1,100 = 1,210)", "Rs. 1,020", "Rs. 1,200"), 0, "Year 2 earns 10% on Rs. 1,100 (Rs. 110), reaching Rs. 1,210."),
            q("fin_2_q5", "What is the simple 'Rule of 72' estimate for doubling money?", listOf("Divide 72 by annual interest % (e.g., 72 ÷ 8% ≈ 9 years)", "Multiply age by 2", "Add 72 rupees"), 0, "72 ÷ rate gives a handy mental estimate of years needed for money to double.")
        ),
        "hlth_1" to listOf(
            q("hlth_1_q2", "Which drink is best for steady everyday hydration?", listOf("Plain clean water (plus unsweetened buttermilk or herbal water)", "Three sugary sodas every morning", "Zero fluids"), 0, "Clean water hydrates cells without blood-sugar spikes."),
            q("hlth_1_q3", "Name two everyday vegetarian sources of protein for balanced meals:", listOf("Lentils (dal), chickpeas, beans, paneer, soy, and nuts", "White sugar and soda", "Plain table salt"), 0, "Plant legumes and dairy/eggs/fish repair muscles and support steady energy."),
            q("hlth_1_q4", "Why does 20–30 minutes of brisk walking daily benefit adults and seniors?", listOf("It strengthens heart health, joint mobility, mood, and sleep quality", "It weakens bones", "It removes all sleep"), 0, "Consistent gentle movement supports healthy aging at every stage."),
            q("hlth_1_q5", "How many hours of sleep do most adults need nightly for sharp memory and immunity?", listOf("7 to 9 hours", "2 hours", "18 hours"), 0, "During 7–9 hours of sleep, the brain consolidates learning and restores tissue.")
        ),
        "cook_1" to listOf(
            q("cook_1_q2", "What does the 'claw grip' protect when chopping vegetables?", listOf("Your fingertips—knuckles guide the flat blade safely while fingertips tuck back", "Your shoes", "The frying pan handle"), 0, "Tucking fingertips inward prevents accidental knife nicks."),
            q("cook_1_q3", "What does 'Mise en Place' (prep before lighting the stove) prevent?", listOf("Burnt onions/spices while you hunt through cabinets for salt", "Water boiling", "Washing vegetables"), 0, "Measuring and chopping first keeps cooking calm and prevents kitchen rush."),
            q("cook_1_q4", "How should you safely calm a tiny grease flare in a frying pan?", listOf("Turn off heat and slide a metal lid on to cut oxygen—NEVER pour water on hot oil!", "Splash cold water onto flaming oil", "Blow into oil"), 0, "Water flashes into steam inside hot oil and splashes burning oil; smothering with a lid puts it out safely."),
            q("cook_1_q5", "Why wash chopping boards thoroughly with soap after cutting raw meat before slicing salad?", listOf("To prevent cross-contamination of raw germs onto fresh ready-to-eat veggies", "To dull the knife", "To make salad warm"), 0, "Separate boards or thorough washing prevents foodborne illness.")
        ),
        "crea_1" to listOf(
            q("crea_1_q2", "Why hold a pencil lightly while mapping initial proportions?", listOf("Light sketch lines erase cleanly and let you adjust angles without dark grooves", "Dark lines save paper", "Light pencils have no lead"), 0, "Drawing light construction shapes first keeps drawings flexible and relaxed."),
            q("crea_1_q3", "What everyday kitchen item behaves like a cylinder when sketching?", listOf("A coffee mug, water bottle, or steel tumbler", "A flat sheet of paper", "A triangular slice"), 0, "Seeing cups and bottles as stacked ovals and cylinders makes 3D drawing simple."),
            q("crea_1_q4", "What does adding soft shading on one side of a circle create?", listOf("An illusion of 3D round depth (like a ball or apple)", "Flatness", "Smaller paper"), 0, "Light vs. shadow value gives flat 2D shapes convincing volume."),
            q("crea_1_q5", "How often do helpful daily sketching warm-ups need to last?", listOf("Just 5–10 joyful minutes drawing simple cups, leaves, or hands around you", "12 continuous hours", "Once every five years"), 0, "Short stress-free observation habits train hand-eye coordination fast.")
        ),
        "life_1" to listOf(
            q("life_1_q2", "Before giving or taking any tablet from a medicine strip, what two details must you always verify?", listOf("Expiry date and exact recommended dosage/patient instructions", "Strip color only", "Store sign"), 0, "Expired medicines lose strength or turn unsafe; dosage depends on age and condition."),
            q("life_1_q3", "What is the safest way to clean a minor knee scrape before applying a clean bandage?", listOf("Rinse gently with clean running water and mild soap around the wound", "Rub soil or dirty ash onto the cut", "Seal it unwashed"), 0, "Clean water washes out grit and lowers infection risk gently."),
            q("life_1_q4", "Why learn the national/local emergency helpline numbers for medical, fire, and police aid?", listOf("In sudden emergencies, calling immediately saves precious minutes without panic", "To block incoming calls", "For quiz games only"), 0, "Memorizing emergency numbers lets anyone—including teens and seniors—summon help fast."),
            q("life_1_q5", "If someone chokes and cannot cough, breathe, or speak, what immediate help is needed?", listOf("Call emergency services and perform trained back blows/abdominal thrusts right away", "Tell them to sleep", "Give dry bread"), 0, "Recognising silent airway blockage triggers rapid life-saving aid.")
        )
    )
}
