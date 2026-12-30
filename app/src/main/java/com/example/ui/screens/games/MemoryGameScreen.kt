package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameId
import com.example.engine.MemoryEngine
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCoral
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint
import com.example.util.SoundEffects
import kotlinx.coroutines.delay

@Composable
fun MemoryGameScreen(
    gameId: GameId,
    grade: Int,
    soundEnabled: Boolean,
    onExit: () -> Unit,
    onFinish: (
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        avgSpeedMs: Long,
        durationSeconds: Int,
        weakTopics: List<String>
    ) -> Unit
) {
    BackHandler { onExit() }
    val startMs = remember { System.currentTimeMillis() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text(gameId.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Grade $grade · Solo Memory",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        if (gameId == GameId.BALL_POSITIONS) {
            BallPositionsGame(grade, soundEnabled) { score, ok, total ->
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                onFinish(
                    score, ok, total, (sec * 1000L) / total.coerceAtLeast(1), sec,
                    if (ok < total - 1) listOf("Memory Grid") else emptyList()
                )
            }
        } else {
            GridPatternGame(grade, soundEnabled) { score, ok, total ->
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                onFinish(
                    score, ok, total, (sec * 1000L) / total.coerceAtLeast(1), sec,
                    if (ok < total - 1) listOf("Memory Grid") else emptyList()
                )
            }
        }
    }
}

@Composable
private fun GridPatternGame(
    grade: Int,
    soundEnabled: Boolean,
    onDone: (score: Int, correct: Int, total: Int) -> Unit
) {
    val maxRounds = 5
    var level by remember { mutableIntStateOf(1) }
    var round by remember { mutableStateOf(MemoryEngine.generateGridPattern(grade, 1)) }
    var revealing by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var wrongTap by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var cleared by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Memorize the glowing tiles!") }

    LaunchedEffect(level) {
        revealing = true
        selected = emptySet()
        wrongTap = null
        status = "Memorize the glowing tiles!"
        delay(round.showDurationMs)
        revealing = false
        status = "Tap all ${round.targetCells.size} tiles you saw!"
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("LEVEL $level/$maxRounds", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = SimianCyan))
            Text("SCORE $score", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = SimianMint))
        }
        Text(status, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until round.gridSize) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until round.gridSize) {
                            val idx = r * round.gridSize + c
                            val isLit = revealing && idx in round.targetCells
                            val isPicked = idx in selected
                            val isBad = wrongTap == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isLit -> SimianMint
                                            isBad -> SimianCoral
                                            isPicked -> SimianCyan
                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = !revealing && !isPicked && wrongTap == null) {
                                        if (idx in round.targetCells) {
                                            val updated = selected + idx
                                            selected = updated
                                            SoundEffects.playCorrect(soundEnabled)
                                            if (updated.size == round.targetCells.size) {
                                                score += 25 + level * 5
                                                cleared++
                                                if (level >= maxRounds) {
                                                    SoundEffects.playWin(soundEnabled)
                                                    onDone(score, cleared, maxRounds)
                                                } else {
                                                    level++
                                                    round = MemoryEngine.generateGridPattern(grade, level)
                                                }
                                            }
                                        } else {
                                            wrongTap = idx
                                            SoundEffects.playWrong(soundEnabled)
                                            if (level >= maxRounds) {
                                                onDone(score, cleared, maxRounds)
                                            } else {
                                                status = "Oops — moving to next round!"
                                                level++
                                                round = MemoryEngine.generateGridPattern(grade, level)
                                            }
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BallPositionsGame(
    grade: Int,
    soundEnabled: Boolean,
    onDone: (score: Int, correct: Int, total: Int) -> Unit
) {
    val maxRounds = 5
    var level by remember { mutableIntStateOf(1) }
    var round by remember { mutableStateOf(MemoryEngine.generateBallPositions(grade, 1)) }
    var revealing by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Track where every colored ball sits!") }

    LaunchedEffect(level) {
        revealing = true
        feedback = "Track where every colored ball sits!"
        delay(round.showDurationMs)
        revealing = false
        feedback = "Where was the ${round.promptColor.colorName} ball?"
    }

    val byCell = remember(round) { round.placements.associateBy { it.cellIndex } }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("ROUND $level/$maxRounds", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = SimianAmber))
            Text("SCORE $score", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = SimianMint))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!revealing) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(round.promptColor.color)
                )
            }
            Text(feedback, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until round.gridSize) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until round.gridSize) {
                            val idx = r * round.gridSize + c
                            val ball = byCell[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                    .clickable(enabled = !revealing) {
                                        val hit = idx == round.promptColor.cellIndex
                                        if (hit) {
                                            score += 30
                                            correctCount++
                                            SoundEffects.playCorrect(soundEnabled)
                                        } else {
                                            SoundEffects.playWrong(soundEnabled)
                                        }
                                        if (level >= maxRounds) {
                                            SoundEffects.playWin(soundEnabled)
                                            onDone(score, correctCount, maxRounds)
                                        } else {
                                            level++
                                            round = MemoryEngine.generateBallPositions(grade, level)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (revealing && ball != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.58f)
                                            .clip(CircleShape)
                                            .background(ball.color)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
