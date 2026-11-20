package com.example.data.catalog

import com.example.model.AudienceGroup
import com.example.model.Lesson
import com.example.model.LessonSection
import com.example.model.PracticeExercise
import com.example.model.QuizQuestion
import com.example.model.SkillLevel

object SystemsAndAppCoursesLessons {
    val lessons: List<Lesson> = listOf(
        // ==================== 2. JAVA PROGRAMMING ====================
        Lesson(
            id = "java_b1",
            subjectId = "programming",
            courseId = "course_java",
            order = 1,
            title = "Java Step 1: Classes, main() & Typed Variables",
            summary = "Understand how every Java program starts inside main(), declare int/String types, and print output.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Java checks variable types before running, catching many typos early!"),
            sections = listOf(
                LessonSection(
                    heading = "Your First Java Class",
                    explanation = "In Java, code lives inside a class matching its file name. Execution starts inside public static void main(String[] args).",
                    realWorldExample = "Displaying a welcome message and lesson count.",
                    codeExample = """
                        public class Welcome {
                            public static void main(String[] args) {
                                String app = "Smart Life";
                                int lessons = 3;
                                System.out.println(app + " - Lessons: " + lessons);
                            }
                        }
                    """.trimIndent(),
                    codeOutput = "Smart Life - Lessons: 3"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "java_b1_ex1",
                    title = "Try It: Declare & Print a Double",
                    prompt = "Declare a double variable called score = 95.5 and print 'Score: ' + score using System.out.println.",
                    hint = "Use double score = 95.5;",
                    sampleSolution = """
                        double score = 95.5;
                        System.out.println("Score: " + score);
                    """.trimIndent(),
                    explanation = "double holds decimal numbers accurately in Java."
                )
            ),
            keyTakeaways = listOf("Java statements end with ';'.", "main() is the entry point of every Java console program."),
            quiz = listOf(
                QuizQuestion(
                    id = "java_b1_q1",
                    prompt = "Which Java type holds whole numbers like 42?",
                    options = listOf("String", "int", "boolean"),
                    correctIndex = 1,
                    explanation = "int stores whole integers, String stores text, and boolean stores true/false."
                )
            )
        ),
        Lesson(
            id = "java_i1",
            subjectId = "programming",
            courseId = "course_java",
            order = 2,
            title = "Java Step 2: Objects, Constructors & ArrayList",
            summary = "Model real-world entities using Java classes and store dynamic lists with ArrayList.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.COLLEGE_STUDENTS to "A class is a blueprint (like 'Student'); an object is a real instance built from it."),
            sections = listOf(
                LessonSection(
                    heading = "Blueprints & Lists",
                    explanation = "Constructors initialize new objects cleanly, while ArrayList<T> grows automatically whenever you add items.",
                    realWorldExample = "Keeping a list of enrolled courses.",
                    codeExample = """
                        import java.util.ArrayList;
                        ArrayList<String> courses = new ArrayList<>();
                        courses.add("Java");
                        courses.add("SQL");
                        System.out.println("Count: " + courses.size());
                    """.trimIndent(),
                    codeOutput = "Count: 2"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "java_i1_ex1",
                    title = "Try It: Loop Over ArrayList",
                    prompt = "Write an enhanced for-each loop that prints every item in ArrayList<String> courses.",
                    hint = "for (String c : courses) { ... }",
                    sampleSolution = """
                        for (String c : courses) {
                            System.out.println(c);
                        }
                    """.trimIndent(),
                    explanation = "Enhanced for-each loops prevent off-by-one index errors."
                )
            ),
            keyTakeaways = listOf("ArrayList resizes dynamically.", "Constructors run when 'new ClassName(...)' is called."),
            quiz = listOf(
                QuizQuestion(
                    id = "java_i1_q1",
                    prompt = "Which method adds a new item to a Java ArrayList?",
                    options = listOf("add()", "push_back()", "append()"),
                    correctIndex = 0,
                    explanation = "Java's ArrayList uses .add(item) and .size()."
                )
            )
        ),
        Lesson(
            id = "java_a1",
            subjectId = "programming",
            courseId = "course_java",
            order = 3,
            title = "Java Step 3: Interfaces, Streams & Exception Safety",
            summary = "Write flexible abstractions with interfaces and process collections cleanly with Streams.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "Interfaces decouple contracts from implementations—making unit testing effortless."),
            sections = listOf(
                LessonSection(
                    heading = "Java Streams & Clean Filtering",
                    explanation = "Java Streams let you chain filter(), map(), and toList() cleanly without mutating shared lists.",
                    realWorldExample = "Finding passing grades from a list of exam scores.",
                    codeExample = """
                        List<Integer> marks = List.of(35, 72, 88);
                        List<Integer> passed = marks.stream()
                            .filter(m -> m >= 50)
                            .toList();
                        System.out.println(passed);
                    """.trimIndent(),
                    codeOutput = "[72, 88]"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "java_a1_ex1",
                    title = "Try It: Interface Contract",
                    prompt = "Write an interface Playable with one method void play();.",
                    hint = "interface Playable { void play(); }",
                    sampleSolution = "interface Playable { void play(); }",
                    explanation = "Classes implementing Playable guarantee they provide a play() behavior."
                )
            ),
            keyTakeaways = listOf("Interfaces define capabilities.", "Streams keep data pipelines readable and immutable."),
            quiz = listOf(
                QuizQuestion(
                    id = "java_a1_q1",
                    prompt = "What does .filter(m -> m >= 50) do in a Java Stream?",
                    options = listOf(
                        "Keeps only items meeting the condition",
                        "Deletes the entire list",
                        "Sorts alphabetically"
                    ),
                    correctIndex = 0,
                    explanation = "Stream.filter keeps elements for which the predicate returns true."
                )
            )
        ),

        // ==================== 5. C PROGRAMMING ====================
        Lesson(
            id = "c_b1",
            subjectId = "programming",
            courseId = "course_c",
            order = 1,
            title = "C Step 1: printf, Format Specifiers & Loops",
            summary = "Write fast C programs using #include <stdio.h>, int variables, and for loops.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Notice %d prints integers and %s prints text in printf()."),
            sections = listOf(
                LessonSection(
                    heading = "Hello C & Format Specifiers",
                    explanation = "Every C program includes stdio.h for printing. Use %d inside printf for integers and return 0 at the end of main().",
                    realWorldExample = "Printing a 1-to-3 countdown.",
                    codeExample = """
                        #include <stdio.h>
                        int main(void) {
                            for (int i = 1; i <= 3; i++) {
                                printf("Step %d\n", i);
                            }
                            return 0;
                        }
                    """.trimIndent(),
                    codeOutput = "Step 1\nStep 2\nStep 3"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "c_b1_ex1",
                    title = "Try It: Sum Two Integers",
                    prompt = "Declare int a = 7, b = 5; and print their sum using printf.",
                    hint = "printf(\"Sum = %d\\n\", a + b);",
                    sampleSolution = "int a = 7, b = 5;\nprintf(\"Sum = %d\\n\", a + b);",
                    explanation = "%d is replaced by the integer expression a + b."
                )
            ),
            keyTakeaways = listOf("#include <stdio.h> provides printf and scanf.", "return 0 tells the OS the program succeeded."),
            quiz = listOf(
                QuizQuestion(
                    id = "c_b1_q1",
                    prompt = "Which format specifier prints an int in C's printf()?",
                    options = listOf("%d", "%c", "%f"),
                    correctIndex = 0,
                    explanation = "%d prints decimal integers; %f prints floats and %c prints single characters."
                )
            )
        ),
        Lesson(
            id = "c_i1",
            subjectId = "programming",
            courseId = "course_c",
            order = 2,
            title = "C Step 2: Arrays, Strings & Pointers Made Clear",
            summary = "Understand memory addresses (&) and pointers (*) without fear through concrete C diagrams.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "A pointer simply stores the street address of a house (variable) in memory!"),
            sections = listOf(
                LessonSection(
                    heading = "Pointers & Dereferencing",
                    explanation = "&x gets the address of variable x; *p visits that address to read or update the value stored there.",
                    realWorldExample = "Swapping or updating values inside a helper function.",
                    codeExample = """
                        int score = 50;
                        int *ptr = &score;
                        *ptr = 75;
                        printf("Updated score: %d\n", score);
                    """.trimIndent(),
                    codeOutput = "Updated score: 75"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "c_i1_ex1",
                    title = "Try It: Read Through a Pointer",
                    prompt = "Given int x = 12; and int *p = &x;, write a printf statement printing x using *p.",
                    hint = "Pass *p instead of x to printf.",
                    sampleSolution = "printf(\"%d\\n\", *p);",
                    explanation = "*p dereferences the pointer and reads 12 from memory."
                )
            ),
            keyTakeaways = listOf("& = address-of operator.", "* = dereference operator (value at address)."),
            quiz = listOf(
                QuizQuestion(
                    id = "c_i1_q1",
                    prompt = "What does '&score' give you in C?",
                    options = listOf("The memory address of score", "Twice the value of score", "A string copy"),
                    correctIndex = 0,
                    explanation = "The & operator yields the memory address where score is stored."
                )
            )
        ),
        Lesson(
            id = "c_a1",
            subjectId = "programming",
            courseId = "course_c",
            order = 3,
            title = "C Step 3: Structs & Dynamic Memory (malloc/free)",
            summary = "Group related fields with struct and allocate/release heap memory safely without leaks.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "Every malloc() must have a matching free(), and always check for NULL first."),
            sections = listOf(
                LessonSection(
                    heading = "Safe Heap Allocation",
                    explanation = "When array size isn't known until runtime, malloc() requests bytes on the heap and free() returns them when finished.",
                    realWorldExample = "Allocating a custom array of student scores.",
                    codeExample = """
                        struct Student { char name[32]; int score; };
                        int *arr = malloc(5 * sizeof(int));
                        if (arr != NULL) {
                            arr[0] = 95;
                            free(arr);
                        }
                    """.trimIndent(),
                    codeOutput = "Safely allocates, uses, and frees heap memory."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "c_a1_ex1",
                    title = "Try It: Define a Point Struct",
                    prompt = "Write a C struct called Point containing two integers x and y.",
                    hint = "struct Point { int x; int y; };",
                    sampleSolution = "struct Point { int x; int y; };",
                    explanation = "Structs group related fields together under a single type."
                )
            ),
            keyTakeaways = listOf("Always check if malloc() returns NULL.", "Call free() once you are done with heap memory."),
            quiz = listOf(
                QuizQuestion(
                    id = "c_a1_q1",
                    prompt = "What happens if you repeatedly call malloc() without ever calling free()?",
                    options = listOf("A memory leak", "Faster CPU clock", "Automatic HTML rendering"),
                    correctIndex = 0,
                    explanation = "Unfreed heap memory remains reserved until the process ends, causing memory leaks."
                )
            )
        ),

        // ==================== 6. C++ PROGRAMMING ====================
        Lesson(
            id = "cpp_b1",
            subjectId = "programming",
            courseId = "course_cpp",
            order = 1,
            title = "C++ Step 1: std::cout, std::string & References",
            summary = "Start writing clean modern C++ using iostream, strings, and pass-by-reference.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "In C++, std::string handles text length automatically—much safer than raw char arrays!"),
            sections = listOf(
                LessonSection(
                    heading = "Modern Output & Strings",
                    explanation = "Include <iostream> and <string> to print clean text and pass big objects efficiently by const reference.",
                    realWorldExample = "Greeting a learner without copying strings unnecessarily.",
                    codeExample = """
                        #include <iostream>
                        #include <string>
                        void greet(const std::string& name) {
                            std::cout << "Hello, " << name << "\n";
                        }
                        int main() { greet("Ananya"); }
                    """.trimIndent(),
                    codeOutput = "Hello, Ananya"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "cpp_b1_ex1",
                    title = "Try It: Add Two Doubles",
                    prompt = "Write a C++ function double add(double a, double b) returning a + b.",
                    hint = "double add(double a, double b) { return a + b; }",
                    sampleSolution = "double add(double a, double b) { return a + b; }",
                    explanation = "Simple typed functions compile down to ultra-fast machine instructions."
                )
            ),
            keyTakeaways = listOf("Use std::cout << ... for output.", "const std::string& avoids unnecessary memory copies."),
            quiz = listOf(
                QuizQuestion(
                    id = "cpp_b1_q1",
                    prompt = "Why do C++ developers pass strings as 'const std::string&'?",
                    options = listOf(
                        "To avoid copying the string while preventing accidental edits",
                        "To delete the string",
                        "Because std::cout requires pointers"
                    ),
                    correctIndex = 0,
                    explanation = "Const references give fast read-only access with zero copy overhead."
                )
            )
        ),
        Lesson(
            id = "cpp_i1",
            subjectId = "programming",
            courseId = "course_cpp",
            order = 2,
            title = "C++ Step 2: std::vector, Classes & Range Loops",
            summary = "Replace raw C arrays with safe, resizable std::vector containers and clean C++ classes.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "std::vector automatically cleans up its memory when it leaves scope!"),
            sections = listOf(
                LessonSection(
                    heading = "Dynamic Containers with std::vector",
                    explanation = "push_back() adds elements to a vector, and range-based for loops inspect them cleanly.",
                    realWorldExample = "Tracking daily scores in a vector.",
                    codeExample = """
                        #include <iostream>
                        #include <vector>
                        int main() {
                            std::vector<int> scores = {85, 92};
                            scores.push_back(98);
                            for (int s : scores) std::cout << s << " ";
                        }
                    """.trimIndent(),
                    codeOutput = "85 92 98"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "cpp_i1_ex1",
                    title = "Try It: Vector Size",
                    prompt = "How do you print the number of items inside std::vector<int> scores?",
                    hint = "Call scores.size().",
                    sampleSolution = "std::cout << scores.size() << \"\\n\";",
                    explanation = ".size() returns the current count of elements in O(1) time."
                )
            ),
            keyTakeaways = listOf("Prefer std::vector over raw arrays.", "Vectors manage heap memory automatically."),
            quiz = listOf(
                QuizQuestion(
                    id = "cpp_i1_q1",
                    prompt = "Which method appends an element to the end of a std::vector?",
                    options = listOf("push_back()", "insert_first()", "malloc()"),
                    correctIndex = 0,
                    explanation = "push_back() appends an item cleanly to the end of std::vector."
                )
            )
        ),
        Lesson(
            id = "cpp_a1",
            subjectId = "programming",
            courseId = "course_cpp",
            order = 3,
            title = "C++ Step 3: STL Algorithms & Smart Pointers (RAII)",
            summary = "Write leak-free modern C++ with std::unique_ptr and fast std::sort / lambdas.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "Modern C++ avoids raw new/delete using std::make_unique."),
            sections = listOf(
                LessonSection(
                    heading = "Smart Pointers & std::sort",
                    explanation = "std::unique_ptr owns a resource exclusively and frees it automatically via RAII when leaving scope.",
                    realWorldExample = "Sorting numbers descending with STL.",
                    codeExample = """
                        #include <algorithm>
                        #include <memory>
                        #include <vector>
                        auto ptr = std::make_unique<int>(42);
                        std::vector<int> nums = {3, 1, 4};
                        std::sort(nums.begin(), nums.end());
                    """.trimIndent(),
                    codeOutput = "nums becomes {1, 3, 4}; ptr cleans up automatically."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "cpp_a1_ex1",
                    title = "Try It: Create a unique_ptr",
                    prompt = "Create a unique_ptr holding a std::string(\"Smart\") using std::make_unique.",
                    hint = "auto s = std::make_unique<std::string>(\"Smart\");",
                    sampleSolution = "auto s = std::make_unique<std::string>(\"Smart\");",
                    explanation = "make_unique constructs the object safely with zero raw 'new' calls."
                )
            ),
            keyTakeaways = listOf("RAII ties memory cleanup to object lifetime.", "STL <algorithm> provides battle-tested sort and find."),
            quiz = listOf(
                QuizQuestion(
                    id = "cpp_a1_q1",
                    prompt = "What is the key benefit of std::unique_ptr?",
                    options = listOf(
                        "It automatically frees owned memory when going out of scope",
                        "It disables functions",
                        "It requires manual free() calls"
                    ),
                    correctIndex = 0,
                    explanation = "Smart pointers implement RAII, eliminating manual delete leaks."
                )
            )
        ),

        // ==================== 7. SQL AND DATABASES ====================
        Lesson(
            id = "sql_b1",
            subjectId = "programming",
            courseId = "course_sql",
            order = 1,
            title = "SQL Step 1: Tables, Rows & Your First SELECT Query",
            summary = "Understand relational tables (rows & columns) and read stored records cleanly with SELECT.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 7,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.ADULTS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Think of a database table like a neat spreadsheet—columns are fields, rows are individual records!"),
            sections = listOf(
                LessonSection(
                    heading = "Querying Columns with SELECT ... FROM",
                    explanation = "Use SELECT to choose which columns to display, and FROM to pick the table. LIMIT keeps results concise.",
                    realWorldExample = "Listing free courses from a catalog table.",
                    codeExample = """
                        SELECT title, level
                        FROM courses
                        LIMIT 5;
                    """.trimIndent(),
                    codeOutput = "Returns up to 5 rows showing only title and level columns."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "sql_b1_ex1",
                    title = "Try It: Select Student Names",
                    prompt = "Write a SQL query to select only the 'name' column from a table called 'students'.",
                    hint = "SELECT column FROM table;",
                    sampleSolution = "SELECT name FROM students;",
                    explanation = "Selecting only needed columns keeps queries fast and clean."
                )
            ),
            keyTakeaways = listOf("Tables store rows and typed columns.", "SELECT chooses columns; FROM picks the table."),
            quiz = listOf(
                QuizQuestion(
                    id = "sql_b1_q1",
                    prompt = "In SQL, which keyword specifies which table to read data from?",
                    options = listOf("FROM", "WHERE", "INSERT"),
                    correctIndex = 0,
                    explanation = "FROM names the source table; WHERE filters rows."
                )
            )
        ),
        Lesson(
            id = "sql_i1",
            subjectId = "programming",
            courseId = "course_sql",
            order = 2,
            title = "SQL Step 2: WHERE Filtering, ORDER BY & GROUP BY",
            summary = "Filter exact rows, sort results, and calculate counts or averages per category.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "GROUP BY turns raw transaction rows into instant business summaries!"),
            sections = listOf(
                LessonSection(
                    heading = "Filtering & Summarizing",
                    explanation = "WHERE filters rows before grouping; COUNT(*) and SUM() summarize each GROUP BY bucket.",
                    realWorldExample = "Counting how many lessons belong to each skill level.",
                    codeExample = """
                        SELECT level, COUNT(*) AS lesson_count
                        FROM lessons
                        WHERE is_free = 1
                        GROUP BY level
                        ORDER BY lesson_count DESC;
                    """.trimIndent(),
                    codeOutput = "beginner: 20 | intermediate: 10 | advanced: 10"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "sql_i1_ex1",
                    title = "Try It: Filter & Sort",
                    prompt = "Select title from books where pages > 200, sorted by title A-Z.",
                    hint = "Use WHERE pages > 200 ORDER BY title ASC;",
                    sampleSolution = "SELECT title FROM books WHERE pages > 200 ORDER BY title ASC;",
                    explanation = "ORDER BY title ASC sorts results alphabetically."
                )
            ),
            keyTakeaways = listOf("WHERE filters rows; GROUP BY aggregates groups.", "ORDER BY sorts ascending (ASC) or descending (DESC)."),
            quiz = listOf(
                QuizQuestion(
                    id = "sql_i1_q1",
                    prompt = "Which SQL clause summarizes rows into category totals like COUNT(*)?",
                    options = listOf("GROUP BY", "DELETE FROM", "LIMIT"),
                    correctIndex = 0,
                    explanation = "GROUP BY groups rows sharing a value so aggregates like COUNT or SUM calculate per group."
                )
            )
        ),
        Lesson(
            id = "sql_a1",
            subjectId = "programming",
            courseId = "course_sql",
            order = 3,
            title = "SQL Step 3: JOINs, Foreign Keys & Indexes",
            summary = "Connect related tables cleanly without duplicating data, and speed up lookups with indexes.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 10,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "An index works just like the index at the back of a textbook—jumping straight to the right page!"),
            sections = listOf(
                LessonSection(
                    heading = "Connecting Tables with INNER JOIN",
                    explanation = "Instead of repeating a student's email on every quiz row, store student_id as a foreign key and JOIN tables when querying.",
                    realWorldExample = "Showing student names alongside their quiz scores.",
                    codeExample = """
                        CREATE INDEX idx_scores_student ON quiz_scores(student_id);

                        SELECT s.name, q.score
                        FROM students s
                        INNER JOIN quiz_scores q ON s.id = q.student_id;
                    """.trimIndent(),
                    codeOutput = "Fast combined rows matching each student to their scores."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "sql_a1_ex1",
                    title = "Try It: Left Join Concept",
                    prompt = "Why might you use LEFT JOIN instead of INNER JOIN when listing students and their quiz scores?",
                    hint = "Think about brand-new students with 0 quizzes yet.",
                    sampleSolution = "LEFT JOIN keeps students even if they have no matching rows in quiz_scores yet.",
                    explanation = "INNER JOIN omits unmatched rows; LEFT JOIN keeps every row from the left table."
                )
            ),
            keyTakeaways = listOf("Foreign keys prevent orphaned records.", "Indexes accelerate frequent WHERE and JOIN lookups."),
            quiz = listOf(
                QuizQuestion(
                    id = "sql_a1_q1",
                    prompt = "What is the main purpose of creating a database INDEX on a column?",
                    options = listOf(
                        "To speed up searching and filtering on that column",
                        "To delete duplicate tables",
                        "To encrypt passwords"
                    ),
                    correctIndex = 0,
                    explanation = "Indexes let the database jump directly to matching rows instead of scanning the entire table."
                )
            )
        ),

        // ==================== 8. ANDROID APP DEVELOPMENT ====================
        Lesson(
            id = "and_b1",
            subjectId = "programming",
            courseId = "course_android",
            order = 1,
            title = "Android Step 1: Kotlin & Jetpack Compose UI Basics",
            summary = "Build clean Android screens declaratively using @Composable functions, Column, Text, and Button.",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Jetpack Compose lets you describe what the screen looks like right in Kotlin!"),
            sections = listOf(
                LessonSection(
                    heading = "Composable Building Blocks",
                    explanation = "Functions marked @Composable draw UI. Stack elements vertically with Column, side by side with Row, and make actions clickable with Button.",
                    realWorldExample = "Building a welcome card inside an Android app.",
                    codeExample = """
                        @Composable
                        fun WelcomeCard(onStart: () -> Unit) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Learn Android Free")
                                Button(onClick = onStart) {
                                    Text("Start Lesson")
                                }
                            }
                        }
                    """.trimIndent(),
                    codeOutput = "Displays bold title above a Material 3 Start Lesson button."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "and_b1_ex1",
                    title = "Try It: Side-by-Side Badge",
                    prompt = "Write a Row showing an Icon and Text('100% Free') separated by 8.dp.",
                    hint = "Use horizontalArrangement = Arrangement.spacedBy(8.dp)",
                    sampleSolution = """
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Verified, contentDescription = null)
                            Text("100% Free")
                        }
                    """.trimIndent(),
                    explanation = "Row arranges children horizontally with consistent spacing."
                )
            ),
            keyTakeaways = listOf("@Composable functions describe UI declaratively.", "Column = vertical, Row = horizontal, Box = layered."),
            quiz = listOf(
                QuizQuestion(
                    id = "and_b1_q1",
                    prompt = "Which Jetpack Compose layout arranges child elements vertically top-to-bottom?",
                    options = listOf("Column", "Row", "NavHost"),
                    correctIndex = 0,
                    explanation = "Column stacks items vertically; Row places items horizontally."
                )
            )
        ),
        Lesson(
            id = "and_i1",
            subjectId = "programming",
            courseId = "course_android",
            order = 2,
            title = "Android Step 2: Interactive State (remember) & LazyColumn",
            summary = "Make buttons update the screen smoothly and render scrollable lists efficiently with LazyColumn.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Compose automatically redraws only the parts of the screen whose state changed!"),
            sections = listOf(
                LessonSection(
                    heading = "State & Efficient Lists",
                    explanation = "remember { mutableStateOf(...) } keeps values across recompositions. LazyColumn renders only visible items on screen so scrolling stays silky smooth.",
                    realWorldExample = "Building an interactive course list or counter.",
                    codeExample = """
                        var count by rememberSaveable { mutableIntStateOf(0) }
                        Button(onClick = { count++ }) {
                            Text("Completed: ${'$'}count")
                        }
                    """.trimIndent(),
                    codeOutput = "Tapping the button increments count and updates the label immediately."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "and_i1_ex1",
                    title = "Try It: Preserve Across Rotation",
                    prompt = "What should you use instead of remember { ... } when you want simple UI state to survive screen rotation?",
                    hint = "Think of 'Saveable'.",
                    sampleSolution = "rememberSaveable { mutableStateOf(...) }",
                    explanation = "rememberSaveable saves primitive/parcelable state across configuration changes."
                )
            ),
            keyTakeaways = listOf("LazyColumn only composes visible list items.", "State changes trigger automatic UI recomposition."),
            quiz = listOf(
                QuizQuestion(
                    id = "and_i1_q1",
                    prompt = "Why should long lists in Jetpack Compose use LazyColumn instead of a plain Column?",
                    options = listOf(
                        "LazyColumn only renders items currently visible on screen, preventing lag",
                        "Column cannot display Text",
                        "LazyColumn disables scrolling"
                    ),
                    correctIndex = 0,
                    explanation = "LazyColumn recycles layout work for visible rows, keeping memory low and scrolling smooth."
                )
            )
        ),
        Lesson(
            id = "and_a1",
            subjectId = "programming",
            courseId = "course_android",
            order = 3,
            title = "Android Step 3: ViewModel, StateFlow & Room Persistence",
            summary = "Architect production Android apps cleanly with MVVM, StateFlow, and offline Room SQLite storage.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 11,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "Keep UI pure: Composables render StateFlow and forward user intents to ViewModel."),
            sections = listOf(
                LessonSection(
                    heading = "MVVM + Room Flow Pipeline",
                    explanation = "Room DAOs return reactive Flow<List<T>>. Your Repository and ViewModel transform it into a StateFlow observed via collectAsStateWithLifecycle().",
                    realWorldExample = "How SMART LIFE saves your lesson progress offline.",
                    codeExample = """
                        @Dao
                        interface ProgressDao {
                            @Query("SELECT * FROM lesson_progress")
                            fun observeProgress(): Flow<List<LessonProgressEntity>>
                        }
                    """.trimIndent(),
                    codeOutput = "UI refreshes automatically whenever Room updates on disk."
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "and_a1_ex1",
                    title = "Try It: Lifecycle-Safe Collection",
                    prompt = "Which Compose function observes a StateFlow while pausing collection when the app goes to the background?",
                    hint = "It ends with WithLifecycle().",
                    sampleSolution = "val uiState by viewModel.uiState.collectAsStateWithLifecycle()",
                    explanation = "collectAsStateWithLifecycle() saves battery and avoids unnecessary work in background."
                )
            ),
            keyTakeaways = listOf("Never call Room DAOs on the main thread.", "Use StateFlow + collectAsStateWithLifecycle()."),
            quiz = listOf(
                QuizQuestion(
                    id = "and_a1_q1",
                    prompt = "Why should Room database writes be marked 'suspend' and called outside UI composables?",
                    options = listOf(
                        "To keep disk I/O off the main thread so the UI never freezes",
                        "Because Kotlin bans suspend functions in ViewModels",
                        "To turn off dark mode"
                    ),
                    correctIndex = 0,
                    explanation = "Running database I/O on background dispatchers keeps frame rendering smooth at 60fps+."
                )
            )
        ),

        // ==================== 10. AI AND MACHINE LEARNING ====================
        Lesson(
            id = "aiml_b1",
            subjectId = "programming",
            courseId = "course_ai_ml",
            order = 1,
            title = "AI & ML Step 1: Features, Labels & Linear Intuition",
            summary = "Understand how machine learning models map numeric inputs (features) to predictions (labels).",
            level = SkillLevel.BEGINNER,
            durationMinutes = 8,
            recommendedAudiences = listOf(AudienceGroup.ALL_AGES, AudienceGroup.TEENAGERS, AudienceGroup.COLLEGE_STUDENTS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Features are clues (like house size); the label is the answer we want to predict (price)!"),
            sections = listOf(
                LessonSection(
                    heading = "Predicting with a Simple Line",
                    explanation = "A linear model learns two numbers—weight (slope) and bias (starting offset)—to predict an outcome from input clues.",
                    realWorldExample = "Estimating exam marks from weekly practice hours.",
                    codeExample = """
                        def predict_score(study_hours):
                            weight = 8
                            bias = 30
                            return min(100, weight * study_hours + bias)

                        print("5 hours/week ->", predict_score(5))
                    """.trimIndent(),
                    codeOutput = "5 hours/week -> 70"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "aiml_b1_ex1",
                    title = "Try It: Compute Prediction Error",
                    prompt = "If actual score = 74 and predicted score = 70, write Python code to calculate absolute error.",
                    hint = "Use abs(actual - predicted).",
                    sampleSolution = "error = abs(74 - 70) # equals 4",
                    explanation = "Measuring how far predictions miss actual targets tells a model how much to adjust."
                )
            ),
            keyTakeaways = listOf("Features = input clues; Label = target answer.", "Models learn weights from labeled examples."),
            quiz = listOf(
                QuizQuestion(
                    id = "aiml_b1_q1",
                    prompt = "In a model predicting crop yield from rainfall and soil nitrogen, what are rainfall and nitrogen called?",
                    options = listOf("Features", "Labels", "CSS selectors"),
                    correctIndex = 0,
                    explanation = "Inputs fed into a model are features; the target value (crop yield) is the label."
                )
            )
        ),
        Lesson(
            id = "aiml_i1",
            subjectId = "programming",
            courseId = "course_ai_ml",
            order = 2,
            title = "AI & ML Step 2: Train/Test Split & Decision Trees",
            summary = "Evaluate models honestly using unseen test data and understand how decision trees ask yes/no questions.",
            level = SkillLevel.INTERMEDIATE,
            durationMinutes = 9,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.ALL_AGES to "Testing a model on training data is like giving a student the exact exam answers beforehand!"),
            sections = listOf(
                LessonSection(
                    heading = "Why Unseen Test Data Matters",
                    explanation = "Splitting data into ~80% training and ~20% test proves whether the model truly learned general patterns rather than memorizing rows.",
                    realWorldExample = "A decision tree checking attendance and assignments before predicting pass/fail.",
                    codeExample = """
                        data = [10, 20, 30, 40, 50]
                        split = int(len(data) * 0.8)
                        train, test = data[:split], data[split:]
                        print("Train:", train, "Test:", test)
                    """.trimIndent(),
                    codeOutput = "Train: [10, 20, 30, 40] Test: [50]"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "aiml_i1_ex1",
                    title = "Try It: Calculate Accuracy",
                    prompt = "If a classifier gets 18 predictions right out of 20 test cases, what is its accuracy percentage?",
                    hint = "(18 / 20) * 100",
                    sampleSolution = "accuracy = (18 / 20) * 100 # 90.0%",
                    explanation = "Accuracy measures the fraction of correct predictions on unseen test data."
                )
            ),
            keyTakeaways = listOf("Never evaluate final model quality on training rows.", "Decision trees split data using clear thresholds."),
            quiz = listOf(
                QuizQuestion(
                    id = "aiml_i1_q1",
                    prompt = "Why do ML engineers hold back a separate test dataset?",
                    options = listOf(
                        "To measure how accurately the model performs on brand-new unseen examples",
                        "To reduce disk space",
                        "To skip training completely"
                    ),
                    correctIndex = 0,
                    explanation = "Unseen test data reveals true generalization vs. memorization."
                )
            )
        ),
        Lesson(
            id = "aiml_a1",
            subjectId = "programming",
            courseId = "course_ai_ml",
            order = 3,
            title = "AI & ML Step 3: Neural Networks, Loss & Overfitting",
            summary = "Grasp layered neurons, gradient descent loss reduction, and how regularization prevents overfitting.",
            level = SkillLevel.ADVANCED,
            durationMinutes = 11,
            recommendedAudiences = listOf(AudienceGroup.COLLEGE_STUDENTS, AudienceGroup.WORKING_PROFESSIONALS),
            ageGuidance = mapOf(AudienceGroup.WORKING_PROFESSIONALS to "Watch validation loss alongside training loss—diverging curves signal overfitting early."),
            sections = listOf(
                LessonSection(
                    heading = "Gradient Descent & Generalization",
                    explanation = "During training, a neural network computes a loss score (how wrong it was) and nudges weights slightly downhill (gradient descent) to lower future errors.",
                    realWorldExample = "Recognizing handwritten digits or spoken Indian language audio.",
                    codeExample = """
                        weight = 2.0
                        learning_rate = 0.1
                        gradient = -4.0  # slope pointing uphill
                        weight = weight - learning_rate * gradient
                        print("Updated weight:", weight)
                    """.trimIndent(),
                    codeOutput = "Updated weight: 2.4"
                )
            ),
            exercises = listOf(
                PracticeExercise(
                    id = "aiml_a1_ex1",
                    title = "Try It: Spot Overfitting",
                    prompt = "If training accuracy is 99% but test accuracy is 61%, what problem is occurring and what helps fix it?",
                    hint = "Think of memorization vs generalization.",
                    sampleSolution = "Overfitting — fix with more diverse training data, simpler models, dropout, or early stopping.",
                    explanation = "A large gap between training and test accuracy means the model memorized noise."
                )
            ),
            keyTakeaways = listOf("Loss measures prediction error; gradient descent lowers loss step by step.", "Monitor validation metrics to catch overfitting."),
            quiz = listOf(
                QuizQuestion(
                    id = "aiml_a1_q1",
                    prompt = "What does 'overfitting' mean in Machine Learning?",
                    options = listOf(
                        "The model memorized training examples so closely that it performs poorly on new data",
                        "The model trains too slowly on GPUs",
                        "The dataset has zero labels"
                    ),
                    correctIndex = 0,
                    explanation = "Overfitting happens when a model fits noise in the training set instead of the true underlying pattern."
                )
            )
        )
    )
}
