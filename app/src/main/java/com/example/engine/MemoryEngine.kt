package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCoral
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint
import com.example.ui.theme.SimianViolet
import kotlin.random.Random

data class GridPatternRound(
    val gridSize: Int,
    val targetCells: Set<Int>,
    val showDurationMs: Long
)

data class BallPlacement(
    val cellIndex: Int,
    val colorName: String,
    val color: Color
)

data class BallPositionsRound(
    val gridSize: Int,
    val placements: List<BallPlacement>,
    val promptColor: BallPlacement,
    val showDurationMs: Long
)

object MemoryEngine {
    private val ballPalette = listOf(
        "Mint" to SimianMint,
        "Cyan" to SimianCyan,
        "Amber" to SimianAmber,
        "Coral" to SimianCoral,
        "Violet" to SimianViolet
    )

    fun generateGridPattern(grade: Int, level: Int, random: Random = Random.Default): GridPatternRound {
        val gridSize = when {
            level <= 2 -> 3
            level <= 5 -> 4
            else -> 5
        }
        val maxTiles = gridSize * gridSize
        val baseCount = if (grade <= 5) 3 else 4
        val tileCount = (baseCount + level - 1).coerceAtMost(maxTiles - 3)
        val targets = (0 until maxTiles).shuffled(random).take(tileCount).toSet()
        val duration = (1500L + tileCount * 160L - level * 80L).coerceIn(1100L, 2600L)
        return GridPatternRound(
            gridSize = gridSize,
            targetCells = targets,
            showDurationMs = duration
        )
    }

    fun generateBallPositions(grade: Int, level: Int, random: Random = Random.Default): BallPositionsRound {
        val gridSize = if (level <= 3) 3 else 4
        val maxCells = gridSize * gridSize
        val ballCount = (when {
            grade <= 5 -> 2
            grade <= 8 -> 3
            else -> 3
        } + (level - 1) / 2).coerceIn(2, ballPalette.size)

        val indices = (0 until maxCells).shuffled(random).take(ballCount)
        val colors = ballPalette.shuffled(random).take(ballCount)
        val placements = indices.mapIndexed { idx, cellIdx ->
            BallPlacement(cellIdx, colors[idx].first, colors[idx].second)
        }
        val prompt = placements[random.nextInt(placements.size)]
        val duration = (2200L + ballCount * 350L - level * 120L).coerceIn(1600L, 3800L)
        return BallPositionsRound(
            gridSize = gridSize,
            placements = placements,
            promptColor = prompt,
            showDurationMs = duration
        )
    }
}
