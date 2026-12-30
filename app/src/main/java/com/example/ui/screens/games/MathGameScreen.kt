package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BotDifficulty
import com.example.data.GameId
import com.example.engine.BotOpponent
import com.example.engine.MathEngine
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BotChip
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCoral
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint
import com.example.util.SoundEffects
import kotlinx.coroutines.delay

@Composable
fun MathGameScreen(
    gameId: GameId,
    grade: Int,
    nickname: String,
    avatarIndex: Int,
    isBotDuel: Boolean,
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
    val haptics = LocalHapticFeedback.current
    val isTimedMode = gameId.isTimedDuel
    val totalRounds = when (gameId) {
        GameId.FLASHED_ADDITION -> 6
        GameId.FASTEST_ANSWER -> 10
        else -> 999
    }

    var countdown by remember { mutableIntStateOf(3) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var roundIndex by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf(MathEngine.generateQuestion(gameId, grade, 0)) }
    var questionStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var startedAtMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Flashed Addition state
    var flashIndex by remember { mutableIntStateOf(-1) }
    var isFlashing by remember { mutableStateOf(gameId == GameId.FLASHED_ADDITION) }

    // Player & bot tracking
    var playerScore by remember { mutableIntStateOf(0) }
    var botScore by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var totalResponseMs by remember { mutableLongStateOf(0L) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var lastCorrect by remember { mutableStateOf<Boolean?>(null) }
    val weakTopics = remember { mutableStateListOf<String>() }
    var finished by remember { mutableStateOf(false) }

    fun finishNow() {
        if (finished) return
        finished = true
        val elapsedSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).toInt().coerceAtLeast(1)
        val avgMs = if (answered > 0) totalResponseMs / answered else 0L
        SoundEffects.playWin(soundEnabled)
        onFinish(playerScore, correct, answered, avgMs, elapsedSec, botScore, weakTopics.toList())
    }

    // 3..2..1 countdown
    LaunchedEffect(countdown) {
        if (countdown > 0) {
            SoundEffects.playTick(soundEnabled)
            delay(550L)
            countdown--
            if (countdown == 0) {
                startedAtMs = System.currentTimeMillis()
                questionStartMs = startedAtMs
            }
        }
    }

    // Timed 60s countdown
    LaunchedEffect(countdown, isTimedMode) {
        if (countdown == 0 && isTimedMode) {
            while (timeLeft > 0 && !finished) {
                delay(1000L)
                timeLeft--
            }
            if (!finished) finishNow()
        }
    }

    // Flashed Addition sequence player
    LaunchedEffect(countdown, roundIndex, question) {
        if (countdown == 0 && gameId == GameId.FLASHED_ADDITION && question.flashSequence.isNotEmpty()) {
            isFlashing = true
            flashIndex = -1
            delay(280L)
            for (i in question.flashSequence.indices) {
                flashIndex = i
                SoundEffects.playTick(soundEnabled)
                delay(question.flashIntervalMs)
                flashIndex = -1
                delay(150L)
            }
            isFlashing = false
            questionStartMs = System.currentTimeMillis()
        }
    }

    // Timed duel Bot scoring loop
    LaunchedEffect(countdown, isTimedMode, isBotDuel) {
        if (countdown == 0 && isTimedMode && isBotDuel) {
            while (timeLeft > 0 && !finished) {
                val playerAvg = if (answered > 0) totalResponseMs / answered else 2700L
                val playerAcc = if (answered > 0) correct.toDouble() / answered else 0.8
                val decision = BotOpponent.decide(botDifficulty, playerAvg, playerAcc)
                delay(decision.thinkTimeMs)
                if (!finished && timeLeft > 0 && decision.isCorrect) {
                    botScore += 10
                }
            }
        }
    }

    // Fastest Answer bot buzz race per round
    LaunchedEffect(countdown, roundIndex, isFlashing) {
        if (countdown == 0 && gameId == GameId.FASTEST_ANSWER && isBotDuel && !finished) {
            val playerAvg = if (answered > 0) totalResponseMs / answered else 2700L
            val playerAcc = if (answered > 0) correct.toDouble() / answered else 0.8
            val decision = BotOpponent.decide(botDifficulty, playerAvg, playerAcc)
            delay(decision.thinkTimeMs)
            if (!finished && roundIndex < totalRounds) {
                if (decision.isCorrect) {
                    botScore += 15
                    answered++
                    feedbackBanner = "${botDifficulty.botName} [BOT] buzzed first!"
                    lastCorrect = false
                    SoundEffects.playWrong(soundEnabled)
                    delay(500L)
                    if (roundIndex + 1 >= totalRounds) {
                        finishNow()
                    } else {
                        roundIndex++
                        question = MathEngine.generateQuestion(gameId, grade, roundIndex)
                        questionStartMs = System.currentTimeMillis()
                        feedbackBanner = null
                    }
                }
            }
        }
    }

    fun submitAnswer(chosen: Int) {
        if (isFlashing || finished) return
        val now = System.currentTimeMillis()
        val elapsed = (now - questionStartMs).coerceIn(150L, 15000L)
        totalResponseMs += elapsed
        answered++
        val isCorrect = chosen == question.answer
        lastCorrect = isCorrect
        if (isCorrect) {
            correct++
            combo++
            val speedBonus = when {
                elapsed < 1600L -> 5
                elapsed < 2800L -> 2
                else -> 0
            }
            val multiplier = (1 + combo / 4).coerceAtMost(3)
            playerScore += (10 + speedBonus) * multiplier
            feedbackBanner = if (combo >= 3) "+${(10 + speedBonus) * multiplier} · ${combo}x streak!" else "Sharp!"
            SoundEffects.playCorrect(soundEnabled)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else {
            combo = 0
            weakTopics.add(question.topic)
            feedbackBanner = "Answer was ${question.answer}"
            SoundEffects.playWrong(soundEnabled)
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }

        if (!isTimedMode && roundIndex + 1 >= totalRounds) {
            // Simulate bot score for Flashed Addition duel
            if (gameId == GameId.FLASHED_ADDITION && isBotDuel) {
                var b = 0
                repeat(totalRounds) {
                    if (BotOpponent.decide(botDifficulty).isCorrect) b += 12
                }
                botScore = b
            }
            finishNow()
        } else {
            roundIndex++
            question = MathEngine.generateQuestion(gameId, grade, roundIndex)
            questionStartMs = now
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onExit, modifier = Modifier.testTag("game_exit_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit game")
                }
                Column {
                    Text(gameId.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Grade $grade · ${if (isBotDuel) "vs ${botDifficulty.botName}" else "Solo"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
            if (isBotDuel) BotChip()
        }

        if (countdown > 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "READY",
                        style = MaterialTheme.typography.labelLarge.copy(color = SimianCyan)
                    )
                    Text(
                        "$countdown",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontSize = 86.sp,
                            color = SimianMint
                        )
                    )
                    if (isBotDuel) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("$nickname vs ${botDifficulty.botName} ", style = MaterialTheme.typography.titleMedium)
                            BotChip()
                        }
                    }
                }
            }
            return
        }

        Spacer(Modifier.height(8.dp))

        // Live Score & Timer Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarBadge(avatarIndex = avatarIndex, size = 34.dp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(nickname, style = MaterialTheme.typography.labelSmall)
                            Text(
                                "$playerScore",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = SimianMint
                                )
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isTimedMode && timeLeft <= 10) SimianCoral.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (isTimedMode && timeLeft <= 10) SimianCoral else SimianCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isTimedMode) "${timeLeft}s" else "${roundIndex + 1}/$totalRounds",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = if (isTimedMode && timeLeft <= 10) SimianCoral else SimianCyan
                                )
                            )
                        }
                    }
                    if (isBotDuel) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${botDifficulty.botName} [BOT]",
                                style = MaterialTheme.typography.labelSmall.copy(color = SimianAmber)
                            )
                            Text(
                                "$botScore",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = SimianAmber
                                )
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("COMBO", style = MaterialTheme.typography.labelSmall)
                            Text(
                                "${combo}x",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = SimianAmber
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = {
                        if (isTimedMode) timeLeft / 60f
                        else (roundIndex.toFloat() / totalRounds.coerceAtLeast(1))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (isTimedMode && timeLeft <= 10) SimianCoral else SimianMint,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Question card
        val borderColor = when (lastCorrect) {
            true -> SimianMint
            false -> SimianCoral
            null -> MaterialTheme.colorScheme.outline
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, borderColor)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(16.dp)) {
                if (gameId == GameId.FLASHED_ADDITION && isFlashing) {
                    if (flashIndex >= 0 && flashIndex < question.flashSequence.size) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "#${flashIndex + 1} of ${question.flashSequence.size}",
                                style = MaterialTheme.typography.labelSmall.copy(color = SimianCyan)
                            )
                            Text(
                                "${question.flashSequence[flashIndex]}",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = MonoFontFamily,
                                    fontSize = 68.sp,
                                    color = SimianAmber
                                )
                            )
                        }
                    } else {
                        Text(
                            "Watch carefully…",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = question.topic.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(color = SimianCyan)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = if (question.prompt.length > 14) 26.sp else 38.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                        if (feedbackBanner != null) {
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = if (lastCorrect == true) SimianMint else SimianAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = feedbackBanner.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (lastCorrect == true) SimianMint else SimianAmber
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // 2x2 large tactile answer options
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            question.options.chunked(2).forEach { rowOpts ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowOpts.forEach { option ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(82.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = !isFlashing) { submitAnswer(option) }
                                .testTag("math_answer_$option"),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$option",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))
        TextButton(
            onClick = { finishNow() },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Finish round early")
        }
    }
}
