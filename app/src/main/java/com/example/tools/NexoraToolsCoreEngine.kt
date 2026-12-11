package com.example.tools

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

enum class ToolConsoleId(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val badge: String,
    val modes: List<String>
) {
    CONVERT(
        id = "console_convert",
        title = "Convert Console",
        shortTitle = "Convert",
        subtitle = "25 live conversion domains showing every unit at once",
        badge = "25 Modes",
        modes = listOf(
            "Length", "Weight", "Temperature", "Volume", "Area & Land",
            "Speed", "Time", "Data Size", "Currency (Custom)", "Cooking",
            "Download Time", "Energy", "Power", "Pressure", "Fuel Economy",
            "Angle", "Force", "Torque", "Flow Rate", "Pixels & Print",
            "Shoe Sizes", "Ring Sizes", "Number Bases", "Roman Numerals", "Amount in Words"
        )
    ),
    CALCULATOR(
        id = "console_calculator",
        title = "Calculator Console",
        shortTitle = "Calculator",
        subtitle = "Standard tape, percent, discount, margin, tax & bill split",
        badge = "8 Modes",
        modes = listOf(
            "Standard Sums", "Percent", "Discount", "Margin & Markup",
            "Tax (GST/VAT)", "Tip & Split", "Itemised Bill", "Unit Price Compare"
        )
    ),
    MONEY_FINANCE(
        id = "console_finance",
        title = "Money & Finance Console",
        shortTitle = "Finance",
        subtitle = "Loan EMI, interest, SIP deposits, salary & cashflow",
        badge = "6 Modes",
        modes = listOf(
            "Loan & EMI", "Simple / Compound", "Deposits & SIP",
            "Salary Converter", "Finance Planner", "Cashflow Forecast"
        )
    ),
    DATES_TIME(
        id = "console_dates",
        title = "Dates & Time Console",
        shortTitle = "Dates & Time",
        subtitle = "Days diff, age, working days, world clock, Unix, sun & prayer",
        badge = "12 Modes",
        modes = listOf(
            "Days Between", "Add / Sub Days", "Age Calculator", "Working Days",
            "Week Number", "Hours Worked", "Time Zones", "World Clock",
            "Meeting Planner", "Unix Timestamp", "Sun & Moon", "Prayer Times"
        )
    ),
    PDF(
        id = "console_pdf",
        title = "PDF Console",
        shortTitle = "PDF",
        subtitle = "Merge, split, reorder, sign, redact, lock & images to PDF",
        badge = "7 Modes",
        modes = listOf(
            "Merge PDFs", "Split Pages", "Reorder Pages", "Sign & Annotate",
            "Edge Redaction", "Lock / Secure", "Images to PDF"
        )
    ),
    IMAGES(
        id = "console_images",
        title = "Images Console",
        shortTitle = "Images",
        subtitle = "Compress, resize, crop, convert, strip EXIF, blur & icons",
        badge = "12 Modes",
        modes = listOf(
            "Compress", "Resize", "Crop", "Format Converter",
            "EXIF Stripper", "Face / Detail Blur", "Annotate", "BG Remover",
            "Watermark Clean", "Social Safe Crop", "Favicon & Icon", "Size Packs"
        )
    ),
    SCAN_READ(
        id = "console_scan",
        title = "Scan & Read Console",
        shortTitle = "Scan & OCR",
        subtitle = "On-device ML Kit OCR, screenshot text, cleanup & QR read",
        badge = "5 Modes",
        modes = listOf(
            "Read Text (OCR)", "Screenshot to Text", "Scan Cleanup",
            "Document Auto-Crop", "QR Payload Reader"
        )
    ),
    QR_BARCODES(
        id = "console_qr",
        title = "QR & Barcodes Console",
        shortTitle = "QR & Codes",
        subtitle = "Link/Text, Wi-Fi, vCard, payment QR & Code-128 barcode",
        badge = "5 Modes",
        modes = listOf(
            "Link / Text QR", "Wi-Fi QR", "vCard Contact QR",
            "Payment Request QR", "Barcode Maker"
        )
    ),
    TEXT_DEV(
        id = "console_text_dev",
        title = "Text & Dev Console",
        shortTitle = "Text & Dev",
        subtitle = "Text cleaner, Base64 codec, invoice notes & JSON formatter",
        badge = "4 Modes",
        modes = listOf(
            "Text Cleaner", "Base64 Encode/Decode", "Invoice Note Builder", "JSON & Case Studio"
        )
    ),
    PASSWORDS_SAFETY(
        id = "console_security",
        title = "Passwords & Safety Console",
        shortTitle = "Safety",
        subtitle = "Passwords, Diceware passphrases, strength, link check & AES",
        badge = "5 Modes",
        modes = listOf(
            "Password & PIN", "Diceware Passphrase", "Strength Checker",
            "Link Safety Check", "Local AES Encrypt"
        )
    ),
    FILES_BATCH(
        id = "console_files",
        title = "Files & Batch Console",
        shortTitle = "Files & ZIP",
        subtitle = "ZIP inspector, unlock/re-save, batch compress, rename & CSV",
        badge = "5 Modes",
        modes = listOf(
            "ZIP Inspector", "ZIP Unlock & Re-Save", "Batch Compressor",
            "Batch Rename Pack", "CSV Cleaner"
        )
    ),
    VIDEO(
        id = "console_video",
        title = "Video Console",
        shortTitle = "Video",
        subtitle = "Video metadata, resize/crop specs, trim, watermark & SRT",
        badge = "5 Modes",
        modes = listOf(
            "Video Resizer", "Video Cropper", "Trim & Audio Plan",
            "Watermark Cleaner", "Subtitle Extractor"
        )
    ),
    COLOUR(
        id = "console_colour",
        title = "Colour Console",
        shortTitle = "Colour",
        subtitle = "HEX, RGB, HSL, CMYK, OKLCH converter & WCAG contrast",
        badge = "2 Modes",
        modes = listOf(
            "Colour Converter (OKLCH)", "WCAG Contrast Checker"
        )
    ),
    ON_CHAIN(
        id = "console_onchain",
        title = "On-Chain Utilities Console",
        shortTitle = "On-Chain",
        subtitle = "Prism-linked sig inspector, calldata, Safe hash, Merkle & Keccak",
        badge = "7 Modes",
        modes = listOf(
            "EIP-55 Checksum", "Keccak-256 Hasher", "Calldata Decoder",
            "Wallet Sig Inspector", "Safe Tx Hash", "Merkle & Airdrop", "TRON Energy & BW"
        )
    ),
    TRADING_MATHS(
        id = "console_trading",
        title = "Trading Maths Console",
        shortTitle = "Trading Maths",
        subtitle = "Liquidation, impermanent loss, funding, tax lots & backtester",
        badge = "7 Modes",
        modes = listOf(
            "Position & Liquidation", "Impermanent Loss", "Funding & Basis",
            "Tax Lot CSV", "Portfolio Risk Radar", "Trading P&L Stats", "Strategy Backtester"
        )
    )
}

data class AzToolDirectoryEntry(
    val id: String,
    val name: String,
    val consoleId: ToolConsoleId,
    val modeIndex: Int,
    val categoryLabel: String
)

@JsonClass(generateAdapter = true)
data class ToolCryptoReceipt(
    val id: String,
    val toolName: String,
    val consoleId: String,
    val inputSummary: String,
    val outputSummary: String,
    val inputSha256: String,
    val outputSha256: String,
    val processingMs: Long,
    val bytesSentOverNetwork: Int = 0,
    val timestampMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ToolChainRecipe(
    val id: String,
    val name: String,
    val steps: List<String>,
    val createdAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class VaultFileEntry(
    val id: String,
    val fileName: String,
    val toolUsed: String,
    val sizeBytes: Long,
    val sha256: String,
    val savedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ToolsVaultState(
    val receipts: List<ToolCryptoReceipt> = emptyList(),
    val savedChains: List<ToolChainRecipe> = listOf(
        ToolChainRecipe(
            id = "chain_img_clean_pdf",
            name = "Resize Image → Strip EXIF → Export PDF",
            steps = listOf("Images: Resize (1280px)", "Images: Strip EXIF Metadata", "PDF: Images to PDF")
        ),
        ToolChainRecipe(
            id = "chain_text_seal",
            name = "Clean Text → Base64 Encode → SHA-256 Receipt",
            steps = listOf("Text: Clean Whitespace", "Dev: Base64 Encode", "Receipt: Hash In / Hash Out")
        )
    ),
    val recentFiles: List<VaultFileEntry> = emptyList()
)

data class ReceiptVerificationResult(
    val isValid: Boolean,
    val expectedHash: String,
    val actualHash: String,
    val summary: String
)

data class OmnibarInstantResult(
    val expression: String,
    val answer: String,
    val detail: String,
    val targetConsole: ToolConsoleId,
    val targetModeIndex: Int = 0
)

object NexoraToolsCoreEngine {

    val ALL_AZ_TOOLS: List<AzToolDirectoryEntry> by lazy {
        ToolConsoleId.entries
            .flatMap { console ->
                console.modes.mapIndexed { idx, modeName ->
                    AzToolDirectoryEntry(
                        id = "${console.id}_$idx",
                        name = modeName,
                        consoleId = console,
                        modeIndex = idx,
                        categoryLabel = console.shortTitle
                    )
                }
            }
            .sortedBy { it.name.lowercase(Locale.US) }
    }

    fun computeSha256Hex(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun createReceipt(
        toolName: String,
        consoleId: String,
        inputBytes: ByteArray,
        outputBytes: ByteArray,
        inputSummary: String,
        outputSummary: String,
        processingMs: Long
    ): ToolCryptoReceipt {
        return ToolCryptoReceipt(
            id = "rcpt_${UUID.randomUUID().toString().take(8)}",
            toolName = toolName,
            consoleId = consoleId,
            inputSummary = inputSummary,
            outputSummary = outputSummary,
            inputSha256 = computeSha256Hex(inputBytes),
            outputSha256 = computeSha256Hex(outputBytes),
            processingMs = processingMs.coerceAtLeast(1L),
            bytesSentOverNetwork = 0,
            timestampMs = System.currentTimeMillis()
        )
    }

    private val receiptMoshi: Moshi by lazy {
        Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    }
    private val receiptAdapter by lazy {
        receiptMoshi.adapter(ToolCryptoReceipt::class.java).indent("  ")
    }

    fun receiptToJson(receipt: ToolCryptoReceipt): String {
        return try {
            receiptAdapter.toJson(receipt)
        } catch (_: Exception) {
            "{\"id\":\"${receipt.id}\",\"outputSha256\":\"${receipt.outputSha256}\",\"bytesSentOverNetwork\":0}"
        }
    }

    fun parseReceiptJson(raw: String): ToolCryptoReceipt? {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("{")) return null
        return try {
            receiptAdapter.fromJson(trimmed)
        } catch (_: Exception) {
            null
        }
    }

    fun verifyOutputAgainstReceipt(
        expectedOutputHashOrJson: String,
        candidateOutputBytes: ByteArray
    ): ReceiptVerificationResult {
        val parsed = parseReceiptJson(expectedOutputHashOrJson)
        val cleanExpected = (parsed?.outputSha256 ?: expectedOutputHashOrJson).trim().lowercase(Locale.US)
        val actual = computeSha256Hex(candidateOutputBytes)
        val matches = cleanExpected.isNotEmpty() && actual.equals(cleanExpected, ignoreCase = true)
        val labelPrefix = if (parsed != null) "[${parsed.toolName}] " else ""
        return ReceiptVerificationResult(
            isValid = matches,
            expectedHash = cleanExpected,
            actualHash = actual,
            summary = if (matches) {
                "${labelPrefix}VERIFIED • SHA-256 output matches receipt identically (0 bytes altered, 0 bytes uploaded)."
            } else {
                "${labelPrefix}MISMATCH • Output content does not match the recorded SHA-256 hash."
            }
        )
    }

    fun suggestConsolesForFile(fileName: String, mimeType: String? = null): List<ToolConsoleId> {
        val lower = (fileName + " " + (mimeType ?: "")).lowercase(Locale.US)
        return when {
            lower.contains(".pdf") || lower.contains("application/pdf") ->
                listOf(ToolConsoleId.PDF, ToolConsoleId.FILES_BATCH, ToolConsoleId.SCAN_READ)
            lower.contains(".png") || lower.contains(".jpg") || lower.contains(".jpeg") ||
                lower.contains(".webp") || lower.contains("image/") ->
                listOf(ToolConsoleId.IMAGES, ToolConsoleId.SCAN_READ, ToolConsoleId.PDF, ToolConsoleId.COLOUR)
            lower.contains(".zip") || lower.contains(".csv") || lower.contains("text/csv") ->
                listOf(ToolConsoleId.FILES_BATCH, ToolConsoleId.TRADING_MATHS, ToolConsoleId.TEXT_DEV)
            lower.contains(".mp4") || lower.contains(".mov") || lower.contains(".mkv") ||
                lower.contains(".srt") || lower.contains("video/") ->
                listOf(ToolConsoleId.VIDEO, ToolConsoleId.FILES_BATCH)
            else -> listOf(ToolConsoleId.FILES_BATCH, ToolConsoleId.TEXT_DEV, ToolConsoleId.PASSWORDS_SAFETY)
        }
    }

    /**
     * Universal `/` Omnibar evaluator for instant live unit math, FX math, and percentage queries.
     * Supports e.g. "5 km in miles", "100 USD to INR", "250 C to F", "18% of 4500", "2.5 GB in MB".
     */
    fun evaluateOmnibarInstant(
        rawQuery: String,
        fxRatesPerUsd: Map<String, Double> = mapOf("USD" to 1.0, "INR" to 84.60, "EUR" to 0.92, "GBP" to 0.79, "JPY" to 153.40)
    ): OmnibarInstantResult? {
        val q = rawQuery.trim().removePrefix("/").trim()
        if (q.length < 3) return null

        // Pattern 1: "18% of 4500"
        val pctRegex = Regex("""^(-?\d+(?:\.\d+)?)\s*%\s*of\s*(-?\d+(?:\.\d+)?)$""", RegexOption.IGNORE_CASE)
        pctRegex.matchEntire(q)?.let { m ->
            val p = m.groupValues[1].toDoubleOrNull() ?: return null
            val base = m.groupValues[2].toDoubleOrNull() ?: return null
            val res = (p / 100.0) * base
            return OmnibarInstantResult(
                expression = "$p% of $base",
                answer = formatCleanNum(res),
                detail = "Instant Percentage • Calculator Console",
                targetConsole = ToolConsoleId.CALCULATOR,
                targetModeIndex = 1
            )
        }

        // Pattern 2: "<number> <from> in/to <to>"
        val convRegex = Regex("""^(-?\d+(?:\.\d+)?)\s*([a-zA-Z°]+)\s+(?:in|to|as|->)\s+([a-zA-Z°]+)$""", RegexOption.IGNORE_CASE)
        val match = convRegex.matchEntire(q) ?: return null
        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val fromU = match.groupValues[2].lowercase(Locale.US).replace("°", "")
        val toU = match.groupValues[3].lowercase(Locale.US).replace("°", "")

        // Temperature
        if (fromU in setOf("c", "celsius", "f", "fahrenheit", "k", "kelvin") &&
            toU in setOf("c", "celsius", "f", "fahrenheit", "k", "kelvin")
        ) {
            val cVal = when {
                fromU.startsWith("f") -> (value - 32.0) * 5.0 / 9.0
                fromU.startsWith("k") -> value - 273.15
                else -> value
            }
            val out = when {
                toU.startsWith("f") -> cVal * 9.0 / 5.0 + 32.0
                toU.startsWith("k") -> cVal + 273.15
                else -> cVal
            }
            return OmnibarInstantResult(
                expression = "$value ${fromU.uppercase(Locale.US)} → ${toU.uppercase(Locale.US)}",
                answer = "${formatCleanNum(out)} °${toU.first().uppercaseChar()}",
                detail = "Temperature • Convert Console",
                targetConsole = ToolConsoleId.CONVERT,
                targetModeIndex = 2
            )
        }

        // Currency FX
        val fromUpper = fromU.uppercase(Locale.US)
        val toUpper = toU.uppercase(Locale.US)
        if (fxRatesPerUsd.containsKey(fromUpper) && fxRatesPerUsd.containsKey(toUpper)) {
            val usd = value / (fxRatesPerUsd[fromUpper] ?: 1.0)
            val converted = usd * (fxRatesPerUsd[toUpper] ?: 1.0)
            return OmnibarInstantResult(
                expression = "$value $fromUpper → $toUpper",
                answer = "${formatCleanNum(converted)} $toUpper",
                detail = "Offline FX Rate • Convert Console",
                targetConsole = ToolConsoleId.CONVERT,
                targetModeIndex = 8
            )
        }

        // Linear Unit Tables
        val lengthToMeters = mapOf(
            "mm" to 0.001, "cm" to 0.01, "m" to 1.0, "meter" to 1.0, "meters" to 1.0,
            "km" to 1000.0, "in" to 0.0254, "inch" to 0.0254, "inches" to 0.0254,
            "ft" to 0.3048, "feet" to 0.3048, "yd" to 0.9144, "mi" to 1609.344, "mile" to 1609.344, "miles" to 1609.344
        )
        if (lengthToMeters.containsKey(fromU) && lengthToMeters.containsKey(toU)) {
            val out = value * (lengthToMeters[fromU]!! / lengthToMeters[toU]!!)
            return OmnibarInstantResult(
                expression = "$value $fromU → $toU",
                answer = "${formatCleanNum(out)} $toU",
                detail = "Length • Convert Console",
                targetConsole = ToolConsoleId.CONVERT,
                targetModeIndex = 0
            )
        }

        val weightToKg = mapOf(
            "mg" to 0.000001, "g" to 0.001, "gram" to 0.001, "grams" to 0.001,
            "kg" to 1.0, "lb" to 0.45359237, "lbs" to 0.45359237, "pound" to 0.45359237, "pounds" to 0.45359237,
            "oz" to 0.0283495231, "t" to 1000.0, "ton" to 1000.0
        )
        if (weightToKg.containsKey(fromU) && weightToKg.containsKey(toU)) {
            val out = value * (weightToKg[fromU]!! / weightToKg[toU]!!)
            return OmnibarInstantResult(
                expression = "$value $fromU → $toU",
                answer = "${formatCleanNum(out)} $toU",
                detail = "Weight • Convert Console",
                targetConsole = ToolConsoleId.CONVERT,
                targetModeIndex = 1
            )
        }

        val dataToBytes = mapOf(
            "b" to 1.0, "kb" to 1024.0, "mb" to 1024.0 * 1024.0,
            "gb" to 1024.0 * 1024.0 * 1024.0, "tb" to 1024.0 * 1024.0 * 1024.0 * 1024.0
        )
        if (dataToBytes.containsKey(fromU) && dataToBytes.containsKey(toU)) {
            val out = value * (dataToBytes[fromU]!! / dataToBytes[toU]!!)
            return OmnibarInstantResult(
                expression = "$value ${fromU.uppercase(Locale.US)} → ${toU.uppercase(Locale.US)}",
                answer = "${formatCleanNum(out)} ${toU.uppercase(Locale.US)}",
                detail = "Data Size • Convert Console",
                targetConsole = ToolConsoleId.CONVERT,
                targetModeIndex = 7
            )
        }

        return null
    }

    fun searchDirectory(query: String): List<AzToolDirectoryEntry> {
        val q = query.trim().removePrefix("/").lowercase(Locale.US)
        if (q.isEmpty()) return ALL_AZ_TOOLS
        return ALL_AZ_TOOLS.filter {
            it.name.lowercase(Locale.US).contains(q) ||
                it.categoryLabel.lowercase(Locale.US).contains(q) ||
                it.consoleId.title.lowercase(Locale.US).contains(q) ||
                it.consoleId.subtitle.lowercase(Locale.US).contains(q)
        }
    }

    fun formatCleanNum(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "0"
        val absV = abs(v)
        return when {
            absV == 0.0 -> "0"
            absV >= 10_000.0 -> String.format(Locale.US, "%,.2f", v)
            absV >= 1.0 -> String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
            else -> String.format(Locale.US, "%.6f", v).trimEnd('0').trimEnd('.')
        }
    }
}

class NexoraToolsVaultStore(private val file: File) {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(ToolsVaultState::class.java)

    @Synchronized
    fun load(): ToolsVaultState {
        if (!file.exists()) return ToolsVaultState()
        return try {
            adapter.fromJson(file.readText()) ?: ToolsVaultState()
        } catch (_: Exception) {
            ToolsVaultState()
        }
    }

    @Synchronized
    fun save(state: ToolsVaultState) {
        try {
            file.parentFile?.mkdirs()
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(adapter.toJson(state))
            if (!tmp.renameTo(file)) {
                file.writeText(tmp.readText())
                tmp.delete()
            }
        } catch (_: Exception) {
            // Keep UI responsive
        }
    }

    @Synchronized
    fun recordReceipt(receipt: ToolCryptoReceipt, fileEntry: VaultFileEntry? = null): ToolsVaultState {
        val cur = load()
        val next = cur.copy(
            receipts = (listOf(receipt) + cur.receipts).take(40),
            recentFiles = if (fileEntry != null) (listOf(fileEntry) + cur.recentFiles).take(25) else cur.recentFiles
        )
        save(next)
        return next
    }
}
