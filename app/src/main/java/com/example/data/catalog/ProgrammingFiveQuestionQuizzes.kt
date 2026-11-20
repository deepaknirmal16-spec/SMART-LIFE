package com.example.data.catalog

import com.example.model.Lesson
import com.example.model.QuizQuestion

object ProgrammingFiveQuestionQuizzes {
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
        // Python (py_b1 already has 2 Qs -> add 3 more; others add 4)
        "py_b1" to listOf(
            q("py_b1_q3", "What does print('Hi ' + 'All') output in Python?", listOf("Hi All", "Hi+All", "Error"), 0, "Using + with two strings joins (concatenates) them together."),
            q("py_b1_q4", "Which variable name follows clean Python snake_case style?", listOf("study_minutes", "123score", "study-minutes"), 0, "Python variable names cannot start with digits or contain hyphens—snake_case with underscores is standard."),
            q("py_b1_q5", "What is the result of 10 - 3 * 2 in Python?", listOf("14", "4", "7"), 1, "Multiplication runs before subtraction: 3 * 2 = 6, then 10 - 6 = 4.")
        ),
        "py_b2" to listOf(
            q("py_b2_q2", "Which comparison operator checks whether two values are equal in Python?", listOf("=", "==", "!="), 1, "Double equals '==' compares two values; single '=' assigns a variable."),
            q("py_b2_q3", "When does the 'else:' branch execute?", listOf("When all preceding if / elif conditions were False", "Always first", "Only on Mondays"), 0, "'else:' acts as the fallback path when earlier checks do not match."),
            q("py_b2_q4", "What does input('Name: ') return by default in Python?", listOf("A string (str)", "Always a float", "A dictionary"), 0, "input() always reads user typing as text (str), so wrap numbers in int() or float() when doing math."),
            q("py_b2_q5", "If age = 15, what prints?\nif age >= 18:\n    print('Adult')\nelif age >= 13:\n    print('Teen')\nelse:\n    print('Child')", listOf("Adult", "Teen", "Child"), 1, "15 >= 18 is False, so Python checks elif 15 >= 13 (True) and prints 'Teen'.")
        ),
        "py_b3" to listOf(
            q("py_b3_q2", "How do you access the VERY FIRST item of items = ['Math', 'Python', 'English']?", listOf("items[0]", "items[1]", "items.first()"), 0, "Python lists use zero-based indexing, so index 0 is the first item."),
            q("py_b3_q3", "What does range(3) produce inside 'for i in range(3):'?", listOf("0, 1, 2", "1, 2, 3", "0, 1, 2, 3"), 0, "range(3) generates 3 numbers starting from 0: 0, 1, and 2."),
            q("py_b3_q4", "Which method adds a new item to the end of a Python list?", listOf("append()", "push()", "malloc()"), 0, "list.append(x) adds x smoothly onto the end of the list."),
            q("py_b3_q5", "What does len(['a', 'b', 'c']) return?", listOf("3", "2", "4"), 0, "len(...) returns the exact number of elements in a list or string.")
        ),
        "py_i1" to listOf(
            q("py_i1_q2", "How do you retrieve a value safely from a dictionary d without crashing if the key is missing?", listOf("d.get('key', 0)", "d.delete('key')", "d[999]"), 0, "dict.get(key, default) returns your fallback default cleanly instead of raising KeyError."),
            q("py_i1_q3", "What keyword starts a function definition in Python?", listOf("def", "func", "function"), 0, "'def' introduces a named reusable Python function."),
            q("py_i1_q4", "If a dictionary has prices = {'Pen': 20, 'Book': 80}, what is prices['Book']?", listOf("80", "20", "'Pen'"), 0, "Passing key 'Book' returns its mapped value 80."),
            q("py_i1_q5", "Why organize repeated formulas into functions?", listOf("Write once, test once, and reuse cleanly anywhere without copy-pasting", "To hide variables forever", "To make files longer"), 0, "Reusable functions reduce bugs and keep programs modular.")
        ),
        "py_a1" to listOf(
            q("py_a1_q2", "What file mode in open('log.txt', 'a') adds new lines to the end without erasing old content?", listOf("'a' (append)", "'w' (overwrite)", "'x'"), 0, "'a' appends to the end of an existing file; 'w' overwrites from scratch."),
            q("py_a1_q3", "Which exception is raised when calling int('hello')?", listOf("ValueError", "FileNotFoundError", "ZeroDivisionError"), 0, "Converting non-numeric text with int() triggers ValueError."),
            q("py_a1_q4", "Why catch specific exceptions like ValueError instead of bare 'except:'?", listOf("Bare except hides bugs like typos, whereas specific catches handle expected errors cleanly", "Python forbids try blocks", "It doubles file size"), 0, "Catching specific exceptions avoids masking unrelated coding mistakes."),
            q("py_a1_q5", "Why pass encoding='utf-8' when opening text files for multilingual apps?", listOf("So Hindi, Odia, Tamil, and accented scripts save reliably across operating systems", "To compress videos", "To skip lines"), 0, "UTF-8 supports every Indian and international script consistently.")
        ),

        // HTML & CSS
        "html_b1" to listOf(
            q("html_b1_q2", "Which heading level represents the main top-level title of a page?", listOf("<h1>", "<h6>", "<p>"), 0, "<h1> is the highest semantic heading level; <h2>–<h6> create nested subsections."),
            q("html_b1_q3", "In <a href='https://example.org'>Learn</a>, what is the visible clickable text?", listOf("Learn", "https://example.org", "a"), 0, "Text placed between <a> and </a> appears as the clickable link label."),
            q("html_b1_q4", "What tag wraps a normal block of body sentences?", listOf("<p>", "<head>", "<title>"), 0, "<p> stands for paragraph."),
            q("html_b1_q5", "Why prefer semantic headings (<h1>, <h2>) over just making <p> text bold?", listOf("Screen readers and search engines rely on real headings to outline the page", "Bold text doesn't work in browsers", "<p> cannot hold words"), 0, "Semantic tags preserve clear document structure for assistive technology.")
        ),
        "html_b2" to listOf(
            q("html_b2_q2", "Which HTML tag creates a NUMBERED (ordered) list of steps?", listOf("<ol>", "<ul>", "<div>"), 0, "<ol> renders ordered 1, 2, 3 steps; <ul> creates bullet points."),
            q("html_b2_q3", "What tag wraps each individual item inside <ul> or <ol>?", listOf("<li>", "<item>", "<p>"), 0, "<li> stands for list item."),
            q("html_b2_q4", "Which HTML5 landmark tag identifies the primary unique content of a page?", listOf("<main>", "<span>", "<br>"), 0, "<main> helps keyboards and screen readers jump straight to core page content."),
            q("html_b2_q5", "Which attribute on <img> specifies the image file path or URL?", listOf("src", "href", "class"), 0, "'src' stands for source path of the image.")
        ),
        "html_b3" to listOf(
            q("html_b3_q2", "Which CSS property rounds the corners of a card?", listOf("border-radius", "margin-top", "line-height"), 0, "border-radius softens sharp box corners into modern rounded shapes."),
            q("html_b3_q3", "What symbol precedes a class selector inside a CSS stylesheet?", listOf("A dot (.)", "A hash (#)", "A star (*)"), 0, ".card matches every HTML element with class='card'."),
            q("html_b3_q4", "Which CSS property controls text color?", listOf("color", "background-color", "padding"), 0, "'color' sets foreground text color; 'background-color' fills behind it."),
            q("html_b3_q5", "Why ensure high contrast between text color and card background color?", listOf("To keep reading comfortable outdoors and for users with low vision", "To remove padding", "To hide borders"), 0, "Strong contrast improves legibility and meets accessibility standards.")
        ),
        "html_i1" to listOf(
            q("html_i1_q2", "What CSS property turns an element into a Flexbox layout container?", listOf("display: flex", "position: grid", "float: wrap"), 0, "Setting display: flex aligns direct children along the main axis."),
            q("html_i1_q3", "Which Flexbox property adds even space between wrapped flex children without outer edge clutter?", listOf("gap", "font-size", "opacity"), 0, "'gap: 12px' spaces rows and columns cleanly inside flex containers."),
            q("html_i1_q4", "What does align-items: center control inside a horizontal flex row?", listOf("Vertical centering along the cross axis", "Font family", "Page title"), 0, "In a standard row, justify-content aligns horizontally and align-items aligns vertically."),
            q("html_i1_q5", "How can you make flex children stack vertically top-to-bottom?", listOf("flex-direction: column", "flex-wrap: nowrap", "display: none"), 0, "flex-direction: column rotates the main axis vertically.")
        ),
        "html_a1" to listOf(
            q("html_a1_q2", "In CSS Grid, what does 'repeat(auto-fit, minmax(220px, 1fr))' achieve?", listOf("Automatically fits as many 220px+ columns as fit the screen width", "Locks the layout to 10 pixels wide", "Deletes mobile cards"), 0, "auto-fit + minmax builds responsive multi-column grids effortlessly."),
            q("html_a1_q3", "Where are global CSS design tokens (custom variables) typically declared?", listOf(":root { --brand-color: ... }", "<footer>", "<title>"), 0, ":root exposes CSS variables across the entire document."),
            q("html_a1_q4", "What HTML input type validates basic email formatting automatically on mobile keyboards?", listOf("type='email'", "type='password'", "type='range'"), 0, "type='email' surfaces the '@' key cleanly and checks basic address syntax."),
            q("html_a1_q5", "What function reads a CSS custom variable like --accent?", listOf("var(--accent)", "get(--accent)", "${'$'}accent"), 0, "var(--name) substitutes the defined CSS variable token.")
        ),

        // JavaScript
        "js_b1" to listOf(
            q("js_b1_q2", "Which keyword creates a constant binding that cannot be reassigned?", listOf("const", "var", "mutable"), 0, "const catches accidental reassignments early."),
            q("js_b1_q3", "What does const add = (a, b) => a + b; return when called as add(4, 9)?", listOf("13", "49", "undefined"), 0, "Single-expression arrow functions return the result of a + b automatically."),
            q("js_b1_q4", "Which operator checks strict equality (same value AND same type) in modern JavaScript?", listOf("===", "=", "=?"), 0, "Triple equals '===' avoids surprising type-coercion bugs."),
            q("js_b1_q5", "Which syntax builds a template string embedding variable 'name'?", listOf("`Hello, ${'$'}{name}`", "'Hello, [name]'", "print(name)"), 0, "Backticks (`) with ${'$'}{...} interpolate values cleanly.")
        ),
        "js_i1" to listOf(
            q("js_i1_q2", "Which array method keeps only elements passing a true/false test?", listOf(".filter()", ".push()", ".join()"), 0, ".filter() returns a new array containing matching items."),
            q("js_i1_q3", "What method attaches a click handler to a button element cleanly in modern JS?", listOf("button.addEventListener('click', handler)", "button.onClickNow()", "console.click()"), 0, "addEventListener supports clean separation between HTML markup and JS behavior."),
            q("js_i1_q4", "Does array.map(...) modify the original array or create a new array?", listOf("It creates and returns a new transformed array", "It deletes the original array", "It converts numbers to CSS"), 0, "map() is non-mutating and returns a fresh array of the same length."),
            q("js_i1_q5", "What does [10, 20, 30].filter(n => n > 15) return?", listOf("[20, 30]", "[10]", "60"), 0, "Only 20 and 30 satisfy > 15.")
        ),
        "js_a1" to listOf(
            q("js_a1_q2", "Why must the 'await' keyword appear inside an 'async' function (or module top-level)?", listOf("So JavaScript can pause that async operation without freezing user clicks/UI", "To stop loops forever", "To skip JSON parsing"), 0, "Async/await keeps the browser responsive during network calls."),
            q("js_a1_q3", "Does fetch() automatically reject on a 404 Not Found HTTP response?", listOf("No—you must check response.ok and throw if false", "Yes always", "Fetch ignores URLs"), 0, "fetch() resolves on any server HTTP response; checking response.ok catches 4xx/5xx errors."),
            q("js_a1_q4", "Which method parses a fetch Response body as a JavaScript object?", listOf("await response.json()", "response.toHtml()", "JSON.stringify(response)"), 0, "response.json() asynchronously parses a JSON response stream."),
            q("js_a1_q5", "Which block runs cleanly regardless of whether try succeeded or catch caught an error?", listOf("finally { ... }", "else if", "break"), 0, "finally is ideal for turning off a 'Loading...' spinner cleanly.")
        ),

        // Web Development
        "web_b1" to listOf(
            q("web_b1_q2", "What HTTP status code means the requested page or resource was NOT found?", listOf("404", "200", "201"), 0, "404 signals Not Found; 200 signals OK."),
            q("web_b1_q3", "Which protocol sends a browser's request when you simply view an article?", listOf("GET", "DELETE", "CSS"), 0, "GET retrieves pages or data cleanly without changing server state."),
            q("web_b1_q4", "What role does DNS play when you type an address like example.org?", listOf("It translates the human domain name into the server's numeric IP address", "It paints CSS borders", "It compiles Python"), 0, "DNS acts like the internet's address book."),
            q("web_b1_q5", "Name the trio of core technologies every web browser runs natively:", listOf("HTML (structure), CSS (style), JavaScript (interactivity)", "C, SQL, Assembly", "PDF, PNG, MP3"), 0, "Browsers combine HTML, CSS, and JS to render interactive pages.")
        ),
        "web_i1" to listOf(
            q("web_i1_q2", "Which quote style does strict JSON require around keys and text strings?", listOf("Double quotes (\"key\")", "Single quotes ('key')", "No quotes"), 0, "Standard JSON requires double quotes for keys and string values."),
            q("web_i1_q3", "Which HTTP header tells an API server you are sending a JSON body?", listOf("Content-Type: application/json", "Background: red", "Host: offline"), 0, "Content-Type informs the server parser how to decode the body."),
            q("web_i1_q4", "Which HTTP status code indicates a newly created resource succeeded on POST?", listOf("201 Created (or 200 OK)", "404 Not Found", "500 Server Error"), 0, "2xx codes confirm successful API requests."),
            q("web_i1_q5", "Why keep trailing commas out of JSON objects?", listOf("Standard JSON parsers reject trailing commas with a syntax error", "Trailing commas add spaces", "Trailing commas encrypt keys"), 0, "Strict JSON does not allow commas after the last property.")
        ),
        "web_a1" to listOf(
            q("web_a1_q2", "What vulnerability occurs when untrusted user text executes injected <script> tags in browsers?", listOf("Cross-Site Scripting (XSS)", "CSS Flexbox", "Responsive Grid"), 0, "Escaping user text via textContent blocks XSS script injection."),
            q("web_a1_q3", "Where should private API keys for third-party APIs or databases stay?", listOf("Securely on a backend server or protected environment, never inside client JS", "Inside index.html comments", "Inside CSS"), 0, "Anything shipped to a browser can be read by anyone inspecting network/source."),
            q("web_a1_q4", "Why compress large images and ship modern sizes on mobile web pages?", listOf("Pages load fast and save mobile data for learners on slower networks", "To blur headings", "To disable links"), 0, "Performance makes free education accessible on budget phones and rural networks."),
            q("web_a1_q5", "Why validate submitted form data on the server even when HTML/JS already checks inputs?", listOf("Client checks can be bypassed by direct HTTP requests—server validation ensures integrity", "HTML inputs never render", "Servers hate numbers"), 0, "Always treat client validation as UX convenience and server validation as security.")
        ),

        // Java
        "java_b1" to listOf(
            q("java_b1_q2", "What symbol ends normal Java statements?", listOf("Semicolon (;)", "Colon (:)", "Arrow (=>)"), 0, "Every Java statement ends with a semicolon ';'."),
            q("java_b1_q3", "Which Java type holds true or false values?", listOf("boolean", "int", "char"), 0, "boolean stores logical true/false conditions."),
            q("java_b1_q4", "Where does execution start in a standard Java console application?", listOf("public static void main(String[] args)", "startProgram()", "index.html"), 0, "The JVM looks specifically for the main(String[] args) entry method."),
            q("java_b1_q5", "Which class prints text followed by a new line in Java?", listOf("System.out.println(...)", "printLine()", "console.log()"), 0, "System.out.println writes output plus a newline.")
        ),
        "java_i1" to listOf(
            q("java_i1_q2", "How do you check how many elements are currently in a Java ArrayList called list?", listOf("list.size()", "list.length", "len(list)"), 0, "Collections in Java use the .size() method."),
            q("java_i1_q3", "When does a Java constructor run?", listOf("Automatically when you create a new object with 'new ClassName(...)'", "Only when the app crashes", "Never"), 0, "Constructors initialize fields of newly created objects."),
            q("java_i1_q4", "Why use an enhanced for-each loop (for (Book b : books))?", listOf("Cleaner syntax with zero risk of off-by-one index errors", "It deletes half the list", "It skips strings"), 0, "For-each loops simplify iterating every item sequentially."),
            q("java_i1_q5", "What is the relationship between a Class and an Object?", listOf("A class is the blueprint; an object is a concrete instance built from that blueprint", "They are unrelated", "An object compiles Java into Python"), 0, "Many distinct objects can be constructed from one shared class blueprint.")
        ),
        "java_a1" to listOf(
            q("java_a1_q2", "Which keyword lets a Java class adopt an interface contract?", listOf("implements", "imports", "includes"), 0, "Classes 'implements InterfaceName' to fulfill all methods declared in the interface."),
            q("java_a1_q3", "In a Java Stream pipeline, what does .map(x -> x * 2) do?", listOf("Transforms each stream element using the lambda function", "Filters out evens", "Writes files"), 0, "map() transforms elements one-for-one in a readable pipeline."),
            q("java_a1_q4", "Which block catches runtime exceptions in Java safely?", listOf("try { ... } catch (ExceptionType e) { ... }", "if/elif", "struct"), 0, "try/catch handles checked and runtime exceptions cleanly without abrupt termination."),
            q("java_a1_q5", "Why mark exception catches specifically (e.g., NumberFormatException) before broad Exception?", listOf("To react accurately to expected failures without hiding unexpected bugs", "Because Java forbids numbers", "To speed up monitors"), 0, "Targeted exception handling makes debugging and recovery reliable.")
        ),

        // C Programming
        "c_b1" to listOf(
            q("c_b1_q2", "Which header file provides printf() and scanf() in C?", listOf("<stdio.h>", "<math.css>", "<iostream>"), 0, "stdio.h stands for Standard Input/Output header."),
            q("c_b1_q3", "What does 'return 0;' at the end of C's main() tell the operating system?", listOf("The program finished successfully with zero errors", "Loop 0 times", "Erase memory"), 0, "Exit status 0 signals clean completion across C/Unix conventions."),
            q("c_b1_q4", "Which format specifier prints a floating-point decimal number in printf()?", listOf("%f", "%d", "%s"), 0, "%f prints float/double values; %d prints integers; %s prints strings."),
            q("c_b1_q5", "How many times does 'for (int i = 0; i < 4; i++)' run?", listOf("4 times (i = 0, 1, 2, 3)", "3 times", "5 times"), 0, "Starting at 0 and stopping when i < 4 runs for 0, 1, 2, and 3.")
        ),
        "c_i1" to listOf(
            q("c_i1_q2", "What does the '*' operator mean when placed before an existing pointer variable (*ptr = 10;)?", listOf("Dereferencing: write 10 into the memory address pointed to by ptr", "Multiplying by 10", "Creating a string"), 0, "Dereferencing visits the target memory cell stored inside the pointer."),
            q("c_i1_q3", "How are strings stored in standard C?", listOf("As arrays of char ending with a '\\0' null terminator", "As HTML divs", "As unlimited objects"), 0, "C relies on the '\\0' byte to know where a char string stops."),
            q("c_i1_q4", "Why must array accesses stay within indices 0 to length - 1 in C?", listOf("C does not automatically bounds-check arrays, so reading past ends causes undefined behavior", "C bans arrays over size 2", "Index 0 doesn't exist"), 0, "Tracking array length prevents dangerous out-of-bounds memory reads/writes."),
            q("c_i1_q5", "If int a = 5; int *p = &a;, what value does *p evaluate to?", listOf("5", "Address of a", "0"), 0, "p holds a's address, so dereferencing *p reads 5.")
        ),
        "c_a1" to listOf(
            q("c_a1_q2", "Where in memory does malloc() allocate blocks?", listOf("On the heap, surviving until free() is called", "Inside CPU registers only", "On paper"), 0, "Heap allocations outlive single function calls until explicitly freed."),
            q("c_a1_q3", "Why check 'if (arr == NULL)' right after calling malloc()?", listOf("Because if memory allocation fails, using a NULL pointer crashes the program", "To allocate twice", "To rename structs"), 0, "Guarding against NULL prevents segmentation faults."),
            q("c_a1_q4", "Which keyword groups different fields (e.g., name and score) into one custom C type?", listOf("struct", "for", "printf"), 0, "struct bundles related variables cleanly together."),
            q("c_a1_q5", "How do you access field 'score' through a struct pointer ptr?", listOf("ptr->score", "ptr::score", "ptr${'$'}score"), 0, "The arrow '->' operator accesses struct members through a pointer.")
        ),

        // C++
        "cpp_b1" to listOf(
            q("cpp_b1_q2", "Which C++ header provides std::cout for clean console printing?", listOf("<iostream>", "<stdio.py>", "<flexbox>"), 0, "<iostream> defines standard stream objects like std::cout and std::cin."),
            q("cpp_b1_q3", "What advantage does std::string have over raw C char arrays?", listOf("It tracks length safely and resizes automatically without buffer overflows", "It deletes text automatically", "It only holds 1 letter"), 0, "std::string handles memory and concatenation safely."),
            q("cpp_b1_q4", "What does '<<' do in std::cout << \"Hi\";?", listOf("Streams text/values into standard output", "Bit-shifts numbers into errors", "Starts a loop"), 0, "cout uses the stream insertion operator '<<'."),
            q("cpp_b1_q5", "Which parameter type lets a function modify a caller's int directly without pointers?", listOf("int& x (pass by reference)", "const int x", "void x"), 0, "Non-const references alias the original variable cleanly.")
        ),
        "cpp_i1" to listOf(
            q("cpp_i1_q2", "Which header provides std::vector in C++?", listOf("<vector>", "<list.js>", "<math>"), 0, "Include <vector> to use the dynamic std::vector container."),
            q("cpp_i1_q3", "How does a range-based loop iterate cleanly over std::vector<int> scores?", listOf("for (int s : scores)", "for (s in scores)", "foreach scores as s"), 0, "C++11 range-based for loops visit every element concisely."),
            q("cpp_i1_q4", "When does a std::vector release its allocated heap memory?", listOf("Automatically when it goes out of scope (RAII destructor)", "Only after calling free() manually", "Never"), 0, "Destructors guarantee clean automatic cleanup."),
            q("cpp_i1_q5", "Which member checks whether a vector has zero elements?", listOf("scores.empty()", "scores.null()", "scores.zero()"), 0, ".empty() returns true cleanly when size() == 0.")
        ),
        "cpp_a1" to listOf(
            q("cpp_a1_q2", "Which helper safely constructs a std::unique_ptr without raw 'new'?", listOf("std::make_unique<T>(...)", "malloc()", "new_raw()"), 0, "std::make_unique prevents exception-safety leaks and eliminates raw new."),
            q("cpp_a1_q3", "Can two std::unique_ptr variables copy and own the exact same object?", listOf("No—unique ownership can only be moved with std::move, never copied", "Yes, 100 times", "Only inside CSS"), 0, "Exclusive ownership ensures only one destructor frees the object."),
            q("cpp_a1_q4", "Which header gives std::sort, std::find, and std::count?", listOf("<algorithm>", "<iostream>", "<string>"), 0, "The STL <algorithm> header provides fast generic algorithms across iterators."),
            q("cpp_a1_q5", "What does RAII stand for in modern C++?", listOf("Resource Acquisition Is Initialization—tying cleanup to object lifetime", "Random Array Integer Input", "Recursive App Interface Index"), 0, "RAII prevents resource leaks cleanly even when exceptions occur.")
        ),

        // SQL
        "sql_b1" to listOf(
            q("sql_b1_q2", "Which SQL keyword limits how many rows a query returns?", listOf("LIMIT", "SELECT", "CREATE"), 0, "LIMIT N caps the output to at most N rows."),
            q("sql_b1_q3", "In a relational table, what represents a single student or book record?", listOf("A row", "A column", "An index"), 0, "Rows hold individual records; columns represent fields/attributes."),
            q("sql_b1_q4", "What does SELECT * FROM books; return?", listOf("All columns from the books table", "Zero columns", "Only column names"), 0, "The asterisk '*' selects every column in the table."),
            q("sql_b1_q5", "Which clause filters which rows match a condition like price < 100?", listOf("WHERE", "ORDER BY", "FROM"), 0, "WHERE keeps only rows satisfying your boolean filter.")
        ),
        "sql_i1" to listOf(
            q("sql_i1_q2", "How do you sort SQL results from highest score to lowest score?", listOf("ORDER BY score DESC", "ORDER BY score ASC", "GROUP BY score"), 0, "DESC sorts descending (highest first); ASC sorts ascending."),
            q("sql_i1_q3", "Which aggregate function adds values across a column?", listOf("SUM(...)", "JOIN", "WHERE"), 0, "SUM() computes numeric totals across rows or GROUP BY groups."),
            q("sql_i1_q4", "In SELECT level, COUNT(*) FROM lessons GROUP BY level;, what happens if GROUP BY is omitted?", listOf("Many SQL engines error or collapse everything into 1 single total row", "It deletes rows", "It creates a PDF"), 0, "Non-aggregated columns in SELECT must appear inside GROUP BY."),
            q("sql_i1_q5", "Which keyword removes duplicate values in SELECT DISTINCT category FROM items;?", listOf("DISTINCT", "UNIQUE_ROW", "FILTER"), 0, "DISTINCT returns each unique value only once.")
        ),
        "sql_a1" to listOf(
            q("sql_a1_q2", "What is a PRIMARY KEY in a relational database table?", listOf("A column (or pair) uniquely identifying every row in the table", "A CSS variable", "A temporary comment"), 0, "Primary keys enforce uniqueness and let foreign keys link cleanly."),
            q("sql_a1_q3", "Which JOIN keeps ALL rows from the left table even when no matching row exists in the right table?", listOf("LEFT JOIN", "INNER JOIN", "CROSS"), 0, "LEFT JOIN fills unmatched right-side fields with NULL rather than dropping left rows."),
            q("sql_a1_q4", "Why avoid repeating a student's full address and phone in every single quiz score row?", listOf("To eliminate duplicate storage and keep edits consistent in one Student row (normalization)", "To slow down disks", "Tables allow only 2 rows"), 0, "Separating tables linked by foreign keys prevents inconsistent duplicate copies."),
            q("sql_a1_q5", "When joining tables a and b, what keyword introduces the matching key condition?", listOf("ON (e.g., ON students.id = loans.student_id)", "INSERT", "LIMIT"), 0, "JOIN ... ON specifies how rows from both tables pair up.")
        ),

        // Android
        "and_b1" to listOf(
            q("and_b1_q2", "Which annotation tells the Jetpack Compose compiler a function renders UI?", listOf("@Composable", "@Database", "@Serializable"), 0, "@Composable enables declarative Compose UI functions."),
            q("and_b1_q3", "Which Compose component arranges children side by side horizontally?", listOf("Row", "Column", "Scaffold"), 0, "Row lays out items horizontally; Column lays them out vertically."),
            q("and_b1_q4", "Why set meaningful contentDescription on clickable Icons or Images?", listOf("So TalkBack screen readers describe the control clearly to blind users", "To add drop shadows", "To change Kotlin version"), 0, "Accessibility descriptions make Android apps usable for everyone."),
            q("and_b1_q5", "Which Material 3 container creates an elevated rounded card surface?", listOf("Card", "Flow", "NavController"), 0, "Card follows M3 shapes, surface colors, and elevation tokens cleanly.")
        ),
        "and_i1" to listOf(
            q("and_i1_q2", "Why pass a stable 'key = { it.id }' inside LazyColumn items(...)?", listOf("Compose can track, animate, and preserve item state accurately across reorders", "It disables scrolling", "It locks the screen"), 0, "Stable keys prevent needless recompositions and visual glitches when lists update."),
            q("and_i1_q3", "Which Compose state holder survives screen rotation?", listOf("rememberSaveable", "remember", "mutableListOf"), 0, "rememberSaveable stores values in a Bundle across configuration changes."),
            q("and_i1_q4", "What happens automatically in Compose when a State value read inside a Composable changes?", listOf("Only the affected scopes recompose to reflect the new state", "The entire app uninstalls", "Android reboots"), 0, "Smart recomposition keeps Compose UI fast and reactive."),
            q("and_i1_q5", "Why enforce a minimum 48.dp touch target on interactive icons/buttons?", listOf("For comfortable, accessible tapping across fingers and motor needs", "To waste screen height", "Icons require 48 colors"), 0, "Android accessibility guidelines recommend at least 48dp × 48dp touch targets.")
        ),
        "and_a1" to listOf(
            q("and_a1_q2", "Which Room annotation marks an interface containing SQL queries?", listOf("@Dao", "@Entity", "@Composable"), 0, "@Dao defines Data Access Object methods generated by Room."),
            q("and_a1_q3", "Why return Flow<List<...>> from a Room DAO query?", listOf("Room automatically emits updated lists whenever underlying table rows change", "Flow pauses the network forever", "It skips SQLite"), 0, "Reactive Flows keep the UI synchronized effortlessly with local storage."),
            q("and_a1_q4", "In MVVM architecture, what does the ViewModel hold?", listOf("Screen UI state (StateFlow) and user action handlers, surviving configuration changes", "Direct Activity references", "Raw HTML files"), 0, "ViewModels decouple business state from Android lifecycle recreation."),
            q("and_a1_q5", "Why use 'viewModelScope.launch' when triggering repository writes from a ViewModel?", listOf("Coroutines automatically cancel cleanly if the ViewModel is cleared, preventing leaks", "It blocks the main thread", "It disables Room"), 0, "Structured concurrency scopes async work safely to ViewModel lifetime.")
        ),

        // AI & ML
        "aiml_b1" to listOf(
            q("aiml_b1_q2", "In ML predicting exam marks from study hours, what is the predicted exam mark called?", listOf("The label (target output)", "The syntax error", "The stylesheet"), 0, "Inputs are features; the target value being predicted is the label."),
            q("aiml_b1_q3", "What does the 'weight' (slope) do in predicted = weight * hours + bias?", listOf("Controls how much the prediction increases for each extra hour studied", "Deletes bias", "Rounds text"), 0, "Weights capture feature strength; bias sets the baseline offset."),
            q("aiml_b1_q4", "Why does Python's abs(actual - predicted) help evaluate numeric errors?", listOf("It treats missing high (+4) and low (-4) evenly without negatives canceling out", "It turns integers to strings", "It removes data"), 0, "Absolute error measures error magnitude regardless of sign."),
            q("aiml_b1_q5", "What happens when real training examples are too noisy or wrong?", listOf("'Garbage in, garbage out'—the learned model makes poor predictions", "The model repairs corrupted labels automatically", "Error hits 0%"), 0, "Clean, accurate training data is the foundation of trustworthy ML.")
        ),
        "aiml_i1" to listOf(
            q("aiml_i1_q2", "Why can a 99% accuracy classifier still be useless on a rare-disease dataset where 99% of people are healthy?", listOf("A model that always predicts 'healthy' achieves 99% accuracy while missing every sick case", "Percentages stop at 99", "Training data was too colorful"), 0, "On imbalanced datasets, check precision/recall alongside plain accuracy."),
            q("aiml_i1_q3", "How does a Decision Tree classify a new item?", listOf("By following a sequence of clear yes/no feature questions down to a leaf prediction", "By guessing randomly", "By compressing JPEGs"), 0, "Decision trees split features step by step into interpretable decision paths."),
            q("aiml_i1_q4", "If a dataset has 100 rows, how many rows typically go to an 80/20 train/test split?", listOf("80 rows for training, 20 unseen rows for testing", "5 rows total", "100 test, 0 train"), 0, "80/20 leaves plenty of examples to train while keeping a reliable test evaluation."),
            q("aiml_i1_q5", "When should you inspect your test set during model tuning?", listOf("Only AFTER training/selecting parameters on a validation split—avoid leaking test answers!", "Copy test rows into training", "Ignore accuracy"), 0, "Keeping the test set untouched yields an honest real-world estimate.")
        ),
        "aiml_a1" to listOf(
            q("aiml_a1_q2", "What does a 'loss function' measure during neural network training?", listOf("How far the model's predictions are from true target labels", "Battery percentage", "RAM speed"), 0, "Lowering the loss score means predictions match targets more closely."),
            q("aiml_a1_q3", "What role does the 'learning rate' play in gradient descent?", listOf("Controls step size when nudging weights downhill—too big overshoots, too tiny crawls", "Turns off GPUs", "Encrypts strings"), 0, "A well-chosen learning rate guides stable, steady convergence."),
            q("aiml_a1_q4", "Name two proven techniques to reduce overfitting in Machine Learning:", listOf("More diverse training data, simpler models/regularization, dropout, or early stopping", "Memorizing test labels", "Deleting validation sets"), 0, "Regularization and diverse examples force models to learn real general patterns."),
            q("aiml_a1_q5", "When training loss keeps dropping while validation loss starts climbing upward, what is happening?", listOf("Overfitting has started—early stopping around the validation minimum preserves generalization", "The model just started running", "Data was deleted"), 0, "Diverging train vs. validation curves are the clearest early signal of overfitting.")
        )
    )
}
