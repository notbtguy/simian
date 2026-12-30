package com.example.engine

import com.example.data.GameId
import kotlin.math.abs
import kotlin.random.Random

data class MathQuestion(
    val prompt: String,
    val answer: Int,
    val options: List<Int>,
    val topic: String,
    val flashSequence: List<Int> = emptyList(),
    val flashIntervalMs: Long = 650L
)

object MathEngine {
    fun generateQuestion(
        gameId: GameId,
        grade: Int,
        roundIndex: Int = 0,
        random: Random = Random.Default
    ): MathQuestion {
        val g = grade.coerceIn(4, 12)
        return when (gameId) {
            GameId.FLASHED_ADDITION -> generateFlashedAddition(g, roundIndex, random)
            GameId.MIXED_ABILITY -> generateMixedAbility(g, random)
            GameId.FASTEST_ANSWER -> generateFastestAnswer(g, random)
            else -> generateSpeedSprint(g, random)
        }
    }

    private fun generateSpeedSprint(grade: Int, random: Random): MathQuestion {
        val opRoll = random.nextInt(100)
        return when {
            grade <= 5 -> when {
                opRoll < 38 -> addQuestion(6..45, 5..39, random)
                opRoll < 70 -> subQuestion(15..65, 4..30, random)
                opRoll < 90 -> mulQuestion(2..10, 2..9, random)
                else -> divQuestion(2..9, 2..9, random)
            }
            grade <= 8 -> when {
                opRoll < 28 -> addQuestion(18..98, 12..89, random)
                opRoll < 52 -> subQuestion(35..140, 12..68, random)
                opRoll < 80 -> mulQuestion(3..14, 3..12, random)
                else -> divQuestion(3..12, 3..14, random)
            }
            else -> when {
                opRoll < 22 -> addQuestion(45..260, 28..195, random)
                opRoll < 44 -> subQuestion(85..340, 24..175, random)
                opRoll < 74 -> mulQuestion(6..19, 4..15, random)
                else -> divQuestion(4..15, 6..19, random)
            }
        }
    }

    private fun generateMixedAbility(grade: Int, random: Random): MathQuestion {
        val roll = random.nextInt(100)
        return when {
            grade <= 5 -> when {
                roll < 25 -> addQuestion(10..55, 8..45, random)
                roll < 48 -> subQuestion(25..80, 7..35, random)
                roll < 68 -> mulQuestion(2..12, 2..10, random)
                roll < 84 -> divQuestion(2..10, 2..11, random)
                else -> fractionHalfQuestion(grade, random)
            }
            grade <= 8 -> when {
                roll < 22 -> mulQuestion(4..15, 4..12, random)
                roll < 40 -> divQuestion(3..12, 4..15, random)
                roll < 58 -> squareOrRootQuestion(grade, random)
                roll < 78 -> percentageQuestion(grade, random)
                else -> algebraQuestion(grade, random)
            }
            else -> when {
                roll < 20 -> mulQuestion(7..22, 5..16, random)
                roll < 40 -> squareOrRootQuestion(grade, random)
                roll < 62 -> percentageQuestion(grade, random)
                roll < 82 -> algebraQuestion(grade, random)
                else -> fractionHalfQuestion(grade, random)
            }
        }
    }

    private fun generateFastestAnswer(grade: Int, random: Random): MathQuestion {
        val roll = random.nextInt(100)
        return when {
            roll < 35 -> addQuestion(
                if (grade <= 5) 5..35 else 15..95,
                if (grade <= 5) 4..28 else 12..85,
                random
            )
            roll < 62 -> subQuestion(
                if (grade <= 5) 18..58 else 45..150,
                if (grade <= 5) 5..25 else 15..75,
                random
            )
            roll < 85 -> mulQuestion(
                if (grade <= 5) 2..9 else 4..13,
                if (grade <= 5) 2..8 else 3..12,
                random
            )
            else -> divQuestion(
                if (grade <= 5) 2..8 else 3..12,
                if (grade <= 5) 2..9 else 3..14,
                random
            )
        }
    }

    private fun generateFlashedAddition(grade: Int, roundIndex: Int, random: Random): MathQuestion {
        val count = (when {
            grade <= 5 -> 3
            grade <= 8 -> 4
            else -> 5
        } + (roundIndex / 3)).coerceAtMost(7)
        val range = when {
            grade <= 5 -> 2..12
            grade <= 8 -> 3..19
            else -> 5..29
        }
        val seq = List(count) { random.nextInt(range.first, range.last + 1) }
        val sum = seq.sum()
        val interval = when {
            grade <= 5 -> 780L
            grade <= 8 -> 620L
            else -> 500L
        }
        return MathQuestion(
            prompt = "Sum all $count flashed numbers",
            answer = sum,
            options = makeOptions(sum, random, spread = maxOf(4, sum / 6)),
            topic = "Flashed Sum",
            flashSequence = seq,
            flashIntervalMs = interval
        )
    }

    private fun addQuestion(r1: IntRange, r2: IntRange, random: Random): MathQuestion {
        val a = random.nextInt(r1.first, r1.last + 1)
        val b = random.nextInt(r2.first, r2.last + 1)
        val ans = a + b
        return MathQuestion("$a + $b", ans, makeOptions(ans, random), "Addition")
    }

    private fun subQuestion(r1: IntRange, r2: IntRange, random: Random): MathQuestion {
        val rawA = random.nextInt(r1.first, r1.last + 1)
        val rawB = random.nextInt(r2.first, r2.last + 1)
        val a = maxOf(rawA, rawB)
        val b = minOf(rawA, rawB)
        val ans = a - b
        return MathQuestion("$a − $b", ans, makeOptions(ans, random), "Subtraction")
    }

    private fun mulQuestion(r1: IntRange, r2: IntRange, random: Random): MathQuestion {
        val a = random.nextInt(r1.first, r1.last + 1)
        val b = random.nextInt(r2.first, r2.last + 1)
        val ans = a * b
        return MathQuestion("$a × $b", ans, makeOptions(ans, random, spread = maxOf(3, a)), "Multiplication")
    }

    private fun divQuestion(r1: IntRange, r2: IntRange, random: Random): MathQuestion {
        val divisor = random.nextInt(r1.first, r1.last + 1)
        val quotient = random.nextInt(r2.first, r2.last + 1)
        val dividend = divisor * quotient
        return MathQuestion("$dividend ÷ $divisor", quotient, makeOptions(quotient, random, spread = 4), "Division")
    }

    private fun squareOrRootQuestion(grade: Int, random: Random): MathQuestion {
        val maxBase = if (grade <= 8) 15 else 22
        val base = random.nextInt(4, maxBase + 1)
        return if (random.nextBoolean()) {
            val ans = base * base
            MathQuestion("$base²", ans, makeOptions(ans, random, spread = maxOf(5, base)), "Squares & Roots")
        } else {
            val sq = base * base
            MathQuestion("√$sq", base, makeOptions(base, random, spread = 4), "Squares & Roots")
        }
    }

    private fun percentageQuestion(grade: Int, random: Random): MathQuestion {
        val percents = if (grade <= 8) listOf(10, 20, 25, 50, 75) else listOf(10, 15, 20, 25, 30, 40, 60, 75)
        val pct = percents[random.nextInt(percents.size)]
        val base = when (pct) {
            15 -> listOf(40, 60, 80, 120, 160, 200)[random.nextInt(6)]
            25, 75 -> listOf(24, 36, 48, 60, 80, 120, 160)[random.nextInt(7)]
            else -> listOf(30, 40, 50, 60, 80, 90, 120, 140, 200)[random.nextInt(9)]
        }
        val ans = (base * pct) / 100
        return MathQuestion("$pct% of $base", ans, makeOptions(ans, random, spread = maxOf(4, ans / 4)), "Percentages")
    }

    private fun algebraQuestion(grade: Int, random: Random): MathQuestion {
        val x = random.nextInt(2, if (grade <= 8) 13 else 18)
        val m = random.nextInt(2, if (grade <= 8) 6 else 9)
        val b = random.nextInt(2, 16)
        val total = m * x + b
        return MathQuestion(
            prompt = "${m}x + $b = $total,  x = ?",
            answer = x,
            options = makeOptions(x, random, spread = 4),
            topic = "Algebra"
        )
    }

    private fun fractionHalfQuestion(grade: Int, random: Random): MathQuestion {
        val pairs = if (grade <= 5) {
            listOf(Triple(1, 2, 12), Triple(1, 4, 16), Triple(3, 4, 12), Triple(1, 3, 18), Triple(2, 3, 15))
        } else {
            listOf(Triple(3, 4, 28), Triple(2, 5, 35), Triple(3, 5, 45), Triple(5, 6, 36), Triple(3, 8, 40))
        }
        val (num, den, whole) = pairs[random.nextInt(pairs.size)]
        val ans = (whole * num) / den
        return MathQuestion("$num/$den of $whole", ans, makeOptions(ans, random, spread = 4), "Fractions")
    }

    private fun makeOptions(answer: Int, random: Random, spread: Int = 6): List<Int> {
        val set = linkedSetOf(answer)
        val safeSpread = spread.coerceAtLeast(3)
        var attempts = 0
        while (set.size < 4 && attempts < 40) {
            attempts++
            val delta = when {
                attempts % 3 == 0 -> listOf(-10, 10, -2, 2, -1, 1)[random.nextInt(6)]
                else -> {
                    val raw = random.nextInt(-safeSpread, safeSpread + 1)
                    if (raw == 0) 2 else raw
                }
            }
            val candidate = answer + delta
            if (candidate >= 0 || answer < 0) {
                if (abs(candidate - answer) <= safeSpread * 3) {
                    set.add(candidate)
                }
            }
        }
        var fallback = 1
        while (set.size < 4) {
            set.add(answer + fallback)
            fallback++
        }
        return set.toList().shuffled(random)
    }
}
