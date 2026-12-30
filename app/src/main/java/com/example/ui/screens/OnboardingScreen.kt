package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.data.BrainCardGenerator
import com.example.data.FocusTrack
import com.example.data.GameId
import com.example.engine.BotOpponent
import com.example.engine.MathEngine
import com.example.ui.components.BotChip
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SimianLogoMark
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SimianCoral
import com.example.util.SoundEffects
import kotlinx.coroutines.delay

/**
 * Calm, trust-first sequential onboarding:
 *   0. Name (with Simian monkey logo)
 *   1. Age (auto-maps to grade 4–12)
 *   2. Gentle check-in: reels today
 *   3. Focus pick
 *   4. Quick 3-question warm-up duel (3 chances only, super fast!)
 *   5. Minimal Brain Card reveal
 *   6. Daily Goal (5 / 10 / 15 min)
 */
@Composable
fun OnboardingScreen(
    soundEnabled: Boolean,
    onComplete: (
        reelsReport: String,
        nickname: String,
        age: Int,
        grade: Int,
        avatarIndex: Int,
        focusTrack: FocusTrack,
        dailyGoalMinutes: Int,
        brainAccuracy: Int,
        brainAvgMs: Long
    ) -> Unit,
    onSkip: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var step by remember { mutableIntStateOf(0) }
    var nickname by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(13) }
    var reelsChoice by remember { mutableStateOf("6–20") }
    var focusTrack by remember { mutableStateOf(FocusTrack.SURPRISE) }
    var dailyGoal by remember { mutableIntStateOf(10) }

    var duelAccuracy by remember { mutableIntStateOf(67) }
    var duelAvgMs by remember { mutableLongStateOf(2400L) }
    var duelPlayerScore by remember { mutableIntStateOf(0) }
    var duelBotScore by remember { mutableIntStateOf(0) }

    val mappedGrade = (age - 5).coerceIn(4, 12)
    val totalSteps = 7

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        // Minimal top progress bar with Back + Skip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 0 && step != 4) {
                IconButton(onClick = { step-- }) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (step + 1).toFloat() / totalSteps },
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.onBackground,
                trackColor = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.width(8.dp))
            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(100)) togetherWith fadeOut(tween(80))
                } else {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                }
            },
            label = "onboarding_step",
            modifier = Modifier.weight(1f)
        ) { activeStep ->
            when (activeStep) {
                0 -> NameWelcomeStep(
                    nickname = nickname,
                    onNicknameChange = { nickname = it.take(18) },
                    onNext = { step = 1 }
                )
                1 -> AgeStep(
                    selectedAge = age,
                    mappedGrade = mappedGrade,
                    onSelectAge = { age = it },
                    onNext = { step = 2 }
                )
                2 -> ReelsCheckInStep(
                    nickname = nickname.ifBlank { "friend" },
                    selected = reelsChoice,
                    onSelect = { reelsChoice = it },
                    onNext = { step = 3 }
                )
                3 -> FocusStep(
                    selected = focusTrack,
                    onSelect = { focusTrack = it },
                    onNext = { step = 4 }
                )
                4 -> ThreeQuestionWarmupStep(
                    grade = mappedGrade,
                    playerName = nickname.ifBlank { "You" },
                    soundEnabled = soundEnabled,
                    onFinish = { pScore, bScore, acc, avgMs ->
                        duelPlayerScore = pScore
                        duelBotScore = bScore
                        duelAccuracy = acc
                        duelAvgMs = avgMs
                        step = 5
                    },
                    onSkipWarmup = {
                        duelAccuracy = 67
                        duelAvgMs = 2400L
                        step = 5
                    }
                )
                5 -> BrainCardStep(
                    nickname = nickname.ifBlank { "Explorer" },
                    focusTrack = focusTrack,
                    accuracy = duelAccuracy,
                    avgMs = duelAvgMs,
                    playerScore = duelPlayerScore,
                    botScore = duelBotScore,
                    onNext = { step = 6 }
                )
                else -> DailyGoalMinimalStep(
                    selectedMinutes = dailyGoal,
                    onSelect = { dailyGoal = it },
                    onDone = {
                        onComplete(
                            reelsChoice,
                            nickname.trim().ifEmpty { "Explorer" },
                            age,
                            mappedGrade,
                            0,
                            focusTrack,
                            dailyGoal,
                            duelAccuracy,
                            duelAvgMs
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun NameWelcomeStep(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(24.dp))
            SimianLogoMark(size = 84.dp)
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Welcome to Simian.",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Quiet, offline brain practice for sharp thinking. First, what should we call you?",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = nickname,
                onValueChange = onNicknameChange,
                label = { Text("Your name") },
                placeholder = { Text("e.g. Arya, Sam, Maya") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_nickname_input")
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Stored only on your device. No account, no ads, no tracking.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
        GradientPrimaryButton(
            text = "Continue",
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            testTag = "onboarding_name_next"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AgeStep(
    selectedAge: Int,
    mappedGrade: Int,
    onSelectAge: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "How old are you?",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "We match puzzles and math difficulty quietly in the background (Grade $mappedGrade).",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(28.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                (9..18).forEach { a ->
                    val isSelected = selectedAge == a
                    Surface(
                        modifier = Modifier
                            .size(width = 64.dp, height = 54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectAge(a) }
                            .testTag("age_chip_$a"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$a",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }
        GradientPrimaryButton(
            text = "Continue",
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            testTag = "onboarding_age_next"
        )
    }
}

@Composable
private fun ReelsCheckInStep(
    nickname: String,
    selected: String,
    onSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    val options = listOf(
        "0–5" to "Light scroll day",
        "6–20" to "Typical day",
        "21–50" to "Easy to lose track",
        "50+" to "Ready for a calmer habit"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Quick check-in, $nickname",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Be honest, how many reels today?",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No judgment here — Simian simply swaps a few minutes of scrolling for crisp thinking.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(24.dp))
            options.forEach { (range, note) ->
                val isSelected = selected == range
                MinimalOptionRow(
                    title = "$range reels",
                    subtitle = note,
                    selected = isSelected,
                    onClick = { onSelect(range) },
                    testTag = "reels_option_$range"
                )
                Spacer(Modifier.height(10.dp))
            }
        }
        GradientPrimaryButton(
            text = "Continue",
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            testTag = "onboarding_reels_next"
        )
    }
}

@Composable
private fun FocusStep(
    selected: FocusTrack,
    onSelect: (FocusTrack) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "What sounds fun first?",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Everything is unlocked offline — this just personalizes your home screen.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(24.dp))
            FocusTrack.entries.forEach { track ->
                MinimalOptionRow(
                    title = track.label,
                    subtitle = track.tagline,
                    selected = selected == track,
                    onClick = { onSelect(track) },
                    testTag = "focus_option_${track.id}"
                )
                Spacer(Modifier.height(10.dp))
            }
        }
        GradientPrimaryButton(
            text = "Try 3 quick questions",
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            testTag = "onboarding_focus_next"
        )
    }
}

/**
 * Fast, welcoming 3-question (3 chances) warm-up duel against Sprout [BOT]
 * so new users jump into the main app in seconds.
 */
@Composable
private fun ThreeQuestionWarmupStep(
    grade: Int,
    playerName: String,
    soundEnabled: Boolean,
    onFinish: (playerScore: Int, botScore: Int, accuracy: Int, avgMs: Long) -> Unit,
    onSkipWarmup: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val totalQuestions = 3

    var countdown by remember { mutableIntStateOf(2) }
    var qIndex by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf(MathEngine.generateQuestion(GameId.SPEED_SPRINT, grade)) }
    var questionStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var playerScore by remember { mutableIntStateOf(0) }
    var botScore by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var totalMs by remember { mutableLongStateOf(0L) }
    var lastResult by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            SoundEffects.playTick(soundEnabled)
            delay(550L)
            countdown--
            if (countdown == 0) {
                questionStartMs = System.currentTimeMillis()
            }
        }
    }

    if (countdown > 0) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SimianLogoMark(size = 64.dp)
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "3-question warm-up",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$playerName vs Sprout ", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    BotChip()
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "$countdown",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = MonoFontFamily,
                        fontSize = 64.sp
                    )
                )
                Spacer(Modifier.height(20.dp))
                TextButton(onClick = onSkipWarmup) {
                    Text("Skip warm-up")
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${qIndex + 1} of $totalQuestions",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$playerScore — $botScore  ",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily)
                    )
                    BotChip()
                }
            }

            Spacer(Modifier.height(28.dp))

            val borderColor = when (lastResult) {
                true -> MaterialTheme.colorScheme.primary
                false -> SimianCoral
                null -> MaterialTheme.colorScheme.outline
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontSize = 40.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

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
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        val now = System.currentTimeMillis()
                                        totalMs += (now - questionStartMs).coerceIn(250L, 12000L)
                                        val ok = option == question.answer
                                        lastResult = ok
                                        if (ok) {
                                            correct++
                                            playerScore += 10
                                            SoundEffects.playCorrect(soundEnabled)
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        } else {
                                            SoundEffects.playWrong(soundEnabled)
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        // Friendly bot takes a shot on this same question
                                        if (BotOpponent.decide(BotDifficulty.EASY).isCorrect) {
                                            botScore += 10
                                        }

                                        if (qIndex + 1 >= totalQuestions) {
                                            val acc = (correct * 100) / totalQuestions
                                            val avg = totalMs / totalQuestions
                                            SoundEffects.playWin(soundEnabled)
                                            onFinish(playerScore, botScore, acc, avg)
                                        } else {
                                            qIndex++
                                            question = MathEngine.generateQuestion(GameId.SPEED_SPRINT, grade)
                                            questionStartMs = now
                                        }
                                    }
                                    .testTag("warmup_option_$option"),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$option",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = MonoFontFamily
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = onSkipWarmup,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Skip to Brain Card")
        }
    }
}

@Composable
private fun BrainCardStep(
    nickname: String,
    focusTrack: FocusTrack,
    accuracy: Int,
    avgMs: Long,
    playerScore: Int,
    botScore: Int,
    onNext: () -> Unit
) {
    val card = remember(accuracy, avgMs, focusTrack) {
        BrainCardGenerator.create(accuracy, avgMs, focusTrack)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Your starting card",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SimianLogoMark(size = 64.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(nickname, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "PACE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                card.speedLabel,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                String.format("%.1fs avg", avgMs / 1000f),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "ACCURACY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                "${card.accuracyPercent}%",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = MonoFontFamily,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                "$playerScore vs $botScore",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = card.note,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        GradientPrimaryButton(
            text = "Set daily goal",
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            testTag = "onboarding_brain_next"
        )
    }
}

@Composable
private fun DailyGoalMinimalStep(
    selectedMinutes: Int,
    onSelect: (Int) -> Unit,
    onDone: () -> Unit
) {
    val goals = listOf(
        5 to "Light daily reset",
        10 to "Recommended pace",
        15 to "Full practice session"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Daily goal",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "A 15-minute daily cap keeps Simian calm and intentional.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(28.dp))
            goals.forEach { (mins, desc) ->
                MinimalOptionRow(
                    title = "$mins minutes a day",
                    subtitle = desc,
                    selected = selectedMinutes == mins,
                    onClick = { onSelect(mins) },
                    testTag = "goal_option_$mins"
                )
                Spacer(Modifier.height(10.dp))
            }
        }
        GradientPrimaryButton(
            text = "Enter Simian",
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            testTag = "onboarding_enter_home"
        )
    }
}

@Composable
private fun MinimalOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
