package com.example

import com.example.kids.KidsProgressSnapshot
import com.example.kids.NexoraKidsLearningEngine
import com.example.kids.NexoraOnlineGamesCatalog
import com.example.kids.OnlineGameCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NexoraKidsLearningEngineTest {

    @Test
    fun rhymesCatalog_has8RhymesAndSynthesizesValidWavAudio() {
        val rhymes = NexoraKidsLearningEngine.rhymes
        assertEquals(8, rhymes.size)
        rhymes.forEach { rhyme ->
            assertTrue("Rhyme ${rhyme.id} must have lyrics", rhyme.lines.isNotEmpty())
            assertTrue("Rhyme ${rhyme.id} must have melody notes", rhyme.melodyNotes.size >= 10)
            val wav = NexoraKidsLearningEngine.synthesizeRhymeMelodyWav(rhyme.melodyNotes, sampleRate = 8000)
            assertTrue("WAV output should exceed 44-byte header", wav.size > 1000)
            // Verify standard RIFF / WAVE header bytes
            assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
            assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
            assertEquals("fmt ", String(wav, 12, 4, Charsets.US_ASCII))
            assertEquals("data", String(wav, 36, 4, Charsets.US_ASCII))
        }
    }

    @Test
    fun kidsGamesDatasets_areCompleteAndPlayable() {
        assertEquals(6, NexoraKidsLearningEngine.colorShapeTargets.size)
        assertTrue(NexoraKidsLearningEngine.phonicsItems.size >= 12)

        for (seed in 0..10) {
            val q = NexoraKidsLearningEngine.createCountingQuestion(seed)
            assertEquals(4, q.options.size)
            assertTrue("Correct answer must be among options", q.options.contains(q.count))
            assertTrue("Count must be in kid-friendly range 2..9", q.count in 2..9)
        }

        val deck = NexoraKidsLearningEngine.createMemoryDeck()
        assertEquals(12, deck.size)
        val grouped = deck.groupBy { it.pairId }
        assertEquals(6, grouped.size)
        assertTrue(grouped.values.all { it.size == 2 })
    }

    @Test
    fun disciplineHabitsAndScenarios_areValidAndAwardBadges() {
        val habits = NexoraKidsLearningEngine.disciplineHabits
        val scenarios = NexoraKidsLearningEngine.disciplineScenarios
        assertEquals(8, habits.size)
        assertEquals(8, scenarios.size)
        scenarios.forEach { s ->
            assertTrue("Scenario ${s.id} needs >= 3 choices", s.options.size >= 3)
            assertTrue("Correct index in bounds for ${s.id}", s.correctIndex in s.options.indices)
        }

        val snapshot = KidsProgressSnapshot(
            completedHabitIdsToday = setOf("wake_early", "brush_teeth", "tidy_toys"),
            completedScenarioIds = setOf("sc_toys", "sc_share"),
            totalStars = 45,
            gamesWon = 3,
            rhymesPlayed = 2
        )
        assertEquals(5, snapshot.badges.size)
    }

    @Test
    fun onlineGamesCatalog_has50UniqueCategorizedPlayableGames() {
        val games = NexoraOnlineGamesCatalog.games
        assertEquals(50, games.size)
        assertEquals(50, games.map { it.id }.toSet().size)

        val nonAllCategories = OnlineGameCategory.entries.filter { it != OnlineGameCategory.ALL }
        assertEquals(7, nonAllCategories.size)
        nonAllCategories.forEach { cat ->
            val filtered = NexoraOnlineGamesCatalog.filterGames("", cat)
            assertTrue("Category ${cat.displayName} must contain games", filtered.isNotEmpty())
        }

        val mathFiltered = NexoraOnlineGamesCatalog.filterGames("binary", OnlineGameCategory.ALL)
        assertEquals(1, mathFiltered.size)
        assertEquals("binary_bits", mathFiltered.first().id)

        listOf("science", "geo", "space", "code", "sports", "emoji", "history", "logic", "discipline").forEach { topic ->
            val bank = NexoraOnlineGamesCatalog.triviaBank(topic)
            assertTrue("Trivia bank '$topic' must have >= 3 questions", bank.size >= 3)
            bank.forEach { item ->
                assertTrue(item.correctIndex in item.options.indices)
            }
        }

        listOf("tech", "animals", "spelling").forEach { variant ->
            val words = NexoraOnlineGamesCatalog.scrambleWords(variant)
            assertTrue("Word scramble '$variant' must have >= 6 words", words.size >= 6)
        }
    }
}
