package com.example.codeacademy

/**
 * Ethical Hacking & Cybersecurity Academy (14 modules + isolated safe labs),
 * Project Builder (11 real projects), Coding Challenges (Daily + Beginner/Intermediate/Advanced),
 * and Starter Python Studio Projects for NEXORA CODE ACADEMY.
 */
object CodeAcademyEcosystemCatalog {

    val cyberSecurityLessons: List<CyberSecurityLesson> = listOf(
        CyberSecurityLesson(
            id = "cyber_fundamentals", title = "Cybersecurity Fundamentals", category = "Core Security",
            summary = "Master the CIA Triad (Confidentiality, Integrity, Availability), threat modeling, and least-privilege defense.",
            defenseChecklist = listOf("Apply least privilege to every user and service", "Encrypt sensitive data in transit and at rest", "Maintain immutable audit trails for critical actions"),
            vulnerableSnippet = "role = request.params['role']  # Trusting client-supplied role",
            secureSnippet = "role = session.verified_role  # Derived strictly from signed server token"
        ),
        CyberSecurityLesson(
            id = "cyber_networking", title = "Networking Fundamentals", category = "Infrastructure",
            summary = "Understand TCP/IP, DNS, TLS handshakes, ports, firewalls, and packet-level defense boundaries.",
            defenseChecklist = listOf("Enforce TLS 1.3 for all external and internal APIs", "Close unused listening ports with default-deny firewall rules", "Validate DNS and certificate chains"),
            vulnerableSnippet = "url = 'http://api.internal.local/login'  # Cleartext transport",
            secureSnippet = "url = 'https://api.example.com/login'  # TLS encrypted + certificate verified"
        ),
        CyberSecurityLesson(
            id = "cyber_linux", title = "Linux Fundamentals", category = "Systems",
            summary = "File permissions (chmod/chown), process isolation, systemd hardening, and safe shell scripting.",
            defenseChecklist = listOf("Run services under dedicated non-root system accounts", "Set 0600 permissions on secret config files", "Quote variables in Bash to prevent word splitting"),
            vulnerableSnippet = "chmod 777 /etc/app/secrets.env  # World-readable & writable",
            secureSnippet = "chmod 600 /etc/app/secrets.env && chown appuser:appuser /etc/app/secrets.env"
        ),
        CyberSecurityLesson(
            id = "cyber_os_sec", title = "Operating System Security", category = "Systems",
            summary = "Memory protection (ASLR/DEP), sandboxing, kernel patching, and secure privilege separation.",
            defenseChecklist = listOf("Enable OS sandboxing and SELinux/AppArmor profiles", "Keep kernel and runtime dependencies patched", "Limit process capabilities and resource quotas"),
            vulnerableSnippet = "exec(user_script)  # Direct unsandboxed host execution",
            secureSnippet = "run_in_isolated_sandbox(user_script, timeout_ms=1500, mem_mb=64)"
        ),
        CyberSecurityLesson(
            id = "cyber_web_sec", title = "Web Security Concepts", category = "Application",
            summary = "Same-Origin Policy, CORS, Content Security Policy (CSP), CSRF tokens, and secure cookies.",
            defenseChecklist = listOf("Set HttpOnly, Secure, and SameSite=Strict on session cookies", "Configure strict Content-Security-Policy headers", "Validate CSRF tokens on state-changing requests"),
            vulnerableSnippet = "Set-Cookie: sid=abc123; Path=/",
            secureSnippet = "Set-Cookie: sid=abc123; Path=/; HttpOnly; Secure; SameSite=Strict"
        ),
        CyberSecurityLesson(
            id = "cyber_crypto", title = "Cryptography Fundamentals", category = "Crypto",
            summary = "Symmetric (AES-GCM), asymmetric (RSA/Ed25519), hashing (SHA-256), and authenticated encryption.",
            defenseChecklist = listOf("Never roll custom cryptographic algorithms", "Use CSPRNGs for keys, tokens, and IVs", "Use authenticated encryption (AES-256-GCM) over ECB"),
            vulnerableSnippet = "digest = hashlib.md5(secret.encode()).hexdigest()  # Broken hash",
            secureSnippet = "digest = hashlib.sha256(secret.encode()).hexdigest()  # Modern SHA-256"
        ),
        CyberSecurityLesson(
            id = "cyber_passwords", title = "Password Security", category = "Identity",
            summary = "Salted key-stretching with Argon2id / PBKDF2, MFA enforcement, and breach-list checks.",
            defenseChecklist = listOf("Hash passwords with unique per-user random salts (Argon2id/PBKDF2)", "Enforce rate limiting and account lockout telemetry", "Support passkeys / TOTP multi-factor auth"),
            vulnerableSnippet = "db.save_user(email, plain_password)",
            secureSnippet = "salt = os.urandom(16)\nhash_pw = pbkdf2_hmac('sha256', plain_password, salt, 210000)"
        ),
        CyberSecurityLesson(
            id = "cyber_auth", title = "Authentication & Authorization", category = "Identity",
            summary = "Distinguishing identity verification (AuthN) from resource permission enforcement (AuthZ / RBAC).",
            defenseChecklist = listOf("Verify object ownership on every server-side read/write", "Use short-lived access tokens with revocation support", "Fail closed when role or permission is missing"),
            vulnerableSnippet = "return db.get_invoice(request.query['invoice_id'])  # IDOR flaw",
            secureSnippet = "return db.get_invoice(id=invoice_id, owner_id=auth_user.id)"
        ),
        CyberSecurityLesson(
            id = "cyber_secure_coding", title = "Secure Coding Practices", category = "Application",
            summary = "Input validation allow-lists, parameterized SQL queries, output encoding, and safe error messages.",
            defenseChecklist = listOf("Always use parameterized queries instead of string concatenation", "Validate input length, type, and format at boundaries", "Never leak stack traces or SQL errors to end users"),
            vulnerableSnippet = "cursor.execute(\"SELECT * FROM users WHERE name = '\" + user_input + \"'\")",
            secureSnippet = "cursor.execute(\"SELECT * FROM users WHERE name = ?\", (user_input,))"
        ),
        CyberSecurityLesson(
            id = "cyber_owasp", title = "OWASP Top 10 Concepts", category = "Standards",
            summary = "Broken Access Control, Cryptographic Failures, Injection, SSRF, and Security Misconfiguration.",
            defenseChecklist = listOf("Audit every API endpoint against Broken Access Control (A01)", "Block SSRF by allow-listing outbound hostnames", "Automate dependency vulnerability scanning in CI"),
            vulnerableSnippet = "requests.get(request.query['callback_url'])  # Unvalidated SSRF",
            secureSnippet = "assert url_host in ALLOWED_WEBHOOK_HOSTS\nrequests.get(validated_url, timeout=5)"
        ),
        CyberSecurityLesson(
            id = "cyber_vuln_awareness", title = "Vulnerability Awareness & CVEs", category = "Governance",
            summary = "Reading CVE advisories, CVSS severity scoring, dependency pinning, and patch prioritization.",
            defenseChecklist = listOf("Maintain an up-to-date Software Bill of Materials (SBOM)", "Prioritize Critical/High CVEs exposed to public networks", "Verify patch fixes with regression tests"),
            vulnerableSnippet = "dependencies: library_x == '1.0.0'  # Unpatched known CVE",
            secureSnippet = "dependencies: library_x == '1.4.2'  # Patched & hash-verified"
        ),
        CyberSecurityLesson(
            id = "cyber_forensics", title = "Digital Forensics Fundamentals", category = "Investigation",
            summary = "Preserving evidence integrity with SHA-256 chain-of-custody hashes, timeline reconstruction, and log correlation.",
            defenseChecklist = listOf("Hash log snapshots immediately to prove integrity", "Analyze copies, never mutate original evidence artifacts", "Correlate UTC timestamps across auth and network logs"),
            vulnerableSnippet = "rm /var/log/auth.log  # Destroys incident forensic evidence",
            secureSnippet = "sha256sum /var/log/auth.log > evidence.sha256 && cp -p /var/log/auth.log /forensics/"
        ),
        CyberSecurityLesson(
            id = "cyber_pentest", title = "Ethical Penetration-Testing Concepts", category = "Authorized Testing",
            summary = "Written rules of engagement, authorized scope boundaries, defensive hypothesis testing, and responsible disclosure.",
            defenseChecklist = listOf("NEVER test any system without explicit written authorization", "Document exact in-scope assets and excluded production systems", "Follow coordinated responsible disclosure timelines"),
            vulnerableSnippet = "# Testing an unapproved domain without written scope = ILLEGAL",
            secureSnippet = "# Authorized isolated training lab with documented scope & rollback plan"
        ),
        CyberSecurityLesson(
            id = "cyber_reporting", title = "Security Reporting & Remediation", category = "Communication",
            summary = "Writing actionable vulnerability reports: impact, reproduction in sandbox, CVSS score, and concrete code patch.",
            defenseChecklist = listOf("Lead with business risk and clear remediation steps", "Include minimal reproducible sandbox steps without leaking secrets", "Track re-test verification until closure"),
            vulnerableSnippet = "Bug report: 'Site is insecure, please fix.'",
            secureSnippet = "Finding: A03 Parameterized Query Missing | Severity: High | Fix: Bind ? placeholders"
        )
    )

    val cyberSandboxLabs: List<CyberSandboxLab> = listOf(
        CyberSandboxLab(
            id = "lab_sqli_defense",
            title = "Lab 01 · SQL Injection Defense Sandbox",
            category = "OWASP A03 · Injection",
            difficulty = "Beginner",
            briefing = "An intentionally vulnerable training login function concatenates raw user input into SQL. Inspect how `' OR '1'='1` breaks it, then rewrite the query safely with parameterization.",
            safeEnvironmentNote = "ISOLATED TRAINING SANDBOX — Runs locally against simulated in-memory table only. Zero external systems touched.",
            vulnerableInputHint = "Vulnerable code: query = \"SELECT * FROM training_users WHERE email = '\" + email + \"'\"",
            challengeObjective = "Patch the query below using a parameterized placeholder (`?` or `:email`) and bound parameter tuple.",
            defaultPayload = "query = \"SELECT * FROM training_users WHERE email = '\" + email + \"'\"",
            expectedFixKeywords = listOf("?", "email"),
            safeSolutionFix = "cursor.execute(\"SELECT * FROM training_users WHERE email = ?\", (email,))",
            remediationExplanation = "Parameterized placeholders separate SQL code structure from user data so injected quotes can never alter query logic."
        ),
        CyberSandboxLab(
            id = "lab_xss_encoding",
            title = "Lab 02 · XSS Output Encoding Sandbox",
            category = "Web Security",
            difficulty = "Beginner",
            briefing = "A training comment widget renders raw user text directly into HTML, enabling `<script>` injection in the sandbox preview.",
            safeEnvironmentNote = "ISOLATED TRAINING SANDBOX — Pure local string analyzer with zero live browser execution.",
            vulnerableInputHint = "Vulnerable code: html = \"<div>\" + comment + \"</div>\"",
            challengeObjective = "Escape or encode untrusted text using `escape(...)` or `htmlspecialchars(...)` before rendering.",
            defaultPayload = "html = \"<div>\" + comment + \"</div>\"",
            expectedFixKeywords = listOf("escape", "comment"),
            safeSolutionFix = "html = \"<div>\" + html_escape(comment) + \"</div>\"",
            remediationExplanation = "Context-aware HTML escaping converts `<` and `>` into safe entities (`&lt;`, `&gt;`), preventing script execution."
        ),
        CyberSandboxLab(
            id = "lab_password_hashing",
            title = "Lab 03 · Password Hashing & Salt Audit",
            category = "Cryptography & Identity",
            difficulty = "Intermediate",
            briefing = "The simulated auth table stores weak unsalted MD5 password hashes. Upgrade the storage routine to salted PBKDF2 or Argon2.",
            safeEnvironmentNote = "ISOLATED TRAINING SANDBOX — Local educational verifier only.",
            vulnerableInputHint = "Vulnerable code: stored = md5(password)",
            challengeObjective = "Replace MD5 with a salted key-derivation function (`pbkdf2` or `argon2`) using a random `salt`.",
            defaultPayload = "stored = hashlib.md5(password.encode()).hexdigest()",
            expectedFixKeywords = listOf("pbkdf2", "salt"),
            safeSolutionFix = "stored = hashlib.pbkdf2_hmac('sha256', password.encode(), salt, 210000)",
            remediationExplanation = "Salted PBKDF2/Argon2 defeats rainbow tables and slows brute-force guessing by orders of magnitude."
        ),
        CyberSandboxLab(
            id = "lab_idor_access",
            title = "Lab 04 · Broken Access Control (IDOR) Fix",
            category = "OWASP A01 · Access Control",
            difficulty = "Intermediate",
            briefing = "A training endpoint fetches records using only `record_id` without checking if `current_user.id` owns the record.",
            safeEnvironmentNote = "ISOLATED TRAINING SANDBOX — Simulated authorization policy evaluator.",
            vulnerableInputHint = "Vulnerable code: return db.find_record(record_id)",
            challengeObjective = "Enforce server-side ownership by checking `owner_id == current_user.id`.",
            defaultPayload = "def get_report(record_id, current_user):\n    return db.find_record(record_id)",
            expectedFixKeywords = listOf("owner_id", "current_user"),
            safeSolutionFix = "def get_report(record_id, current_user):\n    return db.find_record(record_id, owner_id=current_user.id)",
            remediationExplanation = "Never trust client-supplied object IDs alone — always bind queries to the authenticated user's verified identity."
        ),
        CyberSandboxLab(
            id = "lab_forensics_log",
            title = "Lab 05 · Digital Forensics Incident Triage",
            category = "Digital Forensics",
            difficulty = "Advanced",
            briefing = "Analyze the simulated auth log to preserve integrity with SHA-256 and identify the repeated failed login source without mutating the source log.",
            safeEnvironmentNote = "ISOLATED TRAINING SANDBOX — Synthetic log dataset only.",
            vulnerableInputHint = "Log snippet: 02:14 FAILED user=admin src=198.51.100.42 (x47) | 02:15 LOCKED",
            challengeObjective = "Write a forensic preservation + containment step referencing `sha256` and `198.51.100.42`.",
            defaultPayload = "# Inspect log and document forensic hash + source IP",
            expectedFixKeywords = listOf("sha256", "198.51.100.42"),
            safeSolutionFix = "hash = sha256(auth_log); alert_source = '198.51.100.42'; preserve_readonly_copy(auth_log)",
            remediationExplanation = "Hashing logs with SHA-256 establishes verifiable chain of custody while rate-limiting/blocking the brute-force source protects the account."
        )
    )

    val projectTemplates: List<AcademyProjectTemplate> = listOf(
        AcademyProjectTemplate(
            id = "proj_calculator", title = "Smart Scientific Calculator", category = "Fundamentals",
            level = AcademyLevel.BEGINNER, language = "Python",
            description = "Build an expression-safe calculator supporting history, percentages, and error-safe division.",
            milestones = listOf("Implement add, subtract, multiply, divide functions", "Guard against division by zero", "Store and print a formatted calculation history"),
            starterCode = """def calculate(a, op, b):
    if op == "+": return a + b
    if op == "-": return a - b
    if op == "*": return a * b
    if op == "/": return "Error: divide by zero" if b == 0 else round(a / b, 4)
    return "Unknown operator"

print("12 + 8 =", calculate(12, "+", 8))
print("10 / 4 =", calculate(10, "/", 4))
print("5 / 0 =", calculate(5, "/", 0))""",
            aiCoachPrompt = "Guide me step by step to upgrade my Python Smart Calculator with memory storage and unit tests."
        ),
        AcademyProjectTemplate(
            id = "proj_todo", title = "Task & To-Do Application", category = "Productivity",
            level = AcademyLevel.BEGINNER, language = "Python",
            description = "Create a structured task manager with priority tags, completion tracking, and summary metrics.",
            milestones = listOf("Represent tasks using dictionaries", "Add complete_task() and filter_pending() functions", "Compute completion percentage summary"),
            starterCode = """tasks = [
    {"title": "Learn Python loops", "done": True},
    {"title": "Build To-Do app", "done": False},
    {"title": "Pass Daily Challenge", "done": False}
]
done_count = sum(1 for t in tasks if t["done"])
print(f"Completed {done_count}/{len(tasks)} tasks")
for t in tasks:
    mark = "[x]" if t["done"] else "[ ]"
    print(mark, t["title"])""",
            aiCoachPrompt = "Coach me on adding due dates, JSON persistence, and search filtering to this To-Do app."
        ),
        AcademyProjectTemplate(
            id = "proj_weather", title = "Weather Forecast Dashboard", category = "APIs & Data",
            level = AcademyLevel.INTERMEDIATE, language = "Python",
            description = "Parse multi-day weather telemetry, convert Celsius/Fahrenheit, and generate advisories.",
            milestones = listOf("Build C-to-F conversion helper", "Analyze multi-day temperatures for min/max/avg", "Emit weather advisory alerts for extreme readings"),
            starterCode = """forecast = [24, 27, 31, 29, 26]
avg_c = sum(forecast) / len(forecast)
avg_f = round((avg_c * 9 / 5) + 32, 1)
print(f"5-Day Avg: {avg_c:.1f}C / {avg_f}F")
print("Peak Temp:", max(forecast), "C")""",
            aiCoachPrompt = "Help me connect a real REST weather API client with timeout and retry handling for this Weather application."
        ),
        AcademyProjectTemplate(
            id = "proj_chatbot", title = "Intelligent Rule + AI Chatbot", category = "AI Engineering",
            level = AcademyLevel.INTERMEDIATE, language = "Python",
            description = "Design an intent-routing conversational assistant with memory and structured fallback responses.",
            milestones = listOf("Normalize user intent strings", "Route study, coding, and math intents", "Track multi-turn conversation history"),
            starterCode = """def reply(message):
    text = message.lower().strip()
    if "python" in text:
        return "Python is great for AI, APIs, and automation!"
    if "help" in text:
        return "Ask me about Python, algorithms, or cybersecurity."
    return "Interesting question! Let's break it down step by step."

for prompt in ["Help me start", "Why learn Python?"]:
    print("User:", prompt)
    print("Bot:", reply(prompt))""",
            aiCoachPrompt = "Teach me how to extend this Python Chatbot with conversation context windowing and LLM API integration."
        ),
        AcademyProjectTemplate(
            id = "proj_personal_web", title = "Personal Website", category = "Web Frontend",
            level = AcademyLevel.BEGINNER, language = "HTML/CSS",
            description = "Craft a responsive personal bio website with semantic HTML5 sections and clean CSS layout.",
            milestones = listOf("Structure header, bio, skills, and contact sections", "Apply responsive Flexbox/Grid layout", "Validate semantic accessibility labels"),
            starterCode = """<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>My Personal Site</title></head>
<body>
  <header><h1>Hello, I am a NEXORA Developer</h1></header>
  <main><p>Building clean software, AI tools, and accessible web experiences.</p></main>
</body>
</html>""",
            aiCoachPrompt = "Walk me through turning this Personal Website starter into a responsive multi-section layout with modern CSS."
        ),
        AcademyProjectTemplate(
            id = "proj_portfolio_web", title = "Developer Portfolio Website", category = "Web Frontend",
            level = AcademyLevel.INTERMEDIATE, language = "HTML/CSS/JS",
            description = "Showcase interactive project cards, skill filters, and a validated contact section.",
            milestones = listOf("Create reusable project showcase cards", "Add live JavaScript category filter", "Style dark/light responsive grid"),
            starterCode = """const projects = [
  { name: "NEXORA AI Chat", tag: "AI" },
  { name: "Task Manager", tag: "Web" },
  { name: "Packet Audit Lab", tag: "Security" }
];
const aiOnly = projects.filter(p => p.tag === "AI");
console.log("Filtered:", aiOnly.map(p => p.name).join(", "));""",
            aiCoachPrompt = "Guide me to build an interactive portfolio website with project filter pills and animated cards."
        ),
        AcademyProjectTemplate(
            id = "proj_android", title = "Android Jetpack Compose App", category = "Mobile",
            level = AcademyLevel.ADVANCED, language = "Kotlin",
            description = "Architect a modern Android app using MVVM, StateFlow, and Material 3 Compose screens.",
            milestones = listOf("Model immutable UiState data class", "Implement StateFlow ViewModel actions", "Render responsive Material 3 Compose UI"),
            starterCode = """data class HabitUiState(val title: String, val streak: Int)
fun completeToday(state: HabitUiState) = state.copy(streak = state.streak + 1)
val next = completeToday(HabitUiState("Daily Code", 6))
println("${'$'}{next.title}: ${'$'}{next.streak} days")""",
            aiCoachPrompt = "Guide me through adding Room persistence and Compose Navigation to this Android Jetpack Compose starter."
        ),
        AcademyProjectTemplate(
            id = "proj_game", title = "Number & Dungeon Logic Game", category = "Games",
            level = AcademyLevel.INTERMEDIATE, language = "Python",
            description = "Create a turn-based game loop with player stats, scoring rules, and win/loss evaluation.",
            milestones = listOf("Initialize player health, score, and turns", "Process player move outcomes deterministically", "Compute final rank and replay summary"),
            starterCode = """hp = 100
score = 0
events = [("treasure", 40), ("trap", -15), ("boss", 85)]
for kind, delta in events:
    if delta > 0:
        score = score + delta
    else:
        hp = hp + delta
print(f"Game Complete | HP: {hp} | Score: {score}")""",
            aiCoachPrompt = "Coach me on adding inventory, enemy AI turns, and level progression to this Python game."
        ),
        AcademyProjectTemplate(
            id = "proj_database", title = "Inventory Database Application", category = "Databases",
            level = AcademyLevel.ADVANCED, language = "SQL + Python",
            description = "Design normalized relational schemas, parameterized CRUD operations, and analytics queries.",
            milestones = listOf("Define products and orders tables with foreign keys", "Write parameterized insert & search queries", "Aggregate low-stock reorder reports"),
            starterCode = """inventory = [
    {"sku": "NX-101", "name": "GPU Node", "qty": 4, "price": 1200},
    {"sku": "NX-102", "name": "SSD Array", "qty": 18, "price": 240}
]
low_stock = [item["sku"] for item in inventory if item["qty"] < 10]
total_val = sum(item["qty"] * item["price"] for item in inventory)
print("Low stock:", low_stock)
print("Inventory Value: $", total_val)""",
            aiCoachPrompt = "Help me design SQLite/PostgreSQL tables, indexes, and parameterized queries for this Inventory Database app."
        ),
        AcademyProjectTemplate(
            id = "proj_ai_app", title = "AI Sentiment & Text Classifier", category = "AI & ML",
            level = AcademyLevel.PROFESSIONAL, language = "Python",
            description = "Build a clean text feature extractor and scoring classifier ready for ML evaluation.",
            milestones = listOf("Tokenize and clean input text", "Score positive/negative lexical features", "Evaluate precision & accuracy on labeled examples"),
            starterCode = """positive = ["fast", "clean", "great", "love", "brilliant"]
negative = ["slow", "bug", "broken", "crash", "error"]
def classify(text):
    words = text.lower().split()
    pos = sum(1 for w in words if w in positive)
    neg = sum(1 for w in words if w in negative)
    return "POSITIVE" if pos >= neg else "NEGATIVE"

print(classify("NEXORA code editor is fast and clean"))""",
            aiCoachPrompt = "Guide me to evolve this classifier with TF-IDF weighting, train/test splitting, and confusion matrix metrics."
        ),
        AcademyProjectTemplate(
            id = "proj_automation", title = "Log Analyzer & Automation Tool", category = "Automation",
            level = AcademyLevel.PROFESSIONAL, language = "Python",
            description = "Automate log triage, error frequency aggregation, and structured incident summaries.",
            milestones = listOf("Parse structured severity tags from logs", "Count warnings and errors automatically", "Generate an automated executive status report"),
            starterCode = """logs = [
    "INFO startup ok",
    "WARN cache miss",
    "ERROR timeout db-01",
    "INFO retry succeeded",
    "ERROR timeout db-02"
]
errors = [l for l in logs if l.startswith("ERROR")]
print("Total logs:", len(logs))
print("Errors detected:", len(errors))""",
            aiCoachPrompt = "Help me add scheduled batch processing, CSV export, and alert thresholds to this Python Automation tool."
        )
    )

    val codingChallenges: List<CodingChallenge> = listOf(
        CodingChallenge(
            id = "chal_daily_even_sum",
            title = "Daily Challenge · Sum of Even Numbers",
            difficulty = AcademyLevel.BEGINNER,
            isDaily = true,
            timeLimitSeconds = 180,
            description = "Write a Python function `sum_evens(nums)` that returns the sum of all even integers in a list, then print `sum_evens([1, 2, 3, 4, 5, 6])`.",
            starterCode = """def sum_evens(nums):
    total = 0
    for n in nums:
        if n % 2 == 0:
            total = total + n
    return total

print(sum_evens([1, 2, 3, 4, 5, 6]))""",
            testCases = listOf(
                ChallengeTestCase("Sample [1..6]", "", "12"),
                ChallengeTestCase("All even [2, 4, 10]", "print(sum_evens([2, 4, 10]))", "16"),
                ChallengeTestCase("No evens [1, 3, 5]", "print(sum_evens([1, 3, 5]))", "0")
            ),
            hint = "Check divisibility by 2 with `n % 2 == 0` inside a loop and add matching numbers to `total`.",
            explanation = "Iterating once over `nums` runs in O(n) time and O(1) auxiliary space.",
            solutionCode = """def sum_evens(nums):
    total = 0
    for n in nums:
        if n % 2 == 0:
            total = total + n
    return total

print(sum_evens([1, 2, 3, 4, 5, 6]))""",
            xpReward = 50
        ),
        CodingChallenge(
            id = "chal_beg_palindrome",
            title = "Palindrome Verifier",
            difficulty = AcademyLevel.BEGINNER,
            isDaily = false,
            timeLimitSeconds = 240,
            description = "Implement `is_palindrome(word)` returning `True` if `word` reads the same forwards and backwards (case-insensitive).",
            starterCode = """def is_palindrome(word):
    clean = word.lower()
    return clean == clean[::-1]

print(is_palindrome("Radar"))""",
            testCases = listOf(
                ChallengeTestCase("Mixed case 'Radar'", "print(is_palindrome('Radar'))", "True"),
                ChallengeTestCase("Non-palindrome 'Nexora'", "print(is_palindrome('Nexora'))", "False")
            ),
            hint = "Lowercase the string first with `.lower()`, then compare it to its reversed copy.",
            explanation = "Normalizing case ensures 'Radar' and 'radar' both return True cleanly in O(n) time.",
            solutionCode = """def is_palindrome(word):
    clean = word.lower()
    return clean == clean[::-1]

print(is_palindrome("Radar"))""",
            xpReward = 60
        ),
        CodingChallenge(
            id = "chal_int_two_sum",
            title = "Two-Sum Pair Finder",
            difficulty = AcademyLevel.INTERMEDIATE,
            isDaily = false,
            timeLimitSeconds = 360,
            description = "Write `has_pair_sum(nums, target)` that returns `True` if two distinct numbers in `nums` add up to `target`.",
            starterCode = """def has_pair_sum(nums, target):
    seen = []
    for n in nums:
        need = target - n
        if need in seen:
            return True
        seen.append(n)
    return False

print(has_pair_sum([2, 7, 11, 15], 9))""",
            testCases = listOf(
                ChallengeTestCase("Match 2 + 7 = 9", "print(has_pair_sum([2, 7, 11, 15], 9))", "True"),
                ChallengeTestCase("No match target 20", "print(has_pair_sum([1, 3, 5, 8], 20))", "False")
            ),
            hint = "For each number `n`, compute `need = target - n` and check if `need` has already been seen.",
            explanation = "Tracking previously seen complements avoids nested loops and scales cleanly.",
            solutionCode = """def has_pair_sum(nums, target):
    seen = []
    for n in nums:
        need = target - n
        if need in seen:
            return True
        seen.append(n)
    return False

print(has_pair_sum([2, 7, 11, 15], 9))""",
            xpReward = 90
        ),
        CodingChallenge(
            id = "chal_int_fizzbuzz",
            title = "FizzBuzz Sequence",
            difficulty = AcademyLevel.INTERMEDIATE,
            isDaily = false,
            timeLimitSeconds = 240,
            description = "Write `fizzbuzz_label(n)` returning `'FizzBuzz'` for multiples of 15, `'Fizz'` for 3, `'Buzz'` for 5, else `str(n)`.",
            starterCode = """def fizzbuzz_label(n):
    if n % 15 == 0:
        return "FizzBuzz"
    elif n % 3 == 0:
        return "Fizz"
    elif n % 5 == 0:
        return "Buzz"
    return str(n)

print(fizzbuzz_label(15))""",
            testCases = listOf(
                ChallengeTestCase("Multiple of 15", "print(fizzbuzz_label(15))", "FizzBuzz"),
                ChallengeTestCase("Multiple of 3", "print(fizzbuzz_label(9))", "Fizz"),
                ChallengeTestCase("Multiple of 5", "print(fizzbuzz_label(10))", "Buzz"),
                ChallengeTestCase("Other integer", "print(fizzbuzz_label(7))", "7")
            ),
            hint = "Check `n % 15 == 0` BEFORE checking `n % 3 == 0` or `n % 5 == 0`.",
            explanation = "Ordering the most specific condition first prevents 15 from matching only 'Fizz'.",
            solutionCode = """def fizzbuzz_label(n):
    if n % 15 == 0:
        return "FizzBuzz"
    elif n % 3 == 0:
        return "Fizz"
    elif n % 5 == 0:
        return "Buzz"
    return str(n)

print(fizzbuzz_label(15))""",
            xpReward = 75
        ),
        CodingChallenge(
            id = "chal_adv_fibonacci",
            title = "Dynamic Programming Fibonacci",
            difficulty = AcademyLevel.ADVANCED,
            isDaily = false,
            timeLimitSeconds = 420,
            description = "Implement an iterative O(n) `fib(n)` returning the nth Fibonacci number (`fib(0)=0, fib(1)=1, fib(10)=55`).",
            starterCode = """def fib(n):
    if n <= 1:
        return n
    a = 0
    b = 1
    for i in range(2, n + 1):
        c = a + b
        a = b
        b = c
    return b

print(fib(10))""",
            testCases = listOf(
                ChallengeTestCase("fib(10) == 55", "print(fib(10))", "55"),
                ChallengeTestCase("fib(0) == 0", "print(fib(0))", "0"),
                ChallengeTestCase("fib(12) == 144", "print(fib(12))", "144")
            ),
            hint = "Maintain two rolling variables `a` and `b` instead of naive recursion to achieve O(n) time and O(1) space.",
            explanation = "Bottom-up dynamic programming eliminates exponential O(2^n) recomputation.",
            solutionCode = """def fib(n):
    if n <= 1:
        return n
    a = 0
    b = 1
    for i in range(2, n + 1):
        c = a + b
        a = b
        b = c
    return b

print(fib(10))""",
            xpReward = 130
        ),
        CodingChallenge(
            id = "chal_pro_max_subarray",
            title = "Kadane Maximum Subarray",
            difficulty = AcademyLevel.PROFESSIONAL,
            isDaily = false,
            timeLimitSeconds = 480,
            description = "Implement `max_subarray(nums)` using Kadane's O(n) algorithm to return the maximum contiguous subarray sum.",
            starterCode = """def max_subarray(nums):
    best = nums[0]
    current = nums[0]
    for i in range(1, len(nums)):
        x = nums[i]
        current = max(x, current + x)
        best = max(best, current)
    return best

print(max_subarray([-2, 1, -3, 4, -1, 2, 1, -5, 4]))""",
            testCases = listOf(
                ChallengeTestCase("Classic Kadane -> 6", "print(max_subarray([-2, 1, -3, 4, -1, 2, 1, -5, 4]))", "6"),
                ChallengeTestCase("All positive [1,2,3] -> 6", "print(max_subarray([1, 2, 3]))", "6")
            ),
            hint = "At each element `x`, decide whether to start a new subarray at `x` or extend `current + x`.",
            explanation = "Kadane's algorithm achieves optimal O(n) time and O(1) space complexity.",
            solutionCode = """def max_subarray(nums):
    best = nums[0]
    current = nums[0]
    for i in range(1, len(nums)):
        x = nums[i]
        current = max(x, current + x)
        best = max(best, current)
    return best

print(max_subarray([-2, 1, -3, 4, -1, 2, 1, -5, 4]))""",
            xpReward = 160
        )
    )

    val defaultPythonProjects: List<PythonIdeProject> = listOf(
        PythonIdeProject(
            id = "proj_nexora_starter",
            name = "NEXORA Python Starter",
            description = "Interactive playground with algorithms, data stats, and unit tests.",
            files = listOf(
                PythonIdeFile(
                    name = "main.py",
                    content = """# NEXORA Code Academy — Professional Python Studio
import math

def analyze_scores(scores):
    total = sum(scores)
    avg = round(total / len(scores), 2)
    highest = max(scores)
    return avg, highest

student_scores = [84, 91, 96, 88, 95]
avg, top = analyze_scores(student_scores)
print(f"NEXORA Analytics -> Avg: {avg}, Top: {top}")
print("Square root of 144:", math.sqrt(144))"""
                ),
                PythonIdeFile(
                    name = "algorithms.py",
                    content = """# Sorting & Binary Search Lab
def binary_search(arr, target):
    low = 0
    high = len(arr) - 1
    while low <= high:
        mid = (low + high) // 2
        if arr[mid] == target:
            return mid
        elif arr[mid] < target:
            low = mid + 1
        else:
            high = mid - 1
    return -1

data = [4, 12, 19, 27, 35, 48, 63]
print("Index of 35:", binary_search(data, 35))"""
                ),
                PythonIdeFile(
                    name = "tests.py",
                    content = """# Automated Assertion Test Suite
def factorial(n):
    result = 1
    for i in range(2, n + 1):
        result = result * i
    return result

assert factorial(5) == 120
assert factorial(0) == 1
print("ALL TESTS PASSED: factorial(5) =", factorial(5))"""
                )
            )
        ),
        PythonIdeProject(
            id = "proj_ai_toolkit",
            name = "AI & Data Science Lab",
            description = "Linear regression, vector cosine math, and text tokenization.",
            files = listOf(
                PythonIdeFile(
                    name = "model.py",
                    content = """# Simple Linear Predictor in Pure Python
xs = [1, 2, 3, 4, 5]
ys = [3, 5, 7, 9, 11]

def predict(x):
    return 2 * x + 1

for x in [6, 10]:
    print(f"predict({x}) =", predict(x))"""
                )
            )
        )
    )
}
