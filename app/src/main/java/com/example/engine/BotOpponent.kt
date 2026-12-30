package com.example.engine

import com.example.data.BotDifficulty
import kotlin.random.Random

/**
 * Simulates human-like bot timing and occasional mistakes.
 * Adaptive mode mirrors the player's recent response speed and accuracy.
 */
object BotOpponent {
    data class BotDecision(
        val thinkTimeMs: Long,
        val isCorrect: Boolean
    )

    fun decide(
        difficulty: BotDifficulty,
        playerAvgMs: Long = 2800L,
        playerAccuracy: Double = 0.82,
        random: Random = Random.Default
    ): BotDecision {
        return when (difficulty) {
            BotDifficulty.ADAPTIVE -> {
                val baseMs = playerAvgMs.coerceIn(1400L, 6200L)
                val jitter = random.nextLong(-550L, 750L)
                val targetAcc = (playerAccuracy + random.nextDouble(-0.08, 0.08)).coerceIn(0.62, 0.94)
                BotDecision(
                    thinkTimeMs = (baseMs + jitter).coerceIn(1200L, 7200L),
                    isCorrect = random.nextDouble() < targetAcc
                )
            }
            else -> {
                val think = random.nextLong(difficulty.minThinkMs, difficulty.maxThinkMs)
                BotDecision(
                    thinkTimeMs = think,
                    isCorrect = random.nextDouble() < difficulty.accuracy
                )
            }
        }
    }
}
