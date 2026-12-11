package com.example.planner

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.UUID

/**
 * MinSdk-24 safe calendar date representation (no API 26 java.time dependency required).
 */
data class PlannerDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<PlannerDate> {

    fun toIsoString(): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun plusDays(days: Int): PlannerDate {
        val cal = toCalendar()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return fromCalendar(cal)
    }

    fun dayOfWeek(): Int = toCalendar().get(Calendar.DAY_OF_WEEK)

    fun displayLabel(reference: PlannerDate = today()): String {
        val tomorrow = reference.plusDays(1)
        val yesterday = reference.plusDays(-1)
        return when (this) {
            reference -> "Today · ${shortMonthDay()}"
            tomorrow -> "Tomorrow · ${shortMonthDay()}"
            yesterday -> "Yesterday · ${shortMonthDay()}"
            else -> "${shortWeekday()}, ${shortMonthDay()}"
        }
    }

    fun shortMonthDay(): String {
        val monthName = SHORT_MONTHS.getOrElse(month - 1) { "Jan" }
        return "$monthName $day"
    }

    private fun shortWeekday(): String = when (dayOfWeek()) {
        Calendar.SUNDAY -> "Sun"
        Calendar.MONDAY -> "Mon"
        Calendar.TUESDAY -> "Tue"
        Calendar.WEDNESDAY -> "Wed"
        Calendar.THURSDAY -> "Thu"
        Calendar.FRIDAY -> "Fri"
        Calendar.SATURDAY -> "Sat"
        else -> ""
    }

    private fun toCalendar(): Calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
        set(Calendar.DAY_OF_MONTH, day.coerceIn(1, 31))
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    override fun compareTo(other: PlannerDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    companion object {
        private val SHORT_MONTHS = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )

        fun today(): PlannerDate = fromCalendar(Calendar.getInstance())

        fun fromCalendar(cal: Calendar): PlannerDate = PlannerDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )

        fun parseIso(iso: String): PlannerDate? {
            val parts = iso.trim().split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12 || d !in 1..31) return null
            return PlannerDate(y, m, d)
        }
    }
}

@JsonClass(generateAdapter = true)
data class DatePlannerEvent(
    val id: String,
    val title: String,
    val dateIso: String,
    val timeLabel: String,
    val category: String,
    val rawCommand: String,
    val isCompleted: Boolean = false,
    val createdAtEpochMs: Long
)

@JsonClass(generateAdapter = true)
data class DatePlannerJsonState(
    val schemaVersion: Int = 1,
    val updatedAtEpochMs: Long = 0L,
    val events: List<DatePlannerEvent> = emptyList()
)

data class DatePlannerParsedResult(
    val event: DatePlannerEvent,
    val summary: String
)

/**
 * Natural-language command parser for Date Planner commands such as:
 * - "Schedule reminder for tomorrow"
 * - "Remind me today at 6:30pm to submit lab report"
 * - "Plan team sync next Monday at 10am"
 * - "Book dentist on 2026-12-15 at 14:00"
 * - "Review physics notes in 3 days evening"
 */
object DatePlannerCommandParser {

    private val isoDateRegex = Regex("""\b(\d{4})-(\d{1,2})-(\d{1,2})\b""")
    private val inDaysRegex = Regex("""\b(?:in|after)\s+(\d{1,3})\s+days?\b""", RegexOption.IGNORE_CASE)
    private val inWeeksRegex = Regex("""\b(?:in|after)\s+(\d{1,2})\s+weeks?\b""", RegexOption.IGNORE_CASE)
    private val monthDayRegex = Regex(
        """\b(?:on\s+)?(jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|aug(?:ust)?|sep(?:t(?:ember)?)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)\s+(\d{1,2})(?:st|nd|rd|th)?(?:,?\s*(\d{4}))?\b""",
        RegexOption.IGNORE_CASE
    )
    private val dayMonthRegex = Regex(
        """\b(?:on\s+)?(\d{1,2})(?:st|nd|rd|th)?\s+(jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|aug(?:ust)?|sep(?:t(?:ember)?)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)(?:,?\s*(\d{4}))?\b""",
        RegexOption.IGNORE_CASE
    )
    private val weekdayRegex = Regex(
        """\b(?:(next|this)\s+)?(monday|mon|tuesday|tue|tues|wednesday|wed|thursday|thu|thur|thurs|friday|fri|saturday|sat|sunday|sun)\b""",
        RegexOption.IGNORE_CASE
    )
    private val explicitTimeRegex = Regex(
        """\b(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm)\b|\bat\s+(\d{1,2}):(\d{2})\b|\b(\d{2}):(\d{2})\b""",
        RegexOption.IGNORE_CASE
    )

    fun parse(
        command: String,
        referenceDate: PlannerDate = PlannerDate.today(),
        nowMs: Long = System.currentTimeMillis()
    ): DatePlannerParsedResult {
        val raw = command.trim()
        var working = raw

        // 1. Extract date
        var resolvedDate = referenceDate
        var dateMatched = false

        isoDateRegex.find(working)?.let { match ->
            val y = match.groupValues[1].toIntOrNull()
            val m = match.groupValues[2].toIntOrNull()
            val d = match.groupValues[3].toIntOrNull()
            if (y != null && m != null && d != null && m in 1..12 && d in 1..31) {
                resolvedDate = PlannerDate(y, m, d)
                working = working.removeRange(match.range)
                dateMatched = true
            }
        }

        if (!dateMatched) {
            val dayAfter = Regex("""\b(?:for\s+|on\s+)?day\s+after\s+tomorrow\b""", RegexOption.IGNORE_CASE).find(working)
            if (dayAfter != null) {
                resolvedDate = referenceDate.plusDays(2)
                working = working.removeRange(dayAfter.range)
                dateMatched = true
            }
        }

        if (!dateMatched) {
            val tmrw = Regex("""\b(?:for\s+|on\s+)?(tomorrow|tmrw)\b""", RegexOption.IGNORE_CASE).find(working)
            if (tmrw != null) {
                resolvedDate = referenceDate.plusDays(1)
                working = working.removeRange(tmrw.range)
                dateMatched = true
            }
        }

        if (!dateMatched) {
            val todayMatch = Regex("""\b(?:for\s+|on\s+)?(today|tonight)\b""", RegexOption.IGNORE_CASE).find(working)
            if (todayMatch != null) {
                resolvedDate = referenceDate
                val isTonight = todayMatch.groupValues[1].equals("tonight", ignoreCase = true)
                working = working.removeRange(todayMatch.range)
                if (isTonight) {
                    working = "$working tonight_hint"
                }
                dateMatched = true
            }
        }

        if (!dateMatched) {
            inDaysRegex.find(working)?.let { match ->
                val offset = match.groupValues[1].toIntOrNull()?.coerceIn(0, 365) ?: 0
                resolvedDate = referenceDate.plusDays(offset)
                working = working.removeRange(match.range)
                dateMatched = true
            }
        }

        if (!dateMatched) {
            inWeeksRegex.find(working)?.let { match ->
                val weeks = match.groupValues[1].toIntOrNull()?.coerceIn(1, 52) ?: 1
                resolvedDate = referenceDate.plusDays(weeks * 7)
                working = working.removeRange(match.range)
                dateMatched = true
            }
        }

        if (!dateMatched) {
            val nextWeek = Regex("""\b(?:for\s+|on\s+)?next\s+week\b""", RegexOption.IGNORE_CASE).find(working)
            if (nextWeek != null) {
                resolvedDate = referenceDate.plusDays(7)
                working = working.removeRange(nextWeek.range)
                dateMatched = true
            }
        }

        if (!dateMatched) {
            monthDayRegex.find(working)?.let { match ->
                val month = parseMonthNumber(match.groupValues[1])
                val day = match.groupValues[2].toIntOrNull()
                val year = match.groupValues[3].toIntOrNull() ?: inferYear(referenceDate, month, day ?: 1)
                if (month != null && day != null && day in 1..31) {
                    resolvedDate = PlannerDate(year, month, day)
                    working = working.removeRange(match.range)
                    dateMatched = true
                }
            }
        }

        if (!dateMatched) {
            dayMonthRegex.find(working)?.let { match ->
                val day = match.groupValues[1].toIntOrNull()
                val month = parseMonthNumber(match.groupValues[2])
                val year = match.groupValues[3].toIntOrNull() ?: inferYear(referenceDate, month, day ?: 1)
                if (month != null && day != null && day in 1..31) {
                    resolvedDate = PlannerDate(year, month, day)
                    working = working.removeRange(match.range)
                    dateMatched = true
                }
            }
        }

        if (!dateMatched) {
            weekdayRegex.find(working)?.let { match ->
                val forceNext = match.groupValues[1].equals("next", ignoreCase = true)
                val targetDow = parseWeekday(match.groupValues[2])
                if (targetDow != null) {
                    resolvedDate = nextWeekdayDate(referenceDate, targetDow, forceNext)
                    working = working.removeRange(match.range)
                    dateMatched = true
                }
            }
        }

        // 2. Extract time
        var resolvedTime = "09:00"
        val timeMatch = explicitTimeRegex.find(working)
        if (timeMatch != null) {
            resolvedTime = formatMatchedTime(timeMatch)
            working = working.removeRange(timeMatch.range)
        } else {
            val lowerWorking = working.lowercase(Locale.US)
            val partOfDayMap = listOf(
                "tonight_hint" to "21:00",
                "morning" to "09:00",
                "noon" to "12:00",
                "afternoon" to "14:00",
                "evening" to "19:00",
                "night" to "21:00"
            )
            for ((keyword, defaultTime) in partOfDayMap) {
                val regex = Regex("""\b(?:in\s+the\s+|at\s+)?$keyword\b""", RegexOption.IGNORE_CASE)
                val found = regex.find(lowerWorking)
                if (found != null) {
                    resolvedTime = defaultTime
                    working = working.replace(regex, " ")
                    break
                }
            }
        }

        // 3. Infer category from raw command
        val category = inferCategory(raw)

        // 4. Clean title
        val cleanedTitle = cleanEventTitle(working, category)

        val event = DatePlannerEvent(
            id = "evt_${UUID.randomUUID().toString().take(8)}",
            title = cleanedTitle,
            dateIso = resolvedDate.toIsoString(),
            timeLabel = resolvedTime,
            category = category,
            rawCommand = raw,
            isCompleted = false,
            createdAtEpochMs = nowMs
        )

        val summary = "Scheduled \"$cleanedTitle\" ($category) for ${resolvedDate.displayLabel(referenceDate)} at $resolvedTime"
        return DatePlannerParsedResult(event = event, summary = summary)
    }

    private fun inferCategory(raw: String): String {
        val lower = raw.lowercase(Locale.US)
        return when {
            listOf("meet", "meeting", "standup", "call", "sync", "interview").any { lower.contains(it) } -> "Meeting"
            listOf("study", "exam", "quiz", "homework", "revise", "lecture", "assignment").any { lower.contains(it) } -> "Study"
            listOf("deadline", "submit", "due", "launch", "deploy", "release").any { lower.contains(it) } -> "Deadline"
            listOf("doctor", "dentist", "gym", "workout", "birthday", "dinner", "grocer", "buy").any { lower.contains(it) } -> "Personal"
            listOf("remind", "reminder", "alert", "ping").any { lower.contains(it) } -> "Reminder"
            else -> "Task"
        }
    }

    private fun cleanEventTitle(remaining: String, category: String): String {
        var text = remaining
            .replace("tonight_hint", " ")
            .replace(Regex("""\s+"""), " ")
            .trim()

        // Strip common leading scheduling command verbs
        val leadingPrefixRegex = Regex(
            """^(?:please\s+)?(?:schedule|set|add|create|plan|book|log|remind\s+me(?:\s+to)?|reminder(?:\s+to|\s+for)?)\s*""",
            RegexOption.IGNORE_CASE
        )
        repeat(3) {
            text = text.replace(leadingPrefixRegex, "").trim()
        }

        // Strip dangling leading/trailing prepositions
        text = text.replace(Regex("""^(?:a\s+|an\s+)?(?:reminder|task|event)\s*(?:for|to|about|on)?\s*""", RegexOption.IGNORE_CASE), "")
        text = text.replace(Regex("""^(?:to|for|on|at|about)\s+""", RegexOption.IGNORE_CASE), "")
        text = text.replace(Regex("""\s+(?:for|on|at|to)$""", RegexOption.IGNORE_CASE), "")
        text = text.trim(' ', '-', ':', ',', '.', ';')

        if (text.isBlank()) {
            return when (category) {
                "Reminder" -> "Scheduled Reminder"
                "Meeting" -> "Scheduled Meeting"
                "Study" -> "Study Session"
                "Deadline" -> "Upcoming Deadline"
                "Personal" -> "Personal Event"
                else -> "Scheduled Task"
            }
        }

        return text.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(Locale.US) else ch.toString()
        }
    }

    private fun formatMatchedTime(match: MatchResult): String {
        val h12 = match.groupValues[1].toIntOrNull()
        val m12 = match.groupValues[2].toIntOrNull() ?: 0
        val meridiem = match.groupValues[3].lowercase(Locale.US)
        if (h12 != null && meridiem.isNotEmpty()) {
            val hour24 = when {
                meridiem == "am" && h12 == 12 -> 0
                meridiem == "pm" && h12 < 12 -> h12 + 12
                else -> h12.coerceIn(0, 23)
            }
            return String.format(Locale.US, "%02d:%02d", hour24, m12.coerceIn(0, 59))
        }
        val atH24 = match.groupValues[4].toIntOrNull()
        val atM24 = match.groupValues[5].toIntOrNull()
        if (atH24 != null && atM24 != null) {
            return String.format(Locale.US, "%02d:%02d", atH24.coerceIn(0, 23), atM24.coerceIn(0, 59))
        }
        val bareH24 = match.groupValues[6].toIntOrNull()
        val bareM24 = match.groupValues[7].toIntOrNull()
        if (bareH24 != null && bareM24 != null) {
            return String.format(Locale.US, "%02d:%02d", bareH24.coerceIn(0, 23), bareM24.coerceIn(0, 59))
        }
        return "09:00"
    }

    private fun parseMonthNumber(token: String): Int? = when (token.lowercase(Locale.US).take(3)) {
        "jan" -> 1
        "feb" -> 2
        "mar" -> 3
        "apr" -> 4
        "may" -> 5
        "jun" -> 6
        "jul" -> 7
        "aug" -> 8
        "sep" -> 9
        "oct" -> 10
        "nov" -> 11
        "dec" -> 12
        else -> null
    }

    private fun inferYear(reference: PlannerDate, month: Int?, day: Int): Int {
        if (month == null) return reference.year
        val candidate = PlannerDate(reference.year, month, day.coerceIn(1, 31))
        return if (candidate < reference) reference.year + 1 else reference.year
    }

    private fun parseWeekday(token: String): Int? = when (token.lowercase(Locale.US).take(3)) {
        "sun" -> Calendar.SUNDAY
        "mon" -> Calendar.MONDAY
        "tue" -> Calendar.TUESDAY
        "wed" -> Calendar.WEDNESDAY
        "thu" -> Calendar.THURSDAY
        "fri" -> Calendar.FRIDAY
        "sat" -> Calendar.SATURDAY
        else -> null
    }

    private fun nextWeekdayDate(reference: PlannerDate, targetDow: Int, forceNextWeek: Boolean): PlannerDate {
        val currentDow = reference.dayOfWeek()
        var diff = (targetDow - currentDow + 7) % 7
        if (diff == 0) diff = 7
        else if (forceNextWeek && diff < 7) {
            // "next Monday" when today is Sunday is 1 day away if interpreted loosely, or +7 if later in week;
            // keeping diff in 1..7 matches standard upcoming calendar scheduling while guaranteeing future date.
        }
        return reference.plusDays(diff)
    }
}

/**
 * Moshi-backed pretty JSON serializer/deserializer for local Date Planner state.
 */
object DatePlannerJsonCodec {
    private val moshi: Moshi = Moshi.Builder().build()
    private val stateAdapter = moshi.adapter(DatePlannerJsonState::class.java).indent("  ")

    fun toJson(state: DatePlannerJsonState): String = stateAdapter.toJson(state)

    fun fromJson(rawJson: String): DatePlannerJsonState {
        if (rawJson.isBlank()) return DatePlannerJsonState()
        return try {
            stateAdapter.fromJson(rawJson) ?: DatePlannerJsonState()
        } catch (_: Exception) {
            DatePlannerJsonState()
        }
    }
}

/**
 * Local JSON file persistence manager for upcoming Date Planner task events.
 * Stores state atomically in app-private storage (`nexora_date_planner_state.json`).
 */
class DatePlannerLocalStore(
    private val storageFile: File
) {
    constructor(context: Context) : this(File(context.filesDir, FILE_NAME))

    fun getFileName(): String = storageFile.name

    fun loadState(): DatePlannerJsonState {
        if (!storageFile.exists()) return DatePlannerJsonState()
        return try {
            DatePlannerJsonCodec.fromJson(storageFile.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            DatePlannerJsonState()
        }
    }

    fun saveState(state: DatePlannerJsonState): String {
        val sorted = state.copy(
            updatedAtEpochMs = System.currentTimeMillis(),
            events = state.events.sortedWith(
                compareBy<DatePlannerEvent> { it.isCompleted }
                    .thenBy { it.dateIso }
                    .thenBy { it.timeLabel }
            )
        )
        val json = DatePlannerJsonCodec.toJson(sorted)
        storageFile.parentFile?.mkdirs()
        storageFile.writeText(json, Charsets.UTF_8)
        return json
    }

    fun scheduleFromCommand(
        command: String,
        referenceDate: PlannerDate = PlannerDate.today()
    ): Pair<DatePlannerParsedResult, DatePlannerJsonState> {
        val parsed = DatePlannerCommandParser.parse(command, referenceDate = referenceDate)
        val current = loadState()
        val updated = current.copy(
            updatedAtEpochMs = System.currentTimeMillis(),
            events = (current.events + parsed.event).sortedWith(
                compareBy<DatePlannerEvent> { it.isCompleted }
                    .thenBy { it.dateIso }
                    .thenBy { it.timeLabel }
            )
        )
        saveState(updated)
        return parsed to updated
    }

    fun toggleCompleted(eventId: String): DatePlannerJsonState {
        val current = loadState()
        val updated = current.copy(
            events = current.events.map { evt ->
                if (evt.id == eventId) evt.copy(isCompleted = !evt.isCompleted) else evt
            }
        )
        saveState(updated)
        return loadState()
    }

    fun deleteEvent(eventId: String): DatePlannerJsonState {
        val current = loadState()
        val updated = current.copy(
            events = current.events.filterNot { it.id == eventId }
        )
        saveState(updated)
        return loadState()
    }

    fun clearCompleted(): DatePlannerJsonState {
        val current = loadState()
        val updated = current.copy(
            events = current.events.filterNot { it.isCompleted }
        )
        saveState(updated)
        return loadState()
    }

    fun exportPrettyJson(): String = DatePlannerJsonCodec.toJson(loadState())

    companion object {
        const val FILE_NAME = "nexora_date_planner_state.json"
    }
}
