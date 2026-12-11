package com.example.kids

import android.content.Context

enum class OnlineGameCategory(val displayName: String, val emoji: String) {
    ALL("All (50)", "🎮"),
    ARCADE_REFLEX("Arcade & Reflex", "⚡"),
    BOARD_STRATEGY("Board & Strategy", "♟️"),
    WORD_TRIVIA("Word & Trivia", "🔤"),
    MATH_LOGIC("Math & Logic", "🧮"),
    MEMORY_MATCH("Memory & Match", "🧠"),
    KIDS_LEARNING("Kids Learning", "🌈"),
    SPORTS_FUN("Sports & Fun", "⚽")
}

enum class OnlineGameEngineType {
    WHACK_GRID,
    REACTION_LIGHT,
    TIC_TAC_TOE,
    LIGHTS_OUT,
    SLIDE_PUZZLE,
    MERGE_2048,
    MEMORY_PAIR,
    SIMON_ECHO,
    SAFE_SWEEPER,
    RPS_OR_PENALTY,
    HIGH_LOW,
    STROOP_COLOR,
    SPEED_MATH,
    WORD_SCRAMBLE,
    TRIVIA_QUIZ,
    COUNTING_SAFARI,
    PHONICS_MATCH
}

data class OnlineGameSpec(
    val id: String,
    val title: String,
    val emoji: String,
    val category: OnlineGameCategory,
    val engine: OnlineGameEngineType,
    val description: String,
    val variantKey: String = "default",
    val accentHex: Long = 0xFF38BDF8
)

data class ArcadeTriviaItem(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

object NexoraOnlineGamesCatalog {

    val games: List<OnlineGameSpec> = listOf(
        // 1. Arcade & Reflex (10)
        OnlineGameSpec("neon_snake", "Neon Cyber Snake", "🐍", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Tap glowing cyber orbs rapidly to build combo chains.", "snake", 0xFF22D3EE),
        OnlineGameSpec("whack_bot", "Whack-a-Bot Blitz", "🤖", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Tap popping robots before they vanish.", "bot", 0xFF38BDF8),
        OnlineGameSpec("meteor_catch", "Meteor Star Catcher", "☄️", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Catch falling cosmic stars across the grid.", "meteor", 0xFF60A5FA),
        OnlineGameSpec("bubble_pop", "Bubble Pop Rush", "🫧", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Burst shimmering bubbles fast for high scores.", "bubble", 0xFF818CF8),
        OnlineGameSpec("fruit_catch", "Fruit Basket Rush", "🍎", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Tap ripe fruits popping up in the orchard.", "fruit", 0xFFFB7185),
        OnlineGameSpec("laser_target", "Laser Target Sniper", "🎯", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Hit flashing laser bullseyes with sharp reflexes.", "target", 0xFFF43F5E),
        OnlineGameSpec("f1_reaction", "F1 Light Reaction", "⚡", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.REACTION_LIGHT, "Wait for green and tap in under 250ms.", "f1", 0xFF10B981),
        OnlineGameSpec("space_miner", "Asteroid Gem Miner", "💎", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Mine sparkling crystals drifting across deep space.", "gem", 0xFFA855F7),
        OnlineGameSpec("bug_squish", "Code Bug Squasher", "🐛", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Squash pesky software bugs in production.", "bug", 0xFFF59E0B),
        OnlineGameSpec("coin_rain", "Golden Coin Rain", "🪙", OnlineGameCategory.ARCADE_REFLEX, OnlineGameEngineType.WHACK_GRID, "Collect flashing gold coins to build streaks.", "coin", 0xFFFBBF24),

        // 2. Board & Strategy (8)
        OnlineGameSpec("tic_tac_toe", "Tic-Tac-Toe AI Duel", "❌", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.TIC_TAC_TOE, "Beat NEXORA AI on a classic 3x3 strategy grid.", "classic", 0xFF38BDF8),
        OnlineGameSpec("lights_out", "Lights Out Matrix", "💡", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.LIGHTS_OUT, "Toggle neighbor tiles to switch every light off.", "matrix", 0xFFFACC15),
        OnlineGameSpec("slide_puzzle", "Sliding Tile 8-Puzzle", "🔢", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.SLIDE_PUZZLE, "Slide numbered tiles into order 1 through 8.", "slide8", 0xFF60A5FA),
        OnlineGameSpec("neon_2048", "Merge Powers 2048", "🟪", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.MERGE_2048, "Slide and merge matching powers of 2.", "2048", 0xFFA855F7),
        OnlineGameSpec("rps_cup", "Rock Paper Scissors Cup", "✊", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.RPS_OR_PENALTY, "Classic tournament duel against adaptive AI.", "rps", 0xFFFB7185),
        OnlineGameSpec("higher_lower", "Higher or Lower Deck", "🃏", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.HIGH_LOW, "Predict if the next card (1–13) is higher or lower.", "cards", 0xFF2DD4BF),
        OnlineGameSpec("safe_sweeper", "Safe Tile Sweeper", "🚩", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.SAFE_SWEEPER, "Uncover safe neon squares and dodge hidden mines.", "mines", 0xFF34D399),
        OnlineGameSpec("quantum_grid", "Quantum 3-in-a-Row", "🔵", OnlineGameCategory.BOARD_STRATEGY, OnlineGameEngineType.TIC_TAC_TOE, "Futuristic tactical grid showdown vs AI.", "quantum", 0xFF818CF8),

        // 3. Word & Trivia (10)
        OnlineGameSpec("word_scramble", "Word Scramble Blitz", "🔤", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.WORD_SCRAMBLE, "Unscramble shuffled English & tech words.", "tech", 0xFF38BDF8),
        OnlineGameSpec("science_trivia", "STEM Science Trivia", "🔬", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.TRIVIA_QUIZ, "Physics, chemistry, and biology rapid quiz.", "science", 0xFF34D399),
        OnlineGameSpec("world_capitals", "World Capitals Quiz", "🌍", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.TRIVIA_QUIZ, "Match nations around the globe to their capitals.", "geo", 0xFF60A5FA),
        OnlineGameSpec("space_trivia", "Cosmos Explorer Quiz", "🚀", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.TRIVIA_QUIZ, "Planets, galaxies, black holes, and rockets.", "space", 0xFFA855F7),
        OnlineGameSpec("coding_trivia", "Coding IQ Challenge", "💻", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.TRIVIA_QUIZ, "Algorithms, Python, Kotlin, and web trivia.", "code", 0xFF22D3EE),
        OnlineGameSpec("sports_trivia", "World Sports Trivia", "🏆", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.TRIVIA_QUIZ, "Cricket, football, basketball, and chess facts.", "sports", 0xFFF59E0B),
        OnlineGameSpec("animal_anagrams", "Animal Anagrams", "🦁", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.WORD_SCRAMBLE, "Unscramble wild animal names quickly.", "animals", 0xFFFBBF24),
        OnlineGameSpec("emoji_charades", "Emoji Guess Master", "🎬", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.TRIVIA_QUIZ, "Decode fun emoji clues into movies & phrases.", "emoji", 0xFFF472B6),
        OnlineGameSpec("spelling_hero", "Spelling Bee Sprint", "🐝", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.WORD_SCRAMBLE, "Rebuild scrambled vocabulary words accurately.", "spelling", 0xFFFACC15),
        OnlineGameSpec("history_quest", "History Timeline Quiz", "🏛️", OnlineGameCategory.WORD_TRIVIA, OnlineGameEngineType.TRIVIA_QUIZ, "World inventions, explorers, and civilizations.", "history", 0xFFFB7185),

        // 4. Math & Logic (8)
        OnlineGameSpec("speed_math", "Speed Math Dash", "➕", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.SPEED_MATH, "Solve rapid addition & arithmetic equations.", "add", 0xFF38BDF8),
        OnlineGameSpec("times_ninja", "Times Table Ninja", "✖️", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.SPEED_MATH, "Lightning-fast multiplication drills.", "mul", 0xFFA855F7),
        OnlineGameSpec("number_seq", "IQ Number Sequences", "📈", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.SPEED_MATH, "Find the hidden rule and predict the next number.", "seq", 0xFF2DD4BF),
        OnlineGameSpec("binary_bits", "Binary Byte Decoder", "0️⃣", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.SPEED_MATH, "Convert 4-bit binary numbers into decimal.", "bin", 0xFF22D3EE),
        OnlineGameSpec("mental_sub", "Mental Subtraction Pro", "➖", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.SPEED_MATH, "Sharpen mental speed with rapid subtractions.", "sub", 0xFF60A5FA),
        OnlineGameSpec("square_master", "Perfect Squares Drill", "²", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.SPEED_MATH, "Compute squares from 2² up to 15² instantly.", "sq", 0xFF818CF8),
        OnlineGameSpec("odd_one_out", "Logic Odd-One-Out", "🧩", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.TRIVIA_QUIZ, "Spot the item that breaks the logic pattern.", "logic", 0xFF34D399),
        OnlineGameSpec("percent_rush", "Quick Percent Solver", "💯", OnlineGameCategory.MATH_LOGIC, OnlineGameEngineType.SPEED_MATH, "Compute everyday percentages in seconds.", "pct", 0xFFF59E0B),

        // 5. Memory & Match (6)
        OnlineGameSpec("memory_flip", "Memory Pair Flip", "🧠", OnlineGameCategory.MEMORY_MATCH, OnlineGameEngineType.MEMORY_PAIR, "Flip tiles and match all 6 emoji pairs.", "classic", 0xFFF59E0B),
        OnlineGameSpec("simon_echo", "Neon Simon Sequence", "🎵", OnlineGameCategory.MEMORY_MATCH, OnlineGameEngineType.SIMON_ECHO, "Repeat growing color & number patterns.", "simon", 0xFFA855F7),
        OnlineGameSpec("stroop_reflex", "Color Stroop Reflex", "🎨", OnlineGameCategory.MEMORY_MATCH, OnlineGameEngineType.STROOP_COLOR, "Tap the INK color, not the word written!", "stroop", 0xFFEC4899),
        OnlineGameSpec("twin_finder", "Emoji Twin Finder", "✨", OnlineGameCategory.MEMORY_MATCH, OnlineGameEngineType.MEMORY_PAIR, "Boost visual memory matching cosmic twins.", "twins", 0xFF38BDF8),
        OnlineGameSpec("digit_span", "Digit Span Recall", "🔐", OnlineGameCategory.MEMORY_MATCH, OnlineGameEngineType.SIMON_ECHO, "Memorize expanding numeric grid sequences.", "digits", 0xFF2DD4BF),
        OnlineGameSpec("pulse_tap", "Instant Pulse Reflex", "🟢", OnlineGameCategory.MEMORY_MATCH, OnlineGameEngineType.REACTION_LIGHT, "Test your millisecond visual response time.", "pulse", 0xFF34D399),

        // 6. Kids Learning (4)
        OnlineGameSpec("kids_color_pop", "Color & Shape Pop", "🌈", OnlineGameCategory.KIDS_LEARNING, OnlineGameEngineType.STROOP_COLOR, "Cheerful color recognition game for kids.", "kids", 0xFFF472B6),
        OnlineGameSpec("kids_counting", "Counting Safari", "🐥", OnlineGameCategory.KIDS_LEARNING, OnlineGameEngineType.COUNTING_SAFARI, "Count cute animals and tap the right number.", "safari", 0xFF38BDF8),
        OnlineGameSpec("kids_phonics", "ABC Phonics Match", "🍎", OnlineGameCategory.KIDS_LEARNING, OnlineGameEngineType.PHONICS_MATCH, "Match letters A–Z with fun everyday pictures.", "abc", 0xFF34D399),
        OnlineGameSpec("kids_habits", "Good Habits Hero", "🌟", OnlineGameCategory.KIDS_LEARNING, OnlineGameEngineType.TRIVIA_QUIZ, "Pick kind, honest, and disciplined choices.", "discipline", 0xFFFBBF24),

        // 7. Sports & Fun (4)
        OnlineGameSpec("penalty_kick", "Penalty Kick Shootout", "⚽", OnlineGameCategory.SPORTS_FUN, OnlineGameEngineType.RPS_OR_PENALTY, "Aim Left, Center, or Right to beat the goalie!", "penalty", 0xFF22C55E),
        OnlineGameSpec("basketball_shot", "Basketball Free Throw", "🏀", OnlineGameCategory.SPORTS_FUN, OnlineGameEngineType.RPS_OR_PENALTY, "Choose your arc angle to sink clean swishes.", "hoops", 0xFFF97316),
        OnlineGameSpec("cricket_over", "Super Over Cricket", "🏏", OnlineGameCategory.SPORTS_FUN, OnlineGameEngineType.RPS_OR_PENALTY, "Time your batting shot vs the AI bowler!", "cricket", 0xFF3B82F6),
        OnlineGameSpec("lucky_dice", "Lucky Dice High-Low", "🎲", OnlineGameCategory.SPORTS_FUN, OnlineGameEngineType.HIGH_LOW, "Predict high or low rolls to stack combo points.", "dice", 0xFFA855F7)
    )

    fun filterGames(query: String, category: OnlineGameCategory): List<OnlineGameSpec> {
        val q = query.trim().lowercase()
        return games.filter { spec ->
            val catOk = category == OnlineGameCategory.ALL || spec.category == category
            if (!catOk) return@filter false
            if (q.isEmpty()) return@filter true
            spec.title.lowercase().contains(q) ||
                spec.description.lowercase().contains(q) ||
                spec.category.displayName.lowercase().contains(q)
        }
    }

    fun triviaBank(topic: String): List<ArcadeTriviaItem> = when (topic) {
        "science" -> listOf(
            ArcadeTriviaItem("What is the chemical symbol for Gold?", listOf("Au", "Ag", "Gd"), 0),
            ArcadeTriviaItem("Which planet has the most prominent ring system?", listOf("Saturn", "Mars", "Venus"), 0),
            ArcadeTriviaItem("Which organelle generates ATP in eukaryotic cells?", listOf("Mitochondria", "Ribosome", "Golgi Body"), 0),
            ArcadeTriviaItem("What is the SI unit of electrical resistance?", listOf("Ohm (Ω)", "Volt (V)", "Watt (W)"), 0)
        )
        "geo" -> listOf(
            ArcadeTriviaItem("What is the capital city of Japan?", listOf("Tokyo", "Osaka", "Kyoto"), 0),
            ArcadeTriviaItem("What is the capital city of Australia?", listOf("Canberra", "Sydney", "Melbourne"), 0),
            ArcadeTriviaItem("Which is the largest ocean on Earth?", listOf("Pacific Ocean", "Atlantic Ocean", "Indian Ocean"), 0),
            ArcadeTriviaItem("Which continent has the most countries?", listOf("Africa", "Asia", "Europe"), 0)
        )
        "space" -> listOf(
            ArcadeTriviaItem("Which planet is closest to the Sun?", listOf("Mercury", "Venus", "Earth"), 0),
            ArcadeTriviaItem("What is the largest planet in our Solar System?", listOf("Jupiter", "Saturn", "Neptune"), 0),
            ArcadeTriviaItem("Which galaxy is home to our Solar System?", listOf("Milky Way", "Andromeda", "Whirlpool"), 0)
        )
        "code" -> listOf(
            ArcadeTriviaItem("What is the time complexity of Binary Search?", listOf("O(log n)", "O(n²)", "O(n log n)"), 0),
            ArcadeTriviaItem("Which keyword defines a function in Kotlin?", listOf("fun", "def", "proc"), 0),
            ArcadeTriviaItem("What does HTTP stand for?", listOf("HyperText Transfer Protocol", "High Tech Text Path", "Host Terminal Transfer"), 0)
        )
        "sports" -> listOf(
            ArcadeTriviaItem("How many players are on the field per cricket team?", listOf("11", "9", "12"), 0),
            ArcadeTriviaItem("How many points is a shot behind the basketball arc worth?", listOf("3", "2", "4"), 0),
            ArcadeTriviaItem("Which chess piece moves in an L-shape?", listOf("Knight", "Bishop", "Rook"), 0)
        )
        "emoji" -> listOf(
            ArcadeTriviaItem("🚀🌕👨‍🚀 represents which historic moment?", listOf("Moon Landing", "Deep Sea Dive", "Mountain Climb"), 0),
            ArcadeTriviaItem("⚡👓🧙 represents which famous story?", listOf("Harry Potter", "Spider-Man", "Treasure Island"), 0),
            ArcadeTriviaItem("🦁👑🌍 represents which classic film?", listOf("The Lion King", "Finding Nemo", "Frozen"), 0)
        )
        "history" -> listOf(
            ArcadeTriviaItem("Who invented the World Wide Web in 1989?", listOf("Tim Berners-Lee", "Nikola Tesla", "Alan Turing"), 0),
            ArcadeTriviaItem("Who was the first person to walk on the Moon?", listOf("Neil Armstrong", "Buzz Aldrin", "Yuri Gagarin"), 0),
            ArcadeTriviaItem("Which ancient wonder was located in Giza, Egypt?", listOf("Great Pyramid", "Hanging Gardens", "Colossus"), 0)
        )
        "logic" -> listOf(
            ArcadeTriviaItem("Odd one out: 2, 4, 6, 9, 10", listOf("9", "4", "10"), 0),
            ArcadeTriviaItem("Odd one out: Apple, Banana, Carrot, Mango", listOf("Carrot", "Apple", "Banana"), 0),
            ArcadeTriviaItem("Odd one out: Circle, Triangle, Cube, Square", listOf("Cube", "Circle", "Square"), 0)
        )
        "discipline" -> listOf(
            ArcadeTriviaItem("After playtime, what is the disciplined choice?", listOf("Tidy toys back neatly", "Leave them on the floor", "Hide them"), 0),
            ArcadeTriviaItem("When your study timer rings, what should you do?", listOf("Pause screens calmly & focus", "Ignore the timer", "Shout loudly"), 0),
            ArcadeTriviaItem("If you accidentally spill water, what is best?", listOf("Tell honestly & help wipe it", "Blame someone else", "Walk away"), 0)
        )
        else -> listOf(
            ArcadeTriviaItem("What is the boiling point of water at sea level?", listOf("100°C", "50°C", "212°C"), 0),
            ArcadeTriviaItem("How many degrees are in a triangle?", listOf("180°", "90°", "360°"), 0)
        )
    }

    fun scrambleWords(variant: String): List<String> = when (variant) {
        "animals" -> listOf("TIGER", "DOLPHIN", "PENGUIN", "GIRAFFE", "PANDA", "ELEPHANT", "FALCON", "KOALA")
        "spelling" -> listOf("GALAXY", "KINDNESS", "DISCIPLINE", "SCIENCE", "PLANET", "ENERGY", "COMPASS", "WONDER")
        else -> listOf("PYTHON", "KOTLIN", "QUANTUM", "ROCKET", "MATRIX", "NEURAL", "ORBIT", "NEXORA")
    }
}

class NexoraOnlineGamesScoreStore(context: Context) {
    private val prefs = context.getSharedPreferences("nexora_online_games_scores", Context.MODE_PRIVATE)

    fun getBestScore(gameId: String): Int = prefs.getInt("best_$gameId", 0)

    fun recordScore(gameId: String, score: Int): Int {
        val current = getBestScore(gameId)
        val best = maxOf(current, score)
        if (best > current) {
            prefs.edit().putInt("best_$gameId", best).apply()
        }
        return best
    }

    fun getAllBestScores(): Map<String, Int> {
        return NexoraOnlineGamesCatalog.games.associate { it.id to getBestScore(it.id) }
    }
}
