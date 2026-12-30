package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BotDifficulty
import com.example.engine.HexEngine
import com.example.ui.components.BotChip
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianMint
import com.example.util.SoundEffects
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun HexGameScreen(
    grade: Int,
    botDifficulty: BotDifficulty,
    soundEnabled: Boolean,
    onExit: () -> Unit,
    onFinish: (
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        avgSpeedMs: Long,
        durationSeconds: Int,
        botScore: Int,
        weakTopics: List<String>
    ) -> Unit
) {
    BackHandler { onExit() }
    val size = if (grade >= 8) 6 else 5
    var board by remember(size) { mutableStateOf(List(size) { List(size) { HexEngine.EMPTY } }) }
    var isPlayerTurn by remember { mutableStateOf(true) }
    var movesCount by remember { mutableIntStateOf(0) }
    var winner by remember { mutableIntStateOf(HexEngine.EMPTY) }
    val startMs = remember { System.currentTimeMillis() }

    // Bot turn coroutine
    LaunchedEffect(isPlayerTurn, winner) {
        if (!isPlayerTurn && winner == HexEngine.EMPTY) {
            delay(480L)
            val (br, bc) = HexEngine.chooseBotMove(board, botDifficulty)
            val next = HexEngine.copyWith(board, br, bc, HexEngine.BOT)
            board = next
            SoundEffects.playTick(soundEnabled)
            val w = HexEngine.checkWinner(next)
            if (w != HexEngine.EMPTY) {
                winner = w
                delay(550L)
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                onFinish(40, 0, 1, (sec * 1000L) / movesCount.coerceAtLeast(1), sec, 100, listOf("Hex Path"))
            } else {
                isPlayerTurn = true
            }
        }
    }

    val emptyHexColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val borderColor = MaterialTheme.colorScheme.outline
    val playedBorderColor = MaterialTheme.colorScheme.background.copy(alpha = 0.65f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onExit) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Hex Strategy", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${size}×$size · vs ${botDifficulty.botName}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
            BotChip()
        }

        Spacer(Modifier.height(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "You: LEFT ↔ RIGHT",
                    style = MaterialTheme.typography.labelLarge.copy(color = SimianMint, fontWeight = FontWeight.Bold)
                )
                Text(
                    "Bot: TOP ↕ BOTTOM",
                    style = MaterialTheme.typography.labelLarge.copy(color = SimianAmber, fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = when {
                winner == HexEngine.PLAYER -> "You connected across! Win!"
                winner == HexEngine.BOT -> "${botDifficulty.botName} [BOT] connected!"
                isPlayerTurn -> "Your turn — tap an empty hex"
                else -> "${botDifficulty.botName} [BOT] is thinking…"
            },
            style = MaterialTheme.typography.titleMedium.copy(
                color = if (isPlayerTurn) SimianMint else SimianAmber
            )
        )
        Spacer(Modifier.height(14.dp))

        // Responsive Canvas Hex Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.12f)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(22.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            var centersCache by remember { mutableStateOf<List<Triple<Int, Int, Offset>>>(emptyList()) }
            var radiusCache by remember { mutableStateOf(24f) }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isPlayerTurn, winner, board) {
                        detectTapGestures { tap ->
                            if (!isPlayerTurn || winner != HexEngine.EMPTY) return@detectTapGestures
                            val hit = centersCache.minByOrNull { (_, _, c) ->
                                hypot(tap.x - c.x, tap.y - c.y)
                            } ?: return@detectTapGestures
                            val (r, c, center) = hit
                            if (hypot(tap.x - center.x, tap.y - center.y) <= radiusCache * 0.98f &&
                                board[r][c] == HexEngine.EMPTY
                            ) {
                                val next = HexEngine.copyWith(board, r, c, HexEngine.PLAYER)
                                board = next
                                movesCount++
                                SoundEffects.playCorrect(soundEnabled)
                                val w = HexEngine.checkWinner(next)
                                if (w != HexEngine.EMPTY) {
                                    winner = w
                                    val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                                    SoundEffects.playWin(soundEnabled)
                                    val score = (140 - movesCount * 4).coerceAtLeast(80)
                                    onFinish(score, 1, 1, (sec * 1000L) / movesCount.coerceAtLeast(1), sec, 40, emptyList())
                                } else {
                                    isPlayerTurn = false
                                }
                            }
                        }
                    }
            ) {
                val n = size
                val hexR = minOf(
                    size.toFloat() * 0f + this.size.width / (1.75f * (n + (n - 1) * 0.5f)),
                    this.size.height / (1.58f * n)
                )
                val wSpacing = kotlin.math.sqrt(3.0).toFloat() * hexR
                val hSpacing = 1.5f * hexR
                val totalW = wSpacing * (n - 1) + wSpacing * 0.5f * (n - 1) + hexR * 2f
                val totalH = hSpacing * (n - 1) + hexR * 2f
                val startX = (this.size.width - totalW) / 2f + hexR
                val startY = (this.size.height - totalH) / 2f + hexR

                val list = mutableListOf<Triple<Int, Int, Offset>>()
                for (r in 0 until n) {
                    for (c in 0 until n) {
                        val cx = startX + c * wSpacing + r * (wSpacing * 0.5f)
                        val cy = startY + r * hSpacing
                        val center = Offset(cx, cy)
                        list.add(Triple(r, c, center))

                        val path = Path()
                        for (i in 0 until 6) {
                            val angle = (PI / 180.0 * (60 * i - 30)).toFloat()
                            val px = cx + hexR * 0.94f * cos(angle)
                            val py = cy + hexR * 0.94f * sin(angle)
                            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        path.close()

                        val cellVal = board[r][c]
                        val fill = when (cellVal) {
                            HexEngine.PLAYER -> SimianMint
                            HexEngine.BOT -> SimianAmber
                            else -> emptyHexColor
                        }
                        drawPath(path = path, color = fill)

                        val edgeTint = when {
                            c == 0 || c == n - 1 -> SimianMint.copy(alpha = 0.7f)
                            r == 0 || r == n - 1 -> SimianAmber.copy(alpha = 0.7f)
                            else -> borderColor
                        }
                        drawPath(
                            path = path,
                            color = if (cellVal != HexEngine.EMPTY) playedBorderColor else edgeTint,
                            style = Stroke(width = if (c == 0 || c == n - 1 || r == 0 || r == n - 1) 2.8f else 1.5f)
                        )
                    }
                }
                centersCache = list
                radiusCache = hexR
            }
        }
    }
}
