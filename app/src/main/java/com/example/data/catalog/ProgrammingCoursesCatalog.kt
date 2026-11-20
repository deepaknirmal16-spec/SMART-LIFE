package com.example.data.catalog

import com.example.model.FinalPracticeProject
import com.example.model.ProgrammingCourse
import com.example.model.SkillLevel

object ProgrammingCoursesCatalog {
    val courses: List<ProgrammingCourse> = listOf(
        ProgrammingCourse(
            id = "course_python",
            order = 1,
            title = "Python Programming",
            shortCode = "PY",
            tagline = "Friendly, readable code for beginners, automation & AI",
            overview = "Start writing real Python programs from line one. Progress calmly from print statements and variables to loops, functions, dictionaries, and safe file handling.",
            accentIndex = 0,
            finalProject = FinalPracticeProject(
                id = "proj_python",
                title = "Personal Study Tracker CLI",
                goal = "Build a menu-driven Python script that records topics you studied, stores minutes in a dictionary, and saves a summary text file.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 25,
                steps = listOf(
                    "Create an empty dictionary called study_log = {}.",
                    "Ask the user in a loop to enter a subject name and study minutes (or 'done' to stop).",
                    "Add minutes into study_log and print total study time using sum(study_log.values()).",
                    "Write the final report safely to 'study_report.txt' using 'with open(...) as f:' and try/except."
                ),
                starterCode = """
                    study_log = {}
                    while True:
                        topic = input("Topic (or 'done'): ").strip()
                        if topic.lower() == "done":
                            break
                        mins = int(input("Minutes studied: "))
                        study_log[topic] = study_log.get(topic, 0) + mins
                    print("Total minutes:", sum(study_log.values()))
                """.trimIndent(),
                solutionHint = "Wrap int(input(...)) in try/except ValueError so mistyped text never crashes your tracker, then write each key:value line to study_report.txt."
            )
        ),
        ProgrammingCourse(
            id = "course_java",
            order = 2,
            title = "Java Programming",
            shortCode = "JAVA",
            tagline = "Object-oriented programming used across Android & enterprise apps",
            overview = "Learn strongly typed Java step by step—from main() and Scanner input to classes, ArrayLists, interfaces, and clean exception handling.",
            accentIndex = 1,
            finalProject = FinalPracticeProject(
                id = "proj_java",
                title = "Library Book Borrowing Manager",
                goal = "Design a Book class, store books inside an ArrayList, search titles, and toggle borrow status.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 30,
                steps = listOf(
                    "Create a Book class with title, author, and isBorrowed fields plus a borrow() method.",
                    "Store multiple Book objects in an ArrayList<Book>.",
                    "Write a stream or loop to list only available books.",
                    "Handle invalid user choices cleanly without crashing."
                ),
                starterCode = """
                    import java.util.*;
                    class Book {
                        String title;
                        boolean borrowed = false;
                        Book(String title) { this.title = title; }
                    }
                    public class LibraryApp {
                        public static void main(String[] args) {
                            List<Book> books = new ArrayList<>();
                            books.add(new Book("Clean Thinking"));
                            books.forEach(b -> System.out.println(b.title));
                        }
                    }
                """.trimIndent(),
                solutionHint = "Add a toggleBorrow() method on Book and filter with books.stream().filter(b -> !b.borrowed) to display available titles."
            )
        ),
        ProgrammingCourse(
            id = "course_javascript",
            order = 3,
            title = "JavaScript",
            shortCode = "JS",
            tagline = "Bring interactive logic, buttons & live APIs to web pages",
            overview = "Master modern ES6 JavaScript from let/const and functions to arrays, DOM click events, and async/await network requests.",
            accentIndex = 2,
            finalProject = FinalPracticeProject(
                id = "proj_javascript",
                title = "Interactive Quiz & Scoreboard Widget",
                goal = "Build a browser-ready JavaScript quiz controller that tracks answers, calculates score percentage, and updates the DOM dynamically.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 25,
                steps = listOf(
                    "Store an array of question objects ({ prompt, options, correctIndex }).",
                    "Write a renderQuestion() function that updates textContent on click.",
                    "Use array.filter() or a counter variable to track correct answers.",
                    "Show final score with template literals and a Reset button."
                ),
                starterCode = """
                    const questions = [
                      { q: "2 + 2 = ?", ans: 4 },
                      { q: "Capital of India?", ans: "New Delhi" }
                    ];
                    let score = 0;
                    function checkAnswer(userAns, expected) {
                      if (userAns === expected) score++;
                      return `Score: ${'$'}{score}/${'$'}{questions.length}`;
                    }
                """.trimIndent(),
                solutionHint = "Attach button.addEventListener('click', ...) and guard index bounds before advancing to the results view."
            )
        ),
        ProgrammingCourse(
            id = "course_html_css",
            order = 4,
            title = "HTML and CSS",
            shortCode = "HTML",
            tagline = "Design clean, colorful, mobile-friendly web pages from scratch",
            overview = "Learn the building blocks of every website. Write semantic HTML tags, add images and links, and style responsive layouts with CSS Flexbox and Grid.",
            accentIndex = 3,
            finalProject = FinalPracticeProject(
                id = "proj_html_css",
                title = "Responsive Community Learning Profile Card",
                goal = "Create a mobile-first personal learning portfolio page with semantic header, subject cards styled with Flexbox/Grid, and an accessible contact form.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 25,
                steps = listOf(
                    "Create semantic <header>, <main>, <section>, and <footer> structure.",
                    "Define reusable CSS custom properties (--brand-teal, --bg-cream).",
                    "Arrange 3 learning goal cards using CSS Grid with auto-fit.",
                    "Add high-contrast accessible labels on every form input."
                ),
                starterCode = """
                    <main class="card-grid">
                      <article class="goal-card">
                        <h2>Python Basics</h2>
                        <p>Practicing loops every morning.</p>
                      </article>
                    </main>
                    <style>
                      .card-grid { display: grid; gap: 16px; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); }
                      .goal-card { padding: 16px; border-radius: 12px; background: #ffffff; }
                    </style>
                """.trimIndent(),
                solutionHint = "Use max-width: 720px; margin: 0 auto; padding: 16px; on <main> so desktop and phone screens both look balanced."
            )
        ),
        ProgrammingCourse(
            id = "course_c",
            order = 5,
            title = "C Programming",
            shortCode = "C",
            tagline = "Understand how memory, pointers & fast system code really work",
            overview = "Build deep computer science foundations with C—variables, loops, pointers, structs, and safe dynamic memory allocation.",
            accentIndex = 0,
            finalProject = FinalPracticeProject(
                id = "proj_c",
                title = "Student Marks Array & Average Calculator",
                goal = "Store N student scores using malloc(), compute highest, lowest, and average marks via pointers, and free memory cleanly.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 30,
                steps = listOf(
                    "Ask the user how many student scores to enter (n > 0).",
                    "Allocate int *scores = malloc(n * sizeof(int)) and check for NULL.",
                    "Loop to read scores and compute sum and max.",
                    "Print average as a float and call free(scores)."
                ),
                starterCode = """
                    #include <stdio.h>
                    #include <stdlib.h>
                    int main() {
                        int n = 3;
                        int *scores = malloc(n * sizeof(int));
                        if (!scores) return 1;
                        scores[0] = 80; scores[1] = 90; scores[2] = 85;
                        printf("First: %d\n", scores[0]);
                        free(scores);
                        return 0;
                    }
                """.trimIndent(),
                solutionHint = "Cast (float)sum / n during division so decimal averages are not truncated by integer division."
            )
        ),
        ProgrammingCourse(
            id = "course_cpp",
            order = 6,
            title = "C++ Programming",
            shortCode = "C++",
            tagline = "High-performance programming with STL vectors, classes & smart pointers",
            overview = "Combine C-level speed with modern C++ tools: std::cout, references, classes, std::vector, STL algorithms, and RAII smart pointers.",
            accentIndex = 1,
            finalProject = FinalPracticeProject(
                id = "proj_cpp",
                title = "Expense Tracker Using std::vector & Classes",
                goal = "Create an Expense class stored in std::vector<Expense>, sort entries by amount with std::sort, and print category totals.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 30,
                steps = listOf(
                    "Define struct Expense { std::string title; double amount; };",
                    "Push sample expenses into std::vector<Expense>.",
                    "Sort descending using std::sort and a lambda comparator.",
                    "Sum total spending with a range-based for loop."
                ),
                starterCode = """
                    #include <iostream>
                    #include <vector>
                    #include <algorithm>
                    struct Expense { std::string title; double amount; };
                    int main() {
                        std::vector<Expense> items = {{"Books", 250.0}, {"Bus", 40.0}};
                        for (const auto& e : items) std::cout << e.title << ": " << e.amount << "\n";
                    }
                """.trimIndent(),
                solutionHint = "Pass items.begin(), items.end(), and [](const Expense& a, const Expense& b){ return a.amount > b.amount; } to std::sort."
            )
        ),
        ProgrammingCourse(
            id = "course_sql",
            order = 7,
            title = "SQL and Databases",
            shortCode = "SQL",
            tagline = "Organize, query & analyze structured data cleanly",
            overview = "Learn relational tables from scratch: SELECT, WHERE filtering, GROUP BY summaries, multi-table JOINs, and indexing for fast queries.",
            accentIndex = 2,
            finalProject = FinalPracticeProject(
                id = "proj_sql",
                title = "Free School Library Database Queries",
                goal = "Design Students and BorrowedBooks tables with a foreign key, insert sample rows, and write a JOIN query listing active loans.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 25,
                steps = listOf(
                    "CREATE TABLE students (id INTEGER PRIMARY KEY, name TEXT);",
                    "CREATE TABLE loans (id INTEGER PRIMARY KEY, student_id INTEGER, book TEXT);",
                    "INSERT 3 students and 3 loan records.",
                    "Write a SELECT ... JOIN query showing student name alongside borrowed book title."
                ),
                starterCode = """
                    SELECT students.name, loans.book
                    FROM students
                    INNER JOIN loans ON students.id = loans.student_id
                    ORDER BY students.name ASC;
                """.trimIndent(),
                solutionHint = "Add GROUP BY students.id with COUNT(loans.id) if you want to see how many books each student borrowed."
            )
        ),
        ProgrammingCourse(
            id = "course_android",
            order = 8,
            title = "Android App Development",
            shortCode = "APP",
            tagline = "Build real mobile apps with Kotlin, Jetpack Compose & Room",
            overview = "Step into Android engineering: composable UI building blocks, interactive state with remember, Material 3 cards, ViewModels, and Room offline storage.",
            accentIndex = 3,
            finalProject = FinalPracticeProject(
                id = "proj_android",
                title = "Daily Study Habit Counter App",
                goal = "Create a Compose screen with a ViewModel + StateFlow counter, Reset button, and accessible 48dp touch targets.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 30,
                steps = listOf(
                    "Define a StateFlow<Int> inside a ViewModel with increment() and reset() methods.",
                    "Observe it safely with collectAsStateWithLifecycle().",
                    "Build a Material 3 Card displaying today's completed sessions.",
                    "Add a Button with Modifier.minimumInteractiveComponentSize()."
                ),
                starterCode = """
                    @Composable
                    fun HabitCounterCard(count: Int, onAdd: () -> Unit) {
                        Card {
                            Column(Modifier.padding(16.dp)) {
                                Text("Sessions Today: ${'$'}count")
                                Button(onClick = onAdd) { Text("Log Session") }
                            }
                        }
                    }
                """.trimIndent(),
                solutionHint = "Keep business mutations inside the ViewModel so screen rotations preserve the current session count."
            )
        ),
        ProgrammingCourse(
            id = "course_web",
            order = 9,
            title = "Web Development",
            shortCode = "WEB",
            tagline = "Connect HTML, CSS, JavaScript, HTTP APIs & backend logic",
            overview = "Understand the complete web lifecycle: how browsers request pages over HTTP, parse JSON APIs, handle forms securely, and deploy fast sites.",
            accentIndex = 0,
            finalProject = FinalPracticeProject(
                id = "proj_web",
                title = "Weather & Study Tip Dashboard Blueprint",
                goal = "Combine an accessible HTML form, CSS card layout, and JavaScript fetch() call with loading & error states.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 30,
                steps = listOf(
                    "Render a search form with city input and Submit button.",
                    "Show a 'Loading...' state while awaiting fetch(url).",
                    "Check response.ok before calling response.json().",
                    "Display a friendly fallback message if offline."
                ),
                starterCode = """
                    async function loadTip(url) {
                      try {
                        const res = await fetch(url);
                        if (!res.ok) throw new Error("Network issue");
                        const data = await res.json();
                        console.log(data);
                      } catch (err) {
                        console.warn("Showing offline tip instead.");
                      }
                    }
                """.trimIndent(),
                solutionHint = "Always validate user input on the server side too—never trust client-only checks for security."
            )
        ),
        ProgrammingCourse(
            id = "course_ai_ml",
            order = 10,
            title = "AI and Machine Learning",
            shortCode = "AI/ML",
            tagline = "Build intuition for models, training data, evaluation & neural nets",
            overview = "Bridge programming and AI: learn features vs labels, train/test splits, decision trees, accuracy metrics, and how neural networks learn via loss.",
            accentIndex = 1,
            finalProject = FinalPracticeProject(
                id = "proj_ai_ml",
                title = "Exam Study-Hours Score Predictor Concept",
                goal = "Prepare a tiny dataset of (hours_studied -> score), split into train/test sets, fit a simple trend rule, and measure prediction error.",
                difficulty = SkillLevel.ADVANCED,
                estimatedMinutes = 30,
                steps = listOf(
                    "List 6 pairs of (hours, score) data cleanly in Python.",
                    "Keep 4 pairs for training and 2 unseen pairs for testing.",
                    "Compute predictions using a simple slope formula: predicted = 10 * hours + 20.",
                    "Calculate Mean Absolute Error across the 2 unseen test pairs."
                ),
                starterCode = """
                    test_data = [(3, 52), (5, 72)]
                    errors = []
                    for hours, actual in test_data:
                        pred = 10 * hours + 20
                        errors.append(abs(actual - pred))
                    print("Average error:", sum(errors) / len(errors))
                """.trimIndent(),
                solutionHint = "Testing on unseen rows proves whether your rule generalizes instead of merely memorizing training numbers."
            )
        )
    )
}
