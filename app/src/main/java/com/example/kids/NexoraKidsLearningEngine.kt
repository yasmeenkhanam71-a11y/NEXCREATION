package com.example.kids

import android.content.Context
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

data class KidsRhyme(
    val id: String,
    val title: String,
    val emoji: String,
    val ageTag: String,
    val moral: String,
    val accentHex: Long,
    val lines: List<String>,
    // Pair of (frequencyHz, durationSeconds); 0.0 Hz represents a musical rest.
    val melodyNotes: List<Pair<Double, Double>>
)

data class KidsColorShapeTarget(
    val id: String,
    val colorName: String,
    val shapeName: String,
    val colorHex: Long,
    val emoji: String
)

data class KidsPhonicsItem(
    val letter: String,
    val word: String,
    val emoji: String,
    val soundPhrase: String
)

data class KidsCountingQuestion(
    val emoji: String,
    val itemName: String,
    val count: Int,
    val options: List<Int>
)

data class KidsMemoryCard(
    val uid: Int,
    val pairId: String,
    val emoji: String,
    val label: String
)

data class DisciplineHabit(
    val id: String,
    val title: String,
    val emoji: String,
    val category: String,
    val starPoints: Int,
    val tip: String
)

data class DisciplineScenario(
    val id: String,
    val title: String,
    val emoji: String,
    val story: String,
    val options: List<String>,
    val correctIndex: Int,
    val praiseFeedback: String,
    val gentleHint: String
)

data class KidsProgressSnapshot(
    val completedHabitIdsToday: Set<String>,
    val completedScenarioIds: Set<String>,
    val totalStars: Int,
    val gamesWon: Int,
    val rhymesPlayed: Int
) {
    val badges: List<Pair<String, String>>
        get() = buildList {
            if (completedHabitIdsToday.size >= 3) add("🌟" to "Tidy Champion")
            if (completedScenarioIds.size >= 2) add("💛" to "Polite Star")
            if (gamesWon >= 2) add("🏆" to "Brainy Explorer")
            if (rhymesPlayed >= 2) add("🎵" to "Melody Singer")
            if (totalStars >= 40) add("👑" to "Super Helper")
        }
}

object NexoraKidsLearningEngine {

    // Musical note frequencies (Hz)
    private const val REST = 0.0
    private const val C4 = 261.63
    private const val D4 = 293.66
    private const val E4 = 329.63
    private const val F4 = 349.23
    private const val G4 = 392.00
    private const val A4 = 440.00
    private const val B4 = 493.88
    private const val C5 = 523.25
    private const val D5 = 587.33
    private const val E5 = 659.25

    val rhymes: List<KidsRhyme> = listOf(
        KidsRhyme(
            id = "twinkle",
            title = "Twinkle Twinkle Little Star",
            emoji = "⭐",
            ageTag = "Ages 2–6",
            moral = "Be curious about the sky and wonder at nature.",
            accentHex = 0xFF60A5FA,
            lines = listOf(
                "Twinkle, twinkle, little star,",
                "How I wonder what you are!",
                "Up above the world so high,",
                "Like a diamond in the sky.",
                "Twinkle, twinkle, little star,",
                "How I wonder what you are!"
            ),
            melodyNotes = listOf(
                C4 to 0.36, C4 to 0.36, G4 to 0.36, G4 to 0.36, A4 to 0.36, A4 to 0.36, G4 to 0.68,
                F4 to 0.36, F4 to 0.36, E4 to 0.36, E4 to 0.36, D4 to 0.36, D4 to 0.36, C4 to 0.68,
                G4 to 0.36, G4 to 0.36, F4 to 0.36, F4 to 0.36, E4 to 0.36, E4 to 0.36, D4 to 0.68,
                G4 to 0.36, G4 to 0.36, F4 to 0.36, F4 to 0.36, E4 to 0.36, E4 to 0.36, D4 to 0.68,
                C4 to 0.36, C4 to 0.36, G4 to 0.36, G4 to 0.36, A4 to 0.36, A4 to 0.36, G4 to 0.68,
                F4 to 0.36, F4 to 0.36, E4 to 0.36, E4 to 0.36, D4 to 0.36, D4 to 0.36, C4 to 0.72
            )
        ),
        KidsRhyme(
            id = "wheels_bus",
            title = "Wheels on the Bus",
            emoji = "🚌",
            ageTag = "Ages 2–6",
            moral = "Practice hand actions, rhythm, and safe travel habits.",
            accentHex = 0xFFF59E0B,
            lines = listOf(
                "The wheels on the bus go round and round,",
                "Round and round, round and round.",
                "The wheels on the bus go round and round,",
                "All through the town!",
                "The wipers on the bus go swish, swish, swish,",
                "All through the town!"
            ),
            melodyNotes = listOf(
                C4 to 0.28, F4 to 0.36, F4 to 0.20, F4 to 0.20, F4 to 0.36, A4 to 0.36, C5 to 0.36, A4 to 0.36, F4 to 0.60,
                G4 to 0.36, E4 to 0.36, C4 to 0.56, C5 to 0.36, A4 to 0.36, F4 to 0.56,
                C4 to 0.28, F4 to 0.36, F4 to 0.20, F4 to 0.20, F4 to 0.36, A4 to 0.36, C5 to 0.36, A4 to 0.36, F4 to 0.56,
                G4 to 0.42, C4 to 0.42, F4 to 0.72
            )
        ),
        KidsRhyme(
            id = "abc_song",
            title = "The ABC Alphabet Song",
            emoji = "🔤",
            ageTag = "Ages 3–7",
            moral = "Master every letter from A to Z with musical memory.",
            accentHex = 0xFF34D399,
            lines = listOf(
                "A B C D E F G,",
                "H I J K L M N O P,",
                "Q R S, T U V,",
                "W X, Y and Z.",
                "Now I know my A B Cs,",
                "Next time won't you sing with me!"
            ),
            melodyNotes = listOf(
                C4 to 0.34, C4 to 0.34, G4 to 0.34, G4 to 0.34, A4 to 0.34, A4 to 0.34, G4 to 0.62,
                F4 to 0.34, F4 to 0.34, E4 to 0.34, E4 to 0.34, D4 to 0.20, D4 to 0.20, D4 to 0.20, D4 to 0.20, C4 to 0.62,
                G4 to 0.34, G4 to 0.34, F4 to 0.52, E4 to 0.34, E4 to 0.34, D4 to 0.52,
                G4 to 0.34, G4 to 0.34, F4 to 0.52, E4 to 0.34, E4 to 0.34, D4 to 0.52,
                C4 to 0.34, C4 to 0.34, G4 to 0.34, G4 to 0.34, A4 to 0.34, A4 to 0.34, G4 to 0.62,
                F4 to 0.34, F4 to 0.34, E4 to 0.34, E4 to 0.34, D4 to 0.34, D4 to 0.34, C4 to 0.72
            )
        ),
        KidsRhyme(
            id = "baa_baa",
            title = "Baa Baa Black Sheep",
            emoji = "🐑",
            ageTag = "Ages 2–5",
            moral = "Sharing kindly with everyone makes our community happy.",
            accentHex = 0xFFA78BFA,
            lines = listOf(
                "Baa, baa, black sheep, have you any wool?",
                "Yes sir, yes sir, three bags full.",
                "One for the master, one for the dame,",
                "And one for the little boy who lives down the lane."
            ),
            melodyNotes = listOf(
                C4 to 0.38, C4 to 0.38, G4 to 0.38, G4 to 0.38, A4 to 0.22, B4 to 0.22, C5 to 0.22, A4 to 0.22, G4 to 0.64,
                F4 to 0.38, F4 to 0.38, E4 to 0.38, E4 to 0.38, D4 to 0.38, D4 to 0.38, C4 to 0.68,
                G4 to 0.36, G4 to 0.22, G4 to 0.22, F4 to 0.36, F4 to 0.36, E4 to 0.36, E4 to 0.22, E4 to 0.22, D4 to 0.60,
                G4 to 0.28, G4 to 0.24, G4 to 0.24, F4 to 0.28, F4 to 0.28, E4 to 0.28, E4 to 0.28, D4 to 0.42, C4 to 0.72
            )
        ),
        KidsRhyme(
            id = "johny_johny",
            title = "Johny Johny Yes Papa",
            emoji = "🍬",
            ageTag = "Ages 2–5",
            moral = "Always tell the truth to your parents and eat sweets in balance.",
            accentHex = 0xFFF472B6,
            lines = listOf(
                "Johny, Johny! Yes, Papa?",
                "Eating sugar? No, Papa!",
                "Telling lies? No, Papa!",
                "Open your mouth! Ha, ha, ha!"
            ),
            melodyNotes = listOf(
                C4 to 0.30, C4 to 0.30, G4 to 0.30, G4 to 0.30, A4 to 0.30, A4 to 0.30, G4 to 0.56,
                F4 to 0.30, F4 to 0.30, E4 to 0.30, E4 to 0.30, D4 to 0.30, D4 to 0.30, C4 to 0.56,
                G4 to 0.32, G4 to 0.32, F4 to 0.32, E4 to 0.32, D4 to 0.56,
                C4 to 0.28, E4 to 0.28, G4 to 0.28, C5 to 0.36, A4 to 0.28, G4 to 0.28, C5 to 0.68
            )
        ),
        KidsRhyme(
            id = "humpty_dumpty",
            title = "Humpty Dumpty",
            emoji = "🥚",
            ageTag = "Ages 3–6",
            moral = "Stay safe while playing and work together as a team.",
            accentHex = 0xFFFB7185,
            lines = listOf(
                "Humpty Dumpty sat on a wall,",
                "Humpty Dumpty had a great fall.",
                "All the king's horses and all the king's men,",
                "Couldn't put Humpty together again!"
            ),
            melodyNotes = listOf(
                E4 to 0.36, G4 to 0.26, F4 to 0.36, A4 to 0.26, G4 to 0.26, A4 to 0.26, B4 to 0.36, C5 to 0.58,
                E4 to 0.36, G4 to 0.26, F4 to 0.36, A4 to 0.26, G4 to 0.36, E4 to 0.26, D4 to 0.58,
                C5 to 0.32, C5 to 0.24, A4 to 0.32, C5 to 0.24, B4 to 0.32, G4 to 0.24, B4 to 0.52,
                A4 to 0.28, F4 to 0.28, G4 to 0.28, E4 to 0.28, D4 to 0.36, C4 to 0.72
            )
        ),
        KidsRhyme(
            id = "old_macdonald",
            title = "Old MacDonald Had a Farm",
            emoji = "🐄",
            ageTag = "Ages 2–6",
            moral = "Learn animal names, sounds, and care for nature.",
            accentHex = 0xFF2DD4BF,
            lines = listOf(
                "Old MacDonald had a farm, E-I-E-I-O!",
                "And on his farm he had a cow, E-I-E-I-O!",
                "With a moo-moo here and a moo-moo there,",
                "Here a moo, there a moo, everywhere a moo-moo!",
                "Old MacDonald had a farm, E-I-E-I-O!"
            ),
            melodyNotes = listOf(
                G4 to 0.30, G4 to 0.30, G4 to 0.30, D4 to 0.30, E4 to 0.30, E4 to 0.30, D4 to 0.56,
                B4 to 0.30, B4 to 0.30, A4 to 0.30, A4 to 0.30, G4 to 0.62,
                REST to 0.16,
                D4 to 0.24, G4 to 0.30, G4 to 0.30, G4 to 0.30, D4 to 0.30, E4 to 0.30, E4 to 0.30, D4 to 0.56,
                B4 to 0.30, B4 to 0.30, A4 to 0.30, A4 to 0.30, G4 to 0.68
            )
        ),
        KidsRhyme(
            id = "row_boat",
            title = "Row Row Row Your Boat",
            emoji = "🚣",
            ageTag = "Ages 2–6",
            moral = "Stay calm, keep trying gently, and enjoy every journey.",
            accentHex = 0xFF38BDF8,
            lines = listOf(
                "Row, row, row your boat,",
                "Gently down the stream.",
                "Merrily, merrily, merrily, merrily,",
                "Life is but a dream!"
            ),
            melodyNotes = listOf(
                C4 to 0.44, C4 to 0.44, C4 to 0.32, D4 to 0.20, E4 to 0.48,
                E4 to 0.32, D4 to 0.20, E4 to 0.32, F4 to 0.20, G4 to 0.72,
                C5 to 0.18, C5 to 0.18, C5 to 0.18, G4 to 0.18, G4 to 0.18, G4 to 0.18,
                E4 to 0.18, E4 to 0.18, E4 to 0.18, C4 to 0.18, C4 to 0.18, C4 to 0.18,
                G4 to 0.34, F4 to 0.22, E4 to 0.34, D4 to 0.22, C4 to 0.76
            )
        )
    )

    /**
     * Synthesizes a cheerful music-box style 16-bit mono PCM WAV file from the rhyme's note pairs.
     * Plays natively via Android MediaPlayer completely offline with zero permissions.
     */
    fun synthesizeRhymeMelodyWav(
        notes: List<Pair<Double, Double>>,
        sampleRate: Int = 22050
    ): ByteArray {
        val pcmBuffer = ByteArrayOutputStream()
        for ((freq, durationSec) in notes) {
            val totalSamples = (sampleRate * durationSec).toInt().coerceAtLeast(1)
            val attackSamples = (sampleRate * 0.015).toInt().coerceAtLeast(1)
            val releaseSamples = (sampleRate * 0.06).toInt().coerceAtLeast(1)
            for (i in 0 until totalSamples) {
                val sampleShort: Short = if (freq <= 1.0) {
                    0
                } else {
                    val t = i.toDouble() / sampleRate.toDouble()
                    val attackEnv = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                    val remaining = totalSamples - i
                    val releaseEnv = if (remaining < releaseSamples) remaining.toDouble() / releaseSamples else 1.0
                    val decayEnv = Math.exp(-2.4 * t)
                    val envelope = attackEnv * releaseEnv * (0.45 + 0.55 * decayEnv)
                    // Warm music-box timbre: fundamental + soft 2nd & 3rd harmonics
                    val wave = 0.72 * sin(2.0 * PI * freq * t) +
                        0.20 * sin(2.0 * PI * (freq * 2.0) * t) +
                        0.08 * sin(2.0 * PI * (freq * 3.0) * t)
                    (wave * envelope * 20000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                pcmBuffer.write(sampleShort.toInt() and 0xFF)
                pcmBuffer.write((sampleShort.toInt() shr 8) and 0xFF)
            }
        }

        val pcmData = pcmBuffer.toByteArray()
        val dataSize = pcmData.size
        val chunkSize = 36 + dataSize
        val byteRate = sampleRate * 2 // 16-bit mono

        val wav = ByteArrayOutputStream(44 + dataSize)
        wav.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeIntLE(wav, chunkSize)
        wav.write("WAVE".toByteArray(Charsets.US_ASCII))
        wav.write("fmt ".toByteArray(Charsets.US_ASCII))
        writeIntLE(wav, 16) // PCM subchunk size
        writeShortLE(wav, 1) // AudioFormat = 1 (PCM)
        writeShortLE(wav, 1) // NumChannels = 1 (Mono)
        writeIntLE(wav, sampleRate)
        writeIntLE(wav, byteRate)
        writeShortLE(wav, 2) // BlockAlign
        writeShortLE(wav, 16) // BitsPerSample
        wav.write("data".toByteArray(Charsets.US_ASCII))
        writeIntLE(wav, dataSize)
        wav.write(pcmData)
        return wav.toByteArray()
    }

    private fun writeIntLE(out: ByteArrayOutputStream, value: Int) {
        out.write(value and 0xFF)
        out.write((value shr 8) and 0xFF)
        out.write((value shr 16) and 0xFF)
        out.write((value shr 24) and 0xFF)
    }

    private fun writeShortLE(out: ByteArrayOutputStream, value: Int) {
        out.write(value and 0xFF)
        out.write((value shr 8) and 0xFF)
    }

    // ---- KIDS GAMES DATA ----

    val colorShapeTargets: List<KidsColorShapeTarget> = listOf(
        KidsColorShapeTarget("red_heart", "Red", "Heart", 0xFFEF4444, "❤️"),
        KidsColorShapeTarget("blue_star", "Blue", "Diamond", 0xFF3B82F6, "🔷"),
        KidsColorShapeTarget("yellow_star", "Yellow", "Star", 0xFFFACC15, "⭐"),
        KidsColorShapeTarget("green_circle", "Green", "Circle", 0xFF22C55E, "🟢"),
        KidsColorShapeTarget("purple_circle", "Purple", "Circle", 0xFFA855F7, "🟣"),
        KidsColorShapeTarget("orange_square", "Orange", "Square", 0xFFF97316, "🟧")
    )

    val phonicsItems: List<KidsPhonicsItem> = listOf(
        KidsPhonicsItem("A", "Apple", "🍎", "A is for Apple!"),
        KidsPhonicsItem("B", "Ball", "⚽", "B is for Ball!"),
        KidsPhonicsItem("C", "Cat", "🐱", "C is for Cat!"),
        KidsPhonicsItem("D", "Duck", "🦆", "D is for Duck!"),
        KidsPhonicsItem("E", "Elephant", "🐘", "E is for Elephant!"),
        KidsPhonicsItem("F", "Fish", "🐠", "F is for Fish!"),
        KidsPhonicsItem("G", "Grapes", "🍇", "G is for Grapes!"),
        KidsPhonicsItem("H", "House", "🏠", "H is for House!"),
        KidsPhonicsItem("L", "Lion", "🦁", "L is for Lion!"),
        KidsPhonicsItem("M", "Moon", "🌙", "M is for Moon!"),
        KidsPhonicsItem("R", "Rainbow", "🌈", "R is for Rainbow!"),
        KidsPhonicsItem("S", "Sun", "☀️", "S is for Sun!")
    )

    private val countingThemes = listOf(
        "🍎" to "Apples",
        "🐥" to "Chicks",
        "🦋" to "Butterflies",
        "🍓" to "Strawberries",
        "🐶" to "Puppies",
        "🎈" to "Balloons",
        "🌟" to "Stars",
        "🐸" to "Frogs"
    )

    fun createCountingQuestion(roundSeed: Int): KidsCountingQuestion {
        val (emoji, name) = countingThemes[roundSeed.mod(countingThemes.size)]
        val count = ((roundSeed * 3 + 2) % 8) + 2 // 2..9
        val distractors = mutableSetOf(count)
        var delta = 1
        while (distractors.size < 4) {
            val candidateA = (count + delta).coerceIn(1, 10)
            val candidateB = (count - delta).coerceIn(1, 10)
            distractors.add(candidateA)
            if (distractors.size < 4) distractors.add(candidateB)
            delta++
        }
        return KidsCountingQuestion(
            emoji = emoji,
            itemName = name,
            count = count,
            options = distractors.toList().sorted()
        )
    }

    fun createMemoryDeck(): List<KidsMemoryCard> {
        val pairs = listOf(
            "panda" to ("🐼" to "Panda"),
            "rocket" to ("🚀" to "Rocket"),
            "flower" to ("🌻" to "Flower"),
            "cake" to ("🎂" to "Cake"),
            "turtle" to ("🐢" to "Turtle"),
            "crown" to ("👑" to "Crown")
        )
        var uid = 0
        return pairs.flatMap { (id, visual) ->
            listOf(
                KidsMemoryCard(uid++, id, visual.first, visual.second),
                KidsMemoryCard(uid++, id, visual.first, visual.second)
            )
        }.shuffled()
    }

    // ---- DISCIPLINE & GOOD HABITS DATA ----

    val disciplineHabits: List<DisciplineHabit> = listOf(
        DisciplineHabit(
            id = "wake_early",
            title = "Wake Up on Time",
            emoji = "🌅",
            category = "Morning Routine",
            starPoints = 5,
            tip = "Waking up cheerfully gives you energy for the whole day!"
        ),
        DisciplineHabit(
            id = "brush_teeth",
            title = "Brush Teeth Twice Daily",
            emoji = "🪥",
            category = "Cleanliness",
            starPoints = 5,
            tip = "2 minutes in the morning and 2 minutes before bed keeps teeth sparkling!"
        ),
        DisciplineHabit(
            id = "magic_words",
            title = "Say Please, Sorry & Thank You",
            emoji = "💛",
            category = "Good Manners",
            starPoints = 5,
            tip = "Polite magic words brighten everyone's heart."
        ),
        DisciplineHabit(
            id = "tidy_toys",
            title = "Put Toys & Books Back",
            emoji = "🧸",
            category = "Responsibility",
            starPoints = 5,
            tip = "A tidy room keeps your mind calm and makes toys easy to find!"
        ),
        DisciplineHabit(
            id = "healthy_food",
            title = "Eat Fruits & Finish Veggies",
            emoji = "🥦",
            category = "Healthy Body",
            starPoints = 5,
            tip = "Healthy food powers your brain for learning and playing."
        ),
        DisciplineHabit(
            id = "study_focus",
            title = "Finish Homework Before Play",
            emoji = "📚",
            category = "Study Discipline",
            starPoints = 5,
            tip = "First work, then play — that is the secret of champions!"
        ),
        DisciplineHabit(
            id = "respect_elders",
            title = "Listen & Respect Parents & Teachers",
            emoji = "🙏",
            category = "Respect",
            starPoints = 5,
            tip = "Listening carefully shows maturity, kindness, and respect."
        ),
        DisciplineHabit(
            id = "screen_sleep",
            title = "Turn Off Screens & Sleep Early",
            emoji = "🌙",
            category = "Bedtime Discipline",
            starPoints = 5,
            tip = "Good sleep helps your body grow strong and your memory stay sharp!"
        )
    )

    val disciplineScenarios: List<DisciplineScenario> = listOf(
        DisciplineScenario(
            id = "sc_toys",
            title = "After Playtime Mess",
            emoji = "🧸",
            story = "You finished building a big block castle on the living room floor and now it is dinner time. What should you do?",
            options = listOf(
                "Leave the blocks on the floor for Mom or Dad to clean",
                "Quickly pack the blocks back into the toy box and wash your hands",
                "Hide the blocks under the sofa"
            ),
            correctIndex = 1,
            praiseFeedback = "Awesome discipline! Putting away your own toys and washing hands shows real responsibility.",
            gentleHint = "Remember: responsible kids tidy up their own play area so nobody trips!"
        ),
        DisciplineScenario(
            id = "sc_share",
            title = "Sharing with a Friend",
            emoji = "🤝",
            story = "Your friend comes over and really wants to play with your favorite red car while you are holding it. What is the kind choice?",
            options = listOf(
                "Shout 'No! It is mine!' and run away",
                "Take turns playing together or share another fun car too",
                "Throw the car on the floor"
            ),
            correctIndex = 1,
            praiseFeedback = "Wonderful kindness! Taking turns makes playtime twice as fun for everyone.",
            gentleHint = "Think about how happy you feel when a friend takes turns with you."
        ),
        DisciplineScenario(
            id = "sc_honesty",
            title = "Oops! A Spilled Cup",
            emoji = "🥛",
            story = "You accidentally bumped a cup of water on the table and it spilled. Nobody saw it happen. What should you do?",
            options = listOf(
                "Blame your little brother or sister",
                "Quietly walk away and pretend nothing happened",
                "Tell your parent honestly and help wipe it up with a cloth"
            ),
            correctIndex = 2,
            praiseFeedback = "Brave and honest! Everyone makes mistakes, and telling the truth + helping clean is true discipline.",
            gentleHint = "Being honest and helping fix a mistake always earns trust and respect."
        ),
        DisciplineScenario(
            id = "sc_queue",
            title = "Waiting in the School Line",
            emoji = "🎒",
            story = "At school, everyone is standing in a line to drink water. You feel very thirsty. What is the disciplined thing to do?",
            options = listOf(
                "Push past your classmates to reach the front",
                "Wait patiently in your turn in line",
                "Cut into the middle of the line"
            ),
            correctIndex = 1,
            praiseFeedback = "Great patience! Waiting your turn keeps everyone safe and shows strong self-control.",
            gentleHint = "Lines move fast and stay fair when every child waits their turn calmly."
        ),
        DisciplineScenario(
            id = "sc_screen",
            title = "Cartoon Time Is Over",
            emoji = "⏰",
            story = "Your timer rings — your 20 minutes of tablet cartoons are over, and it is time to study. What should you do?",
            options = listOf(
                "Cry and refuse to give back the tablet",
                "Say 'Okay!', pause the video calmly, and start your study time",
                "Hide in another room with the tablet"
            ),
            correctIndex = 1,
            praiseFeedback = "Super self-discipline! Stopping screens on time keeps your eyes healthy and your mind sharp.",
            gentleHint = "Keeping your promise when the timer rings shows you are growing up strong!"
        ),
        DisciplineScenario(
            id = "sc_teacher",
            title = "When the Teacher Speaks",
            emoji = "👩‍🏫",
            story = "Your teacher is explaining an exciting new science activity, and you suddenly remember a funny joke. What should you do?",
            options = listOf(
                "Interrupt loudly while the teacher is talking",
                "Listen quietly and raise your hand when the teacher finishes",
                "Talk loudly to the friend next to you"
            ),
            correctIndex = 1,
            praiseFeedback = "Respectful listener! Raising your hand and listening attentively helps the whole class learn.",
            gentleHint = "Waiting until the speaker finishes and raising your hand is great classroom etiquette."
        ),
        DisciplineScenario(
            id = "sc_litter",
            title = "Snack Wrapper at the Park",
            emoji = "🌳",
            story = "You just finished eating a biscuit at the park and there is no dustbin right beside your bench. What should you do with the wrapper?",
            options = listOf(
                "Drop it on the grass behind the bench",
                "Hold it or keep it in your pocket until you find a dustbin",
                "Kick it under a tree"
            ),
            correctIndex = 1,
            praiseFeedback = "Earth Hero! Keeping parks clean protects animals, trees, and everyone who visits.",
            gentleHint = "Clean habits protect nature — always throw trash in a dustbin."
        ),
        DisciplineScenario(
            id = "sc_bedtime",
            title = "Sleepy Bedtime Routine",
            emoji = "🌙",
            story = "It is 9:00 PM on a school night and Mom says it is time for bed. What is the smartest habit?",
            options = listOf(
                "Brush teeth, pack your school bag, and climb into bed happily",
                "Ask to stay up for two more hours playing games",
                "Skip brushing teeth and jump straight on the bed"
            ),
            correctIndex = 0,
            praiseFeedback = "Champion routine! Brushing teeth and sleeping early helps you wake up bright and happy.",
            gentleHint = "A calm bedtime routine makes mornings easy and gives your brain superpowers!"
        )
    )
}

class NexoraKidsHabitStorage(context: Context) {
    private val prefs = context.getSharedPreferences("nexora_kids_learning_prefs", Context.MODE_PRIVATE)

    private fun todayKey(): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "habits_done_$dateStr"
    }

    fun loadProgress(): KidsProgressSnapshot {
        val habitsDone = prefs.getStringSet(todayKey(), emptySet())?.toSet() ?: emptySet()
        val scenariosDone = prefs.getStringSet("scenarios_done", emptySet())?.toSet() ?: emptySet()
        val stars = prefs.getInt("total_stars", 0)
        val gamesWon = prefs.getInt("games_won", 0)
        val rhymesPlayed = prefs.getInt("rhymes_played", 0)
        return KidsProgressSnapshot(
            completedHabitIdsToday = habitsDone,
            completedScenarioIds = scenariosDone,
            totalStars = stars,
            gamesWon = gamesWon,
            rhymesPlayed = rhymesPlayed
        )
    }

    fun toggleHabit(habit: DisciplineHabit): KidsProgressSnapshot {
        val current = loadProgress()
        val updated = current.completedHabitIdsToday.toMutableSet()
        val deltaStars = if (updated.contains(habit.id)) {
            updated.remove(habit.id)
            -habit.starPoints
        } else {
            updated.add(habit.id)
            habit.starPoints
        }
        val newStars = (current.totalStars + deltaStars).coerceAtLeast(0)
        prefs.edit()
            .putStringSet(todayKey(), updated)
            .putInt("total_stars", newStars)
            .apply()
        return loadProgress()
    }

    fun recordScenarioCompleted(scenarioId: String, rewardStars: Int = 5): KidsProgressSnapshot {
        val current = loadProgress()
        if (current.completedScenarioIds.contains(scenarioId)) return current
        val updated = current.completedScenarioIds + scenarioId
        prefs.edit()
            .putStringSet("scenarios_done", updated)
            .putInt("total_stars", current.totalStars + rewardStars)
            .apply()
        return loadProgress()
    }

    fun recordGameWin(rewardStars: Int = 5): KidsProgressSnapshot {
        val current = loadProgress()
        prefs.edit()
            .putInt("games_won", current.gamesWon + 1)
            .putInt("total_stars", current.totalStars + rewardStars)
            .apply()
        return loadProgress()
    }

    fun recordRhymePlayed(rewardStars: Int = 2): KidsProgressSnapshot {
        val current = loadProgress()
        prefs.edit()
            .putInt("rhymes_played", current.rhymesPlayed + 1)
            .putInt("total_stars", current.totalStars + rewardStars)
            .apply()
        return loadProgress()
    }
}
