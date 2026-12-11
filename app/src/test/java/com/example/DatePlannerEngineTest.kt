package com.example

import com.example.planner.DatePlannerCommandParser
import com.example.planner.DatePlannerJsonCodec
import com.example.planner.DatePlannerLocalStore
import com.example.planner.PlannerDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DatePlannerEngineTest {

    private val refDate = PlannerDate(2026, 12, 6) // Sunday, Dec 6, 2026

    @Test
    fun `parses Schedule reminder for tomorrow into next day Reminder event`() {
        val result = DatePlannerCommandParser.parse(
            command = "Schedule reminder for tomorrow",
            referenceDate = refDate,
            nowMs = 1_700_000_000_000L
        )
        assertEquals("2026-12-07", result.event.dateIso)
        assertEquals("09:00", result.event.timeLabel)
        assertEquals("Reminder", result.event.category)
        assertEquals("Scheduled Reminder", result.event.title)
        assertFalse(result.event.isCompleted)
    }

    @Test
    fun `parses natural language command with time, relative offset, and custom title`() {
        val result = DatePlannerCommandParser.parse(
            command = "Remind me tomorrow at 6:30pm to submit physics lab report",
            referenceDate = refDate
        )
        assertEquals("2026-12-07", result.event.dateIso)
        assertEquals("18:30", result.event.timeLabel)
        assertEquals("Deadline", result.event.category)
        assertTrue(result.event.title.contains("submit physics lab report", ignoreCase = true))
    }

    @Test
    fun `parses explicit ISO date, in N days, and weekday commands`() {
        val isoRes = DatePlannerCommandParser.parse("Book dentist on 2026-12-15 at 14:00", refDate)
        assertEquals("2026-12-15", isoRes.event.dateIso)
        assertEquals("14:00", isoRes.event.timeLabel)
        assertEquals("Personal", isoRes.event.category)

        val offsetRes = DatePlannerCommandParser.parse("Plan team standup in 3 days at 10am", refDate)
        assertEquals("2026-12-09", offsetRes.event.dateIso)
        assertEquals("10:00", offsetRes.event.timeLabel)
        assertEquals("Meeting", offsetRes.event.category)

        val weekdayRes = DatePlannerCommandParser.parse("Study calculus Friday evening", refDate)
        assertEquals("2026-12-11", weekdayRes.event.dateIso)
        assertEquals("19:00", weekdayRes.event.timeLabel)
        assertEquals("Study", weekdayRes.event.category)
    }

    @Test
    fun `local JSON store persists, toggles, reloads, and deletes task events cleanly`() {
        val tempFile = File.createTempFile("nexora_planner_test_", ".json")
        try {
            val store = DatePlannerLocalStore(tempFile)
            val (parsed1, _) = store.scheduleFromCommand("Schedule reminder for tomorrow", refDate)
            val (parsed2, _) = store.scheduleFromCommand("Plan architecture review on 2026-12-10 at 15:00", refDate)

            // Verify raw JSON file exists and deserializes cleanly
            val rawJson = tempFile.readText(Charsets.UTF_8)
            assertTrue(rawJson.contains("\"dateIso\": \"2026-12-07\""))
            assertTrue(rawJson.contains("\"dateIso\": \"2026-12-10\""))

            val reloaded = DatePlannerJsonCodec.fromJson(rawJson)
            assertEquals(2, reloaded.events.size)

            // Toggle completion
            val afterToggle = store.toggleCompleted(parsed1.event.id)
            assertTrue(afterToggle.events.first { it.id == parsed1.event.id }.isCompleted)

            // Delete second event
            val afterDelete = store.deleteEvent(parsed2.event.id)
            assertEquals(1, afterDelete.events.size)
            assertEquals(parsed1.event.id, afterDelete.events.first().id)

            // Clear completed removes remaining completed item
            val afterClear = store.clearCompleted()
            assertTrue(afterClear.events.isEmpty())
        } finally {
            tempFile.delete()
        }
    }
}
