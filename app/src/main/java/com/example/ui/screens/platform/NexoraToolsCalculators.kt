package com.example.ui.screens.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import java.security.SecureRandom
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.text.ParsePosition
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

data class UnitSpec(
    val name: String,
    val symbol: String
)

data class UnitConversionRow(
    val spec: UnitSpec,
    val value: Double,
    val formattedValue: String
)

internal val NEXORA_UNIT_SPECS: Map<String, List<UnitSpec>> = linkedMapOf(
    "Length" to listOf(
        UnitSpec("Meters", "m"),
        UnitSpec("Kilometers", "km"),
        UnitSpec("Centimeters", "cm"),
        UnitSpec("Millimeters", "mm"),
        UnitSpec("Feet", "ft"),
        UnitSpec("Inches", "in"),
        UnitSpec("Miles", "mi"),
        UnitSpec("Yards", "yd")
    ),
    "Mass" to listOf(
        UnitSpec("Kilograms", "kg"),
        UnitSpec("Grams", "g"),
        UnitSpec("Milligrams", "mg"),
        UnitSpec("Pounds", "lb"),
        UnitSpec("Ounces", "oz"),
        UnitSpec("Metric Tons", "t")
    ),
    "Temperature" to listOf(
        UnitSpec("Celsius", "°C"),
        UnitSpec("Fahrenheit", "°F"),
        UnitSpec("Kelvin", "K")
    ),
    "Area" to listOf(
        UnitSpec("Sq Meters", "m²"),
        UnitSpec("Sq Kilometers", "km²"),
        UnitSpec("Sq Feet", "ft²"),
        UnitSpec("Acres", "ac"),
        UnitSpec("Hectares", "ha")
    ),
    "Volume" to listOf(
        UnitSpec("Liters", "L"),
        UnitSpec("Milliliters", "mL"),
        UnitSpec("Gallons (US)", "gal"),
        UnitSpec("Cubic Meters", "m³"),
        UnitSpec("Cups", "cup")
    ),
    "Speed" to listOf(
        UnitSpec("m/s", "m/s"),
        UnitSpec("km/h", "km/h"),
        UnitSpec("mph", "mph"),
        UnitSpec("Knots", "kn")
    ),
    "Data" to listOf(
        UnitSpec("Bytes", "B"),
        UnitSpec("KB", "KB"),
        UnitSpec("MB", "MB"),
        UnitSpec("GB", "GB"),
        UnitSpec("TB", "TB")
    ),
    "Time" to listOf(
        UnitSpec("Seconds", "s"),
        UnitSpec("Minutes", "min"),
        UnitSpec("Hours", "h"),
        UnitSpec("Days", "d"),
        UnitSpec("Weeks", "wk")
    ),
    "Energy" to listOf(
        UnitSpec("Joules", "J"),
        UnitSpec("Kilojoules", "kJ"),
        UnitSpec("Calories", "cal"),
        UnitSpec("kWh", "kWh"),
        UnitSpec("BTU", "BTU")
    )
)

internal val NEXORA_UNIT_CATEGORIES: Map<String, List<String>> =
    NEXORA_UNIT_SPECS.mapValues { (_, specs) -> specs.map { it.name } }

internal fun unitSymbolFor(category: String, unitName: String): String =
    NEXORA_UNIT_SPECS[category]?.firstOrNull { it.name == unitName }?.symbol ?: unitName

/**
 * Parses a numeric input strictly on-device respecting the active [locale]'s decimal and grouping
 * separators (e.g. "1.234,56" in de-DE or "1,234.56" in en-US), while still accepting standard
 * dot-decimal keyboard input across all locales.
 */
internal fun parseLocalizedDouble(
    raw: String,
    locale: Locale = Locale.getDefault()
): Double? {
    val trimmed = raw.trim().replace(" ", "")
    if (trimmed.isEmpty() || trimmed == "-" || trimmed == "." || trimmed == ",") return null

    val symbols = DecimalFormatSymbols.getInstance(locale)
    val decimalSep = symbols.decimalSeparator
    val groupingSep = symbols.groupingSeparator

    // If user typed using the active locale's decimal separator (e.g., ',' in German/French)
    if (decimalSep == ',' && trimmed.contains(',') && !trimmed.contains('.')) {
        val normalized = trimmed.replace(groupingSep.toString(), "").replace(',', '.')
        normalized.toDoubleOrNull()?.let { return it }
    }

    // Strict locale NumberFormat parse consuming the entire string
    val nf = NumberFormat.getNumberInstance(locale)
    val pos = ParsePosition(0)
    val parsed = nf.parse(trimmed, pos)
    if (parsed != null && pos.index == trimmed.length) {
        return parsed.toDouble()
    }

    // Graceful fallback for standard dot-decimal input on any keyboard
    val fallback = trimmed.replace(",", "").toDoubleOrNull()
    return fallback
}

/**
 * Formats a calculated result strictly on-device using [locale] decimal & grouping conventions,
 * switching cleanly to scientific notation only for extreme magnitudes.
 */
internal fun formatLocalizedValue(
    value: Double,
    precision: Int = 4,
    locale: Locale = Locale.getDefault()
): String {
    if (!value.isFinite()) return "—"
    if (value == 0.0) return "0"
    val clampedPrecision = precision.coerceIn(0, 8)
    val magnitude = abs(value)
    if (magnitude >= 1e12 || (magnitude > 0.0 && magnitude < 1e-6)) {
        val sci = DecimalFormat("0.${"#".repeat(clampedPrecision.coerceAtLeast(2))}E0", DecimalFormatSymbols.getInstance(locale))
        return sci.format(value)
    }
    val nf = NumberFormat.getNumberInstance(locale).apply {
        isGroupingUsed = true
        minimumFractionDigits = 0
        maximumFractionDigits = clampedPrecision
    }
    return nf.format(value)
}

internal fun convertUnitValueWithFormula(
    category: String,
    from: String,
    to: String,
    value: Double,
    locale: Locale = Locale.getDefault()
): Pair<Double, String> {
    if (from == to) return value to "1 $from = 1 $to (identity)"

    if (category == "Temperature") {
        val c = when (from) {
            "Fahrenheit" -> (value - 32.0) * 5.0 / 9.0
            "Kelvin" -> value - 273.15
            else -> value
        }
        val out = when (to) {
            "Fahrenheit" -> c * 9.0 / 5.0 + 32.0
            "Kelvin" -> c + 273.15
            else -> c
        }
        val formula = when ("$from->$to") {
            "Celsius->Fahrenheit" -> "°F = (°C × 9/5) + 32"
            "Fahrenheit->Celsius" -> "°C = (°F − 32) × 5/9"
            "Celsius->Kelvin" -> "K = °C + 273.15"
            "Kelvin->Celsius" -> "°C = K − 273.15"
            "Fahrenheit->Kelvin" -> "K = (°F − 32) × 5/9 + 273.15"
            else -> "°F = (K − 273.15) × 9/5 + 32"
        }
        return out to formula
    }

    val factors: Map<String, Double> = when (category) {
        "Length" -> mapOf(
            "Meters" to 1.0,
            "Kilometers" to 1000.0,
            "Centimeters" to 0.01,
            "Millimeters" to 0.001,
            "Feet" to 0.3048,
            "Inches" to 0.0254,
            "Miles" to 1609.344,
            "Yards" to 0.9144
        )
        "Mass" -> mapOf(
            "Kilograms" to 1.0,
            "Grams" to 0.001,
            "Milligrams" to 0.000001,
            "Pounds" to 0.45359237,
            "Ounces" to 0.028349523125,
            "Metric Tons" to 1000.0
        )
        "Area" -> mapOf(
            "Sq Meters" to 1.0,
            "Sq Kilometers" to 1_000_000.0,
            "Sq Feet" to 0.09290304,
            "Acres" to 4046.8564224,
            "Hectares" to 10_000.0
        )
        "Volume" -> mapOf(
            "Liters" to 1.0,
            "Milliliters" to 0.001,
            "Gallons (US)" to 3.785411784,
            "Cubic Meters" to 1000.0,
            "Cups" to 0.2365882365
        )
        "Speed" -> mapOf(
            "m/s" to 1.0,
            "km/h" to (1.0 / 3.6),
            "mph" to 0.44704,
            "Knots" to 0.5144444444
        )
        "Data" -> mapOf(
            "Bytes" to 1.0,
            "KB" to 1024.0,
            "MB" to 1_048_576.0,
            "GB" to 1_073_741_824.0,
            "TB" to 1_099_511_627_776.0
        )
        "Time" -> mapOf(
            "Seconds" to 1.0,
            "Minutes" to 60.0,
            "Hours" to 3600.0,
            "Days" to 86400.0,
            "Weeks" to 604800.0
        )
        "Energy" -> mapOf(
            "Joules" to 1.0,
            "Kilojoules" to 1000.0,
            "Calories" to 4.184,
            "kWh" to 3_600_000.0,
            "BTU" to 1055.05585
        )
        else -> emptyMap()
    }

    val fromFactor = factors[from] ?: 1.0
    val toFactor = factors[to] ?: 1.0
    val ratio = fromFactor / toFactor
    val result = value * ratio
    val formattedRatio = formatLocalizedValue(ratio, precision = 6, locale = locale)
    val formula = "1 ${unitSymbolFor(category, from)} = $formattedRatio ${unitSymbolFor(category, to)}"
    return result to formula
}

internal fun convertAllUnitsInCategory(
    category: String,
    fromUnit: String,
    value: Double,
    precision: Int = 4,
    locale: Locale = Locale.getDefault()
): List<UnitConversionRow> {
    val specs = NEXORA_UNIT_SPECS[category].orEmpty()
    return specs.map { spec ->
        val (converted, _) = convertUnitValueWithFormula(category, fromUnit, spec.name, value, locale)
        UnitConversionRow(
            spec = spec,
            value = converted,
            formattedValue = formatLocalizedValue(converted, precision = precision, locale = locale)
        )
    }
}

internal fun numberToInternationalWords(n: Long): String {
    if (n == 0L) return "Zero"
    val below20 = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )
    val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
    val scales = arrayOf("", "Thousand", "Million", "Billion", "Trillion")

    fun chunk(num: Int): String = when {
        num == 0 -> ""
        num < 20 -> below20[num]
        num < 100 -> "${tens[num / 10]} ${below20[num % 10]}".trim()
        else -> "${below20[num / 100]} Hundred ${chunk(num % 100)}".trim()
    }

    var rem = n
    var idx = 0
    val parts = mutableListOf<String>()
    while (rem > 0 && idx < scales.size) {
        val c = (rem % 1000).toInt()
        if (c > 0) {
            val words = chunk(c)
            parts.add(0, if (scales[idx].isNotEmpty()) "$words ${scales[idx]}" else words)
        }
        rem /= 1000
        idx++
    }
    return parts.joinToString(" ").trim()
}

internal fun numberToIndianWords(n: Long): String {
    if (n == 0L) return "Zero"
    val below20 = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )
    val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")

    fun twoDigits(v: Int): String = when {
        v == 0 -> ""
        v < 20 -> below20[v]
        else -> "${tens[v / 10]} ${below20[v % 10]}".trim()
    }

    fun threeDigits(v: Int): String = when {
        v == 0 -> ""
        v < 100 -> twoDigits(v)
        else -> "${below20[v / 100]} Hundred ${twoDigits(v % 100)}".trim()
    }

    val parts = mutableListOf<String>()
    var rem = n
    val crores = rem / 10_000_000L
    if (crores > 0) {
        parts += "${numberToIndianWords(crores)} Crore"
        rem %= 10_000_000L
    }
    val lakhs = (rem / 100_000L).toInt()
    if (lakhs > 0) {
        parts += "${twoDigits(lakhs)} Lakh"
        rem %= 100_000L
    }
    val thousands = (rem / 1_000L).toInt()
    if (thousands > 0) {
        parts += "${twoDigits(thousands)} Thousand"
        rem %= 1_000L
    }
    val rest = rem.toInt()
    if (rest > 0) {
        parts += threeDigits(rest)
    }
    return parts.joinToString(" ").trim()
}

internal fun countBusinessDays(start: LocalDate, end: LocalDate): Long {
    if (start == end) return 0L
    val forward = !end.isBefore(start)
    var cur = if (forward) start else end
    val target = if (forward) end else start
    var count = 0L
    var guard = 0
    while (cur.isBefore(target) && guard < 40_000) {
        cur = cur.plusDays(1)
        if (cur.dayOfWeek != DayOfWeek.SATURDAY && cur.dayOfWeek != DayOfWeek.SUNDAY) {
            count++
        }
        guard++
    }
    return if (forward) count else -count
}

internal fun generateSecurePassword(length: Int, upper: Boolean, digits: Boolean, symbols: Boolean): String {
    val lowerChars = "abcdefghijklmnopqrstuvwxyz"
    val upperChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val digitChars = "0123456789"
    val symbolChars = "!@#\$%^&*()-_=+[]{}?"
    val pool = buildString {
        append(lowerChars)
        if (upper) append(upperChars)
        if (digits) append(digitChars)
        if (symbols) append(symbolChars)
    }
    val rng = SecureRandom()
    return (1..length.coerceIn(6, 64)).map { pool[rng.nextInt(pool.length)] }.joinToString("")
}

internal fun validateMultiChainAddress(raw: String): Pair<Boolean, String> {
    val v = raw.trim()
    return when {
        v.startsWith("0x") && v.length == 42 && v.drop(2).all { it.isDigit() || it.lowercaseChar() in 'a'..'f' } -> {
            val mixed = v.drop(2).any { it.isUpperCase() } && v.drop(2).any { it.isLowerCase() }
            true to if (mixed) "Valid EVM (0x) · Mixed-Case EIP-55 Format" else "Valid EVM (0x) · Non-Checksummed Hex"
        }
        v.startsWith("bc1") && v.length in 26..62 && v.all { it.isLowerCase() || it.isDigit() } ->
            true to "Valid Bitcoin Native SegWit (Bech32)"
        (v.startsWith("1") || v.startsWith("3")) && v.length in 26..35 &&
            v.all { it in "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz" } ->
            true to "Valid Bitcoin Base58 (P2PKH / P2SH)"
        v.length in 32..44 && v.all { it in "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz" } ->
            true to "Valid Solana Base58 Public Key"
        else ->
            false to "Unrecognized address format (expected EVM 0x, BTC bc1/1/3, or SOL Base58)"
    }
}

internal fun convertUnixTimestamp(raw: String): String {
    val t = raw.trim()
    val epoch = t.toLongOrNull() ?: return "Enter Unix seconds (e.g. 1735689600) or ms"
    val instant = if (t.length >= 13) Instant.ofEpochMilli(epoch) else Instant.ofEpochSecond(epoch)
    val utc = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'")
        .withZone(ZoneId.of("UTC"))
        .format(instant)
    val local = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z")
        .withZone(ZoneId.systemDefault())
        .format(instant)
    return "UTC: $utc\nLocal: $local"
}

internal fun toTitleCase(input: String): String =
    input.split(Regex("\\s+")).joinToString(" ") { w ->
        if (w.isEmpty()) w else w.lowercase().replaceFirstChar { it.titlecase(Locale.US) }
    }

internal fun toCamelCase(input: String): String {
    val words = input.trim().split(Regex("[\\s_\\-]+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return ""
    return words.mapIndexed { idx, w ->
        val low = w.lowercase(Locale.US)
        if (idx == 0) low else low.replaceFirstChar { it.titlecase(Locale.US) }
    }.joinToString("")
}

internal fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
}
