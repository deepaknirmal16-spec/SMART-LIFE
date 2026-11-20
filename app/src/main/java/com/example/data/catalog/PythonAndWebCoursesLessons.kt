package com.example.data.catalog

import com.example.model.AudienceGroup
import com.example.model.Lesson
import com.example.model.LessonSection
import com.example.model.PracticeExercise
import com.example.model.QuizQuestion
import com.example.model.SkillLevel

object PythonAndWebCoursesLessons {
    val lessons: List<Lesson> = listOf(
        // ==================== 1. PYTHON PROGRAMMING (3 Beginner + 1 Intermediate + 1 Advanced) ====================
        Lesson(
            id = "py_b1",
            subjectId = "programming",
            courseId = "course_python",
            order = 1,
            title = "Python Step 1: Print, Variables & Simple Math",
            summary = "Write your very first Python lines, store numbers and names in variables, and do quick calculations.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Think of print() like a magic megaphone that makes the computer speak on screen!",
                AudienceGroup.SENIOR_CITIZENS to "Python reads almost like plain English—no complicated punctuation needed.",
                AudienceGroup.ALL_AGES to "Variables let your program remember names, scores, and prices cleanly."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Displaying Output with print()",
                    explanation = "Every Python journey starts with print(). Whatever text you put inside quotes appears on the screen immediately.",
                    realWorldExample = "Greeting a student when they open a study app.",
                    codeExample = """
                        name = "Aarav"
                        lessons_done = 3
                        print("Welcome,", name)
                        print("Next lesson number:", lessons_done + 1)
                    """.trimIndent(),
                    codeOutput = "Welcome, Aarav\nNext lesson number: 4"
                ),
                LessonSection(
                    heading = "Variables & Math Operators",
                    explanation = "Use '=' to store a value inside a variable name. You can add (+), subtract (-), multiply (*), and divide (/) right away.",
                    realWorldExample = "Calculating total cost of 3 notebooks at Rs. 40 each.",
                    codeExample = """
                        price = 40
                        qty = 3
                        total = price * qty
                        print("Total:", total)
                    """.trimIndent(),
                    codeOutput = "Total: 120"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "py_b1_ex1",
                    title = "Try It: Pocket Savings Calculator",
                    prompt = "Create two variables: daily_saving = 20 and days = 7. Multiply them to find weekly_saving and print the result.",
                    hint = "Use weekly_saving = daily_saving * days and pass it to print().",
                    sampleSolution = """
                        daily_saving = 20
                        days = 7
                        weekly_saving = daily_saving * days
                        print("Weekly saving:", weekly_saving)
                    """.trimIndent(),
                    explanation = "Storing numbers in clear names makes your math easy to update later if daily_saving changes."
                )
            ),
            keyTakeaways = listOf(
                "print(...) displays messages and values on screen.",
                "Variables store text (strings) or numbers without needing type declarations.",
                "Python uses *, /, +, and - for arithmetic."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "py_b1_q1",
                    prompt = "What does this Python code print?\nx = 5\ny = 3\nprint(x * y)",
                    options = listOf("8", "15", "53"),
                    correctIndex = 1,
                    explanation = "The * operator multiplies 5 and 3, producing 15."
                ),
                QuizQuestion(
                    id = "py_b1_q2",
                    prompt = "Which line correctly stores the text 'Smart Life' in a variable?",
                    options = listOf("app == 'Smart Life'", "app = 'Smart Life'", "'Smart Life' = app"),
                    correctIndex = 1,
                    explanation = "In Python, the variable name always goes on the left of a single '=' sign."
                )
            ),
            isPopularCourse = true
        ),
        Lesson(
            id = "py_b2",
            subjectId = "programming",
            courseId = "course_python",
            order = 2,
            title = "Python Step 2: Strings, User Input & If-Else Decisions",
            summary = "Ask learners questions with input(), format clean replies, and branch program behavior using if/elif/else.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Notice how Python uses 4 spaces of indentation inside an if block to show which lines belong together."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Making Smart Decisions with if / else",
                    explanation = "Your program can check comparisons like >=, <, or ==. If the check is True, the indented code underneath runs.",
                    realWorldExample = "Checking if a quiz score passes 50%.",
                    codeExample = """
                        score = 80
                        if score >= 50:
                            print("Passed! Well done.")
                        else:
                            print("Keep practicing!")
                    """.trimIndent(),
                    codeOutput = "Passed! Well done."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "py_b2_ex1",
                    title = "Try It: Temperature Advice",
                    prompt = "Given temp = 34, print 'Drink water!' if temp > 30, otherwise print 'Pleasant weather.'",
                    hint = "Remember the colon ':' at the end of if temp > 30: and else:",
                    sampleSolution = """
                        temp = 34
                        if temp > 30:
                            print("Drink water!")
                        else:
                            print("Pleasant weather.")
                    """.trimIndent(),
                    explanation = "Because 34 > 30 is True, Python runs the first indented print statement."
                )
            ),
            keyTakeaways = listOf(
                "if / elif / else lets code choose different paths.",
                "Indentation (spaces at the start of a line) defines blocks in Python."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "py_b2_q1",
                    prompt = "What punctuation must appear at the end of an 'if score >= 50' line in Python?",
                    options = listOf("A semicolon (;)", "A colon (:)", "A question mark (?)"),
                    correctIndex = 1,
                    explanation = "Python if, elif, and else headers always end with a colon ':' before the indented block."
                )
            )
        ),
        Lesson(
            id = "py_b3",
            subjectId = "programming",
            courseId = "course_python",
            order = 3,
            title = "Python Step 3: Lists & For Loops",
            summary = "Store collections of items inside a Python list and process every item automatically with a for loop.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "Think of a list like a school backpack holding multiple notebooks in order!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Lists & Repeating with for",
                    explanation = "Square brackets [ ] create a list. A 'for item in items:' loop visits each element from start to finish without copying code.",
                    realWorldExample = "Printing each subject in your daily study plan.",
                    codeExample = """
                        subjects = ["Math", "Python", "English"]
                        for topic in subjects:
                            print("Today's goal:", topic)
                    """.trimIndent(),
                    codeOutput = "Today's goal: Math\nToday's goal: Python\nToday's goal: English"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "py_b3_ex1",
                    title = "Try It: Sum a List of Marks",
                    prompt = "Write a for loop that adds every number in marks = [10, 20, 30] into total = 0 and prints total.",
                    hint = "Inside the loop write: total = total + m",
                    sampleSolution = """
                        marks = [10, 20, 30]
                        total = 0
                        for m in marks:
                            total = total + m
                        print("Total:", total)
                    """.trimIndent(),
                    explanation = "Each pass through the loop adds the next mark into total, ending with 60."
                )
            ),
            keyTakeaways = listOf(
                "Lists hold ordered items inside [ ].",
                "for loops iterate cleanly over every item in a list or range()."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "py_b3_q1",
                    prompt = "How many times will this loop run?\nfor n in [2, 4, 6, 8]:\n    print(n)",
                    options = listOf("2 times", "4 times", "8 times"),
                    correctIndex = 1,
                    explanation = "The list contains 4 elements, so the loop body executes once per element (4 times)."
                )
            )
        ),
        Lesson(
            id = "py_i1",
            subjectId = "programming",
            courseId = "course_python",
            order = 4,
            title = "Python Step 4: Reusable Functions & Dictionaries",
            summary = "Package logic into def functions and look up key-value pairs rapidly with dictionaries.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Functions avoid copy-pasting the same formula in 10 places."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Defining Functions with def & return",
                    explanation = "Use def to name a reusable action that accepts inputs (parameters) and sends back an answer with return.",
                    realWorldExample = "Calculating a 10% discount anywhere in an app.",
                    codeExample = """
                        def apply_discount(price, percent):
                            return price - (price * percent / 100)

                        prices = {"Notebook": 100, "Pen": 20}
                        print("Discounted notebook:", apply_discount(prices["Notebook"], 10))
                    """.trimIndent(),
                    codeOutput = "Discounted notebook: 90.0"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "py_i1_ex1",
                    title = "Try It: Greeting Function",
                    prompt = "Define a function greet(language, name) that prints 'Namaste <name>' if language == 'hi', else 'Hello <name>'.",
                    hint = "Pass two parameters inside def greet(language, name):",
                    sampleSolution = """
                        def greet(language, name):
                            if language == "hi":
                                print("Namaste", name)
                            else:
                                print("Hello", name)
                        greet("hi", "Meera")
                    """.trimIndent(),
                    explanation = "Functions make multilingual greetings reusable across your entire program."
                )
            ),
            keyTakeaways = listOf(
                "def defines reusable functions; return sends a computed result back.",
                "Dictionaries map unique keys (like 'Notebook') to values (100)."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "py_i1_q1",
                    prompt = "What does the 'return' keyword do inside a Python function?",
                    options = listOf(
                        "Deletes the function",
                        "Sends a value back to the code that called the function",
                        "Restarts the computer"
                    ),
                    correctIndex = 1,
                    explanation = "return passes the computed answer back to the caller so it can be printed or stored."
                )
            )
        ),
        Lesson(
            id = "py_a1",
            subjectId = "programming",
            courseId = "course_python",
            order = 5,
            title = "Python Step 5: Safe File I/O & Error Handling (try/except)",
            summary = "Save data permanently to files with context managers and prevent crashes when input or files go wrong.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 11,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.WORKING_PROFESSIONALS to "Using 'with open(...)' guarantees files close automatically even if an error occurs."
            ),
            sections = listOf(
                LessonSection(
                    heading = "try / except & with open()",
                    explanation = "Real-world programs face missing files or bad user numbers. Wrapping risky steps in try/except lets your program recover gracefully.",
                    realWorldExample = "Saving daily study minutes safely to disk.",
                    codeExample = """
                        try:
                            with open("notes.txt", "w", encoding="utf-8") as file:
                                file.write("Learned Python file handling!\n")
                            print("Saved cleanly.")
                        except OSError as err:
                            print("Could not save file:", err)
                    """.trimIndent(),
                    codeOutput = "Saved cleanly."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "py_a1_ex1",
                    title = "Try It: Safe Age Input Parser",
                    prompt = "Write a try/except ValueError block that converts text = 'abc' using int(text) and prints 'Please enter digits only' on failure.",
                    hint = "Put int(text) inside try: and catch ValueError in except:",
                    sampleSolution = """
                        text = "abc"
                        try:
                            age = int(text)
                            print("Age:", age)
                        except ValueError:
                            print("Please enter digits only")
                    """.trimIndent(),
                    explanation = "Catching ValueError prevents a crash and gives the user a helpful message."
                )
            ),
            keyTakeaways = listOf(
                "with open(...) automatically closes files after reading or writing.",
                "Always catch specific exceptions like ValueError or OSError."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "py_a1_q1",
                    prompt = "Why should you use 'with open(...) as f:' instead of just open(...) in Python?",
                    options = listOf(
                        "It automatically closes the file safely when the block finishes",
                        "It skips writing any text",
                        "It turns text into images"
                    ),
                    correctIndex = 0,
                    explanation = "Context managers guarantee the file handle is closed properly, even when exceptions happen."
                )
            )
        ),

        // ==================== 4. HTML AND CSS (3 Beginner + 1 Intermediate + 1 Advanced) ====================
        Lesson(
            id = "html_b1",
            subjectId = "programming",
            courseId = "course_html_css",
            order = 1,
            title = "HTML Step 1: Tags, Headings, Paragraphs & Links",
            summary = "Build your very first webpage using simple HTML tags that every web browser understands.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.CHILDREN to "HTML tags are like labeled containers—<p> wraps a paragraph and <h1> wraps a big headline!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Anatomy of an HTML Element",
                    explanation = "Most HTML tags come in pairs: an opening tag like <h1> and a closing tag like </h1>. Use <a> with href to link to another page.",
                    realWorldExample = "Creating a simple learning welcome card in a browser.",
                    codeExample = """
                        <h1>Welcome to Smart Life</h1>
                        <p>Free coding lessons for every learner.</p>
                        <a href="https://example.org">Start Python</a>
                    """.trimIndent(),
                    codeOutput = "Large bold heading: Welcome to Smart Life\nParagraph text + clickable link 'Start Python'"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "html_b1_ex1",
                    title = "Try It: Mini Intro Card",
                    prompt = "Write an <h2> with your favorite subject and a <p> sentence explaining why you want to learn it.",
                    hint = "Remember to close both </h2> and </p>.",
                    sampleSolution = """
                        <h2>Web Design</h2>
                        <p>I want to build helpful community websites.</p>
                    """.trimIndent(),
                    explanation = "Clear headings (<h1>..<h3>) give structure for both readers and screen readers."
                )
            ),
            keyTakeaways = listOf(
                "<h1>..<h6> define headings; <p> defines paragraphs.",
                "<a href='...'> creates clickable hyperlinks."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "html_b1_q1",
                    prompt = "Which HTML tag creates a clickable hyperlink?",
                    options = listOf("<link-text>", "<a href='...'>", "<p>"),
                    correctIndex = 1,
                    explanation = "The anchor tag <a> with the href attribute creates clickable links on web pages."
                )
            )
        ),
        Lesson(
            id = "html_b2",
            subjectId = "programming",
            courseId = "course_html_css",
            order = 2,
            title = "HTML Step 2: Images, Lists & Semantic Page Structure",
            summary = "Add accessible images with alt text, organize bulleted steps with <ul>/<li>, and structure pages cleanly.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.CHILDREN, AudienceGroup.TEENAGERS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Always write a clear 'alt' description on <img> so blind users with screen readers know what the picture shows."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Lists & Semantic Sections",
                    explanation = "Use <ul> for bulleted lists and <ol> for numbered steps. Wrap page regions in <header>, <main>, and <footer>.",
                    realWorldExample = "Listing 3 steps of a recipe or coding tutorial.",
                    codeExample = """
                        <main>
                          <h2>Daily Study Plan</h2>
                          <ol>
                            <li>Read one lesson</li>
                            <li>Try the coding exercise</li>
                            <li>Complete the quiz</li>
                          </ol>
                          <img src="study.jpg" alt="Student notebook on desk">
                        </main>
                    """.trimIndent(),
                    codeOutput = "Numbered steps 1, 2, 3 inside <main> + accessible image."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "html_b2_ex1",
                    title = "Try It: Accessible Image & List",
                    prompt = "Create a <ul> list of 2 subjects you like and add an <img> tag with a meaningful alt description.",
                    hint = "Use <li> inside <ul>, and set alt='...' on <img>.",
                    sampleSolution = """
                        <ul>
                          <li>Python</li>
                          <li>Science</li>
                        </ul>
                        <img src="books.png" alt="Stack of colorful study books">
                    """.trimIndent(),
                    explanation = "Semantic lists and alt attributes make web pages accessible on phones and screen readers."
                )
            ),
            keyTakeaways = listOf(
                "<ul> = bulleted list; <ol> = numbered list; <li> = list item.",
                "Always provide descriptive alt text on <img> tags."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "html_b2_q1",
                    prompt = "Why is the 'alt' attribute important on an <img> tag?",
                    options = listOf(
                        "It describes the image for screen readers and shows if the image fails to load",
                        "It makes the file bigger",
                        "It turns the image into a video"
                    ),
                    correctIndex = 0,
                    explanation = "alt text is essential for accessibility and graceful fallback when networks are slow."
                )
            )
        ),
        Lesson(
            id = "html_b3",
            subjectId = "programming",
            courseId = "course_html_css",
            order = 3,
            title = "CSS Step 3: Colors, Fonts, Borders & Padding",
            summary = "Style plain HTML into welcoming, readable cards using CSS selectors, spacing, and rounded corners.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Padding adds breathing room inside a card; margin adds space outside between cards."
            ),
            sections = listOf(
                LessonSection(
                    heading = "The CSS Box Model Made Visual",
                    explanation = "Every HTML box has content inside, padding around it, an optional border, and margin separating neighbors. Good padding makes mobile reading comfortable.",
                    realWorldExample = "Styling a study tip card with soft teal accents.",
                    codeExample = """
                        <style>
                          .tip-card {
                            background-color: #ecfdf5;
                            color: #064e3b;
                            padding: 16px;
                            border-radius: 14px;
                            font-family: sans-serif;
                          }
                        </style>
                        <div class="tip-card">Practice 15 minutes daily!</div>
                    """.trimIndent(),
                    codeOutput = "Rounded mint-green card with dark forest text and clean 16px padding."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "html_b3_ex1",
                    title = "Try It: Style a Primary Button",
                    prompt = "Write a CSS rule for .btn giving it background: #0e6d67, color: white, padding: 12px 20px, and border-radius: 10px.",
                    hint = "Class selectors in CSS start with a dot: .btn { ... }",
                    sampleSolution = """
                        .btn {
                          background: #0e6d67;
                          color: #ffffff;
                          padding: 12px 20px;
                          border-radius: 10px;
                          border: none;
                        }
                    """.trimIndent(),
                    explanation = "High color contrast between #0e6d67 and white makes buttons crisp and easy to tap."
                )
            ),
            keyTakeaways = listOf(
                "Padding = space inside the border; Margin = space outside.",
                "Class selectors (.card) let you reuse styles on many elements."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "html_b3_q1",
                    prompt = "Which CSS property adds space INSIDE an element between its text and its border?",
                    options = listOf("margin", "padding", "font-weight"),
                    correctIndex = 1,
                    explanation = "padding adds inner breathing space inside the box, while margin adds outer space."
                )
            )
        ),
        Lesson(
            id = "html_i1",
            subjectId = "programming",
            courseId = "course_html_css",
            order = 4,
            title = "HTML & CSS Step 4: Flexbox & Responsive Design",
            summary = "Align navigation bars and cards smoothly across narrow phones and wide screens with CSS Flexbox.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.ALL_AGES to "Flexbox with flex-wrap: wrap automatically stacks cards neatly on small mobile screens!"
            ),
            sections = listOf(
                LessonSection(
                    heading = "Aligning Items Effortlessly with display: flex",
                    explanation = "Setting display: flex on a container turns its direct children into flexible rows or columns with clean gap spacing.",
                    realWorldExample = "Responsive subject chips wrapping automatically on mobile.",
                    codeExample = """
                        .chip-row {
                          display: flex;
                          flex-wrap: wrap;
                          gap: 10px;
                          align-items: center;
                        }
                    """.trimIndent(),
                    codeOutput = "Items flow side by side and wrap smoothly to new rows on narrow screens."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "html_i1_ex1",
                    title = "Try It: Centered Navbar Row",
                    prompt = "Write a .navbar flex rule that spaces the logo on the left and menu links on the right.",
                    hint = "Use justify-content: space-between; and align-items: center;",
                    sampleSolution = """
                        .navbar {
                          display: flex;
                          justify-content: space-between;
                          align-items: center;
                        }
                    """.trimIndent(),
                    explanation = "justify-content controls horizontal distribution; align-items centers vertically."
                )
            ),
            keyTakeaways = listOf(
                "display: flex + flex-wrap: wrap creates mobile-friendly layouts fast.",
                "Use gap instead of messy margins between flex items."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "html_i1_q1",
                    prompt = "Which Flexbox property lets cards move onto the next line on small mobile screens instead of overflowing?",
                    options = listOf("flex-wrap: wrap", "border-style: solid", "text-align: right"),
                    correctIndex = 0,
                    explanation = "flex-wrap: wrap allows children to wrap cleanly onto multiple lines when width is tight."
                )
            )
        ),
        Lesson(
            id = "html_a1",
            subjectId = "programming",
            courseId = "course_html_css",
            order = 5,
            title = "HTML & CSS Step 5: CSS Grid, Custom Variables & Accessible Forms",
            summary = "Build two-dimensional CSS Grid dashboards, themeable CSS variables, and keyboard-friendly forms.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(
                AudienceGroup.WORKING_PROFESSIONALS to "CSS variables (--token) make light and dark themes trivial to maintain."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Responsive Grid & Accessible Labels",
                    explanation = "CSS Grid's repeat(auto-fit, minmax(220px, 1fr)) builds responsive card grids without writing dozens of media queries. Always pair <label for='id'> with <input id='id'>.",
                    realWorldExample = "Course dashboard adapting from 1 phone column to 3 desktop columns.",
                    codeExample = """
                        :root { --accent: #0e6d67; }
                        .grid {
                          display: grid;
                          grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
                          gap: 16px;
                        }
                    """.trimIndent(),
                    codeOutput = "Fluid multi-column grid adapting automatically to screen width."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "html_a1_ex1",
                    title = "Try It: Accessible Email Input",
                    prompt = "Connect a <label> to an <input type='email'> using matching 'for' and 'id' attributes.",
                    hint = "Set for='user-email' on <label> and id='user-email' on <input>.",
                    sampleSolution = """
                        <label for="user-email">Email Address</label>
                        <input id="user-email" type="email" required>
                    """.trimIndent(),
                    explanation = "Matching for/id lets tapping the label focus the input and helps screen readers announce it."
                )
            ),
            keyTakeaways = listOf(
                "CSS Grid auto-fit handles responsive dashboards cleanly.",
                "Always associate <label for='...'> with every form input."
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "html_a1_q1",
                    prompt = "How do you properly connect an HTML <label> to an <input> for accessibility?",
                    options = listOf(
                        "Match the label's 'for' attribute to the input's 'id'",
                        "Give both a random background color",
                        "Put them on different pages"
                    ),
                    correctIndex = 0,
                    explanation = "Matching 'for' and 'id' creates a programmatic link used by assistive technologies and tap targets."
                )
            )
        ),

        // ==================== 3. JAVASCRIPT ====================
        Lesson(
            id = "js_b1",
            subjectId = "programming",
            courseId = "course_javascript",
            order = 1,
            title = "JavaScript Step 1: let, const & Arrow Functions",
            summary = "Declare variables safely with const/let and write concise reusable functions in JavaScript.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Prefer const by default; use let only when a variable needs to change."),
            sections = listOf(
                LessonSection(
                    heading = "const vs let & Functions",
                    explanation = "Use const for values that won't be reassigned (like a tax rate) and let for counters or scores that update.",
                    realWorldExample = "Computing a greeting and quiz percentage in the browser console.",
                    codeExample = """
                        const appName = "Smart Life";
                        let points = 10;
                        points += 15;
                        const double = (n) => n * 2;
                        console.log(appName, points, double(points));
                    """.trimIndent(),
                    codeOutput = "Smart Life 25 50"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "js_b1_ex1",
                    title = "Try It: Square Function",
                    prompt = "Write a const arrow function square(n) that returns n * n, and log square(6).",
                    hint = "const square = (n) => n * n;",
                    sampleSolution = """
                        const square = (n) => n * n;
                        console.log(square(6));
                    """.trimIndent(),
                    explanation = "Single-expression arrow functions return their value automatically without needing braces."
                )
            ),
            keyTakeaways = listOf("Use const unless reassignment is needed.", "Arrow functions (x) => ... keep callbacks crisp."),
            quiz = listOf(
                QuizQuestion(
                    id = "js_b1_q1",
                    prompt = "When should you use 'let' instead of 'const' in JavaScript?",
                    options = listOf(
                        "When the variable's value will be reassigned later",
                        "Never",
                        "Only for HTML tags"
                    ),
                    correctIndex = 0,
                    explanation = "const prevents accidental reassignment; let is used for values like counters that change."
                )
            )
        ),
        Lesson(
            id = "js_i1",
            subjectId = "programming",
            courseId = "course_javascript",
            order = 2,
            title = "JavaScript Step 2: Arrays (map/filter) & DOM Events",
            summary = "Transform arrays cleanly with .map() and .filter(), and react to button clicks on a page.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to ".filter() keeps matching items; .map() transforms every item into a new shape."),
            sections = listOf(
                LessonSection(
                    heading = "Transforming Data with map & filter",
                    explanation = "Instead of mutating arrays in place, filter() selects matching items and map() builds formatted views.",
                    realWorldExample = "Filtering completed courses and rendering badges.",
                    codeExample = """
                        const lessons = [
                          { title: "HTML", done: true },
                          { title: "CSS", done: false }
                        ];
                        const completed = lessons.filter(l => l.done).map(l => l.title);
                        console.log(completed);
                    """.trimIndent(),
                    codeOutput = "[\"HTML\"]"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "js_i1_ex1",
                    title = "Try It: Filter Passing Scores",
                    prompt = "Given scores = [40, 75, 90, 30], use .filter() to keep only scores >= 50.",
                    hint = "scores.filter(s => s >= 50)",
                    sampleSolution = "const passing = [40, 75, 90, 30].filter(s => s >= 50);",
                    explanation = "filter() returns a brand new array [75, 90] without changing the original list."
                )
            ),
            keyTakeaways = listOf(".filter() selects items matching a true/false rule.", ".map() transforms each item into a new array."),
            quiz = listOf(
                QuizQuestion(
                    id = "js_i1_q1",
                    prompt = "What does [1, 2, 3].map(n => n * 10) return?",
                    options = listOf("[10, 20, 30]", "60", "[1, 2, 3]"),
                    correctIndex = 0,
                    explanation = "map() applies the arrow function to every element, returning a new array [10, 20, 30]."
                )
            )
        ),
        Lesson(
            id = "js_a1",
            subjectId = "programming",
            courseId = "course_javascript",
            order = 3,
            title = "JavaScript Step 3: Async/Await & Fetch API",
            summary = "Load live data from web APIs cleanly using async/await and try/catch error handling.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "Always check response.ok because fetch() only rejects on network loss, not HTTP 404/500."),
            sections = listOf(
                LessonSection(
                    heading = "Asynchronous Network Requests",
                    explanation = "Network requests take time. Marking a function async lets you await fetch() cleanly without freezing the user interface.",
                    realWorldExample = "Fetching a daily quote or dictionary definition.",
                    codeExample = """
                        async function fetchLesson(url) {
                          try {
                            const response = await fetch(url);
                            if (!response.ok) throw new Error("HTTP " + response.status);
                            return await response.json();
                          } catch (error) {
                            console.error("Failed to load:", error.message);
                          }
                        }
                    """.trimIndent(),
                    codeOutput = "Returns parsed JSON object or logs clean fallback error."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "js_a1_ex1",
                    title = "Try It: Guard Bad Responses",
                    prompt = "Explain in one line of code how to throw an error inside an async fetch function when response.ok is false.",
                    hint = "Use if (!response.ok) { throw new Error(...); }",
                    sampleSolution = "if (!response.ok) throw new Error(`HTTP error ${'$'}{response.status}`);",
                    explanation = "Checking response.ok ensures 404 or 500 server responses jump straight into your catch block."
                )
            ),
            keyTakeaways = listOf("await pauses only the async function, never the UI thread.", "Wrap await calls in try/catch."),
            quiz = listOf(
                QuizQuestion(
                    id = "js_a1_q1",
                    prompt = "Why do we wrap 'await fetch(...)' inside try/catch?",
                    options = listOf(
                        "To handle offline networks or HTTP errors gracefully without crashing",
                        "To turn JavaScript into Python",
                        "To disable CSS styles"
                    ),
                    correctIndex = 0,
                    explanation = "try/catch lets your app show a friendly retry message when networks fail."
                )
            )
        ),

        // ==================== 9. WEB DEVELOPMENT ====================
        Lesson(
            id = "web_b1",
            subjectId = "programming",
            courseId = "course_web",
            order = 1,
            title = "Web Dev Step 1: Browsers, URLs & Client-Server Basics",
            summary = "See what really happens in the milliseconds after you tap a link: DNS, HTTP requests, and HTML/CSS/JS.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Think of the browser as a diner (client) ordering a meal from a kitchen (server) via HTTP."),
            sections = listOf(
                LessonSection(
                    heading = "HTTP Requests & Status Codes",
                    explanation = "Your browser sends a GET request for a page. The server replies with status 200 OK (success) or 404 Not Found plus HTML, CSS, and JS files.",
                    realWorldExample = "Opening a free encyclopedia article over HTTPS.",
                    codeExample = """
                        GET /lessons/intro.html HTTP/1.1
                        Host: smartlife.example.org

                        HTTP/1.1 200 OK
                        Content-Type: text/html; charset=utf-8
                    """.trimIndent(),
                    codeOutput = "Browser receives HTML and renders the page on screen."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "web_b1_ex1",
                    title = "Try It: Recognize HTTP Status Codes",
                    prompt = "Match 200, 404, and 500 to: 'Server error', 'Success', and 'Page not found'.",
                    hint = "2xx = good, 4xx = client/missing, 5xx = server issue.",
                    sampleSolution = "200 = Success, 404 = Page not found, 500 = Server error",
                    explanation = "Knowing status codes helps you debug web requests within seconds."
                )
            ),
            keyTakeaways = listOf("HTTPS encrypts traffic between browser and server.", "HTTP 200 means OK; 404 means not found."),
            quiz = listOf(
                QuizQuestion(
                    id = "web_b1_q1",
                    prompt = "What does HTTPS add compared to plain HTTP?",
                    options = listOf(
                        "Encryption so passwords and data stay private in transit",
                        "Larger font size",
                        "Offline-only storage"
                    ),
                    correctIndex = 0,
                    explanation = "HTTPS uses TLS encryption to protect users against eavesdropping on public Wi-Fi."
                )
            )
        ),
        Lesson(
            id = "web_i1",
            subjectId = "programming",
            courseId = "course_web",
            order = 2,
            title = "Web Dev Step 2: REST APIs, JSON & Form Submission",
            summary = "Exchange structured JSON data cleanly between frontend interfaces and backend endpoints.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "JSON uses simple key-value pairs that almost every programming language understands."),
            sections = listOf(
                LessonSection(
                    heading = "POSTing JSON Safely",
                    explanation = "Use GET to read data and POST/PUT to create or update records. Set Content-Type: application/json so the server parses the payload.",
                    realWorldExample = "Submitting quiz progress to a backend API.",
                    codeExample = """
                        {
                          "lessonId": "html_b1",
                          "completed": true,
                          "score": 100
                        }
                    """.trimIndent(),
                    codeOutput = "Clean, language-neutral JSON payload."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "web_i1_ex1",
                    title = "Try It: Valid JSON Object",
                    prompt = "Write a JSON object describing a course with keys 'title' (string) and 'free' (boolean true).",
                    hint = "Remember JSON requires double quotes around every key and string.",
                    sampleSolution = """{"title": "Python Basics", "free": true}""",
                    explanation = "Double quotes and no trailing commas keep JSON valid across every parser."
                )
            ),
            keyTakeaways = listOf("JSON requires double quotes on keys.", "Use GET for reading and POST for creating data."),
            quiz = listOf(
                QuizQuestion(
                    id = "web_i1_q1",
                    prompt = "Which HTTP method is standard for submitting new form data to create a record?",
                    options = listOf("POST", "CSS", "PING"),
                    correctIndex = 0,
                    explanation = "POST sends a request body cleanly to create or submit new data."
                )
            )
        ),
        Lesson(
            id = "web_a1",
            subjectId = "programming",
            courseId = "course_web",
            order = 3,
            title = "Web Dev Step 3: Security, Auth Tokens & Performance",
            summary = "Protect users from XSS, keep secrets on the server, and keep pages blazing fast on mobile networks.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "Never embed secret API keys inside frontend JavaScript bundles."),
            sections = listOf(
                LessonSection(
                    heading = "Frontend Security Rules",
                    explanation = "Escape untrusted text (use textContent instead of raw innerHTML) to prevent XSS, and proxy private AI or database calls through a backend.",
                    realWorldExample = "Rendering user comments safely without executing injected <script> tags.",
                    codeExample = """
                        // Safe: treats input strictly as plain text
                        commentEl.textContent = userComment;
                    """.trimIndent(),
                    codeOutput = "Renders plain text safely—scripts cannot execute."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "web_a1_ex1",
                    title = "Try It: Spot the Security Risk",
                    prompt = "Why should secret API keys live on a backend server instead of frontend JS?",
                    hint = "Anyone can open Browser DevTools -> Network/Sources.",
                    sampleSolution = "Frontend code runs on the user's device, so any key embedded in JS can be inspected and stolen.",
                    explanation = "Server-side environment secrets protect quotas, billing, and user data."
                )
            ),
            keyTakeaways = listOf("Use textContent instead of innerHTML for user input.", "Never expose API keys in frontend code."),
            quiz = listOf(
                QuizQuestion(
                    id = "web_a1_q1",
                    prompt = "Which DOM property safely displays user-entered text without executing HTML/scripts?",
                    options = listOf("textContent", "eval()", "document.write()"),
                    correctIndex = 0,
                    explanation = "textContent escapes text automatically, preventing Cross-Site Scripting (XSS)."
                )
            )
        )
    )
}
