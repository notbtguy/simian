package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCoral
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint
import com.example.ui.theme.SimianViolet
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

enum class GameCategory(val label: String) {
    MATH("Math"),
    PUZZLE("Puzzle"),
    MEMORY("Memory"),
    STRATEGY("Strategy")
}

enum class GameId(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GameCategory,
    val supportsBotDuel: Boolean,
    val countsAsPuzzle: Boolean,
    val isTimedDuel: Boolean
) {
    SPEED_SPRINT(
        "speed_sprint",
        "Speed Sprint",
        "60-sec rapid fire arithmetic",
        GameCategory.MATH,
        supportsBotDuel = true,
        countsAsPuzzle = false,
        isTimedDuel = true
    ),
    MIXED_ABILITY(
        "mixed_ability",
        "Mixed Ability",
        "Ops, roots, percentages & algebra",
        GameCategory.MATH,
        supportsBotDuel = true,
        countsAsPuzzle = false,
        isTimedDuel = true
    ),
    FASTEST_ANSWER(
        "fastest_answer",
        "Fastest Answer",
        "First to buzz wins the round",
        GameCategory.MATH,
        supportsBotDuel = true,
        countsAsPuzzle = false,
        isTimedDuel = false
    ),
    FLASHED_ADDITION(
        "flashed_addition",
        "Flashed Addition",
        "Catch each number & sum them",
        GameCategory.MATH,
        supportsBotDuel = true,
        countsAsPuzzle = false,
        isTimedDuel = false
    ),
    MINI_SUDOKU(
        "mini_sudoku",
        "Mini Sudoku",
        "Classic logic grid, sized by grade",
        GameCategory.PUZZLE,
        supportsBotDuel = false,
        countsAsPuzzle = true,
        isTimedDuel = false
    ),
    CROSS_MATH(
        "cross_math",
        "Cross-Math",
        "Fill cells to solve every line",
        GameCategory.PUZZLE,
        supportsBotDuel = false,
        countsAsPuzzle = true,
        isTimedDuel = false
    ),
    CAGE_ARITHMETIC(
        "cage_arithmetic",
        "Cage Arithmetic",
        "Hit every cage target with no repeats",
        GameCategory.PUZZLE,
        supportsBotDuel = false,
        countsAsPuzzle = true,
        isTimedDuel = false
    ),
    NUMBER_MAZE(
        "number_maze",
        "Number Maze",
        "Chain moves to hit the exact target",
        GameCategory.PUZZLE,
        supportsBotDuel = false,
        countsAsPuzzle = true,
        isTimedDuel = false
    ),
    GRID_PATTERN(
        "grid_pattern",
        "Grid Pattern",
        "Flash matrix recall & speed",
        GameCategory.MEMORY,
        supportsBotDuel = false,
        countsAsPuzzle = true,
        isTimedDuel = false
    ),
    BALL_POSITIONS(
        "ball_positions",
        "Ball Positions",
        "Remember where each color landed",
        GameCategory.MEMORY,
        supportsBotDuel = false,
        countsAsPuzzle = true,
        isTimedDuel = false
    ),
    HEX(
        "hex",
        "Hex",
        "Connect left to right before the bot",
        GameCategory.STRATEGY,
        supportsBotDuel = true,
        countsAsPuzzle = false,
        isTimedDuel = false
    );

    companion object {
        fun fromId(id: String): GameId = entries.firstOrNull { it.id == id } ?: SPEED_SPRINT
    }
}

enum class BotDifficulty(
    val id: String,
    val label: String,
    val botName: String,
    val targetElo: Int,
    val accuracy: Double,
    val minThinkMs: Long,
    val maxThinkMs: Long
) {
    EASY("easy", "Easy", "Sprout", 880, 0.72, 4400L, 7800L),
    MEDIUM("medium", "Medium", "Cipher", 1040, 0.84, 2900L, 5200L),
    HARD("hard", "Hard", "Apex", 1220, 0.93, 1750L, 3300L),
    ADAPTIVE("adaptive", "Adaptive", "Mirror", 1000, 0.82, 2400L, 4800L);

    companion object {
        fun fromId(id: String): BotDifficulty = entries.firstOrNull { it.id == id } ?: ADAPTIVE
    }
}

enum class FocusTrack(val id: String, val label: String, val tagline: String) {
    NUMBERS("numbers", "Numbers", "Fast arithmetic & sprints"),
    PUZZLES("puzzles", "Puzzles", "Sudoku, cages & number mazes"),
    MEMORY("memory", "Memory", "Patterns, grids & tracking"),
    SURPRISE("surprise", "Surprise me", "A crisp mix of everything");

    companion object {
        fun fromId(id: String): FocusTrack = entries.firstOrNull { it.id == id } ?: SURPRISE
    }
}

enum class LeagueTier(
    val label: String,
    val minElo: Int,
    val color: Color
) {
    BRONZE("Bronze", 0, Color(0xFFD98A4E)),
    SILVER("Silver", 950, Color(0xFFCBD5E1)),
    GOLD("Gold", 1080, SimianAmber),
    PLATINUM("Platinum", 1220, SimianCyan),
    DIAMOND("Diamond", 1380, SimianViolet),
    APEX("Apex Simian", 1550, SimianMint);

    companion object {
        fun fromElo(elo: Int): LeagueTier =
            entries.lastOrNull { elo >= it.minElo } ?: BRONZE

        fun nextTier(elo: Int): LeagueTier? {
            val current = fromElo(elo)
            val idx = entries.indexOf(current)
            return entries.getOrNull(idx + 1)
        }
    }
}

data class LocalBotChallenger(
    val name: String,
    val tag: String,
    val elo: Int,
    val avatarIndex: Int,
    val specialty: String,
    val difficulty: BotDifficulty
)

val LocalBotRoster = listOf(
    LocalBotChallenger("Twig", "BOT", 830, 0, "Warmup Sprint", BotDifficulty.EASY),
    LocalBotChallenger("Sprout", "BOT", 895, 1, "Friendly Pace", BotDifficulty.EASY),
    LocalBotChallenger("Pebble", "BOT", 955, 2, "Steady Sums", BotDifficulty.EASY),
    LocalBotChallenger("Nova", "BOT", 1015, 3, "Cross-Math Fan", BotDifficulty.MEDIUM),
    LocalBotChallenger("Cipher", "BOT", 1070, 4, "Mixed Duelist", BotDifficulty.MEDIUM),
    LocalBotChallenger("Pulse", "BOT", 1135, 5, "Fastest Buzz", BotDifficulty.MEDIUM),
    LocalBotChallenger("Prism", "BOT", 1205, 2, "Hex Tactician", BotDifficulty.HARD),
    LocalBotChallenger("Vector", "BOT", 1285, 0, "Cage Master", BotDifficulty.HARD),
    LocalBotChallenger("Apex", "BOT", 1390, 4, "Grand Sprinter", BotDifficulty.HARD),
    LocalBotChallenger("Solstice", "BOT", 1510, 3, "Legend Bot", BotDifficulty.HARD)
)

data class AvatarPreset(
    val id: Int,
    val label: String,
    val color: Color
)

val AvatarPresets = listOf(
    AvatarPreset(0, "Mint Spark", SimianMint),
    AvatarPreset(1, "Sky Bolt", SimianCyan),
    AvatarPreset(2, "Solar Gold", SimianAmber),
    AvatarPreset(3, "Coral Pulse", SimianCoral),
    AvatarPreset(4, "Violet Flux", SimianViolet),
    AvatarPreset(5, "Ocean Glide", SimianCyan)
)

data class DailyQuestItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val current: Int,
    val target: Int,
    val rewardXp: Int
) {
    val isDone: Boolean get() = current >= target
}

data class BrainCardSummary(
    val title: String,
    val speedLabel: String,
    val accuracyPercent: Int,
    val avgMs: Long,
    val note: String
)

object EloCalculator {
    const val STARTING_ELO = 1000
    const val K_FACTOR = 32.0

    /**
     * Standard Elo update with K=32. Used exclusively on bot duels.
     * outcome: 1.0 = win, 0.5 = draw, 0.0 = loss
     */
    fun calculateDelta(playerElo: Int, botElo: Int, outcome: Double): Int {
        val expected = 1.0 / (1.0 + 10.0.pow((botElo - playerElo) / 400.0))
        return (K_FACTOR * (outcome - expected)).roundToInt()
    }
}

object BrainCardGenerator {
    fun create(accuracy: Int, avgSpeedMs: Long, focus: FocusTrack): BrainCardSummary {
        val speedLabel = when {
            avgSpeedMs <= 0L -> "Warming up"
            avgSpeedMs < 1800L -> "Lightning"
            avgSpeedMs < 3000L -> "Quick"
            avgSpeedMs < 4800L -> "Steady"
            else -> "Thoughtful"
        }
        val title = when {
            accuracy >= 90 && avgSpeedMs in 1..2500 -> "Spark Sprinter"
            accuracy >= 90 -> "Precision Sage"
            avgSpeedMs in 1..2200 -> "Rapid Scout"
            focus == FocusTrack.PUZZLES -> "Pattern Explorer"
            focus == FocusTrack.MEMORY -> "Recall Runner"
            accuracy >= 70 -> "Steady Tactician"
            else -> "Curious Challenger"
        }
        val note = "Fun practice card based on your last run — not an IQ or health measure."
        return BrainCardSummary(
            title = title,
            speedLabel = speedLabel,
            accuracyPercent = accuracy.coerceIn(0, 100),
            avgMs = avgSpeedMs,
            note = note
        )
    }
}

object TipGenerator {
    fun tipFor(weakTopics: List<String>, accuracy: Int, avgSpeedMs: Long): String {
        val first = weakTopics.firstOrNull()
        return when (first) {
            "Multiplication" -> "Split tricky products into friendly tens — like 14×6 = (10×6) + (4×6)."
            "Division" -> "Think backward from multiplication facts to spot exact quotients faster."
            "Subtraction" -> "Count up from the smaller number to the next ten, then add the rest."
            "Percentages" -> "Find 10% first by shifting the decimal, then double or halve to build any %."
            "Squares & Roots" -> "Anchor around familiar squares like 12² = 144 and 15² = 225."
            "Fractions" -> "Compare fractions by turning them into quick decimals or common halves."
            "Algebra" -> "Undo the outer operation first to isolate the unknown cleanly."
            "Flashed Sum" -> "Group flashed numbers into pairs that make 10 as they appear."
            "Sudoku Logic" -> "Scan the row, column, and box with the most filled clues before guessing."
            "Memory Grid" -> "Chunk glowing tiles into simple shapes like an L, diagonal, or pair."
            "Hex Path" -> "Build strong two-step bridges instead of placing single stones in a row."
            else -> when {
                accuracy < 70 -> "Slow down by half a second per turn — clean accuracy beats rushed guesses."
                avgSpeedMs > 4200L -> "Trust your first clean estimate, then lock it in to lift your pace."
                else -> "Try bumping one bot tier higher next duel to keep growing your rating."
            }
        }
    }
}

object DateKeys {
    fun todayKey(nowMs: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(nowMs))
    }

    fun yesterdayKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMs
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun twoDaysAgoKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMs
        cal.add(Calendar.DAY_OF_YEAR, -2)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun weekKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMs
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun last7DayKeys(nowMs: Long = System.currentTimeMillis()): List<Pair<String, String>> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMs
        cal.add(Calendar.DAY_OF_YEAR, -6)
        return (0 until 7).map {
            val date = cal.time
            val pair = fmt.format(date) to labelFmt.format(date).take(2)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            pair
        }
    }
}

object PinHasher {
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }

    fun verify(pin: String, salt: String, expectedHash: String): Boolean {
        if (salt.isEmpty() || expectedHash.isEmpty()) return false
        return MessageDigest.isEqual(
            hashPin(pin, salt).toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}
