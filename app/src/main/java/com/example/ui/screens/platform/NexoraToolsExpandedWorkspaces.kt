package com.example.ui.screens.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Immutable
data class ToolProcessingReceipt(
    val id: String,
    val toolName: String,
    val elapsedMs: Long,
    val method: String = "100% On-Device Local",
    val status: String = "COMPLETED",
    val outputChecksum: String,
    val timestampLabel: String
)

fun createToolReceipt(toolName: String, startNanos: Long, outputPayload: String): ToolProcessingReceipt {
    val elapsed = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(1L)
    val digest = MessageDigest.getInstance("SHA-256")
        .digest(outputPayload.toByteArray(Charsets.UTF_8))
        .take(6)
        .joinToString("") { "%02x".format(it) }
    val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
    return ToolProcessingReceipt(
        id = UUID.randomUUID().toString().take(8),
        toolName = toolName,
        elapsedMs = elapsed,
        outputChecksum = "sha256:$digest…",
        timestampLabel = ts
    )
}

// --- Pure deterministic utility engines (unit-tested) ---

fun computeWcagContrastRatio(fgHex: String, bgHex: String): Double? {
    val fg = parseHexRgb(fgHex) ?: return null
    val bg = parseHexRgb(bgHex) ?: return null
    val l1 = relativeLuminance(fg.first, fg.second, fg.third)
    val l2 = relativeLuminance(bg.first, bg.second, bg.third)
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

fun parseHexRgb(hex: String): Triple<Int, Int, Int>? {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 || !clean.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) return null
    val r = clean.substring(0, 2).toInt(16)
    val g = clean.substring(2, 4).toInt(16)
    val b = clean.substring(4, 6).toInt(16)
    return Triple(r, g, b)
}

private fun relativeLuminance(r: Int, g: Int, b: Int): Double {
    fun channel(c: Int): Double {
        val s = c / 255.0
        return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
}

fun intToRomanNumeral(number: Int): String {
    if (number !in 1..3999) return "Range: 1–3999"
    val pairs = listOf(
        1000 to "M", 900 to "CM", 500 to "D", 400 to "CD",
        100 to "C", 90 to "XC", 50 to "L", 40 to "XL",
        10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I"
    )
    var rem = number
    val sb = StringBuilder()
    for ((v, sym) in pairs) {
        while (rem >= v) {
            sb.append(sym)
            rem -= v
        }
    }
    return sb.toString()
}

fun solveQuadratic(a: Double, b: Double, c: Double): String {
    if (abs(a) < 1e-12) {
        return if (abs(b) < 1e-12) "Invalid equation (a and b cannot both be 0)"
        else String.format(Locale.US, "Linear root: x = %.4f", -c / b)
    }
    val d = b * b - 4.0 * a * c
    return when {
        d > 0.0 -> {
            val r1 = (-b + sqrt(d)) / (2.0 * a)
            val r2 = (-b - sqrt(d)) / (2.0 * a)
            String.format(Locale.US, "Δ = %.3f (> 0) · Two real roots:\nx₁ = %.4f,  x₂ = %.4f", d, r1, r2)
        }
        abs(d) < 1e-12 -> {
            val r = -b / (2.0 * a)
            String.format(Locale.US, "Δ = 0 · Repeated real root:\nx = %.4f", r)
        }
        else -> {
            val real = -b / (2.0 * a)
            val imag = sqrt(-d) / (2.0 * a)
            String.format(Locale.US, "Δ = %.3f (< 0) · Complex conjugate roots:\nx = %.4f ± %.4fi", d, real, abs(imag))
        }
    }
}

fun computeStatisticsSummary(csvNumbers: String): String {
    val nums = csvNumbers.split(",", " ", "\n", ";")
        .mapNotNull { it.trim().toDoubleOrNull() }
        .sorted()
    if (nums.isEmpty()) return "Enter comma-separated numbers (e.g. 12, 18, 24, 31, 40)."
    val n = nums.size
    val sum = nums.sum()
    val mean = sum / n
    val median = if (n % 2 == 1) nums[n / 2] else (nums[n / 2 - 1] + nums[n / 2]) / 2.0
    val variance = nums.sumOf { (it - mean).pow(2) } / n
    val stdDev = sqrt(variance)
    return String.format(
        Locale.US,
        "Count: %d | Sum: %.2f\nMean: %.4f | Median: %.4f\nMin: %.4f | Max: %.4f\nVariance: %.4f | Std Dev: %.4f",
        n, sum, mean, median, nums.first(), nums.last(), variance, stdDev
    )
}

fun convertCsvToJson(csvInput: String): String {
    val lines = csvInput.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.size < 2) return "Provide a header row + at least 1 data row."
    val headers = lines.first().split(",").map { it.trim() }
    fun escapeJson(v: String): String = v
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
    val rows = lines.drop(1).map { row ->
        val cols = row.split(",").map { it.trim() }
        val fields = headers.mapIndexed { idx, h ->
            "    \"${escapeJson(h)}\": \"${escapeJson(cols.getOrElse(idx) { "" })}\""
        }.joinToString(",\n")
        "  {\n$fields\n  }"
    }
    return "[\n${rows.joinToString(",\n")}\n]"
}

fun inspectJwtStructure(jwt: String): String {
    val parts = jwt.trim().split(".")
    if (parts.size < 2) return "Invalid JWT format — expected header.payload.signature"
    return runCatching {
        fun decodePart(segment: String): String {
            val padded = segment.replace('-', '+').replace('_', '/')
            val padLen = (4 - padded.length % 4) % 4
            val bytes = Base64.decode(padded + "=".repeat(padLen), Base64.DEFAULT)
            val raw = String(bytes, Charsets.UTF_8)
            return runCatching { JSONObject(raw).toString(2) }.getOrDefault(raw)
        }
        val header = decodePart(parts[0])
        val payload = decodePart(parts[1])
        "HEADER (Local Decode):\n$header\n\nPAYLOAD (Claims):\n$payload\n\nSIGNATURE PRESENT: ${parts.size >= 3 && parts[2].isNotBlank()}\n(Read-only inspection — never verifies private signing secrets)"
    }.getOrElse { "JWT decode error: ${it.message}" }
}

fun decodeEvmCalldataSelector(calldataHex: String): String {
    val clean = calldataHex.trim().lowercase()
    if (!clean.startsWith("0x") || clean.length < 10) {
        return "Enter 0x-prefixed hex calldata (minimum 4 bytes / 10 chars, e.g. 0xa9059cbb...)."
    }
    val selector = clean.substring(0, 10)
    val known = mapOf(
        "0xa9059cbb" to "ERC-20 transfer(address to, uint256 amount)",
        "0x095ea7b3" to "ERC-20 approve(address spender, uint256 amount) — CHECK ALLOWANCE CAP",
        "0x23b872dd" to "ERC-20 / ERC-721 transferFrom(address from, address to, uint256 value)",
        "0x38ed1739" to "Uniswap V2 swapExactTokensForTokens(...)",
        "0x7ff36ab5" to "Uniswap V2 swapExactETHForTokens(...)",
        "0x42842e0e" to "ERC-721 safeTransferFrom(address from, address to, uint256 tokenId)",
        "0xa22cb465" to "ERC-721/1155 setApprovalForAll(address operator, bool approved) — HIGH PRIVILEGE",
        "0xd505accf" to "EIP-2612 permit(address owner, address spender, uint256 value, uint256 deadline, ...)"
    )
    val payloadBytes = ((clean.length - 10) / 2).coerceAtLeast(0)
    val wordCount = payloadBytes / 32
    val signature = known[selector] ?: "Custom / Unregistered Contract Function ($selector)"
    return "Selector: $selector\nDecoded Method: $signature\nPayload Size: $payloadBytes bytes ($wordCount × 32-byte ABI words)\nMode: 100% Local Read-Only Inspector"
}

// --- Composable Workspaces ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TextAndColorToolsWorkspace(
    onRecordReceipt: (ToolProcessingReceipt) -> Unit
) {
    val context = LocalContext.current
    var textInput by remember { mutableStateOf("NEXORA Prism\nNEXORA Tools\nNEXORA Prism\nNEXORA Academy") }
    var textOutput by remember { mutableStateOf("") }
    var fgHex by remember { mutableStateOf("#F3F6FF") }
    var bgHex by remember { mutableStateOf("#080D18") }

    val wordsCount = remember(textInput) { textInput.trim().split(Regex("\\s+")).count { it.isNotBlank() } }
    val linesCount = remember(textInput) { if (textInput.isEmpty()) 0 else textInput.lines().size }
    val readSeconds = remember(wordsCount) { ((wordsCount / 3.3)).toInt().coerceAtLeast(1) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Text Cleaner, Sorter, Slug & Counter",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = SwissTextPrimary
                )
                Text(
                    text = "$wordsCount words · ${textInput.length} chars · $linesCount lines · ~${readSeconds}s read",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = SwissPrimaryBlue
                )
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    label = { Text("Input text") },
                    minLines = 3,
                    colors = nexoraInputColors(),
                    modifier = Modifier.fillMaxWidth().testTag("tools_text_studio_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        textOutput = textInput.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString("\n")
                        onRecordReceipt(createToolReceipt("Duplicate Line Remover", t0, textOutput))
                    }) { Text("Dedupe Lines", fontSize = 11.5.sp) }

                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        textOutput = textInput.lines().sorted().joinToString("\n")
                        onRecordReceipt(createToolReceipt("Text Sorter (A–Z)", t0, textOutput))
                    }) { Text("Sort A–Z", fontSize = 11.5.sp) }

                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        textOutput = textInput.lowercase(Locale.US)
                            .replace(Regex("[^a-z0-9]+"), "-")
                            .trim('-')
                        onRecordReceipt(createToolReceipt("Slug Generator", t0, textOutput))
                    }) { Text("URL Slug", fontSize = 11.5.sp) }

                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        textOutput = textInput.replace(Regex("[ \\t]+"), " ").replace(Regex("\\n{3,}"), "\n\n").trim()
                        onRecordReceipt(createToolReceipt("Whitespace Cleaner", t0, textOutput))
                    }) { Text("Clean Spaces", fontSize = 11.5.sp) }
                }
                if (textOutput.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SwissSurfaceSubtle,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = textOutput,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.5.sp,
                                color = SwissTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("NEXORA Text Output", textOutput))
                                Toast.makeText(context, "Copied output", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = SwissPrimaryBlue, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Color Converter & WCAG Contrast Checker
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Color Converter & WCAG Contrast Checker",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = SwissTextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = fgHex,
                        onValueChange = { fgHex = it },
                        label = { Text("Foreground HEX") },
                        singleLine = true,
                        colors = nexoraInputColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bgHex,
                        onValueChange = { bgHex = it },
                        label = { Text("Background HEX") },
                        singleLine = true,
                        colors = nexoraInputColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                val fgRgb = remember(fgHex) { parseHexRgb(fgHex) }
                val bgRgb = remember(bgHex) { parseHexRgb(bgHex) }
                val ratio = remember(fgHex, bgHex) { computeWcagContrastRatio(fgHex, bgHex) }
                if (fgRgb != null && bgRgb != null && ratio != null) {
                    val fgColor = Color(fgRgb.first, fgRgb.second, fgRgb.third)
                    val bgColor = Color(bgRgb.first, bgRgb.second, bgRgb.third)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "NEXORA Contrast Preview · ${String.format(Locale.US, "%.2f:1", ratio)}",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = fgColor
                            )
                            Text(
                                text = "FG rgb(${fgRgb.first}, ${fgRgb.second}, ${fgRgb.third}) on BG rgb(${bgRgb.first}, ${bgRgb.second}, ${bgRgb.third})",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = fgColor.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val aaPass = ratio >= 4.5
                        val aaaPass = ratio >= 7.0
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (aaPass) SwissEmeraldWash else SwissCoralWash
                        ) {
                            Text(
                                text = if (aaPass) "WCAG AA PASS" else "WCAG AA FAIL",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = if (aaPass) SwissEmerald else SwissCoral,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (aaaPass) SwissEmeraldWash else SwissBlueWash
                        ) {
                            Text(
                                text = if (aaaPass) "WCAG AAA PASS" else "WCAG AAA < 7:1",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = if (aaaPass) SwissEmerald else SwissPrimaryBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathAndScienceToolsWorkspace(
    onRecordReceipt: (ToolProcessingReceipt) -> Unit
) {
    // Quadratic Solver
    var qa by remember { mutableStateOf("1") }
    var qb by remember { mutableStateOf("-5") }
    var qc by remember { mutableStateOf("6") }
    var quadResult by remember { mutableStateOf(solveQuadratic(1.0, -5.0, 6.0)) }

    // Scientific Function Evaluator
    var sciValue by remember { mutableStateOf("45") }
    var sciOutput by remember { mutableStateOf("") }

    // Statistics Engine
    var statsInput by remember { mutableStateOf("14, 18, 22, 27, 31, 35, 42") }
    var statsOutput by remember { mutableStateOf(computeStatisticsSummary("14, 18, 22, 27, 31, 35, 42")) }

    // Number Base & Roman Converter
    var baseIntInput by remember { mutableStateOf("2026") }

    // GST / VAT & Bill Splitter
    var billAmount by remember { mutableStateOf("1200") }
    var taxPct by remember { mutableStateOf("18") }
    var splitPeople by remember { mutableStateOf("4") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Quadratic Equation Solver
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quadratic Equation Solver (ax² + bx + c = 0)", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = qa, onValueChange = { qa = it }, label = { Text("a") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = qb, onValueChange = { qb = it }, label = { Text("b") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = qc, onValueChange = { qc = it }, label = { Text("c") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        val t0 = System.nanoTime()
                        quadResult = solveQuadratic(qa.toDoubleOrNull() ?: 0.0, qb.toDoubleOrNull() ?: 0.0, qc.toDoubleOrNull() ?: 0.0)
                        onRecordReceipt(createToolReceipt("Quadratic Equation Solver", t0, quadResult))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                    modifier = Modifier.fillMaxWidth().testTag("tools_solve_quadratic_btn")
                ) { Text("Solve Equation", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold) }
                Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                    Text(quadResult, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = SwissPrimaryBlue, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // Scientific Calculator & Number Base / Roman Converter
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Scientific Functions & Number Base / Roman Lab", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                OutlinedTextField(
                    value = sciValue,
                    onValueChange = { sciValue = it },
                    label = { Text("Numeric input (degrees for trig)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = nexoraInputColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("sin", "cos", "tan", "√x", "ln", "log₁₀", "x²").forEach { fn ->
                        OutlinedButton(onClick = {
                            val t0 = System.nanoTime()
                            val v = sciValue.toDoubleOrNull() ?: 0.0
                            val rad = Math.toRadians(v)
                            val res = when (fn) {
                                "sin" -> sin(rad)
                                "cos" -> cos(rad)
                                "tan" -> tan(rad)
                                "√x" -> if (v >= 0) sqrt(v) else Double.NaN
                                "ln" -> if (v > 0) ln(v) else Double.NaN
                                "log₁₀" -> if (v > 0) log10(v) else Double.NaN
                                else -> v * v
                            }
                            sciOutput = String.format(Locale.US, "%s(%.4f) = %.6f", fn, v, res)
                            onRecordReceipt(createToolReceipt("Scientific Calculator ($fn)", t0, sciOutput))
                        }) { Text(fn, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp) }
                    }
                }
                if (sciOutput.isNotBlank()) {
                    Text(sciOutput, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = SwissEmerald)
                }

                OutlinedTextField(
                    value = baseIntInput,
                    onValueChange = { baseIntInput = it },
                    label = { Text("Decimal integer for Base & Roman conversion") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = nexoraInputColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                val parsedInt = baseIntInput.trim().toIntOrNull()
                if (parsedInt != null && parsedInt >= 0) {
                    Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("BIN: ${parsedInt.toString(2)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissTextPrimary)
                            Text("OCT: ${parsedInt.toString(8)}   |   HEX: 0x${parsedInt.toString(16).uppercase()}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissPrimaryBlue)
                            Text("ROMAN: ${intToRomanNumeral(parsedInt)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissViolet)
                        }
                    }
                }
            }
        }

        // Statistics & GST/Bill Splitter
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Descriptive Statistics Engine", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                OutlinedTextField(
                    value = statsInput,
                    onValueChange = { statsInput = it },
                    label = { Text("Dataset (comma-separated numbers)") },
                    colors = nexoraInputColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val t0 = System.nanoTime()
                        statsOutput = computeStatisticsSummary(statsInput)
                        onRecordReceipt(createToolReceipt("Statistics Calculator", t0, statsOutput))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SwissEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Compute Statistics", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold) }
                Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                    Text(statsOutput, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissTextPrimary, modifier = Modifier.padding(12.dp))
                }
            }
        }

        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("GST / VAT & Bill Splitter", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = billAmount, onValueChange = { billAmount = it }, label = { Text("Subtotal") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = taxPct, onValueChange = { taxPct = it }, label = { Text("Tax %") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = nexoraInputColors(), modifier = Modifier.weight(0.8f))
                    OutlinedTextField(value = splitPeople, onValueChange = { splitPeople = it }, label = { Text("People") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = nexoraInputColors(), modifier = Modifier.weight(0.7f))
                }
                val base = billAmount.toDoubleOrNull() ?: 0.0
                val tax = base * ((taxPct.toDoubleOrNull() ?: 0.0) / 100.0)
                val total = base + tax
                val people = (splitPeople.toIntOrNull() ?: 1).coerceAtLeast(1)
                val perPerson = total / people
                Surface(shape = RoundedCornerShape(10.dp), color = SwissEmeraldWash, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = String.format(Locale.US, "Tax: %.2f | Total: %.2f | Per Person (%d): %.2f", tax, total, people, perPerson),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = SwissEmerald,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperProToolsWorkspace(
    onRecordReceipt: (ToolProcessingReceipt) -> Unit
) {
    val context = LocalContext.current
    var regexPattern by remember { mutableStateOf("""\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}\b""") }
    var regexText by remember { mutableStateOf("Contact team@nexora.ai or research@nexora.org for API access.") }
    var regexMatches by remember { mutableStateOf("") }

    var devPayload by remember { mutableStateOf("name,division,status\nPrism,Intelligence,Live\nTools,Utility Studio,Local") }
    var devProOutput by remember { mutableStateOf("") }

    var calldataInput by remember { mutableStateOf("0xa9059cbb00000000000000000000000071c7656ec7ab88b098defb751b7401b5f6d8976f") }
    var calldataDecoded by remember { mutableStateOf(decodeEvmCalldataSelector("0xa9059cbb00000000000000000000000071c7656ec7ab88b098defb751b7401b5f6d8976f")) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Regex Live Tester
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Regex Tester & Match Inspector", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                OutlinedTextField(value = regexPattern, onValueChange = { regexPattern = it }, label = { Text("Pattern (case-insensitive)") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = regexText, onValueChange = { regexText = it }, label = { Text("Sample text") }, minLines = 2, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        val t0 = System.nanoTime()
                        regexMatches = runCatching {
                            val rx = Regex(regexPattern, RegexOption.IGNORE_CASE)
                            val found = rx.findAll(regexText).map { it.value }.toList()
                            if (found.isEmpty()) "0 matches found." else "${found.size} match(es): ${found.joinToString(" | ")}"
                        }.getOrElse { "Invalid regex: ${it.message}" }
                        onRecordReceipt(createToolReceipt("Regex Tester", t0, regexMatches))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SwissViolet),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Run Regex Test", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold) }
                if (regexMatches.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                        Text(regexMatches, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissViolet, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        // CSV->JSON, URL Codec, UUID v4 & JWT Inspector
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CSV → JSON, URL Codec, UUID v4 & JWT Inspector", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                OutlinedTextField(value = devPayload, onValueChange = { devPayload = it }, label = { Text("CSV, URL string, or JWT token") }, minLines = 3, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        devProOutput = convertCsvToJson(devPayload)
                        onRecordReceipt(createToolReceipt("CSV to JSON Converter", t0, devProOutput))
                    }) { Text("CSV → JSON", fontSize = 11.5.sp) }

                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        devProOutput = URLEncoder.encode(devPayload, "UTF-8")
                        onRecordReceipt(createToolReceipt("URL Encoder", t0, devProOutput))
                    }) { Text("URL Encode", fontSize = 11.5.sp) }

                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        devProOutput = runCatching { URLDecoder.decode(devPayload, "UTF-8") }.getOrElse { "Decode error: ${it.message}" }
                        onRecordReceipt(createToolReceipt("URL Decoder", t0, devProOutput))
                    }) { Text("URL Decode", fontSize = 11.5.sp) }

                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        devProOutput = List(4) { UUID.randomUUID().toString() }.joinToString("\n")
                        onRecordReceipt(createToolReceipt("UUID v4 Generator", t0, devProOutput))
                    }) { Text("4× UUID v4", fontSize = 11.5.sp) }

                    OutlinedButton(onClick = {
                        val t0 = System.nanoTime()
                        devProOutput = inspectJwtStructure(devPayload)
                        onRecordReceipt(createToolReceipt("JWT Structure Inspector", t0, devProOutput))
                    }) { Text("Inspect JWT", fontSize = 11.5.sp) }
                }
                if (devProOutput.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Text(devProOutput, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SwissTextPrimary, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("NEXORA Dev Output", devProOutput))
                                Toast.makeText(context, "Copied result", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = SwissPrimaryBlue, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // On-Chain Calldata 4-Byte Selector Decoder
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("On-Chain Calldata 4-Byte Decoder (Read-Only)", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                OutlinedTextField(value = calldataInput, onValueChange = { calldataInput = it }, label = { Text("0x Calldata hex") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        val t0 = System.nanoTime()
                        calldataDecoded = decodeEvmCalldataSelector(calldataInput)
                        onRecordReceipt(createToolReceipt("Calldata Selector Decoder", t0, calldataDecoded))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SwissAmber),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Decode Selector Locally", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, color = Color(0xFF080D18)) }
                Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                    Text(calldataDecoded, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissTextPrimary, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}

@Composable
fun ToolProcessingReceiptsCard(
    receipts: List<ToolProcessingReceipt>,
    onClearReceipts: () -> Unit
) {
    if (receipts.isEmpty()) return
    NexoraSwissCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = SwissEmerald, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Processing Receipts (${receipts.size})",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = SwissTextPrimary
                    )
                }
                OutlinedButton(onClick = onClearReceipts) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", fontSize = 11.sp)
                }
            }
            receipts.take(5).forEach { r ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SwissSurfaceSubtle,
                    border = BorderStroke(1.dp, SwissBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(r.toolName, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = SwissTextPrimary)
                            Text(
                                text = "${r.method} · ${r.elapsedMs}ms · ${r.outputChecksum} · ${r.timestampLabel}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = SwissTextSecondary
                            )
                        }
                        Icon(Icons.Default.CheckCircle, contentDescription = r.status, tint = SwissEmerald, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
