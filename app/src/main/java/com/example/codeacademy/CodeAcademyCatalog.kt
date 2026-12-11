package com.example.codeacademy

/**
 * Complete catalog for NEXORA CODE ACADEMY — 20 Programming Languages & 4-Level Learning System.
 * Every language includes interactive multi-level lessons, annotated code, hands-on exercises, hints, and solutions.
 */
object CodeAcademyCatalog {

    private data class LanguageSeed(
        val id: String,
        val name: String,
        val badge: String,
        val category: String,
        val accentHex: Long,
        val tagline: String,
        val ext: String,
        val helloCode: String,
        val helloOut: String,
        val loopCode: String,
        val loopOut: String,
        val oopCode: String,
        val oopOut: String,
        val proCode: String,
        val proOut: String
    )

    private val languageSeeds: List<LanguageSeed> = listOf(
        LanguageSeed(
            id = "python", name = "Python", badge = "PY", category = "AI & Backend",
            accentHex = 0xFF38BDF8, tagline = "AI, Data Science, Automation & Backend", ext = ".py",
            helloCode = "name = \"NEXORA\"\nlevel = 1\nprint(f\"Welcome to {name} Level {level}\")",
            helloOut = "Welcome to NEXORA Level 1",
            loopCode = "total = 0\nfor i in range(1, 6):\n    total = total + i\nprint(\"Sum:\", total)",
            loopOut = "Sum: 15",
            oopCode = "def summarize_scores(scores):\n    avg = sum(scores) / len(scores)\n    return round(avg, 1)\nprint(\"Average:\", summarize_scores([88, 92, 96]))",
            oopOut = "Average: 92.0",
            proCode = "def moving_avg(values, window):\n    out = []\n    for i in range(len(values) - window + 1):\n        out.append(sum(values[i:i+window]) / window)\n    return out\nprint(moving_avg([10, 20, 30, 40], 2))",
            proOut = "[15.0, 25.0, 35.0]"
        ),
        LanguageSeed(
            id = "java", name = "Java", badge = "JAVA", category = "Enterprise & Android",
            accentHex = 0xFFF59E0B, tagline = "Enterprise Backends, JVM & High-Scale Systems", ext = ".java",
            helloCode = "public class Main {\n  public static void main(String[] args) {\n    String academy = \"NEXORA\";\n    System.out.println(\"Hello \" + academy);\n  }\n}",
            helloOut = "Hello NEXORA",
            loopCode = "int sum = 0;\nfor (int i = 1; i <= 5; i++) { sum += i; }\nSystem.out.println(\"Sum: \" + sum);",
            loopOut = "Sum: 15",
            oopCode = "record Task(String title, boolean done) {}\nvar t = new Task(\"Learn OOP\", true);\nSystem.out.println(t.title() + \": \" + t.done());",
            oopOut = "Learn OOP: true",
            proCode = "List<Integer> nums = List.of(2, 4, 6);\nint total = nums.stream().mapToInt(n -> n * n).sum();\nSystem.out.println(\"Squares: \" + total);",
            proOut = "Squares: 56"
        ),
        LanguageSeed(
            id = "javascript", name = "JavaScript", badge = "JS", category = "Web & Full-Stack",
            accentHex = 0xFFEAB308, tagline = "Interactive Web Apps, Node.js & APIs", ext = ".js",
            helloCode = "const platform = 'NEXORA Code Academy';\nconsole.log(`Ready: ${'$'}{platform}`);",
            helloOut = "Ready: NEXORA Code Academy",
            loopCode = "const nums = [1, 2, 3, 4, 5];\nconst sum = nums.reduce((a, b) => a + b, 0);\nconsole.log('Total:', sum);",
            loopOut = "Total: 15",
            oopCode = "class Learner {\n  constructor(name) { this.name = name; }\n  greet() { return `Hi ${'$'}{this.name}`; }\n}\nconsole.log(new Learner('Ava').greet());",
            oopOut = "Hi Ava",
            proCode = "async function fetchStatus() {\n  return { ok: true, service: 'nexora-api' };\n}\nfetchStatus().then(res => console.log(res.service));",
            proOut = "nexora-api"
        ),
        LanguageSeed(
            id = "typescript", name = "TypeScript", badge = "TS", category = "Web & Full-Stack",
            accentHex = 0xFF3B82F6, tagline = "Type-Safe Modern Frontend & Scalable Node Services", ext = ".ts",
            helloCode = "interface Course { title: string; level: number; }\nconst c: Course = { title: 'TypeScript Core', level: 1 };\nconsole.log(`${'$'}{c.title} L${'$'}{c.level}`);",
            helloOut = "TypeScript Core L1",
            loopCode = "const scores: number[] = [80, 90, 100];\nconst avg = scores.reduce((a, b) => a + b, 0) / scores.length;\nconsole.log(avg);",
            loopOut = "90",
            oopCode = "function identity<T>(value: T): T { return value; }\nconsole.log(identity<string>('Generic Safe'));",
            oopOut = "Generic Safe",
            proCode = "type ApiResult<T> = { ok: true; data: T } | { ok: false; error: string };\nconst r: ApiResult<number> = { ok: true, data: 200 };\nconsole.log(r.ok ? r.data : r.error);",
            proOut = "200"
        ),
        LanguageSeed(
            id = "c", name = "C", badge = "C", category = "Systems & Embedded",
            accentHex = 0xFF60A5FA, tagline = "Operating Systems, Compilers & Low-Level Memory", ext = ".c",
            helloCode = "#include <stdio.h>\nint main() {\n  printf(\"NEXORA C Engine Ready\\n\");\n  return 0;\n}",
            helloOut = "NEXORA C Engine Ready",
            loopCode = "int sum = 0;\nfor (int i = 1; i <= 5; i++) sum += i;\nprintf(\"Sum=%d\\n\", sum);",
            loopOut = "Sum=15",
            oopCode = "int value = 42;\nint *ptr = &value;\nprintf(\"Dereferenced: %d\\n\", *ptr);",
            oopOut = "Dereferenced: 42",
            proCode = "typedef struct { int id; double score; } Student;\nStudent s = { 1, 98.5 };\nprintf(\"ID:%d Score:%.1f\\n\", s.id, s.score);",
            proOut = "ID:1 Score:98.5"
        ),
        LanguageSeed(
            id = "cpp", name = "C++", badge = "C++", category = "Systems & Games",
            accentHex = 0xFF818CF8, tagline = "High-Performance Engines, Competitive Algorithms & Robotics", ext = ".cpp",
            helloCode = "#include <iostream>\nint main() {\n  std::cout << \"NEXORA C++20\" << std::endl;\n}",
            helloOut = "NEXORA C++20",
            loopCode = "std::vector<int> v = {3, 1, 4, 2};\nstd::sort(v.begin(), v.end());\nstd::cout << v.front() << \"..\" << v.back();",
            loopOut = "1..4",
            oopCode = "class Vector2 { public: int x, y; int dot(Vector2 o) { return x*o.x + y*o.y; } };\nVector2 a{2, 3}, b{4, 5};\nstd::cout << a.dot(b);",
            oopOut = "23",
            proCode = "auto ptr = std::make_unique<int>(99);\nstd::cout << \"SmartPtr=\" << *ptr;",
            proOut = "SmartPtr=99"
        ),
        LanguageSeed(
            id = "csharp", name = "C#", badge = "C#", category = "Apps & Games",
            accentHex = 0xFFA855F7, tagline = ".NET Cloud Services, Unity Games & Enterprise Apps", ext = ".cs",
            helloCode = "using System;\nConsole.WriteLine(\"NEXORA .NET Ready\");",
            helloOut = "NEXORA .NET Ready",
            loopCode = "int[] data = { 2, 4, 6, 8 };\nConsole.WriteLine(data.Sum());",
            loopOut = "20",
            oopCode = "public record Badge(string Name, int Xp);\nvar b = new Badge(\"Builder\", 100);\nConsole.WriteLine(b.Name);",
            oopOut = "Builder",
            proCode = "var evens = Enumerable.Range(1, 10).Where(x => x % 2 == 0).Count();\nConsole.WriteLine($\"Evens: {evens}\");",
            proOut = "Evens: 5"
        ),
        LanguageSeed(
            id = "html", name = "HTML", badge = "HTML", category = "Web Frontend",
            accentHex = 0xFFF97316, tagline = "Semantic Document Structure & Accessible Web UI", ext = ".html",
            helloCode = "<main>\n  <h1>NEXORA Portfolio</h1>\n  <p>Accessible semantic markup</p>\n</main>",
            helloOut = "NEXORA Portfolio",
            loopCode = "<nav aria-label=\"Main\">\n  <a href=\"#projects\">Projects</a>\n  <a href=\"#contact\">Contact</a>\n</nav>",
            loopOut = "Projects",
            oopCode = "<form>\n  <label for=\"email\">Email</label>\n  <input id=\"email\" type=\"email\" required />\n</form>",
            oopOut = "Email",
            proCode = "<article data-status=\"live\">\n  <header><h2>Production Landing Card</h2></header>\n</article>",
            proOut = "Production Landing Card"
        ),
        LanguageSeed(
            id = "css", name = "CSS", badge = "CSS", category = "Web Frontend",
            accentHex = 0xFF06B6D4, tagline = "Responsive Grid, Flexbox, Animations & Design Systems", ext = ".css",
            helloCode = ".hero-card {\n  display: flex;\n  gap: 16px;\n  border-radius: 16px;\n}",
            helloOut = "display: flex",
            loopCode = ".grid-board {\n  display: grid;\n  grid-template-columns: repeat(3, 1fr);\n}",
            loopOut = "grid-template-columns",
            oopCode = ":root { --neon-blue: #38BDF8; }\n.btn { background: var(--neon-blue); color: #080D19; }",
            oopOut = "--neon-blue",
            proCode = "@media (min-width: 768px) {\n  .layout { grid-template-columns: 280px 1fr; }\n}",
            proOut = "min-width: 768px"
        ),
        LanguageSeed(
            id = "php", name = "PHP", badge = "PHP", category = "Web Backend",
            accentHex = 0xFF8B5CF6, tagline = "Server-Side Web Platforms, Laravel & REST APIs", ext = ".php",
            helloCode = "<?php\n\$app = \"NEXORA PHP\";\necho \"Booted: \" . \$app;\n?>",
            helloOut = "Booted: NEXORA PHP",
            loopCode = "<?php\n\$nums = [10, 20, 30];\necho array_sum(\$nums);\n?>",
            loopOut = "60",
            oopCode = "<?php\nfunction safeHtml(string \$s): string { return htmlspecialchars(\$s, ENT_QUOTES); }\necho safeHtml(\"<b>ok</b>\");\n?>",
            oopOut = "&lt;b&gt;ok&lt;/b&gt;",
            proCode = "<?php\n\$payload = [\"status\" => \"ok\", \"version\" => 2];\necho json_encode(\$payload);\n?>",
            proOut = "\"status\":\"ok\""
        ),
        LanguageSeed(
            id = "sql", name = "SQL", badge = "SQL", category = "Databases",
            accentHex = 0xFF10B981, tagline = "Relational Queries, Indexing, Analytics & Transactions", ext = ".sql",
            helloCode = "SELECT name, xp FROM students WHERE xp >= 100 ORDER BY xp DESC;",
            helloOut = "SELECT name, xp",
            loopCode = "SELECT course_id, COUNT(*) AS learners FROM enrollments GROUP BY course_id;",
            loopOut = "GROUP BY course_id",
            oopCode = "SELECT s.name, p.title FROM students s INNER JOIN projects p ON s.id = p.student_id;",
            oopOut = "INNER JOIN projects",
            proCode = "CREATE INDEX idx_students_xp ON students(xp DESC);\nEXPLAIN QUERY PLAN SELECT * FROM students WHERE xp > 500;",
            proOut = "idx_students_xp"
        ),
        LanguageSeed(
            id = "kotlin", name = "Kotlin", badge = "KT", category = "Android & Multiplatform",
            accentHex = 0xFF7C3AED, tagline = "Modern Android, Jetpack Compose & Coroutines", ext = ".kt",
            helloCode = "fun main() {\n  val studio = \"NEXORA Kotlin\"\n  println(\"Running \$studio\")\n}",
            helloOut = "Running NEXORA Kotlin",
            loopCode = "val squares = (1..5).map { it * it }\nprintln(squares.sum())",
            loopOut = "55",
            oopCode = "data class Lesson(val title: String, val done: Boolean)\nval l = Lesson(\"Coroutines\", true)\nprintln(l.title)",
            oopOut = "Coroutines",
            proCode = "sealed interface UiState { data object Loading : UiState; data class Ready(val count: Int) : UiState }\nval s: UiState = UiState.Ready(20)\nprintln(s)",
            proOut = "Ready(count=20)"
        ),
        LanguageSeed(
            id = "swift", name = "Swift", badge = "SW", category = "Apple Platforms",
            accentHex = 0xFFFB7185, tagline = "iOS, macOS, SwiftUI & Safe Native Performance", ext = ".swift",
            helloCode = "let platform = \"NEXORA Swift\"\nprint(\"Hello \\(platform)\")",
            helloOut = "Hello NEXORA Swift",
            loopCode = "let values = [2, 4, 6]\nprint(values.reduce(0, +))",
            loopOut = "12",
            oopCode = "struct Developer { let name: String; let level: Int }\nlet dev = Developer(name: \"Leo\", level: 2)\nprint(dev.name)",
            oopOut = "Leo",
            proCode = "enum ResultState { case ready(Int), failed(String) }\nlet state = ResultState.ready(100)\nprint(state)",
            proOut = "ready(100)"
        ),
        LanguageSeed(
            id = "go", name = "Go", badge = "GO", category = "Cloud & Microservices",
            accentHex = 0xFF22D3EE, tagline = "Concurrent Cloud Services, DevOps CLIs & Distributed Systems", ext = ".go",
            helloCode = "package main\nimport \"fmt\"\nfunc main() { fmt.Println(\"NEXORA Go Service\") }",
            helloOut = "NEXORA Go Service",
            loopCode = "sum := 0\nfor i := 1; i <= 5; i++ { sum += i }\nfmt.Println(sum)",
            loopOut = "15",
            oopCode = "type Worker struct { ID int }\nfunc (w Worker) Run() string { return \"active\" }\nfmt.Println(Worker{ID: 1}.Run())",
            oopOut = "active",
            proCode = "ch := make(chan string, 1)\nch <- \"goroutine ok\"\nfmt.Println(<-ch)",
            proOut = "goroutine ok"
        ),
        LanguageSeed(
            id = "rust", name = "Rust", badge = "RS", category = "Systems & Security",
            accentHex = 0xFFEA580C, tagline = "Memory-Safe Systems, WebAssembly & Zero-Cost Abstractions", ext = ".rs",
            helloCode = "fn main() {\n  println!(\"NEXORA Rust Safe Core\");\n}",
            helloOut = "NEXORA Rust Safe Core",
            loopCode = "let sum: i32 = (1..=5).sum();\nprintln!(\"Sum={}\", sum);",
            loopOut = "Sum=15",
            oopCode = "fn greet(name: &str) -> String { format!(\"Hello {}\", name) }\nprintln!(\"{}\", greet(\"Borrow Checker\"));",
            oopOut = "Hello Borrow Checker",
            proCode = "let res: Result<i32, &str> = Ok(42);\nprintln!(\"{}\", res.unwrap_or(0));",
            proOut = "42"
        ),
        LanguageSeed(
            id = "dart", name = "Dart", badge = "DART", category = "Cross-Platform",
            accentHex = 0xFF0EA5E9, tagline = "Flutter Multi-Platform Mobile, Web & Desktop UI", ext = ".dart",
            helloCode = "void main() {\n  print('NEXORA Dart Ready');\n}",
            helloOut = "NEXORA Dart Ready",
            loopCode = "final total = [1, 2, 3, 4].fold(0, (a, b) => a + b);\nprint(total);",
            loopOut = "10",
            oopCode = "class Module { final String name; const Module(this.name); }\nprint(const Module('Flutter').name);",
            oopOut = "Flutter",
            proCode = "Future<String> load() async => 'Stream Ready';\nload().then(print);",
            proOut = "Stream Ready"
        ),
        LanguageSeed(
            id = "ruby", name = "Ruby", badge = "RB", category = "Web & Scripting",
            accentHex = 0xFFF43F5E, tagline = "Expressive Scripting, Automation & Ruby on Rails", ext = ".rb",
            helloCode = "studio = 'NEXORA Ruby'\nputs \"Welcome to #{studio}\"",
            helloOut = "Welcome to NEXORA Ruby",
            loopCode = "puts (1..5).sum",
            loopOut = "15",
            oopCode = "class Course; attr_reader :name; def initialize(n); @name = n; end; end\nputs Course.new('Rails').name",
            oopOut = "Rails",
            proCode = "metrics = { passed: 12, total: 12 }\nputs metrics.transform_values { |v| v * 10 }",
            proOut = "120"
        ),
        LanguageSeed(
            id = "r", name = "R", badge = "R", category = "Data Science",
            accentHex = 0xFF2563EB, tagline = "Statistical Computing, Research Analytics & Visualization", ext = ".R",
            helloCode = "scores <- c(82, 91, 95, 88)\ncat(\"Mean:\", mean(scores))\n",
            helloOut = "Mean: 89",
            loopCode = "nums <- 1:5\ncat(\"Sum:\", sum(nums))",
            loopOut = "Sum: 15",
            oopCode = "df <- data.frame(lang=c(\"R\",\"Py\"), score=c(95,98))\nprint(nrow(df))",
            oopOut = "2",
            proCode = "model <- lm(c(2,4,6) ~ c(1,2,3))\ncat(\"Slope:\", coef(model)[2])",
            proOut = "Slope: 2"
        ),
        LanguageSeed(
            id = "matlab", name = "MATLAB", badge = "MAT", category = "Engineering & Math",
            accentHex = 0xFFD97706, tagline = "Matrix Math, Signal Processing, Control & Simulation", ext = ".m",
            helloCode = "A = [1 2; 3 4];\ndisp(det(A));",
            helloOut = "-2",
            loopCode = "x = 1:5;\ndisp(sum(x));",
            loopOut = "15",
            oopCode = "f = @(x) x.^2 + 1;\ndisp(f(4));",
            oopOut = "17",
            proCode = "t = 0:0.1:1;\ny = sin(2*pi*t);\ndisp(length(y));",
            proOut = "11"
        ),
        LanguageSeed(
            id = "bash", name = "Bash", badge = "SH", category = "Linux & DevOps",
            accentHex = 0xFF34D399, tagline = "Linux Shell Scripting, CI/CD Pipelines & Security Audits", ext = ".sh",
            helloCode = "NAME=\"NEXORA\"\necho \"Shell initialized for \$NAME\"",
            helloOut = "Shell initialized for NEXORA",
            loopCode = "for i in 1 2 3; do echo \"Step \$i\"; done",
            loopOut = "Step 3",
            oopCode = "check_port() { echo \"Auditing port \$1 safely\"; }\ncheck_port 443",
            oopOut = "Auditing port 443 safely",
            proCode = "grep -i \"ERROR\" app.log | wc -l",
            proOut = "grep -i"
        )
    )

    val allLanguageCourses: List<ProgrammingLanguageCourse> = languageSeeds.map { seed ->
        ProgrammingLanguageCourse(
            id = seed.id,
            name = seed.name,
            badge = seed.badge,
            category = seed.category,
            accentHex = seed.accentHex,
            tagline = seed.tagline,
            fileExtension = seed.ext,
            lessons = listOf(
                AcademyLesson(
                    id = "${seed.id}_l1_basics",
                    languageId = seed.id,
                    level = AcademyLevel.BEGINNER,
                    title = "${seed.name} Foundations: Variables & Output",
                    durationMinutes = 12,
                    summary = "Start from zero: learn how ${seed.name} stores data in variables and prints clear results.",
                    conceptExplanation = "Every program turns input into output by holding values in named variables. In ${seed.name}, clean variable naming and readable syntax make your code easy to reason about and debug from day one.",
                    codeExample = seed.helloCode,
                    lineByLineNotes = listOf(
                        "Line 1: Declares core state or entry point in ${seed.name}.",
                        "Line 2: Binds structured data or prepares formatted output.",
                        "Final Line: Emits verifiable output to the console stream."
                    ),
                    exercisePrompt = "Run or modify the ${seed.name} starter code so the output includes '${seed.helloOut}'.",
                    starterCode = seed.helloCode,
                    expectedOutputContains = seed.helloOut,
                    hint = "Verify the exact string casing so the output contains '${seed.helloOut}'.",
                    solutionCode = seed.helloCode
                ),
                AcademyLesson(
                    id = "${seed.id}_l2_control",
                    languageId = seed.id,
                    level = AcademyLevel.INTERMEDIATE,
                    title = "${seed.name} Control Flow, Loops & Collections",
                    durationMinutes = 18,
                    summary = "Master iteration, accumulation, and structured collections for real algorithmic problem solving.",
                    conceptExplanation = "Loops and functional reductions let ${seed.name} process collections of any size cleanly without repeating code. Always check loop boundaries and initial accumulator values.",
                    codeExample = seed.loopCode,
                    lineByLineNotes = listOf(
                        "Initialize the collection or accumulator state safely.",
                        "Iterate deterministically over every element.",
                        "Print or return the verified aggregated result."
                    ),
                    exercisePrompt = "Complete the ${seed.name} loop/collection snippet so it outputs '${seed.loopOut}'.",
                    starterCode = seed.loopCode,
                    expectedOutputContains = seed.loopOut,
                    hint = "Confirm your loop upper bound includes all target items to produce '${seed.loopOut}'.",
                    solutionCode = seed.loopCode
                ),
                AcademyLesson(
                    id = "${seed.id}_l3_architecture",
                    languageId = seed.id,
                    level = AcademyLevel.ADVANCED,
                    title = "${seed.name} Functions, OOP & Modular Design",
                    durationMinutes = 24,
                    summary = "Encapsulate reusable logic using clean functions, data types, and object-oriented abstractions.",
                    conceptExplanation = "Production ${seed.name} codebases isolate responsibilities into composable functions and typed models. This prevents subtle side effects and makes automated testing straightforward.",
                    codeExample = seed.oopCode,
                    lineByLineNotes = listOf(
                        "Define a cohesive type or pure function with clear inputs.",
                        "Apply transformation or validation logic inside the boundary.",
                        "Invoke the abstraction and verify its deterministic output."
                    ),
                    exercisePrompt = "Build and validate the ${seed.name} modular structure to produce '${seed.oopOut}'.",
                    starterCode = seed.oopCode,
                    expectedOutputContains = seed.oopOut,
                    hint = "Keep your function pure and verify the printed value matches '${seed.oopOut}'.",
                    solutionCode = seed.oopCode
                ),
                AcademyLesson(
                    id = "${seed.id}_l4_production",
                    languageId = seed.id,
                    level = AcademyLevel.PROFESSIONAL,
                    title = "${seed.name} Production Patterns & Engineering",
                    durationMinutes = 30,
                    summary = "Apply idiomatic production patterns, performance techniques, and safety best practices in ${seed.name}.",
                    conceptExplanation = "Professional engineers optimize for clarity, safety, and predictable performance under load. Study how ${seed.name} handles abstractions, concurrency/data pipelines, or memory safety cleanly.",
                    codeExample = seed.proCode,
                    lineByLineNotes = listOf(
                        "Model edge-safe structures or algorithms suited for scale.",
                        "Eliminate redundant allocations and handle boundaries explicitly.",
                        "Verify output contract before shipping to production."
                    ),
                    exercisePrompt = "Validate the production ${seed.name} implementation so the output contains '${seed.proOut}'.",
                    starterCode = seed.proCode,
                    expectedOutputContains = seed.proOut,
                    hint = "Check edge conditions and make sure '${seed.proOut}' appears in your verified output.",
                    solutionCode = seed.proCode
                )
            )
        )
    }

    val fourLevelCurriculum: List<CurriculumTrackTopic> = listOf(
        // LEVEL 1 – BEGINNER
        CurriculumTrackTopic("lvl1_what_is_prog", AcademyLevel.BEGINNER, "What is Programming?", "How instructions translate human logic into software.", "python"),
        CurriculumTrackTopic("lvl1_computers", AcademyLevel.BEGINNER, "How Computers Work", "CPU, RAM, binary representation, and execution cycles.", "c"),
        CurriculumTrackTopic("lvl1_variables", AcademyLevel.BEGINNER, "Variables & Data Types", "Numbers, strings, booleans, and memory bindings.", "python"),
        CurriculumTrackTopic("lvl1_operators", AcademyLevel.BEGINNER, "Operators & Expressions", "Arithmetic, comparison, and boolean logic.", "python"),
        CurriculumTrackTopic("lvl1_conditions", AcademyLevel.BEGINNER, "Conditions (if / elif / else)", "Branching decisions and guarding edge cases.", "javascript"),
        CurriculumTrackTopic("lvl1_loops", AcademyLevel.BEGINNER, "Loops & Iteration", "Repeating work safely with for and while loops.", "python"),
        CurriculumTrackTopic("lvl1_functions", AcademyLevel.BEGINNER, "Functions & Reusability", "Parameters, return values, and clean decomposition.", "python"),
        CurriculumTrackTopic("lvl1_problem_solving", AcademyLevel.BEGINNER, "Basic Problem Solving", "Breaking problems into small verifiable steps.", "python"),

        // LEVEL 2 – INTERMEDIATE
        CurriculumTrackTopic("lvl2_oop", AcademyLevel.INTERMEDIATE, "Object-Oriented Programming", "Classes, encapsulation, interfaces, and composition.", "java"),
        CurriculumTrackTopic("lvl2_ds", AcademyLevel.INTERMEDIATE, "Data Structures", "Arrays, lists, hash maps, stacks, queues, and trees.", "cpp"),
        CurriculumTrackTopic("lvl2_algos", AcademyLevel.INTERMEDIATE, "Algorithms & Big-O", "Sorting, binary search, recursion, and complexity.", "python"),
        CurriculumTrackTopic("lvl2_files", AcademyLevel.INTERMEDIATE, "File Handling & JSON", "Reading, writing, and validating structured files safely.", "python"),
        CurriculumTrackTopic("lvl2_apis", AcademyLevel.INTERMEDIATE, "REST APIs & HTTP", "Status codes, JSON contracts, headers, and error handling.", "typescript"),
        CurriculumTrackTopic("lvl2_db_basics", AcademyLevel.INTERMEDIATE, "Database Fundamentals", "Tables, primary keys, joins, and SQL queries.", "sql"),
        CurriculumTrackTopic("lvl2_debugging", AcademyLevel.INTERMEDIATE, "Systematic Debugging", "Reading stack traces, breakpoints, and root-cause isolation.", "python"),

        // LEVEL 3 – ADVANCED
        CurriculumTrackTopic("lvl3_adv_algos", AcademyLevel.ADVANCED, "Advanced Algorithms", "Graphs, shortest paths, and dynamic programming.", "cpp"),
        CurriculumTrackTopic("lvl3_arch", AcademyLevel.ADVANCED, "Software Architecture", "Clean Architecture, MVVM, modular boundaries & testing.", "kotlin"),
        CurriculumTrackTopic("lvl3_backend", AcademyLevel.ADVANCED, "Backend Development", "Auth, rate limiting, concurrency, and resilient services.", "go"),
        CurriculumTrackTopic("lvl3_frontend", AcademyLevel.ADVANCED, "Frontend Development", "Component state, accessibility, and responsive layouts.", "typescript"),
        CurriculumTrackTopic("lvl3_db_mgmt", AcademyLevel.ADVANCED, "Database Management", "Indexing, query optimization, migrations & transactions.", "sql"),
        CurriculumTrackTopic("lvl3_cloud", AcademyLevel.ADVANCED, "Cloud Computing", "Containers, serverless workloads, and observability.", "bash"),
        CurriculumTrackTopic("lvl3_git", AcademyLevel.ADVANCED, "Git & GitHub Workflows", "Branching, code reviews, CI checks, and release hygiene.", "bash"),
        CurriculumTrackTopic("lvl3_app_dev", AcademyLevel.ADVANCED, "Application Development", "End-to-end Android, iOS, and desktop engineering.", "kotlin"),

        // LEVEL 4 – PROFESSIONAL
        CurriculumTrackTopic("lvl4_fullstack", AcademyLevel.PROFESSIONAL, "Full-Stack Engineering", "Unified frontend, API gateway, and database delivery.", "typescript"),
        CurriculumTrackTopic("lvl4_ai_ml", AcademyLevel.PROFESSIONAL, "AI & Machine Learning", "Feature pipelines, model evaluation, and prompt engineering.", "python"),
        CurriculumTrackTopic("lvl4_dl", AcademyLevel.PROFESSIONAL, "Deep Learning Foundations", "Neural layers, gradient descent, and transformer concepts.", "python"),
        CurriculumTrackTopic("lvl4_automation", AcademyLevel.PROFESSIONAL, "Workflow Automation", "Scheduled pipelines, resilient retries, and CLI tooling.", "python"),
        CurriculumTrackTopic("lvl4_mobile", AcademyLevel.PROFESSIONAL, "Production App Development", "Offline-first sync, performance profiling & Play compliance.", "kotlin"),
        CurriculumTrackTopic("lvl4_cyber", AcademyLevel.PROFESSIONAL, "Cybersecurity Fundamentals", "Threat modeling, OWASP defense, and zero-trust coding.", "rust"),
        CurriculumTrackTopic("lvl4_real_projects", AcademyLevel.PROFESSIONAL, "Real-World Capstone Projects", "Shipping portfolio-grade multi-module software.", "python"),
        CurriculumTrackTopic("lvl4_deploy", AcademyLevel.PROFESSIONAL, "Deployment & Production Ops", "Release automation, telemetry, rollback & SLA monitoring.", "go")
    )

    val languages: List<ProgrammingLanguageCourse>
        get() = allLanguageCourses

    val fourLevelTopics: List<CurriculumTrackTopic>
        get() = fourLevelCurriculum

    fun findLanguage(id: String): ProgrammingLanguageCourse =
        allLanguageCourses.firstOrNull { it.id == id } ?: allLanguageCourses.first()
}
