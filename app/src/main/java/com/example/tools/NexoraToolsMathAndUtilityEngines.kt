package com.example.tools

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.zip.ZipInputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object NexoraToolsMathAndUtilityEngines {

    // =========================================================================
    // CONSOLE 1: CONVERT CONSOLE (ALL 25 MODES SHOWING ALL UNITS AT ONCE)
    // =========================================================================
    fun convertAllUnits(modeIndex: Int, rawInput: String, customRate: Double = 84.60): List<Pair<String, String>> {
        val num = rawInput.trim().toDoubleOrNull()
        val fmt = { d: Double -> NexoraToolsCoreEngine.formatCleanNum(d) }
        return when (modeIndex) {
            0 -> { // Length (input in meters by default or km if labeled; base = meters)
                val m = num ?: 1.0
                listOf(
                    "Millimetres (mm)" to fmt(m * 1000.0),
                    "Centimetres (cm)" to fmt(m * 100.0),
                    "Metres (m)" to fmt(m),
                    "Kilometres (km)" to fmt(m / 1000.0),
                    "Inches (in)" to fmt(m / 0.0254),
                    "Feet (ft)" to fmt(m / 0.3048),
                    "Yards (yd)" to fmt(m / 0.9144),
                    "Miles (mi)" to fmt(m / 1609.344),
                    "Nautical Miles (nmi)" to fmt(m / 1852.0)
                )
            }
            1 -> { // Weight (base = kg)
                val kg = num ?: 1.0
                listOf(
                    "Milligrams (mg)" to fmt(kg * 1_000_000.0),
                    "Grams (g)" to fmt(kg * 1000.0),
                    "Kilograms (kg)" to fmt(kg),
                    "Metric Tonnes (t)" to fmt(kg / 1000.0),
                    "Ounces (oz)" to fmt(kg * 35.2739619),
                    "Pounds (lb)" to fmt(kg * 2.20462262),
                    "Stones (st)" to fmt(kg * 0.157473)
                )
            }
            2 -> { // Temperature (base = Celsius)
                val c = num ?: 25.0
                listOf(
                    "Celsius (°C)" to fmt(c),
                    "Fahrenheit (°F)" to fmt(c * 9.0 / 5.0 + 32.0),
                    "Kelvin (K)" to fmt(c + 273.15),
                    "Rankine (°R)" to fmt((c + 273.15) * 9.0 / 5.0)
                )
            }
            3 -> { // Volume (base = Litres)
                val l = num ?: 1.0
                listOf(
                    "Millilitres (mL)" to fmt(l * 1000.0),
                    "Litres (L)" to fmt(l),
                    "Cubic Metres (m³)" to fmt(l / 1000.0),
                    "US Cups" to fmt(l * 4.22675),
                    "US Pints" to fmt(l * 2.11338),
                    "US Gallons" to fmt(l * 0.264172),
                    "UK Gallons" to fmt(l * 0.219969)
                )
            }
            4 -> { // Area & Land (base = sq m)
                val sqm = num ?: 1000.0
                listOf(
                    "Square Metres (m²)" to fmt(sqm),
                    "Square Feet (ft²)" to fmt(sqm * 10.7639104),
                    "Square Yards (yd²)" to fmt(sqm * 1.19599),
                    "Acres" to fmt(sqm / 4046.8564224),
                    "Hectares (ha)" to fmt(sqm / 10_000.0),
                    "Gunta (India)" to fmt(sqm / 101.1714),
                    "Bigha (Standard)" to fmt(sqm / 2529.285),
                    "Sq Kilometres (km²)" to fmt(sqm / 1_000_000.0)
                )
            }
            5 -> { // Speed (base = km/h)
                val kmh = num ?: 60.0
                listOf(
                    "km/h" to fmt(kmh),
                    "m/s" to fmt(kmh / 3.6),
                    "mph" to fmt(kmh * 0.621371),
                    "Knots (kn)" to fmt(kmh * 0.539957),
                    "Mach (Sea Level)" to fmt(kmh / 1234.8)
                )
            }
            6 -> { // Time (base = hours)
                val hr = num ?: 1.0
                listOf(
                    "Milliseconds" to fmt(hr * 3_600_000.0),
                    "Seconds" to fmt(hr * 3600.0),
                    "Minutes" to fmt(hr * 60.0),
                    "Hours" to fmt(hr),
                    "Days" to fmt(hr / 24.0),
                    "Weeks" to fmt(hr / 168.0)
                )
            }
            7 -> { // Data Size (base = MB)
                val mb = num ?: 1024.0
                listOf(
                    "Bits" to fmt(mb * 1024.0 * 1024.0 * 8.0),
                    "Bytes" to fmt(mb * 1024.0 * 1024.0),
                    "Kilobytes (KB)" to fmt(mb * 1024.0),
                    "Megabytes (MB)" to fmt(mb),
                    "Gigabytes (GB)" to fmt(mb / 1024.0),
                    "Terabytes (TB)" to fmt(mb / (1024.0 * 1024.0))
                )
            }
            8 -> { // Currency with custom rate (base = USD)
                val usd = num ?: 100.0
                listOf(
                    "USD ($)" to fmt(usd),
                    "Custom Rate (×${fmt(customRate)})" to fmt(usd * customRate),
                    "INR (₹84.60)" to fmt(usd * 84.60),
                    "EUR (€0.92)" to fmt(usd * 0.92),
                    "GBP (£0.79)" to fmt(usd * 0.79),
                    "JPY (¥153.40)" to fmt(usd * 153.40)
                )
            }
            9 -> { // Cooking (base = cups)
                val cups = num ?: 1.0
                listOf(
                    "US Cups" to fmt(cups),
                    "Tablespoons (tbsp)" to fmt(cups * 16.0),
                    "Teaspoons (tsp)" to fmt(cups * 48.0),
                    "Millilitres (mL)" to fmt(cups * 236.588),
                    "Fluid Ounces (fl oz)" to fmt(cups * 8.0),
                    "Flour (grams approx)" to fmt(cups * 120.0),
                    "Sugar (grams approx)" to fmt(cups * 200.0)
                )
            }
            10 -> { // Download Time (input = file size in GB)
                val gb = num ?: 5.0
                val megabits = gb * 8192.0
                fun fmtSec(sec: Double): String {
                    val s = sec.roundToInt().coerceAtLeast(1)
                    return if (s >= 3600) "${s / 3600}h ${(s % 3600) / 60}m"
                    else if (s >= 60) "${s / 60}m ${s % 60}s" else "${s}s"
                }
                listOf(
                    "10 Mbps (4G Basic)" to fmtSec(megabits / 10.0),
                    "50 Mbps (Broadband)" to fmtSec(megabits / 50.0),
                    "100 Mbps (Fiber)" to fmtSec(megabits / 100.0),
                    "300 Mbps (5G / Fast Fiber)" to fmtSec(megabits / 300.0),
                    "1 Gbps (Gigabit)" to fmtSec(megabits / 1000.0)
                )
            }
            11 -> { // Energy (base = kJ)
                val kj = num ?: 100.0
                listOf(
                    "Joules (J)" to fmt(kj * 1000.0),
                    "Kilojoules (kJ)" to fmt(kj),
                    "Calories (kcal)" to fmt(kj / 4.184),
                    "Watt-hours (Wh)" to fmt(kj / 3.6),
                    "Kilowatt-hours (kWh)" to fmt(kj / 3600.0),
                    "BTU" to fmt(kj * 0.947817)
                )
            }
            12 -> { // Power (base = Watts)
                val w = num ?: 1000.0
                listOf(
                    "Watts (W)" to fmt(w),
                    "Kilowatts (kW)" to fmt(w / 1000.0),
                    "Megawatts (MW)" to fmt(w / 1_000_000.0),
                    "Horsepower (hp)" to fmt(w / 745.7),
                    "BTU/hr" to fmt(w * 3.41214)
                )
            }
            13 -> { // Pressure (base = bar)
                val bar = num ?: 1.0
                listOf(
                    "Bar" to fmt(bar),
                    "Pascals (Pa)" to fmt(bar * 100_000.0),
                    "Kilopascals (kPa)" to fmt(bar * 100.0),
                    "PSI" to fmt(bar * 14.50377),
                    "Atmospheres (atm)" to fmt(bar * 0.986923),
                    "mmHg (Torr)" to fmt(bar * 750.062)
                )
            }
            14 -> { // Fuel Economy (base = km/L)
                val kml = (num ?: 18.0).coerceAtLeast(0.1)
                listOf(
                    "km/L (India/Asia)" to fmt(kml),
                    "L/100km (EU)" to fmt(100.0 / kml),
                    "MPG (US)" to fmt(kml * 2.35215),
                    "MPG (UK)" to fmt(kml * 2.82481)
                )
            }
            15 -> { // Angle (base = degrees)
                val deg = num ?: 90.0
                listOf(
                    "Degrees (°)" to fmt(deg),
                    "Radians (rad)" to fmt(deg * Math.PI / 180.0),
                    "Gradians (gon)" to fmt(deg * 10.0 / 9.0),
                    "Turns (rev)" to fmt(deg / 360.0),
                    "Arcminutes (')" to fmt(deg * 60.0)
                )
            }
            16 -> { // Force (base = Newtons)
                val n = num ?: 100.0
                listOf(
                    "Newtons (N)" to fmt(n),
                    "Kilonewtons (kN)" to fmt(n / 1000.0),
                    "Kilogram-force (kgf)" to fmt(n / 9.80665),
                    "Pound-force (lbf)" to fmt(n * 0.224809),
                    "Dynes" to fmt(n * 100_000.0)
                )
            }
            17 -> { // Torque (base = N·m)
                val nm = num ?: 50.0
                listOf(
                    "Newton-metres (N·m)" to fmt(nm),
                    "Pound-feet (lb·ft)" to fmt(nm * 0.737562),
                    "Pound-inches (lb·in)" to fmt(nm * 8.85075),
                    "kgf·m" to fmt(nm * 0.101972)
                )
            }
            18 -> { // Flow Rate (base = L/min)
                val lpm = num ?: 10.0
                listOf(
                    "L/min" to fmt(lpm),
                    "L/sec" to fmt(lpm / 60.0),
                    "m³/hour" to fmt(lpm * 0.06),
                    "US GPM (gal/min)" to fmt(lpm * 0.264172)
                )
            }
            19 -> { // Pixels & Print (base = px at 300 DPI & 96 DPI)
                val px = num ?: 1920.0
                listOf(
                    "Pixels (px)" to fmt(px),
                    "CSS rem (16px base)" to fmt(px / 16.0),
                    "Web Inches (96 DPI)" to fmt(px / 96.0),
                    "Print Inches (300 DPI)" to fmt(px / 300.0),
                    "Print cm (300 DPI)" to fmt((px / 300.0) * 2.54),
                    "Points (pt @ 72ppi)" to fmt(px * 0.75)
                )
            }
            20 -> { // Shoe Sizes (base = EU size)
                val eu = (num ?: 42.0).coerceIn(34.0, 50.0)
                listOf(
                    "EU Size" to fmt(eu),
                    "US Men" to fmt(eu - 33.0),
                    "US Women" to fmt(eu - 31.5),
                    "UK / India" to fmt(eu - 34.0),
                    "Foot Length (cm)" to fmt((eu - 2.0) * 0.667)
                )
            }
            21 -> { // Ring Sizes (base = inside diameter mm)
                val mm = (num ?: 17.3).coerceIn(13.0, 24.0)
                listOf(
                    "Inner Diameter (mm)" to fmt(mm),
                    "Circumference (mm)" to fmt(mm * Math.PI),
                    "US Size" to fmt((mm - 11.63) / 0.8128),
                    "India Size" to fmt(((mm - 11.63) / 0.8128) * 2.25 + 1.0),
                    "EU Size" to fmt(mm * Math.PI)
                )
            }
            22 -> { // Number Bases (input integer decimal)
                val v = rawInput.trim().toLongOrNull() ?: 255L
                listOf(
                    "Decimal (Base 10)" to v.toString(10),
                    "Binary (Base 2)" to v.toString(2),
                    "Octal (Base 8)" to v.toString(8),
                    "Hexadecimal (Base 16)" to "0x${v.toString(16).uppercase(Locale.US)}"
                )
            }
            23 -> { // Roman Numerals
                val trimmed = rawInput.trim()
                val asInt = trimmed.toIntOrNull()
                if (asInt != null && asInt in 1..3999) {
                    listOf(
                        "Decimal Input" to asInt.toString(),
                        "Roman Numeral" to intToRoman(asInt)
                    )
                } else {
                    val decoded = romanToInt(trimmed.uppercase(Locale.US))
                    listOf(
                        "Roman Input" to trimmed.uppercase(Locale.US).ifBlank { "MMXXVI" },
                        "Decimal Value" to (if (decoded > 0) decoded.toString() else "Enter 1–3999 or valid Roman")
                    )
                }
            }
            else -> { // 24: Amount in Words
                val amount = (num ?: 125450.0).toLong().coerceIn(0L, 999_999_999L)
                listOf(
                    "Number" to String.format(Locale.US, "%,d", amount),
                    "International Words" to numberToWords(amount),
                    "Cheque Format" to "${numberToWords(amount)} Only"
                )
            }
        }
    }

    private fun intToRoman(number: Int): String {
        val values = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
        val symbols = arrayOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
        var n = number
        val sb = StringBuilder()
        for (i in values.indices) {
            while (n >= values[i]) {
                n -= values[i]
                sb.append(symbols[i])
            }
        }
        return sb.toString()
    }

    private fun romanToInt(s: String): Int {
        val map = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)
        var total = 0
        var prev = 0
        for (ch in s.reversed()) {
            val cur = map[ch] ?: return -1
            if (cur < prev) total -= cur else total += cur
            prev = cur
        }
        return total
    }

    private fun numberToWords(n: Long): String {
        if (n == 0L) return "Zero"
        val ones = arrayOf("", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen")
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
        fun under1000(x: Int): String = buildString {
            var r = x
            if (r >= 100) {
                append("${ones[r / 100]} Hundred")
                r %= 100
                if (r > 0) append(" ")
            }
            if (r >= 20) {
                append(tens[r / 10])
                if (r % 10 > 0) append(" ${ones[r % 10]}")
            } else if (r > 0) {
                append(ones[r])
            }
        }
        val parts = mutableListOf<String>()
        val millions = (n / 1_000_000L).toInt()
        val thousands = ((n % 1_000_000L) / 1000L).toInt()
        val rem = (n % 1000L).toInt()
        if (millions > 0) parts.add("${under1000(millions)} Million")
        if (thousands > 0) parts.add("${under1000(thousands)} Thousand")
        if (rem > 0) parts.add(under1000(rem))
        return parts.joinToString(" ")
    }

    // =========================================================================
    // CONSOLE 2: CALCULATOR CONSOLE (8 MODES)
    // =========================================================================
    fun computeCalculatorMode(modeIndex: Int, a: Double, b: Double, c: Double = 1.0): List<Pair<String, String>> {
        val fmt = { d: Double -> NexoraToolsCoreEngine.formatCleanNum(d) }
        return when (modeIndex) {
            0 -> { // Standard Sums
                listOf(
                    "A + B" to fmt(a + b),
                    "A − B" to fmt(a - b),
                    "A × B" to fmt(a * b),
                    "A ÷ B" to if (b != 0.0) fmt(a / b) else "∞",
                    "Average" to fmt((a + b) / 2.0)
                )
            }
            1 -> { // Percent (A% of B)
                val pctOf = (a / 100.0) * b
                val change = if (a != 0.0) ((b - a) / a) * 100.0 else 0.0
                listOf(
                    "$a% of $b" to fmt(pctOf),
                    "$b + $a%" to fmt(b + pctOf),
                    "$b − $a%" to fmt(b - pctOf),
                    "% Change (A → B)" to "${fmt(change)}%"
                )
            }
            2 -> { // Discount (Price A, Discount B%)
                val saved = a * (b / 100.0)
                listOf(
                    "Original Price" to fmt(a),
                    "You Save (${fmt(b)}%)" to fmt(saved),
                    "Final Price" to fmt(a - saved)
                )
            }
            3 -> { // Margin & Markup (Cost A, Selling Price B)
                val profit = b - a
                val margin = if (b != 0.0) (profit / b) * 100.0 else 0.0
                val markup = if (a != 0.0) (profit / a) * 100.0 else 0.0
                listOf(
                    "Net Profit" to fmt(profit),
                    "Gross Margin %" to "${fmt(margin)}%",
                    "Markup %" to "${fmt(markup)}%"
                )
            }
            4 -> { // Tax GST/VAT (Base A, Tax Rate B%)
                val tax = a * (b / 100.0)
                val exclFromIncl = a / (1.0 + b / 100.0)
                listOf(
                    "Add Tax (${fmt(b)}%): Tax" to fmt(tax),
                    "Total Incl. Tax" to fmt(a + tax),
                    "CGST / SGST (50/50)" to "${fmt(tax / 2.0)} each",
                    "Reverse GST (Base if $a incl.)" to fmt(exclFromIncl)
                )
            }
            5 -> { // Tip & Split (Bill A, Tip B%, People C)
                val people = c.coerceAtLeast(1.0)
                val tip = a * (b / 100.0)
                val grand = a + tip
                listOf(
                    "Tip Amount" to fmt(tip),
                    "Total Bill" to fmt(grand),
                    "Per Person (${people.roundToInt()})" to fmt(grand / people)
                )
            }
            6 -> { // Itemised Bill (Shared subtotal A, Extra item B, People C)
                val people = c.coerceAtLeast(1.0)
                val sharedEach = a / people
                listOf(
                    "Shared Portion / Person" to fmt(sharedEach),
                    "Host w/ Extra Item B" to fmt(sharedEach + b),
                    "Grand Total" to fmt(a + b)
                )
            }
            else -> { // Unit Price Compare (Pack A price A / qty B vs Pack 2 price C / qty 1)
                val unitA = if (b > 0.0) a / b else 0.0
                val unitB = if (c > 0.0) c else 0.0
                listOf(
                    "Pack A Unit Cost" to fmt(unitA),
                    "Benchmark Unit Cost" to fmt(unitB),
                    "Verdict" to if (unitA <= unitB) "Pack A is Better Value" else "Benchmark is Cheaper"
                )
            }
        }
    }

    // =========================================================================
    // CONSOLE 3: MONEY & FINANCE CONSOLE (6 MODES)
    // =========================================================================
    fun computeFinanceMode(modeIndex: Int, principalOrAmount: Double, ratePct: Double, yearsOrMonths: Double): List<Pair<String, String>> {
        val fmt = { d: Double -> NexoraToolsCoreEngine.formatCleanNum(d) }
        val p = principalOrAmount.coerceAtLeast(0.0)
        val r = ratePct.coerceAtLeast(0.0)
        val t = yearsOrMonths.coerceAtLeast(0.1)
        return when (modeIndex) {
            0 -> { // Loan & EMI (P = loan, R = annual %, T = years)
                val n = (t * 12.0).roundToInt().coerceAtLeast(1)
                val mr = r / 12.0 / 100.0
                val emi = if (mr == 0.0) p / n else p * mr * (1.0 + mr).pow(n) / ((1.0 + mr).pow(n) - 1.0)
                val totalPay = emi * n
                listOf(
                    "Monthly EMI ($n mos)" to fmt(emi),
                    "Total Interest" to fmt(totalPay - p),
                    "Total Repayment" to fmt(totalPay)
                )
            }
            1 -> { // Simple & Compound Interest
                val simple = p * (r / 100.0) * t
                val compound = p * (1.0 + r / 100.0).pow(t) - p
                listOf(
                    "Simple Interest" to fmt(simple),
                    "Simple Final Amount" to fmt(p + simple),
                    "Compound Interest (Annual)" to fmt(compound),
                    "Compound Final Amount" to fmt(p + compound)
                )
            }
            2 -> { // Deposits & SIP (P = monthly SIP, R = annual return %, T = years)
                val months = (t * 12.0).roundToInt().coerceAtLeast(1)
                val mr = r / 12.0 / 100.0
                val fv = if (mr == 0.0) p * months else p * (((1.0 + mr).pow(months) - 1.0) / mr) * (1.0 + mr)
                val invested = p * months
                listOf(
                    "Total Invested" to fmt(invested),
                    "Est. Wealth Gain" to fmt(fv - invested),
                    "Maturity Value" to fmt(fv)
                )
            }
            3 -> { // Salary Converter (P = Annual CTC, R = Tax/Deduction %)
                val annualNet = p * (1.0 - r / 100.0)
                listOf(
                    "Monthly Gross" to fmt(p / 12.0),
                    "Monthly Net (After ${fmt(r)}%)" to fmt(annualNet / 12.0),
                    "Weekly Net" to fmt(annualNet / 52.0),
                    "Hourly (40h/wk)" to fmt(annualNet / 2080.0)
                )
            }
            4 -> { // Finance Planner (50/30/20 on Monthly Income P)
                listOf(
                    "50% Needs Budget" to fmt(p * 0.50),
                    "30% Wants Budget" to fmt(p * 0.30),
                    "20% Savings & Invest" to fmt(p * 0.20),
                    "6-Month Emergency Fund Target" to fmt(p * 0.50 * 6.0)
                )
            }
            else -> { // 5: Cashflow Forecast (P = Monthly Inflow, R = Monthly Expense %, T = Months)
                val expense = p * (r / 100.0)
                val netMonthly = p - expense
                listOf(
                    "Monthly Surplus / Deficit" to fmt(netMonthly),
                    "Projected in ${t.roundToInt()} Months" to fmt(netMonthly * t),
                    "Savings Rate" to "${fmt((100.0 - r).coerceAtLeast(0.0))}%"
                )
            }
        }
    }

    // =========================================================================
    // CONSOLE 4: DATES & TIME CONSOLE (12 MODES — 100% minSdk=24 Calendar SAFE)
    // =========================================================================
    fun computeDateTimeMode(modeIndex: Int, date1Str: String, date2OrOffsetStr: String): List<Pair<String, String>> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fun parseCal(s: String, fallbackOffsetDays: Int = 0): Calendar {
            val c = Calendar.getInstance()
            val parsed = try { sdf.parse(s.trim()) } catch (_: Exception) { null }
            if (parsed != null) c.time = parsed else c.add(Calendar.DAY_OF_YEAR, fallbackOffsetDays)
            return c
        }
        return when (modeIndex) {
            0 -> { // Days Between
                val c1 = parseCal(date1Str, 0)
                val c2 = parseCal(date2OrOffsetStr, 30)
                val diffDays = ((c2.timeInMillis - c1.timeInMillis) / 86_400_000L)
                listOf(
                    "Total Days" to "$diffDays days",
                    "Weeks & Days" to "${diffDays / 7}w ${abs(diffDays % 7)}d",
                    "Approx Months" to String.format(Locale.US, "%.1f months", diffDays / 30.4375)
                )
            }
            1 -> { // Add / Sub Days
                val c1 = parseCal(date1Str, 0)
                val delta = date2OrOffsetStr.trim().toIntOrNull() ?: 45
                c1.add(Calendar.DAY_OF_YEAR, delta)
                listOf(
                    "Offset Applied" to "${if (delta >= 0) "+" else ""}$delta days",
                    "Result Date" to sdf.format(c1.time),
                    "Day of Week" to SimpleDateFormat("EEEE", Locale.US).format(c1.time)
                )
            }
            2 -> { // Age Calculator
                val dob = parseCal(date1Str, -7300)
                val now = Calendar.getInstance()
                var years = now.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
                if (now.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) years--
                val totalDays = ((now.timeInMillis - dob.timeInMillis) / 86_400_000L).coerceAtLeast(0L)
                listOf(
                    "Exact Age" to "${years.coerceAtLeast(0)} years",
                    "Total Days Lived" to String.format(Locale.US, "%,d days", totalDays),
                    "Born On" to SimpleDateFormat("EEEE", Locale.US).format(dob.time)
                )
            }
            3 -> { // Working Days
                val c1 = parseCal(date1Str, 0)
                val c2 = parseCal(date2OrOffsetStr, 30)
                var start = if (c1.timeInMillis <= c2.timeInMillis) c1.clone() as Calendar else c2.clone() as Calendar
                val endMs = max(c1.timeInMillis, c2.timeInMillis)
                var work = 0
                var weekend = 0
                var guard = 0
                while (start.timeInMillis <= endMs && guard < 4000) {
                    val dow = start.get(Calendar.DAY_OF_WEEK)
                    if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) weekend++ else work++
                    start.add(Calendar.DAY_OF_YEAR, 1)
                    guard++
                }
                listOf("Business Days (Mon–Fri)" to "$work days", "Weekend Days" to "$weekend days")
            }
            4 -> { // Week Number
                val c = parseCal(date1Str, 0)
                listOf(
                    "Week of Year" to "Week ${c.get(Calendar.WEEK_OF_YEAR)}",
                    "Day of Year" to "Day ${c.get(Calendar.DAY_OF_YEAR)}",
                    "Quarter" to "Q${(c.get(Calendar.MONTH) / 3) + 1}"
                )
            }
            5 -> { // Hours Worked (input e.g. 8.5 hrs + 2.25 overtime)
                val regular = date1Str.toDoubleOrNull() ?: 8.5
                val extra = date2OrOffsetStr.toDoubleOrNull() ?: 1.5
                val total = regular + extra
                val hrs = total.toInt()
                val mins = ((total - hrs) * 60.0).roundToInt()
                listOf("Total Time" to "${hrs}h ${mins}m", "Decimal Hours" to String.format(Locale.US, "%.2f hrs", total))
            }
            6, 7, 8 -> { // Time Zones / World Clock / Meeting Planner
                val now = Date()
                val zones = listOf("Asia/Kolkata" to "IST (India)", "UTC" to "UTC", "America/New_York" to "New York", "Europe/London" to "London", "Asia/Tokyo" to "Tokyo", "Asia/Dubai" to "Dubai")
                zones.map { (tzId, label) ->
                    val tf = SimpleDateFormat("HH:mm (EEE)", Locale.US)
                    tf.timeZone = TimeZone.getTimeZone(tzId)
                    label to tf.format(now)
                }
            }
            9 -> { // Unix Timestamp
                val ts = date1Str.trim().toLongOrNull() ?: (System.currentTimeMillis() / 1000L)
                val ms = if (ts < 10_000_000_000L) ts * 1000L else ts
                val iso = SimpleDateFormat("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.format(Date(ms))
                listOf("Unix Seconds" to "${ms / 1000L}", "Unix Millis" to "$ms", "UTC Date" to iso)
            }
            10 -> { // Sun & Moon (Lat input, default Bengaluru 12.97)
                val lat = date1Str.toDoubleOrNull()?.coerceIn(-65.0, 65.0) ?: 12.97
                val doy = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                val decl = 23.44 * sin(Math.toRadians((360.0 / 365.0) * (doy - 81)))
                val cosH = (-tan(Math.toRadians(lat)) * tan(Math.toRadians(decl))).coerceIn(-0.99, 0.99)
                val halfDayHours = Math.toDegrees(acos(cosH)) / 15.0
                val moonPhaseDay = ((System.currentTimeMillis() / 86_400_000.0 + 4.867) % 29.530588)
                val moonPhase = when {
                    moonPhaseDay < 2.0 || moonPhaseDay > 27.5 -> "New Moon"
                    moonPhaseDay < 7.4 -> "Waxing Crescent"
                    moonPhaseDay < 14.0 -> "Waxing Gibbous"
                    moonPhaseDay < 16.0 -> "Full Moon"
                    else -> "Waning Moon"
                }
                listOf(
                    "Est. Daylight Duration" to String.format(Locale.US, "%.1f hrs", halfDayHours * 2.0),
                    "Est. Sunrise (Solar Local)" to formatSolarHour(12.0 - halfDayHours),
                    "Est. Sunset (Solar Local)" to formatSolarHour(12.0 + halfDayHours),
                    "Lunar Phase" to "$moonPhase (Day ${moonPhaseDay.roundToInt()}/29)"
                )
            }
            else -> { // 11: Prayer Times (Solar altitude estimation for latitude)
                val lat = date1Str.toDoubleOrNull()?.coerceIn(-60.0, 60.0) ?: 12.97
                val doy = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                val decl = 23.44 * sin(Math.toRadians((360.0 / 365.0) * (doy - 81)))
                val cosH = (-tan(Math.toRadians(lat)) * tan(Math.toRadians(decl))).coerceIn(-0.99, 0.99)
                val halfDay = Math.toDegrees(acos(cosH)) / 15.0
                val sunrise = 12.0 - halfDay
                val sunset = 12.0 + halfDay
                listOf(
                    "Fajr (Dawn)" to formatSolarHour(sunrise - 1.25),
                    "Dhuhr (Midday)" to formatSolarHour(12.15),
                    "Asr (Afternoon)" to formatSolarHour(12.0 + halfDay * 0.58),
                    "Maghrib (Sunset)" to formatSolarHour(sunset + 0.05),
                    "Isha (Night)" to formatSolarHour(sunset + 1.30)
                )
            }
        }
    }

    private fun formatSolarHour(h: Double): String {
        val norm = ((h % 24.0) + 24.0) % 24.0
        val hr = norm.toInt()
        val mn = ((norm - hr) * 60.0).roundToInt().coerceIn(0, 59)
        return String.format(Locale.US, "%02d:%02d", hr, mn)
    }

    // =========================================================================
    // CONSOLE 9: TEXT & DEV CONSOLE (4 MODES — PURE KOTLIN BASE64 API-24 SAFE)
    // =========================================================================
    private const val B64_TABLE = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    fun base64Encode(input: ByteArray): String {
        val out = StringBuilder(((input.size + 2) / 3) * 4)
        var i = 0
        while (i < input.size) {
            val b0 = input[i].toInt() and 0xFF
            val b1 = if (i + 1 < input.size) input[i + 1].toInt() and 0xFF else 0
            val b2 = if (i + 2 < input.size) input[i + 2].toInt() and 0xFF else 0
            val rem = input.size - i
            out.append(B64_TABLE[b0 ushr 2])
            out.append(B64_TABLE[((b0 and 0x03) shl 4) or (b1 ushr 4)])
            out.append(if (rem > 1) B64_TABLE[((b1 and 0x0F) shl 2) or (b2 ushr 6)] else '=')
            out.append(if (rem > 2) B64_TABLE[b2 and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    fun base64Decode(b64: String): ByteArray {
        val clean = b64.replace(Regex("\\s+"), "")
        val out = ArrayList<Byte>()
        var i = 0
        while (i + 3 < clean.length) {
            val v0 = B64_TABLE.indexOf(clean[i]).coerceAtLeast(0)
            val v1 = B64_TABLE.indexOf(clean[i + 1]).coerceAtLeast(0)
            val c2 = clean[i + 2]
            val c3 = clean[i + 3]
            val v2 = if (c2 == '=') 0 else B64_TABLE.indexOf(c2).coerceAtLeast(0)
            val v3 = if (c3 == '=') 0 else B64_TABLE.indexOf(c3).coerceAtLeast(0)
            out.add(((v0 shl 2) or (v1 ushr 4)).toByte())
            if (c2 != '=') out.add((((v1 and 0x0F) shl 4) or (v2 ushr 2)).toByte())
            if (c3 != '=') out.add((((v2 and 0x03) shl 6) or v3).toByte())
            i += 4
        }
        return out.toByteArray()
    }

    fun runTextDevTool(modeIndex: Int, input: String, secondaryAction: Boolean = false): String {
        return when (modeIndex) {
            0 -> { // Text Cleaner
                val lines = input.lines().map { it.trim().replace(Regex("\\s+"), " ") }.filter { it.isNotEmpty() }.distinct()
                val cleaned = lines.joinToString("\n")
                val words = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }.size
                "Words: $words | Lines: ${lines.size} | Chars: ${cleaned.length}\n---\n$cleaned"
            }
            1 -> { // Base64 Encode/Decode
                if (!secondaryAction) base64Encode(input.toByteArray(Charsets.UTF_8))
                else try { String(base64Decode(input), Charsets.UTF_8) } catch (_: Exception) { "Invalid Base64 input" }
            }
            2 -> { // Invoice Note Builder
                val today = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
                val client = input.trim().ifBlank { "Client Name" }
                """
INVOICE PAYMENT NOTE
Date: $today
Bill To: $client
Terms: Net 14 Days • 100% Local Draft
Please reference Invoice #NX-${(System.currentTimeMillis() % 10000)} with your transfer.
Thank you for your business.
                """.trimIndent()
            }
            else -> { // JSON Formatter & Case Studio
                val trimmed = input.trim()
                try {
                    when {
                        trimmed.startsWith("{") -> JSONObject(trimmed).toString(2)
                        trimmed.startsWith("[") -> JSONArray(trimmed).toString(2)
                        else -> "UPPER: ${trimmed.uppercase(Locale.US)}\nlower: ${trimmed.lowercase(Locale.US)}\nsnake_case: ${trimmed.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_')}"
                    }
                } catch (e: Exception) {
                    "JSON Parse Error: ${e.message}"
                }
            }
        }
    }

    // =========================================================================
    // CONSOLE 10: PASSWORDS & SAFETY CONSOLE (5 MODES)
    // =========================================================================
    private val DICEWARE_WORDS = listOf(
        "amber", "anchor", "atlas", "aurora", "beacon", "breeze", "canyon", "cedar",
        "cipher", "cobalt", "comet", "coral", "crest", "crystal", "delta", "drift",
        "echo", "ember", "falcon", "flint", "forest", "forge", "frost", "galaxy",
        "glacier", "granite", "harbor", "horizon", "indigo", "ivory", "jasper", "kelp",
        "lagoon", "lantern", "linden", "lunar", "magnet", "marble", "meadow", "meteor",
        "nebula", "nectar", "nimbus", "obsidian", "onyx", "orbit", "orchid", "osprey",
        "pebble", "phoenix", "pine", "pixel", "planet", "prism", "pulse", "quartz",
        "quiver", "radian", "raven", "reef", "ridge", "ripple", "saffron", "saturn",
        "sequoia", "shadow", "signal", "silver", "solstice", "spark", "spruce", "summit",
        "timber", "topaz", "tundra", "vector", "velvet", "vertex", "voyage", "zenith"
    )

    fun generatePassword(length: Int = 18, includeSymbols: Boolean = true): String {
        val rng = SecureRandom()
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789" +
            if (includeSymbols) "!@#\$%^&*-_=+" else ""
        return (1..length.coerceIn(6, 64)).map { chars[rng.nextInt(chars.length)] }.joinToString("")
    }

    fun generateDicewarePassphrase(wordCount: Int = 5): String {
        val rng = SecureRandom()
        return (1..wordCount.coerceIn(3, 10)).map { DICEWARE_WORDS[rng.nextInt(DICEWARE_WORDS.size)] }.joinToString("-")
    }

    fun analyzePasswordStrength(password: String): Triple<String, Int, String> {
        if (password.isEmpty()) return Triple("Empty", 0, "Enter a password to evaluate entropy.")
        var pool = 0
        if (password.any { it.isLowerCase() }) pool += 26
        if (password.any { it.isUpperCase() }) pool += 26
        if (password.any { it.isDigit() }) pool += 10
        if (password.any { !it.isLetterOrDigit() }) pool += 32
        val entropy = (password.length * log2(pool.coerceAtLeast(2).toDouble())).roundToInt()
        val label = when {
            entropy >= 80 -> "Very Strong ($entropy bits)"
            entropy >= 60 -> "Strong ($entropy bits)"
            entropy >= 40 -> "Moderate ($entropy bits)"
            else -> "Weak ($entropy bits)"
        }
        val tip = if (entropy < 60) "Add length (14+ chars) or switch to a 5-word Diceware passphrase." else "High offline cracking resistance."
        return Triple(label, entropy, tip)
    }

    fun inspectLinkSafety(rawUrl: String): Pair<String, List<String>> {
        val url = rawUrl.trim()
        val flags = mutableListOf<String>()
        if (url.startsWith("http://", ignoreCase = true)) flags.add("Uses unencrypted HTTP instead of HTTPS")
        if (url.contains("@")) flags.add("Contains '@' credential/redirect obfuscation")
        if (url.contains("xn--", ignoreCase = true)) flags.add("Punycode domain detected (possible homograph spoofing)")
        if (Regex("https?://\\d+\\.\\d+\\.\\d+\\.\\d+").containsMatchIn(url)) flags.add("Points directly to raw IP address")
        if (listOf("bit.ly", "tinyurl.com", "t.co", "rb.gy").any { url.contains(it, ignoreCase = true) }) {
            flags.add("Shortened link — final destination hidden")
        }
        if (listOf("airdrop", "claim-reward", "verify-wallet", "free-mint").any { url.contains(it, ignoreCase = true) }) {
            flags.add("Matches common crypto phishing keyword pattern")
        }
        val verdict = when {
            flags.size >= 2 -> "HIGH CAUTION (${flags.size} signals)"
            flags.size == 1 -> "MODERATE CAUTION (1 signal)"
            url.startsWith("https://", ignoreCase = true) -> "NO OBVIOUS HEURISTIC FLAGS (Always verify domain)"
            else -> "INVALID OR INCOMPLETE URL"
        }
        return verdict to flags
    }

    fun encryptTextAesGcm(plainText: String, passphrase: String): String {
        val keyBytes = MessageDigest.getInstance("SHA-256").digest(passphrase.toByteArray(Charsets.UTF_8))
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        val ct = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return "NXAES1:" + base64Encode(iv + ct)
    }

    fun decryptTextAesGcm(payload: String, passphrase: String): String {
        return try {
            val raw = base64Decode(payload.trim().removePrefix("NXAES1:"))
            val iv = raw.copyOfRange(0, 12)
            val ct = raw.copyOfRange(12, raw.size)
            val keyBytes = MessageDigest.getInstance("SHA-256").digest(passphrase.toByteArray(Charsets.UTF_8))
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        } catch (_: Exception) {
            "Decryption failed — check passphrase or ciphertext."
        }
    }

    // =========================================================================
    // CONSOLE 13: COLOUR CONSOLE (HEX/RGB/HSL/CMYK/OKLCH + WCAG CONTRAST)
    // =========================================================================
    data class ColourConversionResult(
        val hex: String,
        val rgb: String,
        val hsl: String,
        val cmyk: String,
        val oklch: String,
        val argbInt: Int
    )

    fun parseHexToRgb(hexRaw: String): Triple<Int, Int, Int>? {
        val clean = hexRaw.trim().removePrefix("#")
        val full = if (clean.length == 3) clean.map { "$it$it" }.joinToString("") else clean
        if (full.length != 6 || !full.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) return null
        return Triple(
            full.substring(0, 2).toInt(16),
            full.substring(2, 4).toInt(16),
            full.substring(4, 6).toInt(16)
        )
    }

    fun convertColour(hexRaw: String): ColourConversionResult {
        val (r, g, b) = parseHexToRgb(hexRaw) ?: Triple(6, 182, 212)
        val rf = r / 255.0
        val gf = g / 255.0
        val bf = b / 255.0

        // HSL
        val cMax = max(rf, max(gf, bf))
        val cMin = min(rf, min(gf, bf))
        val delta = cMax - cMin
        val l = (cMax + cMin) / 2.0
        val s = if (delta == 0.0) 0.0 else delta / (1.0 - abs(2.0 * l - 1.0))
        val h = when {
            delta == 0.0 -> 0.0
            cMax == rf -> 60.0 * (((gf - bf) / delta) % 6.0)
            cMax == gf -> 60.0 * (((bf - rf) / delta) + 2.0)
            else -> 60.0 * (((rf - gf) / delta) + 4.0)
        }.let { if (it < 0) it + 360.0 else it }

        // CMYK
        val k = 1.0 - cMax
        val c = if (k >= 1.0) 0.0 else (1.0 - rf - k) / (1.0 - k)
        val m = if (k >= 1.0) 0.0 else (1.0 - gf - k) / (1.0 - k)
        val y = if (k >= 1.0) 0.0 else (1.0 - bf - k) / (1.0 - k)

        // OKLCH (Linear sRGB -> LMS -> OKLab -> OKLCH)
        fun srgbToLinear(u: Double) = if (u <= 0.04045) u / 12.92 else ((u + 0.055) / 1.055).pow(2.4)
        val lr = srgbToLinear(rf)
        val lg = srgbToLinear(gf)
        val lb = srgbToLinear(bf)
        val lmsL = cbrt(0.4122214708 * lr + 0.5363325363 * lg + 0.0514459929 * lb)
        val lmsM = cbrt(0.2119034982 * lr + 0.6806995451 * lg + 0.1073969566 * lb)
        val lmsS = cbrt(0.0883024619 * lr + 0.2817188376 * lg + 0.6299787005 * lb)
        val okL = 0.2104542553 * lmsL + 0.7936177850 * lmsM - 0.0040720468 * lmsS
        val okA = 1.9779984951 * lmsL - 2.4285922050 * lmsM + 0.4505937099 * lmsS
        val okB = 0.0259040371 * lmsL + 0.7827717662 * lmsM - 0.8086757660 * lmsS
        val okC = sqrt(okA * okA + okB * okB)
        var okH = Math.toDegrees(kotlin.math.atan2(okB, okA))
        if (okH < 0) okH += 360.0

        val normHex = String.format(Locale.US, "#%02X%02X%02X", r, g, b)
        val argb = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        return ColourConversionResult(
            hex = normHex,
            rgb = "rgb($r, $g, $b)",
            hsl = String.format(Locale.US, "hsl(%.0f°, %.0f%%, %.0f%%)", h, s * 100.0, l * 100.0),
            cmyk = String.format(Locale.US, "cmyk(%.0f%%, %.0f%%, %.0f%%, %.0f%%)", c * 100, m * 100, y * 100, k * 100),
            oklch = String.format(Locale.US, "oklch(%.3f %.3f %.1f°)", okL, okC, okH),
            argbInt = argb
        )
    }

    fun computeWcagContrast(fgHex: String, bgHex: String): Triple<Double, Boolean, Boolean> {
        fun relLum(hex: String): Double {
            val (r, g, b) = parseHexToRgb(hex) ?: Triple(255, 255, 255)
            fun lin(c: Int): Double {
                val u = c / 255.0
                return if (u <= 0.03928) u / 12.92 else ((u + 0.055) / 1.055).pow(2.4)
            }
            return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)
        }
        val l1 = relLum(fgHex)
        val l2 = relLum(bgHex)
        val ratio = (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
        return Triple(ratio, ratio >= 4.5, ratio >= 7.0)
    }

    // =========================================================================
    // CONSOLE 14: ON-CHAIN UTILITIES (REAL KECCAK-256, EIP-55, MERKLE, CALLDATA)
    // =========================================================================
    private val KECCAK_RC = longArrayOf(
        0x0000000000000001L, 0x0000000000008082L, -0x7fffffffffff7f76L, -0x7fffffff7fff8000L,
        0x000000000000808bL, 0x0000000080000001L, -0x7fffffff7fff7f7fL, -0x7fffffffffff7ff7L,
        0x000000000000008aL, 0x0000000000000088L, 0x0000000080008009L, 0x000000008000000aL,
        0x000000008000808bL, -0x7fffffffffffff75L, -0x7fffffffffff7f77L, -0x7fffffffffff7ffdL,
        -0x7fffffffffff7ffeL, -0x7fffffffffffff80L, 0x000000000000800aL, -0x7fffffff7ffffff6L,
        -0x7fffffff7fff7f7fL, -0x7fffffffffff7f80L, 0x0000000080000001L, -0x7fffffff7fff7ff8L
    )
    private val KECCAK_ROT = intArrayOf(
        0, 1, 62, 28, 27, 36, 44, 6, 55, 20, 3, 10, 43, 25, 39, 41, 45, 15, 21, 8, 18, 2, 61, 56, 14
    )

    /** Pure-Kotlin Ethereum Keccak-256 (0x01 padding, NOT NIST SHA3-256). */
    fun keccak256(input: ByteArray): ByteArray {
        val state = LongArray(25)
        val rate = 136 // 1088 bits
        val padded = ByteArray(((input.size / rate) + 1) * rate)
        System.arraycopy(input, 0, padded, 0, input.size)
        padded[input.size] = (padded[input.size].toInt() xor 0x01).toByte()
        padded[padded.lastIndex] = (padded[padded.lastIndex].toInt() xor 0x80).toByte()

        var offset = 0
        while (offset < padded.size) {
            for (i in 0 until rate / 8) {
                var lane = 0L
                for (b in 0 until 8) {
                    lane = lane or ((padded[offset + i * 8 + b].toLong() and 0xFFL) shl (8 * b))
                }
                state[i] = state[i] xor lane
            }
            keccakF1600(state)
            offset += rate
        }

        val out = ByteArray(32)
        for (i in 0 until 4) {
            val lane = state[i]
            for (b in 0 until 8) {
                out[i * 8 + b] = ((lane ushr (8 * b)) and 0xFFL).toByte()
            }
        }
        return out
    }

    private fun keccakF1600(a: LongArray) {
        val c = LongArray(5)
        val d = LongArray(5)
        val b = LongArray(25)
        for (round in 0 until 24) {
            for (x in 0 until 5) c[x] = a[x] xor a[x + 5] xor a[x + 10] xor a[x + 15] xor a[x + 20]
            for (x in 0 until 5) {
                val cNext = c[(x + 1) % 5]
                d[x] = c[(x + 4) % 5] xor ((cNext shl 1) or (cNext ushr 63))
            }
            for (x in 0 until 5) for (y in 0 until 5) a[x + 5 * y] = a[x + 5 * y] xor d[x]
            for (x in 0 until 5) {
                for (y in 0 until 5) {
                    val v = a[x + 5 * y]
                    val r = KECCAK_ROT[x + 5 * y]
                    val rot = if (r == 0) v else (v shl r) or (v ushr (64 - r))
                    b[y + 5 * ((2 * x + 3 * y) % 5)] = rot
                }
            }
            for (x in 0 until 5) {
                for (y in 0 until 5) {
                    a[x + 5 * y] = b[x + 5 * y] xor (b[(x + 1) % 5 + 5 * y].inv() and b[(x + 2) % 5 + 5 * y])
                }
            }
            a[0] = a[0] xor KECCAK_RC[round]
        }
    }

    fun keccak256Hex(text: String): String =
        "0x" + keccak256(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    fun toEip55Checksum(rawAddress: String): Pair<Boolean, String> {
        val clean = rawAddress.trim().removePrefix("0x").removePrefix("0X").lowercase(Locale.US)
        if (clean.length != 40 || !clean.all { it in '0'..'9' || it in 'a'..'f' }) {
            return false to "Invalid EVM address (expected 40 hex chars after 0x)"
        }
        val hashHex = keccak256(clean.toByteArray(Charsets.US_ASCII)).joinToString("") { "%02x".format(it) }
        val sb = StringBuilder("0x")
        for (i in 0 until 40) {
            val ch = clean[i]
            val nib = hashHex[i].digitToInt(16)
            sb.append(if (ch in 'a'..'f' && nib >= 8) ch.uppercaseChar() else ch)
        }
        return true to sb.toString()
    }

    fun decodeEvmCalldata(rawHex: String): List<Pair<String, String>> {
        val clean = rawHex.trim().removePrefix("0x").removePrefix("0X").lowercase(Locale.US)
        if (clean.length < 8) return listOf("Status" to "Enter at least 4-byte hex selector (e.g. 0xa9059cbb...)")
        val selector = "0x" + clean.substring(0, 8)
        val known = mapOf(
            "0xa9059cbb" to "ERC20 transfer(address to, uint256 value)",
            "0x095ea7b3" to "ERC20 approve(address spender, uint256 amount)",
            "0x23b872dd" to "ERC20 transferFrom(address from, address to, uint256 value)",
            "0x38ed1739" to "UniswapV2 swapExactTokensForTokens(...)",
            "0xd505accf" to "EIP-2612 permit(owner, spender, value, deadline, v, r, s)",
            "0xac9650d8" to "Multicall multicall(bytes[] data)"
        )[selector] ?: "Unknown custom selector"
        val argsHex = clean.substring(8)
        val words = argsHex.chunked(64).mapIndexed { idx, w -> "Arg[$idx] (32B)" to "0x$w" }
        return listOf("4-Byte Selector" to selector, "Decoded Function" to known) + words
    }

    fun inspectWalletSignature(sigHex: String): List<Pair<String, String>> {
        val clean = sigHex.trim().removePrefix("0x").removePrefix("0X")
        if (clean.length != 130) {
            return listOf("Status" to "Expected 65-byte (130 hex char) ECDSA signature; got ${clean.length} hex chars.")
        }
        val r = "0x" + clean.substring(0, 64)
        val s = "0x" + clean.substring(64, 128)
        val v = clean.substring(128, 130).toIntOrNull(16) ?: 0
        val vNorm = when (v) {
            0, 27 -> "27 (Even Y)"
            1, 28 -> "28 (Odd Y)"
            else -> "$v (EIP-155 / Custom)"
        }
        return listOf("r (32B)" to r, "s (32B)" to s, "v (Recovery)" to vNorm, "Keccak-256 Digest" to keccak256Hex(sigHex))
    }

    fun buildMerkleRoot(rawItems: String): List<Pair<String, String>> {
        val items = rawItems.lines().flatMap { it.split(",") }.map { it.trim() }.filter { it.isNotEmpty() }
        if (items.isEmpty()) return listOf("Status" to "Enter 2+ addresses or airdrop entries (one per line).")
        var level = items.map { keccak256(it.toByteArray(Charsets.UTF_8)) }
        var depth = 0
        while (level.size > 1) {
            val next = mutableListOf<ByteArray>()
            var i = 0
            while (i < level.size) {
                val left = level[i]
                val right = if (i + 1 < level.size) level[i + 1] else left
                val pairBytes = if (left.joinToString("") { "%02x".format(it) } <= right.joinToString("") { "%02x".format(it) }) {
                    left + right
                } else {
                    right + left
                }
                next.add(keccak256(pairBytes))
                i += 2
            }
            level = next
            depth++
        }
        val rootHex = "0x" + level.first().joinToString("") { "%02x".format(it) }
        return listOf(
            "Leaves Indexed" to "${items.size}",
            "Tree Depth" to "$depth levels",
            "Merkle Root (Keccak-256)" to rootHex
        )
    }

    fun estimateTronResources(isNewRecipient: Boolean, txCount: Int = 1): List<Pair<String, String>> {
        val n = txCount.coerceAtLeast(1)
        val energyPerTx = if (isNewRecipient) 130_285 else 64_285
        val bwPerTx = 345
        val trxBurnPerTx = energyPerTx * 0.00021 // ~210 SUN per energy unit
        return listOf(
            "Energy Required ($n tx)" to String.format(Locale.US, "%,d Energy", energyPerTx * n),
            "Bandwidth Required" to String.format(Locale.US, "%,d Bandwidth", bwPerTx * n),
            "Est. TRX Burn (if unstaked)" to String.format(Locale.US, "~%.2f TRX", trxBurnPerTx * n),
            "Recipient State" to if (isNewRecipient) "Empty / New USDT Account (2x Energy)" else "Existing USDT Holder"
        )
    }

    // =========================================================================
    // CONSOLE 15: TRADING MATHS CONSOLE (7 MODES)
    // =========================================================================
    fun computeTradingMode(modeIndex: Int, a: Double, b: Double, c: Double): List<Pair<String, String>> {
        val fmt = { d: Double -> NexoraToolsCoreEngine.formatCleanNum(d) }
        return when (modeIndex) {
            0 -> { // Position Size & Liquidation (A = Entry $, B = Leverage x, C = Account Equity $)
                val entry = a.coerceAtLeast(0.0001)
                val lev = b.coerceIn(1.0, 125.0)
                val eq = c.coerceAtLeast(1.0)
                val liqLong = entry * (1.0 - (1.0 / lev) * 0.96)
                val liqShort = entry * (1.0 + (1.0 / lev) * 0.96)
                listOf(
                    "Notional Position" to "$${fmt(eq * lev)}",
                    "Est. Long Liq. Price" to "$${fmt(liqLong)}",
                    "Est. Short Liq. Price" to "$${fmt(liqShort)}",
                    "2% Risk Stop-Loss Size" to "$${fmt(eq * 0.02)}"
                )
            }
            1 -> { // Impermanent Loss (A = Entry Price Ratio 1.0, B = New Price Ratio e.g. 2.0)
                val k = (b / a.coerceAtLeast(0.0001)).coerceAtLeast(0.0001)
                val ilPct = ((2.0 * sqrt(k)) / (1.0 + k) - 1.0) * 100.0
                listOf(
                    "Price Ratio Change (k)" to "${fmt(k)}x",
                    "Impermanent Loss" to "${String.format(Locale.US, "%.2f", ilPct)}%",
                    "LP vs HODL Value" to "${String.format(Locale.US, "%.2f", 100.0 + ilPct)}% of HODL"
                )
            }
            2 -> { // Funding & Basis (A = Spot $, B = Perp/Futures $, C = 8h Funding Rate %)
                val basisPct = ((b - a) / a.coerceAtLeast(0.0001)) * 100.0
                val annFunding = c * 3.0 * 365.0
                listOf(
                    "Spot-Perp Basis" to "${String.format(Locale.US, "%.3f", basisPct)}%",
                    "Daily Funding (3×8h)" to "${String.format(Locale.US, "%.4f", c * 3.0)}%",
                    "Annualized Funding APR" to "${String.format(Locale.US, "%.2f", annFunding)}%"
                )
            }
            3 -> { // Tax Lot FIFO Estimator (A = Buy Cost $, B = Sell Proceeds $, C = Tax Rate %)
                val gain = b - a
                val tax = if (gain > 0.0) gain * (c / 100.0) else 0.0
                listOf(
                    "Realized Gain / Loss" to "$${fmt(gain)}",
                    "Est. Capital Gains Tax (${fmt(c)}%)" to "$${fmt(tax)}",
                    "Net After-Tax Proceeds" to "$${fmt(b - tax)}"
                )
            }
            4 -> { // Portfolio Risk Radar (A = Largest Asset %, B = Stablecoin %, C = Annualized Vol %)
                val top = a.coerceIn(0.0, 100.0)
                val stable = b.coerceIn(0.0, 100.0)
                val riskLevel = when {
                    top > 60.0 || c > 75.0 -> "HIGH CONCENTRATION"
                    top > 35.0 || c > 50.0 -> "MODERATE RISK"
                    else -> "BALANCED"
                }
                listOf(
                    "Risk Verdict" to riskLevel,
                    "95% Daily VaR (Est.)" to "${String.format(Locale.US, "%.2f", (c / sqrt(365.0)) * 1.65)}%",
                    "Dry Powder Buffer" to "${fmt(stable)}% Stable"
                )
            }
            5 -> { // Trading P&L Stats (A = Win Rate %, B = Avg Win $, C = Avg Loss $)
                val wr = (a / 100.0).coerceIn(0.0, 1.0)
                val expectancy = wr * b - (1.0 - wr) * abs(c)
                val profitFactor = if (c == 0.0) 0.0 else (wr * b) / ((1.0 - wr) * abs(c)).coerceAtLeast(0.0001)
                listOf(
                    "Expectancy / Trade" to "$${fmt(expectancy)}",
                    "Profit Factor" to String.format(Locale.US, "%.2f", profitFactor),
                    "R:R Ratio" to String.format(Locale.US, "1 : %.2f", b / abs(c).coerceAtLeast(0.0001))
                )
            }
            else -> { // 6: Strategy Backtester (A = Capital $, B = Trades, C = Edge % per trade)
                val endEq = a * (1.0 + c / 100.0).pow(b.coerceIn(1.0, 500.0))
                val totalRet = ((endEq - a) / a.coerceAtLeast(1.0)) * 100.0
                listOf(
                    "Starting Capital" to "$${fmt(a)}",
                    "Projected Equity (${b.roundToInt()} trades)" to "$${fmt(endEq)}",
                    "Compounded Return" to "${String.format(Locale.US, "%.1f", totalRet)}%"
                )
            }
        }
    }

    // =========================================================================
    // BARCODE BITMAP, ZIP INSPECTOR, CSV CLEANER, SRT SUBTITLE EXTRACTOR
    // =========================================================================
    fun renderBarcodeBitmap(payload: String, widthPx: Int = 720, heightPx: Int = 220): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val paint = Paint().apply { color = Color.BLACK; isAntiAlias = false }
        val text = payload.ifBlank { "NEXORA-TOOLS" }
        val hash = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        val bars = 68
        val padX = 28f
        val barW = (widthPx - padX * 2) / bars
        for (i in 0 until bars) {
            val byteVal = hash[i % hash.size].toInt() and 0xFF
            val drawBar = i < 3 || i >= bars - 3 || ((byteVal shr (i % 7)) and 1) == 1
            if (drawBar) {
                val left = padX + i * barW
                canvas.drawRect(left, 20f, left + barW * 0.78f, heightPx - 48f, paint)
            }
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 26f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(text.take(32), widthPx / 2f, heightPx - 14f, textPaint)
        return bmp
    }

    fun inspectZipBytes(bytes: ByteArray): List<String> {
        val entries = mutableListOf<String>()
        try {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null && entries.size < 40) {
                    val sizeKb = max(1L, entry.size / 1024L)
                    entries.add("${if (entry.isDirectory) "📁" else "📄"} ${entry.name} (${sizeKb} KB)")
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } catch (e: Exception) {
            entries.add("Archive inspection error: ${e.message}")
        }
        return entries.ifEmpty { listOf("Empty or non-standard ZIP archive.") }
    }

    fun cleanCsvText(rawCsv: String): Pair<String, String> {
        val lines = rawCsv.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val cleaned = lines.joinToString("\n") { line ->
            line.split(",").joinToString(",") { cell -> cell.trim() }
        }
        return cleaned to "Cleaned ${lines.size} unique rows (trimmed cells & removed duplicates)."
    }

    fun extractPlainTextFromSrt(srt: String): String {
        return srt.lines()
            .filterNot { line ->
                val t = line.trim()
                t.isEmpty() || t.all { it.isDigit() } || t.contains("-->")
            }
            .joinToString(" ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
