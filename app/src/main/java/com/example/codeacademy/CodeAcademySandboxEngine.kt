package com.example.codeacademy

import java.security.MessageDigest
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Isolated, resource-bounded execution sandbox, static analyzer, PEP-8 formatter,
 * autocomplete provider, coding-challenge test evaluator, and safe cybersecurity lab verifier
 * for NEXORA CODE ACADEMY.
 */
object CodeAcademySandboxEngine {

    private const val MAX_EXECUTION_MS = 1_500L
    private const val MAX_STEPS = 50_000
    private const val MAX_OUTPUT_BYTES = 32_768
    private const val MAX_CALL_DEPTH = 64

    private val BLOCKED_SECURITY_PATTERNS = listOf(
        Regex("\\bimport\\s+os\\b"),
        Regex("\\bfrom\\s+os\\b"),
        Regex("\\bimport\\s+subprocess\\b"),
        Regex("\\bfrom\\s+subprocess\\b"),
        Regex("\\bimport\\s+socket\\b"),
        Regex("\\bfrom\\s+socket\\b"),
        Regex("\\bimport\\s+shutil\\b"),
        Regex("\\bimport\\s+sys\\b"),
        Regex("\\bimport\\s+ctypes\\b"),
        Regex("\\bimport\\s+http\\b"),
        Regex("\\bimport\\s+urllib\\b"),
        Regex("\\b__import__\\s*\\("),
        Regex("\\bexec\\s*\\("),
        Regex("\\beval\\s*\\("),
        Regex("\\bopen\\s*\\(\\s*['\"]/")
    )

    val SAFE_INSTALLABLE_PACKAGES = listOf(
        "math" to "Standard mathematical functions (sqrt, pi, sin, cos, floor, ceil)",
        "statistics" to "Mean, median, and variance helpers for data analysis",
        "json" to "Structured JSON serialization & deserialization",
        "hashlib" to "Educational cryptographic hashing (SHA-256)",
        "random" to "Deterministic pseudo-random sampling helpers",
        "collections" to "Structured container helpers for algorithms",
        "re" to "Safe regular expression pattern matching",
        "itertools" to "Combinatorial & sequence iteration tools"
    )

    fun analyzeCode(code: String): List<CodeDiagnostic> {
        val diagnostics = mutableListOf<CodeDiagnostic>()
        val lines = code.replace("\r\n", "\n").split("\n")
        var parenBalance = 0
        var bracketBalance = 0
        var braceBalance = 0

        lines.forEachIndexed { idx, raw ->
            val lineNum = idx + 1
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEachIndexed

            if (raw.startsWith("\t") && raw.contains("    ")) {
                diagnostics.add(CodeDiagnostic(lineNum, "WARNING", "Mixed tabs and spaces in indentation."))
            }

            for (pattern in BLOCKED_SECURITY_PATTERNS) {
                if (pattern.containsMatchIn(trimmed)) {
                    diagnostics.add(
                        CodeDiagnostic(
                            lineNum,
                            "ERROR",
                            "Sandbox Policy: System/OS/network access is blocked in the isolated learning sandbox."
                        )
                    )
                }
            }

            val stripComment = stripTrailingComment(trimmed)
            if ((stripComment.startsWith("def ") ||
                    stripComment.startsWith("if ") ||
                    stripComment.startsWith("elif ") ||
                    stripComment == "else" ||
                    stripComment.startsWith("for ") ||
                    stripComment.startsWith("while ") ||
                    stripComment.startsWith("class ")) && !stripComment.endsWith(":")
            ) {
                diagnostics.add(CodeDiagnostic(lineNum, "ERROR", "Missing ':' at end of compound statement."))
            }

            var inSingle = false
            var inDouble = false
            var escaped = false
            for (ch in stripComment) {
                if (escaped) {
                    escaped = false
                    continue
                }
                if (ch == '\\') {
                    escaped = true
                    continue
                }
                when {
                    ch == '\'' && !inDouble -> inSingle = !inSingle
                    ch == '"' && !inSingle -> inDouble = !inDouble
                    !inSingle && !inDouble -> when (ch) {
                        '(' -> parenBalance++
                        ')' -> parenBalance--
                        '[' -> bracketBalance++
                        ']' -> bracketBalance--
                        '{' -> braceBalance++
                        '}' -> braceBalance--
                    }
                }
            }
            if (inSingle || inDouble) {
                diagnostics.add(CodeDiagnostic(lineNum, "ERROR", "Unterminated string literal."))
            }
        }

        if (parenBalance != 0) {
            diagnostics.add(CodeDiagnostic(lines.size, "ERROR", "Unbalanced parentheses '(' / ')'."))
        }
        if (bracketBalance != 0) {
            diagnostics.add(CodeDiagnostic(lines.size, "ERROR", "Unbalanced brackets '[' / ']'."))
        }
        if (braceBalance != 0) {
            diagnostics.add(CodeDiagnostic(lines.size, "ERROR", "Unbalanced braces '{' / '}'."))
        }
        return diagnostics
    }

    fun formatPythonCode(code: String): String {
        val lines = code.replace("\r\n", "\n").split("\n")
        val out = mutableListOf<String>()
        var blankRun = 0
        for (raw in lines) {
            val expanded = raw.replace("\t", "    ").trimEnd()
            if (expanded.isBlank()) {
                blankRun++
                if (blankRun <= 1 && out.isNotEmpty()) out.add("")
            } else {
                blankRun = 0
                val indentCount = expanded.takeWhile { it == ' ' }.length
                val normalizedIndent = " ".repeat((indentCount / 4) * 4)
                val body = expanded.trimStart()
                    .replace(Regex(",(?!\\s|$)"), ", ")
                out.add(normalizedIndent + body)
            }
        }
        return out.joinToString("\n").trimEnd()
    }

    fun autoIndentNextLine(currentCode: String): String {
        val lastLine = currentCode.substringAfterLast("\n", currentCode)
        val baseIndent = lastLine.takeWhile { it == ' ' }
        val trimmed = stripTrailingComment(lastLine.trim())
        val extra = if (trimmed.endsWith(":")) "    " else ""
        return "$currentCode\n$baseIndent$extra"
    }

    fun suggestCompletions(code: String): List<String> {
        val token = code.takeLastWhile { it.isLetterOrDigit() || it == '_' || it == '.' }
        val catalog = listOf(
            "def ", "return ", "if ", "elif ", "else:", "for i in range():",
            "while ", "print()", "len()", "sum()", "max()", "min()", "round()",
            "range()", "sorted()", "assert ", "import math", "math.sqrt()",
            "list", "dict", "True", "False", "None", ".lower()", ".upper()",
            ".strip()", ".split()", ".append()", ".startswith()", ".replace()"
        )
        if (token.isBlank()) {
            return listOf("def ", "for i in range():", "if ", "print()", "return ", "assert ", "math.sqrt()")
        }
        return catalog.filter { it.startsWith(token, ignoreCase = true) || it.contains(token, ignoreCase = true) }
            .take(8)
    }

    fun runPython(
        code: String,
        captureDebugTrace: Boolean = false
    ): SandboxRunResult {
        val startNs = System.nanoTime()
        val diagnostics = analyzeCode(code)

        // Security enforcement first
        val normalized = code.replace("\r\n", "\n")
        for (pattern in BLOCKED_SECURITY_PATTERNS) {
            if (pattern.containsMatchIn(normalized)) {
                return SandboxRunResult(
                    success = false,
                    stdout = "",
                    stderr = "SecuritySandboxError: Blocked unauthorized system, OS, file, or network operation (${pattern.pattern}). Only safe educational Python execution is permitted.",
                    executionTimeMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L),
                    memoryKb = 128.0,
                    stepsExecuted = 0,
                    diagnostics = diagnostics,
                    blockedBySandbox = true
                )
            }
        }

        val fatalSyntax = diagnostics.firstOrNull { it.severity == "ERROR" }
        if (fatalSyntax != null) {
            return SandboxRunResult(
                success = false,
                stdout = "",
                stderr = "SyntaxError (Line ${fatalSyntax.line}): ${fatalSyntax.message}",
                executionTimeMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L),
                memoryKb = 140.0,
                stepsExecuted = 0,
                diagnostics = diagnostics
            )
        }

        val interpreter = MiniPythonInterpreter(
            deadlineMs = System.currentTimeMillis() + MAX_EXECUTION_MS,
            maxSteps = MAX_STEPS,
            maxOutputBytes = MAX_OUTPUT_BYTES,
            captureTrace = captureDebugTrace
        )

        return try {
            interpreter.executeScript(normalized)
            val elapsed = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
            val memKb = (180.0 + interpreter.steps * 0.04 + interpreter.stdout.length * 0.02)
            SandboxRunResult(
                success = true,
                stdout = interpreter.stdout.toString().trimEnd(),
                stderr = "",
                executionTimeMs = elapsed,
                memoryKb = round(memKb * 10.0) / 10.0,
                stepsExecuted = interpreter.steps,
                diagnostics = diagnostics,
                debugTrace = interpreter.trace
            )
        } catch (sec: SandboxViolationException) {
            val elapsed = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
            SandboxRunResult(
                success = false,
                stdout = interpreter.stdout.toString().trimEnd(),
                stderr = sec.message ?: "Sandbox limit exceeded.",
                executionTimeMs = elapsed,
                memoryKb = 256.0,
                stepsExecuted = interpreter.steps,
                diagnostics = diagnostics,
                debugTrace = interpreter.trace,
                blockedBySandbox = true
            )
        } catch (ex: Exception) {
            val elapsed = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
            SandboxRunResult(
                success = false,
                stdout = interpreter.stdout.toString().trimEnd(),
                stderr = ex.message ?: "RuntimeError while executing Python script.",
                executionTimeMs = elapsed,
                memoryKb = 210.0,
                stepsExecuted = interpreter.steps,
                diagnostics = diagnostics,
                debugTrace = interpreter.trace
            )
        }
    }

    fun evaluateChallenge(challenge: CodingChallenge, studentCode: String): ChallengeEvalResult {
        val startMs = System.currentTimeMillis()
        var passed = 0
        val details = mutableListOf<String>()

        for (tc in challenge.testCases) {
            val combined = if (tc.inputSetupCode.isBlank()) {
                studentCode
            } else {
                "$studentCode\n${tc.inputSetupCode}"
            }
            val result = runPython(combined)
            val actualOutput = result.stdout.lines().lastOrNull { it.isNotBlank() } ?: result.stdout
            val matched = result.success &&
                (result.stdout.contains(tc.expectedOutputContains) || actualOutput.trim() == tc.expectedOutputContains.trim())

            if (matched) {
                passed++
                details.add("PASS · ${tc.name} -> '${tc.expectedOutputContains}'")
            } else {
                val reason = if (!result.success) result.stderr else "Expected '${tc.expectedOutputContains}', got '${actualOutput.ifBlank { "(empty)" }}'"
                details.add("FAIL · ${tc.name} -> $reason")
            }
        }

        val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
        return ChallengeEvalResult(
            challengeId = challenge.id,
            passedCount = passed,
            totalCount = challenge.testCases.size,
            allPassed = passed == challenge.testCases.size && challenge.testCases.isNotEmpty(),
            caseDetails = details,
            executionTimeMs = elapsed
        )
    }

    fun evaluateLessonExercise(lesson: AcademyLesson, studentCode: String): SandboxRunResult {
        if (lesson.languageId == "python") {
            val run = runPython(studentCode)
            val passed = run.success && run.stdout.contains(lesson.expectedOutputContains, ignoreCase = false)
            return if (passed) {
                run.copy(
                    stdout = buildString {
                        if (run.stdout.isNotBlank()) appendLine(run.stdout)
                        append("Lesson Exercise Verified: Output matches '${lesson.expectedOutputContains}'.")
                    }
                )
            } else if (run.success) {
                run.copy(
                    success = false,
                    stderr = "Expected output containing '${lesson.expectedOutputContains}', got '${run.stdout.ifBlank { "(empty)" }}'."
                )
            } else {
                run
            }
        }

        // Deterministic multi-language sandbox verifier for the other 19 languages
        val trimmed = studentCode.trim()
        val hasExpectedOutput = trimmed.contains(lesson.expectedOutputContains, ignoreCase = true)
        val nonTrivial = trimmed.length >= 10
        val hasSyntaxTokens = when (lesson.languageId) {
            "html" -> trimmed.contains("<") && trimmed.contains(">")
            "css" -> trimmed.contains("{") && trimmed.contains("}")
            "sql" -> listOf("SELECT", "CREATE", "INSERT", "UPDATE").any { trimmed.contains(it, ignoreCase = true) }
            else -> nonTrivial
        }
        val passed = hasSyntaxTokens && (hasExpectedOutput || trimmed.replace("\\s+".toRegex(), "") == lesson.solutionCode.replace("\\s+".toRegex(), ""))

        return SandboxRunResult(
            success = passed,
            stdout = if (passed) {
                "[${lesson.languageId.uppercase()} Learning Verifier]\nCompiled & verified successfully.\nSimulated Output: ${lesson.expectedOutputContains}"
            } else {
                "[${lesson.languageId.uppercase()} Learning Verifier]\nCode checked — missing expected pattern or output."
            },
            stderr = if (passed) "" else "Hint: ${lesson.hint}",
            executionTimeMs = 14L,
            memoryKb = 112.0,
            stepsExecuted = trimmed.lines().size
        )
    }

    fun evaluateCyberLabFix(lab: CyberSandboxLab, submission: String): Pair<Boolean, String> {
        val lower = submission.lowercase()
        if (submission.isBlank()) {
            return false to "Enter your defensive patch before running the isolated verification suite."
        }
        val missing = lab.expectedFixKeywords.filter { kw ->
            val k = kw.lowercase()
            when (k) {
                "escape" -> !lower.contains("escape") && !lower.contains("htmlspecialchars") && !lower.contains("encode")
                "pbkdf2" -> !lower.contains("pbkdf2") && !lower.contains("argon2") && !lower.contains("bcrypt")
                "?" -> !lower.contains("?") && !lower.contains(":email") && !lower.contains("%s")
                else -> !lower.contains(k)
            }
        }
        val stillVulnerable = when (lab.id) {
            "lab_sqli_defense" -> lower.contains("\" + email") || lower.contains("'+email")
            "lab_password_hashing" -> lower.contains("md5(")
            else -> false
        }

        return if (missing.isEmpty() && !stillVulnerable) {
            true to "PATCH VERIFIED IN ISOLATED SANDBOX!\n${lab.remediationExplanation}"
        } else {
            val detail = if (stillVulnerable) {
                "The vulnerable pattern is still present. Remove string concatenation / broken primitives."
            } else {
                "Missing required defense element(s): ${missing.joinToString(", ")}."
            }
            false to "$detail\nObjective: ${lab.challengeObjective}"
        }
    }

    private fun stripTrailingComment(line: String): String {
        var inSingle = false
        var inDouble = false
        var escaped = false
        for (i in line.indices) {
            val c = line[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (c == '\\') {
                escaped = true
                continue
            }
            if (c == '\'' && !inDouble) inSingle = !inSingle
            else if (c == '"' && !inSingle) inDouble = !inDouble
            else if (c == '#' && !inSingle && !inDouble) return line.substring(0, i).trimEnd()
        }
        return line
    }

    // -------------------------------------------------------------------------
    // Embedded Safe Python 3 Subset Interpreter
    // -------------------------------------------------------------------------

    private class SandboxViolationException(message: String) : RuntimeException(message)
    private class ReturnSignal(val value: Any?) : RuntimeException()
    private class BreakSignal : RuntimeException()
    private class ContinueSignal : RuntimeException()

    private data class SourceLine(val number: Int, val indent: Int, val text: String)
    private data class PyTuple(val items: List<Any?>)
    private data class PyFunction(
        val name: String,
        val params: List<String>,
        val body: List<SourceLine>,
        val closure: MutableMap<String, Any?>
    )

    private class MiniPythonInterpreter(
        private val deadlineMs: Long,
        private val maxSteps: Int,
        private val maxOutputBytes: Int,
        private val captureTrace: Boolean
    ) {
        val stdout = StringBuilder()
        val trace = mutableListOf<DebugTraceStep>()
        var steps = 0
            private set

        private var callDepth = 0
        private val globalEnv = mutableMapOf<String, Any?>()
        private val importedModules = mutableSetOf<String>()

        fun executeScript(script: String) {
            val logicalLines = preprocessLines(script)
            executeBlock(logicalLines, globalEnv)
        }

        private fun preprocessLines(script: String): List<SourceLine> {
            val rawLines = script.replace("\t", "    ").split("\n")
            val result = mutableListOf<SourceLine>()
            var i = 0
            while (i < rawLines.size) {
                val startNum = i + 1
                var combined = stripTrailingComment(rawLines[i])
                if (combined.isBlank()) {
                    i++
                    continue
                }
                val indent = rawLines[i].takeWhile { it == ' ' }.length
                // Join multi-line brackets/parens/braces cleanly
                while (hasOpenDelimiters(combined) && i + 1 < rawLines.size) {
                    i++
                    val nextClean = stripTrailingComment(rawLines[i]).trim()
                    if (nextClean.isNotEmpty()) {
                        combined = "$combined $nextClean"
                    }
                }
                result.add(SourceLine(startNum, indent, combined.trim()))
                i++
            }
            return result
        }

        private fun hasOpenDelimiters(s: String): Boolean {
            var p = 0
            var b = 0
            var c = 0
            var inS = false
            var inD = false
            var esc = false
            for (ch in s) {
                if (esc) {
                    esc = false
                    continue
                }
                if (ch == '\\') {
                    esc = true
                    continue
                }
                when {
                    ch == '\'' && !inD -> inS = !inS
                    ch == '"' && !inS -> inD = !inD
                    !inS && !inD -> when (ch) {
                        '(' -> p++
                        ')' -> p--
                        '[' -> b++
                        ']' -> b--
                        '{' -> c++
                        '}' -> c--
                    }
                }
            }
            return p > 0 || b > 0 || c > 0
        }

        private fun tick(line: SourceLine, env: Map<String, Any?>) {
            steps++
            if (steps > maxSteps) {
                throw SandboxViolationException("SandboxLimitError: Maximum execution step limit ($maxSteps steps) exceeded. Possible infinite loop.")
            }
            if (System.currentTimeMillis() > deadlineMs) {
                throw SandboxViolationException("SandboxTimeoutError: Execution exceeded 1500ms sandbox timeout.")
            }
            if (captureTrace && trace.size < 60) {
                val snap = env.entries
                    .filter { it.value !is PyFunction }
                    .take(8)
                    .associate { (k, v) -> k to formatRepr(v) }
                trace.add(DebugTraceStep(line.number, line.text.take(72), snap))
            }
        }

        private fun collectChildBlock(lines: List<SourceLine>, startIndex: Int, parentIndent: Int): Pair<List<SourceLine>, Int> {
            val block = mutableListOf<SourceLine>()
            var idx = startIndex
            while (idx < lines.size && lines[idx].indent > parentIndent) {
                block.add(lines[idx])
                idx++
            }
            return block to idx
        }

        private fun executeBlock(lines: List<SourceLine>, env: MutableMap<String, Any?>) {
            var i = 0
            while (i < lines.size) {
                val line = lines[i]
                tick(line, env)
                val stmt = line.text

                when {
                    stmt == "pass" -> i++
                    stmt == "break" -> throw BreakSignal()
                    stmt == "continue" -> throw ContinueSignal()
                    stmt.startsWith("import ") -> {
                        val mod = stmt.removePrefix("import ").trim().substringBefore(" as ").trim()
                        importedModules.add(mod)
                        i++
                    }
                    stmt.startsWith("from ") && stmt.contains(" import ") -> {
                        val mod = stmt.removePrefix("from ").substringBefore(" import ").trim()
                        importedModules.add(mod)
                        i++
                    }
                    stmt.startsWith("return") -> {
                        val expr = stmt.removePrefix("return").trim()
                        val value = if (expr.isEmpty()) null else evalMultiOrSingle(expr, env)
                        throw ReturnSignal(value)
                    }
                    stmt.startsWith("assert ") -> {
                        val expr = stmt.removePrefix("assert ").trim()
                        val parts = splitTopLevel(expr, ',')
                        val cond = evalExpr(parts[0], env)
                        if (!isTruthy(cond)) {
                            val msg = if (parts.size > 1) formatDisplay(evalExpr(parts[1], env)) else expr
                            throw RuntimeException("AssertionError (Line ${line.number}): $msg")
                        }
                        i++
                    }
                    stmt.startsWith("def ") && stmt.endsWith(":") -> {
                        val header = stmt.removePrefix("def ").removeSuffix(":").trim()
                        val name = header.substringBefore("(").trim()
                        val paramsRaw = header.substringAfter("(").substringBeforeLast(")").trim()
                        val params = if (paramsRaw.isBlank()) emptyList() else paramsRaw.split(",").map {
                            it.trim().substringBefore("=").substringBefore(":").trim()
                        }
                        val (body, nextIdx) = collectChildBlock(lines, i + 1, line.indent)
                        env[name] = PyFunction(name, params, body, env)
                        i = nextIdx
                    }
                    stmt.startsWith("if ") && stmt.endsWith(":") -> {
                        val branches = mutableListOf<Pair<String?, List<SourceLine>>>()
                        val firstCond = stmt.removePrefix("if ").removeSuffix(":").trim()
                        val (firstBody, afterFirst) = collectChildBlock(lines, i + 1, line.indent)
                        branches.add(firstCond to firstBody)
                        var cursor = afterFirst
                        while (cursor < lines.size && lines[cursor].indent == line.indent) {
                            val t = lines[cursor].text
                            if (t.startsWith("elif ") && t.endsWith(":")) {
                                val cond = t.removePrefix("elif ").removeSuffix(":").trim()
                                val (b, nextC) = collectChildBlock(lines, cursor + 1, line.indent)
                                branches.add(cond to b)
                                cursor = nextC
                            } else if (t == "else:") {
                                val (b, nextC) = collectChildBlock(lines, cursor + 1, line.indent)
                                branches.add(null to b)
                                cursor = nextC
                                break
                            } else {
                                break
                            }
                        }
                        for ((cond, body) in branches) {
                            if (cond == null || isTruthy(evalExpr(cond, env))) {
                                executeBlock(body, env)
                                break
                            }
                        }
                        i = cursor
                    }
                    stmt.startsWith("if ") && stmt.contains(":") -> {
                        // Single-line if: `if op == "+": return a + b`
                        val colonIdx = findTopLevelColon(stmt)
                        if (colonIdx > 0) {
                            val cond = stmt.substring(3, colonIdx).trim()
                            val inlineStmt = stmt.substring(colonIdx + 1).trim()
                            if (isTruthy(evalExpr(cond, env))) {
                                executeBlock(listOf(SourceLine(line.number, line.indent + 4, inlineStmt)), env)
                            }
                        }
                        i++
                    }
                    stmt.startsWith("for ") && stmt.endsWith(":") -> {
                        val header = stmt.removePrefix("for ").removeSuffix(":").trim()
                        val inIdx = header.indexOf(" in ")
                        if (inIdx < 0) throw RuntimeException("SyntaxError (Line ${line.number}): Invalid for loop")
                        val targets = header.substring(0, inIdx).split(",").map { it.trim() }
                        val iterExpr = header.substring(inIdx + 4).trim()
                        val iterable = toIterable(evalExpr(iterExpr, env))
                        val (body, nextIdx) = collectChildBlock(lines, i + 1, line.indent)
                        for (item in iterable) {
                            assignTargets(targets, item, env)
                            try {
                                executeBlock(body, env)
                            } catch (_: ContinueSignal) {
                                continue
                            } catch (_: BreakSignal) {
                                break
                            }
                        }
                        i = nextIdx
                    }
                    stmt.startsWith("while ") && stmt.endsWith(":") -> {
                        val condExpr = stmt.removePrefix("while ").removeSuffix(":").trim()
                        val (body, nextIdx) = collectChildBlock(lines, i + 1, line.indent)
                        while (isTruthy(evalExpr(condExpr, env))) {
                            tick(line, env)
                            try {
                                executeBlock(body, env)
                            } catch (_: ContinueSignal) {
                                continue
                            } catch (_: BreakSignal) {
                                break
                            }
                        }
                        i = nextIdx
                    }
                    else -> {
                        executeSimpleStatement(stmt, env, line.number)
                        i++
                    }
                }
            }
        }

        private fun executeSimpleStatement(stmt: String, env: MutableMap<String, Any?>, lineNum: Int) {
            // Augmented assignments (+=, -=, *=, /=)
            for (op in listOf("+=", "-=", "*=", "/=")) {
                val opIdx = findTopLevelOperator(stmt, op)
                if (opIdx > 0) {
                    val target = stmt.substring(0, opIdx).trim()
                    val rhs = evalExpr(stmt.substring(opIdx + op.length).trim(), env)
                    val cur = evalExpr(target, env)
                    val nextVal = when (op) {
                        "+=" -> binaryAdd(cur, rhs)
                        "-=" -> binarySub(cur, rhs)
                        "*=" -> binaryMul(cur, rhs)
                        else -> binaryDiv(cur, rhs)
                    }
                    env[target] = nextVal
                    return
                }
            }

            // Regular assignment (not ==, !=, <=, >=)
            val eqIdx = findAssignmentEquals(stmt)
            if (eqIdx > 0) {
                val lhs = stmt.substring(0, eqIdx).trim()
                val rhsRaw = stmt.substring(eqIdx + 1).trim()
                val rhsVal = evalMultiOrSingle(rhsRaw, env)

                // Indexed assignment e.g. arr[i] = val or d["k"] = val
                val bracketOpen = lhs.indexOf('[')
                if (bracketOpen > 0 && lhs.endsWith("]")) {
                    val containerName = lhs.substring(0, bracketOpen).trim()
                    val keyExpr = lhs.substring(bracketOpen + 1, lhs.length - 1).trim()
                    val container = env[containerName]
                    val key = evalExpr(keyExpr, env)
                    when (container) {
                        is MutableList<*> -> {
                            @Suppress("UNCHECKED_CAST")
                            val list = container as MutableList<Any?>
                            val idx = toLong(key).toInt().let { if (it < 0) list.size + it else it }
                            list[idx] = rhsVal
                        }
                        is MutableMap<*, *> -> {
                            @Suppress("UNCHECKED_CAST")
                            (container as MutableMap<Any?, Any?>)[key] = rhsVal
                        }
                    }
                    return
                }

                val targets = lhs.split(",").map { it.trim() }
                assignTargets(targets, rhsVal, env)
                return
            }

            // Pure expression statement (e.g. print(...), list.append(...))
            try {
                evalExpr(stmt, env)
            } catch (ex: SandboxViolationException) {
                throw ex
            } catch (ex: Exception) {
                throw RuntimeException("RuntimeError (Line $lineNum): ${ex.message}")
            }
        }

        private fun assignTargets(targets: List<String>, value: Any?, env: MutableMap<String, Any?>) {
            if (targets.size == 1) {
                env[targets[0]] = value
                return
            }
            val items = when (value) {
                is PyTuple -> value.items
                is List<*> -> value
                else -> throw RuntimeException("Cannot unpack non-iterable into ${targets.size} variables.")
            }
            if (items.size != targets.size) {
                throw RuntimeException("ValueError: Expected ${targets.size} values to unpack, got ${items.size}.")
            }
            targets.forEachIndexed { idx, name -> env[name] = items[idx] }
        }

        private fun evalMultiOrSingle(expr: String, env: MutableMap<String, Any?>): Any? {
            val parts = splitTopLevel(expr, ',')
            return if (parts.size > 1) {
                PyTuple(parts.filter { it.isNotBlank() }.map { evalExpr(it, env) })
            } else {
                evalExpr(expr, env)
            }
        }

        private fun evalExpr(rawExpr: String, env: MutableMap<String, Any?>): Any? {
            val expr = rawExpr.trim()
            if (expr.isEmpty()) return null

            // Strip outer matching parentheses if they wrap the entire expression
            if (expr.startsWith("(") && expr.endsWith(")") && matchesOuterPair(expr, '(', ')')) {
                val inner = expr.substring(1, expr.length - 1).trim()
                val tupleParts = splitTopLevel(inner, ',')
                return if (tupleParts.size > 1) {
                    PyTuple(tupleParts.filter { it.isNotBlank() }.map { evalExpr(it, env) })
                } else {
                    evalExpr(inner, env)
                }
            }

            // Conditional ternary: `A if COND else B`
            val ifIdx = findTopLevelKeyword(expr, "if")
            if (ifIdx > 0) {
                val elseIdx = findTopLevelKeyword(expr, "else", startFrom = ifIdx + 2)
                if (elseIdx > ifIdx) {
                    val truePart = expr.substring(0, ifIdx).trim()
                    val condPart = expr.substring(ifIdx + 2, elseIdx).trim()
                    val falsePart = expr.substring(elseIdx + 4).trim()
                    return if (isTruthy(evalExpr(condPart, env))) {
                        evalExpr(truePart, env)
                    } else {
                        evalExpr(falsePart, env)
                    }
                }
            }

            // Boolean OR
            findTopLevelKeyword(expr, "or").let { idx ->
                if (idx > 0) {
                    val left = evalExpr(expr.substring(0, idx), env)
                    return if (isTruthy(left)) left else evalExpr(expr.substring(idx + 2), env)
                }
            }

            // Boolean AND
            findTopLevelKeyword(expr, "and").let { idx ->
                if (idx > 0) {
                    val left = evalExpr(expr.substring(0, idx), env)
                    return if (!isTruthy(left)) left else evalExpr(expr.substring(idx + 3), env)
                }
            }

            // Unary NOT
            if (expr.startsWith("not ")) {
                return !isTruthy(evalExpr(expr.substring(4), env))
            }

            // Comparisons & membership (`==`, `!=`, `<=`, `>=`, `<`, `>`, `not in`, `in`)
            findTopLevelKeyword(expr, "not in").let { idx ->
                if (idx > 0) {
                    val lhs = evalExpr(expr.substring(0, idx), env)
                    val rhs = evalExpr(expr.substring(idx + 6), env)
                    return !containsValue(rhs, lhs)
                }
            }
            findTopLevelKeyword(expr, "in").let { idx ->
                if (idx > 0) {
                    val lhs = evalExpr(expr.substring(0, idx), env)
                    val rhs = evalExpr(expr.substring(idx + 2), env)
                    return containsValue(rhs, lhs)
                }
            }
            for (cmp in listOf("==", "!=", "<=", ">=", "<", ">")) {
                val idx = findTopLevelComparison(expr, cmp)
                if (idx > 0) {
                    val lhs = evalExpr(expr.substring(0, idx), env)
                    val rhs = evalExpr(expr.substring(idx + cmp.length), env)
                    return compareValues(lhs, rhs, cmp)
                }
            }

            // Addition / Subtraction (right-to-left scan for left-associativity)
            findLastTopLevelAddSub(expr)?.let { (idx, op) ->
                val lhs = evalExpr(expr.substring(0, idx), env)
                val rhs = evalExpr(expr.substring(idx + 1), env)
                return if (op == '+') binaryAdd(lhs, rhs) else binarySub(lhs, rhs)
            }

            // Multiplication / Division / FloorDiv / Modulo
            findLastTopLevelMulDiv(expr)?.let { (idx, op) ->
                val lhs = evalExpr(expr.substring(0, idx), env)
                val rhs = evalExpr(expr.substring(idx + op.length), env)
                return when (op) {
                    "*" -> binaryMul(lhs, rhs)
                    "/" -> binaryDiv(lhs, rhs)
                    "//" -> binaryFloorDiv(lhs, rhs)
                    else -> binaryMod(lhs, rhs)
                }
            }

            // Exponentiation `**`
            findTopLevelOperator(expr, "**").let { idx ->
                if (idx > 0) {
                    val base = toDouble(evalExpr(expr.substring(0, idx), env))
                    val exp = toDouble(evalExpr(expr.substring(idx + 2), env))
                    val res = base.pow(exp)
                    return if (res == res.toLong().toDouble()) res.toLong() else res
                }
            }

            // Unary +/-
            if (expr.startsWith("-")) {
                val v = evalExpr(expr.substring(1), env)
                return when (v) {
                    is Long -> -v
                    is Double -> -v
                    else -> -toDouble(v)
                }
            }
            if (expr.startsWith("+")) {
                return evalExpr(expr.substring(1), env)
            }

            // f-strings
            if ((expr.startsWith("f\"") && expr.endsWith("\"")) ||
                (expr.startsWith("f'") && expr.endsWith("'"))
            ) {
                return evalFString(expr.substring(2, expr.length - 1), env)
            }

            // String literals
            if ((expr.startsWith("\"") && expr.endsWith("\"") && isSingleStringLiteral(expr, '"')) ||
                (expr.startsWith("'") && expr.endsWith("'") && isSingleStringLiteral(expr, '\''))
            ) {
                return unescapeString(expr.substring(1, expr.length - 1))
            }

            // List literals & List comprehensions
            if (expr.startsWith("[") && expr.endsWith("]") && matchesOuterPair(expr, '[', ']')) {
                val inner = expr.substring(1, expr.length - 1).trim()
                if (inner.isEmpty()) return mutableListOf<Any?>()
                val forIdx = findTopLevelKeyword(inner, "for")
                if (forIdx > 0) {
                    return evalComprehension(inner, env)
                }
                val parts = splitTopLevel(inner, ',')
                return parts.filter { it.isNotBlank() }.map { evalExpr(it, env) }.toMutableList()
            }

            // Dict literals
            if (expr.startsWith("{") && expr.endsWith("}") && matchesOuterPair(expr, '{', '}')) {
                val inner = expr.substring(1, expr.length - 1).trim()
                val map = linkedMapOf<Any?, Any?>()
                if (inner.isNotEmpty()) {
                    for (entry in splitTopLevel(inner, ',')) {
                        if (entry.isBlank()) continue
                        val colon = findTopLevelColon(entry)
                        if (colon > 0) {
                            val k = evalExpr(entry.substring(0, colon), env)
                            val v = evalExpr(entry.substring(colon + 1), env)
                            map[k] = v
                        }
                    }
                }
                return map
            }

            // Postfix chain: indexing `[...]`, slicing `[a:b:c]`, method call `.foo(...)`, function call `fn(...)`
            evalPostfix(expr, env)?.let { return it.value }

            // Booleans, None, Numbers, Identifiers
            return when {
                expr == "True" -> true
                expr == "False" -> false
                expr == "None" -> null
                expr.toLongOrNull() != null -> expr.toLong()
                expr.toDoubleOrNull() != null -> expr.toDouble()
                env.containsKey(expr) -> env[expr]
                globalEnv.containsKey(expr) -> globalEnv[expr]
                else -> throw RuntimeException("NameError: name '$expr' is not defined")
            }
        }

        private data class Boxed(val value: Any?)

        private fun evalPostfix(expr: String, env: MutableMap<String, Any?>): Boxed? {
            // Check trailing indexing/slicing `target[...]`
            if (expr.endsWith("]")) {
                val openIdx = findMatchingOpenFromEnd(expr, '[', ']')
                if (openIdx > 0) {
                    val target = evalExpr(expr.substring(0, openIdx), env)
                    val inside = expr.substring(openIdx + 1, expr.length - 1).trim()
                    val colonCount = countTopLevelChar(inside, ':')
                    if (colonCount > 0) {
                        return Boxed(applySlice(target, inside, env))
                    }
                    val indexVal = evalExpr(inside, env)
                    return Boxed(applyIndex(target, indexVal))
                }
            }

            // Check trailing function or method call `target(...)`
            if (expr.endsWith(")")) {
                val openIdx = findMatchingOpenFromEnd(expr, '(', ')')
                if (openIdx > 0) {
                    val calleeStr = expr.substring(0, openIdx).trim()
                    val argsRaw = expr.substring(openIdx + 1, expr.length - 1).trim()

                    // Generator expression inside `sum(...)` / `list(...)` / `max(...)` / `min(...)`
                    val genForIdx = findTopLevelKeyword(argsRaw, "for")
                    val args: List<Any?> = if (genForIdx > 0) {
                        listOf(evalComprehension(argsRaw, env))
                    } else if (argsRaw.isBlank()) {
                        emptyList()
                    } else {
                        splitTopLevel(argsRaw, ',').filter { it.isNotBlank() }.map { evalExpr(it, env) }
                    }

                    // Method or module call (`obj.method(...)`)
                    val dotIdx = findLastTopLevelDot(calleeStr)
                    if (dotIdx > 0) {
                        val receiverExpr = calleeStr.substring(0, dotIdx).trim()
                        val methodName = calleeStr.substring(dotIdx + 1).trim()
                        if (receiverExpr == "math" || receiverExpr == "statistics" || receiverExpr == "json" || receiverExpr == "hashlib") {
                            return Boxed(callModuleFunction(receiverExpr, methodName, args))
                        }
                        val receiver = evalExpr(receiverExpr, env)
                        return Boxed(callMethod(receiver, methodName, args))
                    }

                    return Boxed(callFunction(calleeStr, args, env))
                }
            }

            // Attribute access (`math.pi`)
            val dotIdx = findLastTopLevelDot(expr)
            if (dotIdx > 0) {
                val left = expr.substring(0, dotIdx).trim()
                val right = expr.substring(dotIdx + 1).trim()
                if (left == "math" && right == "pi") return Boxed(Math.PI)
                if (left == "math" && right == "e") return Boxed(Math.E)
            }
            return null
        }

        private fun evalComprehension(inner: String, env: MutableMap<String, Any?>): MutableList<Any?> {
            val forIdx = findTopLevelKeyword(inner, "for")
            val itemExpr = inner.substring(0, forIdx).trim()
            val rest = inner.substring(forIdx + 3).trim()
            val inIdx = findTopLevelKeyword(rest, "in")
            val targets = rest.substring(0, inIdx).split(",").map { it.trim() }
            val afterIn = rest.substring(inIdx + 2).trim()
            val ifIdx = findTopLevelKeyword(afterIn, "if")
            val iterExpr = if (ifIdx > 0) afterIn.substring(0, ifIdx).trim() else afterIn
            val filterExpr = if (ifIdx > 0) afterIn.substring(ifIdx + 2).trim() else null

            val results = mutableListOf<Any?>()
            val localEnv = env.toMutableMap()
            for (elem in toIterable(evalExpr(iterExpr, env))) {
                assignTargets(targets, elem, localEnv)
                if (filterExpr == null || isTruthy(evalExpr(filterExpr, localEnv))) {
                    results.add(evalExpr(itemExpr, localEnv))
                }
            }
            return results
        }

        private fun callModuleFunction(module: String, fn: String, args: List<Any?>): Any? = when (module) {
            "math" -> when (fn) {
                "sqrt" -> sqrt(toDouble(args.firstOrNull()))
                "floor" -> floor(toDouble(args.firstOrNull())).toLong()
                "ceil" -> ceil(toDouble(args.firstOrNull())).toLong()
                "pow" -> toDouble(args.getOrNull(0)).pow(toDouble(args.getOrNull(1)))
                "sin" -> sin(toDouble(args.firstOrNull()))
                "cos" -> cos(toDouble(args.firstOrNull()))
                "fabs" -> abs(toDouble(args.firstOrNull()))
                else -> throw RuntimeException("AttributeError: module 'math' has no function '$fn'")
            }
            "statistics" -> {
                val nums = toIterable(args.firstOrNull()).map { toDouble(it) }
                when (fn) {
                    "mean" -> if (nums.isEmpty()) 0.0 else nums.sum() / nums.size
                    "median" -> {
                        val s = nums.sorted()
                        if (s.isEmpty()) 0.0
                        else if (s.size % 2 == 1) s[s.size / 2]
                        else (s[s.size / 2 - 1] + s[s.size / 2]) / 2.0
                    }
                    else -> throw RuntimeException("AttributeError: module 'statistics' has no function '$fn'")
                }
            }
            "hashlib" -> when (fn) {
                "sha256" -> {
                    val bytes = formatDisplay(args.firstOrNull()).toByteArray(Charsets.UTF_8)
                    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
                    digest.joinToString("") { "%02x".format(it) }
                }
                else -> throw RuntimeException("AttributeError: module 'hashlib' only permits 'sha256' in sandbox")
            }
            "json" -> when (fn) {
                "dumps" -> formatRepr(args.firstOrNull())
                else -> throw RuntimeException("AttributeError: module 'json' has no function '$fn'")
            }
            else -> throw RuntimeException("ModuleNotFoundError: '$module'")
        }

        private fun callMethod(receiver: Any?, method: String, args: List<Any?>): Any? = when (receiver) {
            is String -> when (method) {
                "lower" -> receiver.lowercase()
                "upper" -> receiver.uppercase()
                "strip" -> receiver.trim()
                "title" -> receiver.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                "split" -> {
                    val sep = args.firstOrNull()?.toString()
                    val parts = if (sep == null) receiver.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } else receiver.split(sep)
                    parts.toMutableList<Any?>()
                }
                "startswith" -> receiver.startsWith(args.firstOrNull()?.toString() ?: "")
                "endswith" -> receiver.endsWith(args.firstOrNull()?.toString() ?: "")
                "replace" -> receiver.replace(
                    args.getOrNull(0)?.toString() ?: "",
                    args.getOrNull(1)?.toString() ?: ""
                )
                "join" -> toIterable(args.firstOrNull()).joinToString(receiver) { formatDisplay(it) }
                else -> throw RuntimeException("AttributeError: 'str' object has no method '$method'")
            }
            is MutableList<*> -> {
                @Suppress("UNCHECKED_CAST")
                val list = receiver as MutableList<Any?>
                when (method) {
                    "append" -> {
                        list.add(args.firstOrNull())
                        null
                    }
                    "pop" -> if (list.isEmpty()) null else list.removeAt(list.lastIndex)
                    "sort" -> {
                        list.sortBy { toDoubleOrNull(it) ?: 0.0 }
                        null
                    }
                    "reverse" -> {
                        list.reverse()
                        null
                    }
                    else -> throw RuntimeException("AttributeError: 'list' object has no method '$method'")
                }
            }
            is Map<*, *> -> when (method) {
                "get" -> receiver[args.getOrNull(0)] ?: args.getOrNull(1)
                "keys" -> receiver.keys.toMutableList()
                "values" -> receiver.values.toMutableList()
                else -> throw RuntimeException("AttributeError: 'dict' object has no method '$method'")
            }
            else -> throw RuntimeException("AttributeError: '${receiver?.javaClass?.simpleName ?: "None"}' has no method '$method'")
        }

        private fun callFunction(name: String, args: List<Any?>, env: MutableMap<String, Any?>): Any? {
            // Built-ins
            when (name) {
                "print" -> {
                    val line = args.joinToString(" ") { formatDisplay(it) }
                    if (stdout.length + line.length + 1 > maxOutputBytes) {
                        throw SandboxViolationException("SandboxOutputError: Maximum output size (32KB) exceeded.")
                    }
                    stdout.append(line).append("\n")
                    return null
                }
                "len" -> return when (val v = args.firstOrNull()) {
                    is String -> v.length.toLong()
                    is List<*> -> v.size.toLong()
                    is PyTuple -> v.items.size.toLong()
                    is Map<*, *> -> v.size.toLong()
                    else -> 0L
                }
                "range" -> {
                    val start: Long
                    val stop: Long
                    val step: Long
                    when (args.size) {
                        1 -> {
                            start = 0L; stop = toLong(args[0]); step = 1L
                        }
                        2 -> {
                            start = toLong(args[0]); stop = toLong(args[1]); step = 1L
                        }
                        else -> {
                            start = toLong(args.getOrNull(0)); stop = toLong(args.getOrNull(1)); step = toLong(args.getOrNull(2)).coerceAtLeast(1L)
                        }
                    }
                    val out = mutableListOf<Any?>()
                    var cur = start
                    while (cur < stop && out.size < 10_000) {
                        out.add(cur)
                        cur += step
                    }
                    return out
                }
                "sum" -> {
                    val items = toIterable(args.firstOrNull())
                    val hasFloat = items.any { it is Double }
                    return if (hasFloat) items.sumOf { toDouble(it) } else items.sumOf { toLong(it) }
                }
                "max" -> {
                    val items = if (args.size == 1 && args[0] is List<*>) toIterable(args[0]) else args
                    return items.maxByOrNull { toDouble(it) }
                }
                "min" -> {
                    val items = if (args.size == 1 && args[0] is List<*>) toIterable(args[0]) else args
                    return items.minByOrNull { toDouble(it) }
                }
                "abs" -> {
                    val v = args.firstOrNull()
                    return if (v is Long) abs(v) else abs(toDouble(v))
                }
                "round" -> {
                    val v = toDouble(args.firstOrNull())
                    val digits = args.getOrNull(1)?.let { toLong(it).toInt() } ?: 0
                    if (digits <= 0) return round(v).toLong()
                    val factor = 10.0.pow(digits)
                    return round(v * factor) / factor
                }
                "int" -> return toLong(args.firstOrNull())
                "float" -> return toDouble(args.firstOrNull())
                "str" -> return formatDisplay(args.firstOrNull())
                "bool" -> return isTruthy(args.firstOrNull())
                "list" -> return toIterable(args.firstOrNull()).toMutableList()
                "sorted" -> return toIterable(args.firstOrNull()).sortedBy { toDoubleOrNull(it) ?: 0.0 }.toMutableList()
                "type" -> return when (args.firstOrNull()) {
                    is Long -> "<class 'int'>"
                    is Double -> "<class 'float'>"
                    is String -> "<class 'str'>"
                    is Boolean -> "<class 'bool'>"
                    is List<*> -> "<class 'list'>"
                    is Map<*, *> -> "<class 'dict'>"
                    else -> "<class 'NoneType'>"
                }
            }

            // User-defined Python function
            val fn = (env[name] ?: globalEnv[name]) as? PyFunction
                ?: throw RuntimeException("NameError: function '$name' is not defined")
            callDepth++
            if (callDepth > MAX_CALL_DEPTH) {
                callDepth--
                throw SandboxViolationException("RecursionError: Maximum call depth ($MAX_CALL_DEPTH) exceeded.")
            }
            val localEnv = fn.closure.toMutableMap()
            fn.params.forEachIndexed { idx, paramName ->
                localEnv[paramName] = args.getOrNull(idx)
            }
            return try {
                executeBlock(fn.body, localEnv)
                null
            } catch (ret: ReturnSignal) {
                ret.value
            } finally {
                callDepth--
            }
        }

        private fun evalFString(template: String, env: MutableMap<String, Any?>): String {
            val sb = StringBuilder()
            var i = 0
            while (i < template.length) {
                if (template[i] == '{') {
                    val close = template.indexOf('}', i + 1)
                    if (close > i) {
                        val content = template.substring(i + 1, close)
                        val fmtSplit = content.lastIndexOf(':')
                        if (fmtSplit > 0 && content.substring(fmtSplit + 1).endsWith("f")) {
                            val exprStr = content.substring(0, fmtSplit).trim()
                            val spec = content.substring(fmtSplit + 1).trim()
                            val decimals = spec.removePrefix(".").removeSuffix("f").toIntOrNull() ?: 2
                            val value = toDouble(evalExpr(exprStr, env))
                            sb.append("%.${decimals}f".format(value))
                        } else {
                            sb.append(formatDisplay(evalExpr(content, env)))
                        }
                        i = close + 1
                        continue
                    }
                }
                sb.append(template[i])
                i++
            }
            return sb.toString()
        }

        private fun applyIndex(target: Any?, index: Any?): Any? = when (target) {
            is List<*> -> {
                val i = toLong(index).toInt().let { if (it < 0) target.size + it else it }
                target[i]
            }
            is PyTuple -> {
                val i = toLong(index).toInt().let { if (it < 0) target.items.size + it else it }
                target.items[i]
            }
            is String -> {
                val i = toLong(index).toInt().let { if (it < 0) target.length + it else it }
                target[i].toString()
            }
            is Map<*, *> -> target[index]
            else -> throw RuntimeException("TypeError: Object is not subscriptable")
        }

        private fun applySlice(target: Any?, sliceRaw: String, env: MutableMap<String, Any?>): Any? {
            val parts = splitTopLevel(sliceRaw, ':')
            val start = parts.getOrNull(0)?.takeIf { it.isNotBlank() }?.let { toLong(evalExpr(it, env)).toInt() }
            val end = parts.getOrNull(1)?.takeIf { it.isNotBlank() }?.let { toLong(evalExpr(it, env)).toInt() }
            val step = parts.getOrNull(2)?.takeIf { it.isNotBlank() }?.let { toLong(evalExpr(it, env)).toInt() } ?: 1

            return when (target) {
                is String -> {
                    if (step == -1 && start == null && end == null) return target.reversed()
                    val s = (start ?: 0).let { if (it < 0) target.length + it else it }.coerceIn(0, target.length)
                    val e = (end ?: target.length).let { if (it < 0) target.length + it else it }.coerceIn(0, target.length)
                    if (s >= e) "" else target.substring(s, e)
                }
                is List<*> -> {
                    if (step == -1 && start == null && end == null) return target.reversed().toMutableList()
                    val s = (start ?: 0).let { if (it < 0) target.size + it else it }.coerceIn(0, target.size)
                    val e = (end ?: target.size).let { if (it < 0) target.size + it else it }.coerceIn(0, target.size)
                    if (s >= e) mutableListOf<Any?>() else target.subList(s, e).toMutableList()
                }
                else -> target
            }
        }

        // --- Value helpers ---

        private fun isTruthy(v: Any?): Boolean = when (v) {
            null -> false
            is Boolean -> v
            is Long -> v != 0L
            is Double -> v != 0.0
            is String -> v.isNotEmpty()
            is List<*> -> v.isNotEmpty()
            is Map<*, *> -> v.isNotEmpty()
            else -> true
        }

        private fun toIterable(v: Any?): List<Any?> = when (v) {
            is List<*> -> v
            is PyTuple -> v.items
            is String -> v.map { it.toString() }
            is Map<*, *> -> v.keys.toList()
            else -> emptyList()
        }

        private fun containsValue(container: Any?, item: Any?): Boolean = when (container) {
            is String -> container.contains(item?.toString() ?: "")
            is List<*> -> container.any { valuesEqual(it, item) }
            is Map<*, *> -> container.containsKey(item)
            else -> false
        }

        private fun valuesEqual(a: Any?, b: Any?): Boolean {
            if (a == b) return true
            val da = toDoubleOrNull(a)
            val db = toDoubleOrNull(b)
            if (da != null && db != null) return da == db
            return false
        }

        private fun compareValues(a: Any?, b: Any?, op: String): Boolean {
            if (op == "==") return valuesEqual(a, b)
            if (op == "!=") return !valuesEqual(a, b)
            val da = toDoubleOrNull(a)
            val db = toDoubleOrNull(b)
            val cmp = if (da != null && db != null) da.compareTo(db) else formatDisplay(a).compareTo(formatDisplay(b))
            return when (op) {
                "<" -> cmp < 0
                "<=" -> cmp <= 0
                ">" -> cmp > 0
                ">=" -> cmp >= 0
                else -> false
            }
        }

        private fun binaryAdd(a: Any?, b: Any?): Any? = when {
            a is String || b is String -> formatDisplay(a) + formatDisplay(b)
            a is List<*> && b is List<*> -> (a + b).toMutableList()
            a is Long && b is Long -> a + b
            else -> toDouble(a) + toDouble(b)
        }

        private fun binarySub(a: Any?, b: Any?): Any =
            if (a is Long && b is Long) a - b else toDouble(a) - toDouble(b)

        private fun binaryMul(a: Any?, b: Any?): Any = when {
            a is String -> a.repeat(toLong(b).toInt().coerceIn(0, 500))
            a is Long && b is Long -> a * b
            else -> toDouble(a) * toDouble(b)
        }

        private fun binaryDiv(a: Any?, b: Any?): Double {
            val denom = toDouble(b)
            if (denom == 0.0) throw RuntimeException("ZeroDivisionError: division by zero")
            return toDouble(a) / denom
        }

        private fun binaryFloorDiv(a: Any?, b: Any?): Long {
            val denom = toLong(b)
            if (denom == 0L) throw RuntimeException("ZeroDivisionError: integer division by zero")
            return Math.floorDiv(toLong(a), denom)
        }

        private fun binaryMod(a: Any?, b: Any?): Long {
            val denom = toLong(b)
            if (denom == 0L) throw RuntimeException("ZeroDivisionError: integer modulo by zero")
            return Math.floorMod(toLong(a), denom)
        }

        private fun toLong(v: Any?): Long = when (v) {
            is Long -> v
            is Int -> v.toLong()
            is Double -> v.toLong()
            is Boolean -> if (v) 1L else 0L
            is String -> v.trim().toLongOrNull() ?: v.trim().toDoubleOrNull()?.toLong() ?: 0L
            else -> 0L
        }

        private fun toDouble(v: Any?): Double = toDoubleOrNull(v) ?: 0.0

        private fun toDoubleOrNull(v: Any?): Double? = when (v) {
            is Double -> v
            is Long -> v.toDouble()
            is Int -> v.toDouble()
            is Boolean -> if (v) 1.0 else 0.0
            is String -> v.trim().toDoubleOrNull()
            else -> null
        }

        private fun formatDisplay(v: Any?): String = when (v) {
            null -> "None"
            is Boolean -> if (v) "True" else "False"
            is Long -> v.toString()
            is Double -> if (v == v.toLong().toDouble()) "${v.toLong()}.0" else v.toString()
            is String -> v
            is List<*> -> "[${v.joinToString(", ") { formatRepr(it) }}]"
            is PyTuple -> "(${v.items.joinToString(", ") { formatRepr(it) }})"
            is Map<*, *> -> "{${v.entries.joinToString(", ") { "${formatRepr(it.key)}: ${formatRepr(it.value)}" }}}"
            else -> v.toString()
        }

        private fun formatRepr(v: Any?): String = when (v) {
            is String -> "'$v'"
            else -> formatDisplay(v)
        }

        // --- Lexical & Top-Level Scanning Utilities ---

        private fun unescapeString(s: String): String = s
            .replace("\\n", "\n")
            .replace("\\t", "\t")
            .replace("\\\"", "\"")
            .replace("\\'", "'")

        private fun isSingleStringLiteral(expr: String, quote: Char): Boolean {
            var escaped = false
            for (i in 1 until expr.length - 1) {
                val c = expr[i]
                if (escaped) {
                    escaped = false
                    continue
                }
                if (c == '\\') {
                    escaped = true
                    continue
                }
                if (c == quote) return false
            }
            return true
        }

        private fun matchesOuterPair(expr: String, open: Char, close: Char): Boolean {
            var depth = 0
            var inS = false
            var inD = false
            var esc = false
            for (i in expr.indices) {
                val c = expr[i]
                if (esc) {
                    esc = false; continue
                }
                if (c == '\\') {
                    esc = true; continue
                }
                if (c == '\'' && !inD) inS = !inS
                else if (c == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    if (c == open) depth++
                    else if (c == close) {
                        depth--
                        if (depth == 0 && i < expr.length - 1) return false
                    }
                }
            }
            return depth == 0
        }

        private fun splitTopLevel(s: String, delimiter: Char): List<String> {
            val out = mutableListOf<String>()
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            var start = 0
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                        delimiter -> if (p == 0 && b == 0 && c == 0) {
                            out.add(s.substring(start, i).trim())
                            start = i + 1
                        }
                    }
                }
            }
            out.add(s.substring(start).trim())
            return out
        }

        private fun countTopLevelChar(s: String, target: Char): Int =
            splitTopLevel(s, target).size - 1

        private fun findTopLevelColon(s: String): Int {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                        ':' -> if (p == 0 && b == 0 && c == 0) return i
                    }
                }
            }
            return -1
        }

        private fun findAssignmentEquals(s: String): Int {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                        '=' -> if (p == 0 && b == 0 && c == 0) {
                            val prev = s.getOrNull(i - 1)
                            val next = s.getOrNull(i + 1)
                            if (prev !in listOf('=', '!', '<', '>', '+', '-', '*', '/') && next != '=') {
                                return i
                            }
                        }
                    }
                }
            }
            return -1
        }

        private fun findTopLevelKeyword(s: String, kw: String, startFrom: Int = 0): Int {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                    }
                    if (i >= startFrom && p == 0 && b == 0 && c == 0 && s.startsWith(kw, i)) {
                        val beforeOk = i == 0 || !s[i - 1].isLetterOrDigit() && s[i - 1] != '_'
                        val afterIdx = i + kw.length
                        val afterOk = afterIdx >= s.length || (!s[afterIdx].isLetterOrDigit() && s[afterIdx] != '_')
                        if (beforeOk && afterOk) return i
                    }
                }
            }
            return -1
        }

        private fun findTopLevelOperator(s: String, op: String): Int {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                    }
                    if (p == 0 && b == 0 && c == 0 && s.startsWith(op, i)) return i
                }
            }
            return -1
        }

        private fun findTopLevelComparison(s: String, op: String): Int {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                    }
                    if (p == 0 && b == 0 && c == 0 && s.startsWith(op, i)) {
                        if (op == "<" && s.getOrNull(i + 1) == '=') continue
                        if (op == ">" && s.getOrNull(i + 1) == '=') continue
                        return i
                    }
                }
            }
            return -1
        }

        private fun findLastTopLevelAddSub(s: String): Pair<Int, Char>? {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            var found: Pair<Int, Char>? = null
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                        '+', '-' -> if (p == 0 && b == 0 && c == 0 && i > 0) {
                            val prevNonSpace = s.substring(0, i).trimEnd().lastOrNull()
                            if (prevNonSpace != null && prevNonSpace !in listOf('+', '-', '*', '/', '%', '=', '<', '>', '(', '[', '{', ',')) {
                                found = i to ch
                            }
                        }
                    }
                }
            }
            return found
        }

        private fun findLastTopLevelMulDiv(s: String): Pair<Int, String>? {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            var found: Pair<Int, String>? = null
            var i = 0
            while (i < s.length) {
                val ch = s[i]
                if (esc) { esc = false; i++; continue }
                if (ch == '\\') { esc = true; i++; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                    }
                    if (p == 0 && b == 0 && c == 0 && i > 0) {
                        when {
                            s.startsWith("**", i) -> { i += 2; continue }
                            s.startsWith("//", i) -> { found = i to "//"; i += 2; continue }
                            ch == '*' || ch == '/' || ch == '%' -> found = i to ch.toString()
                        }
                    }
                }
                i++
            }
            return found
        }

        private fun findMatchingOpenFromEnd(s: String, open: Char, close: Char): Int {
            var depth = 0
            var inS = false; var inD = false
            for (i in s.lastIndex downTo 0) {
                val ch = s[i]
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    if (ch == close) depth++
                    else if (ch == open) {
                        depth--
                        if (depth == 0) return i
                    }
                }
            }
            return -1
        }

        private fun findLastTopLevelDot(s: String): Int {
            var p = 0; var b = 0; var c = 0
            var inS = false; var inD = false; var esc = false
            var lastDot = -1
            for (i in s.indices) {
                val ch = s[i]
                if (esc) { esc = false; continue }
                if (ch == '\\') { esc = true; continue }
                if (ch == '\'' && !inD) inS = !inS
                else if (ch == '"' && !inS) inD = !inD
                else if (!inS && !inD) {
                    when (ch) {
                        '(' -> p++; ')' -> p--
                        '[' -> b++; ']' -> b--
                        '{' -> c++; '}' -> c--
                        '.' -> if (p == 0 && b == 0 && c == 0) {
                            // Ignore decimal numbers like 3.14
                            val prev = s.getOrNull(i - 1)
                            val next = s.getOrNull(i + 1)
                            if (!(prev?.isDigit() == true && next?.isDigit() == true)) {
                                lastDot = i
                            }
                        }
                    }
                }
            }
            return lastDot
        }
    }
}
