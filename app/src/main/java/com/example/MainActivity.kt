package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameCategory
import com.example.data.GameId
import com.example.ui.components.PuzzleCapGateDialog
import com.example.ui.components.TimeLimitGateDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ParentTeacherScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.games.HexGameScreen
import com.example.ui.screens.games.MathGameScreen
import com.example.ui.screens.games.MemoryGameScreen
import com.example.ui.screens.games.PuzzleGameScreen
import com.example.ui.theme.SimianMint
import com.example.ui.theme.SimianTheme
import com.example.viewmodel.AppRoute
import com.example.viewmodel.MainTab
import com.example.viewmodel.SimianViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SimianViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val route by viewModel.route.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()

            SimianTheme(
                darkTheme = uiState.profile.darkTheme,
                reducedMotion = uiState.profile.reducedMotion
            ) {
                SimianAppHost(
                    viewModel = viewModel,
                    uiState = uiState,
                    route = route,
                    currentTab = currentTab
                )
            }
        }
    }
}

@Composable
private fun SimianAppHost(
    viewModel: SimianViewModel,
    uiState: com.example.viewmodel.SimianUiState,
    route: AppRoute,
    currentTab: MainTab
) {
    val showBottomBar = route is AppRoute.Main

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val icon = when (tab) {
                            MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                            MainTab.PLAY -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
                            MainTab.LEADERBOARD -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
                            MainTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onBackground,
                                selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    if (uiState.profile.reducedMotion) {
                        fadeIn(tween(80)) togetherWith fadeOut(tween(60))
                    } else {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    }
                },
                label = "root_route"
            ) { currentRoute ->
                when (currentRoute) {
                    AppRoute.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    AppRoute.Onboarding -> {
                        OnboardingScreen(
                            soundEnabled = uiState.profile.soundEnabled,
                            onComplete = { reels, nick, age, grade, avatar, focus, goal, acc, avgMs ->
                                viewModel.completeOnboarding(reels, nick, age, grade, avatar, focus, goal, acc, avgMs)
                            },
                            onSkip = { viewModel.skipOnboarding() }
                        )
                    }
                    AppRoute.Main -> {
                        when (currentTab) {
                            MainTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onLaunchGame = { g, duel, diff -> viewModel.launchGame(g, duel, diff) },
                                onOpenDailyPuzzle = { viewModel.openDailyPuzzle() },
                                onOpenPlayTab = { viewModel.selectTab(MainTab.PLAY) },
                                onOpenParentView = { viewModel.openParentTeacherView() }
                            )
                            MainTab.PLAY -> PlayScreen(
                                uiState = uiState,
                                onSelectBotDifficulty = { diff ->
                                    viewModel.updatePreferences(preferredBot = diff)
                                },
                                onLaunchGame = { g, duel, diff -> viewModel.launchGame(g, duel, diff) }
                            )
                            MainTab.LEADERBOARD -> LeaderboardScreen(uiState = uiState)
                            MainTab.PROFILE -> ProfileScreen(
                                uiState = uiState,
                                onUpdateProfile = { name, grade, avatar ->
                                    viewModel.updateProfileDetails(name, grade, avatar)
                                },
                                onUpdatePreferences = { sound, motion, dark, goal ->
                                    viewModel.updatePreferences(sound, motion, dark, goal)
                                },
                                onOpenParentTeacher = { viewModel.openParentTeacherView() }
                            )
                        }
                    }
                    is AppRoute.ActiveGame -> {
                        when (currentRoute.gameId.category) {
                            GameCategory.MATH -> MathGameScreen(
                                gameId = currentRoute.gameId,
                                grade = uiState.profile.grade,
                                nickname = uiState.profile.nickname,
                                avatarIndex = uiState.profile.avatarIndex,
                                isBotDuel = currentRoute.isBotDuel,
                                botDifficulty = currentRoute.botDifficulty,
                                soundEnabled = uiState.profile.soundEnabled,
                                onExit = { viewModel.navigateBackToMain() },
                                onFinish = { score, correct, total, avgMs, secs, botScore, weak ->
                                    viewModel.finishMatch(
                                        gameId = currentRoute.gameId,
                                        score = score,
                                        correctCount = correct,
                                        totalQuestions = total,
                                        avgSpeedMs = avgMs,
                                        durationSeconds = secs,
                                        isBotDuel = currentRoute.isBotDuel,
                                        botDifficulty = currentRoute.botDifficulty,
                                        botScore = botScore,
                                        weakTopics = weak,
                                        isDailyPuzzle = currentRoute.isDailyPuzzle
                                    )
                                }
                            )
                            GameCategory.PUZZLE -> PuzzleGameScreen(
                                gameId = currentRoute.gameId,
                                grade = uiState.profile.grade,
                                isDailyPuzzle = currentRoute.isDailyPuzzle,
                                soundEnabled = uiState.profile.soundEnabled,
                                onExit = { viewModel.navigateBackToMain() },
                                onFinish = { score, correct, total, avgMs, secs, weak ->
                                    viewModel.finishMatch(
                                        gameId = currentRoute.gameId,
                                        score = score,
                                        correctCount = correct,
                                        totalQuestions = total,
                                        avgSpeedMs = avgMs,
                                        durationSeconds = secs,
                                        isBotDuel = false,
                                        botDifficulty = null,
                                        botScore = 0,
                                        weakTopics = weak,
                                        isDailyPuzzle = currentRoute.isDailyPuzzle
                                    )
                                }
                            )
                            GameCategory.MEMORY -> MemoryGameScreen(
                                gameId = currentRoute.gameId,
                                grade = uiState.profile.grade,
                                soundEnabled = uiState.profile.soundEnabled,
                                onExit = { viewModel.navigateBackToMain() },
                                onFinish = { score, correct, total, avgMs, secs, weak ->
                                    viewModel.finishMatch(
                                        gameId = currentRoute.gameId,
                                        score = score,
                                        correctCount = correct,
                                        totalQuestions = total,
                                        avgSpeedMs = avgMs,
                                        durationSeconds = secs,
                                        isBotDuel = false,
                                        botDifficulty = null,
                                        botScore = 0,
                                        weakTopics = weak
                                    )
                                }
                            )
                            GameCategory.STRATEGY -> HexGameScreen(
                                grade = uiState.profile.grade,
                                botDifficulty = currentRoute.botDifficulty,
                                soundEnabled = uiState.profile.soundEnabled,
                                onExit = { viewModel.navigateBackToMain() },
                                onFinish = { score, correct, total, avgMs, secs, botScore, weak ->
                                    viewModel.finishMatch(
                                        gameId = currentRoute.gameId,
                                        score = score,
                                        correctCount = correct,
                                        totalQuestions = total,
                                        avgSpeedMs = avgMs,
                                        durationSeconds = secs,
                                        isBotDuel = true,
                                        botDifficulty = currentRoute.botDifficulty,
                                        botScore = botScore,
                                        weakTopics = weak
                                    )
                                }
                            )
                        }
                    }
                    is AppRoute.Result -> {
                        ResultScreen(
                            record = currentRoute.record,
                            gameId = currentRoute.gameId,
                            correctCount = currentRoute.correctCount,
                            totalQuestions = currentRoute.totalQuestions,
                            weakTopics = currentRoute.weakTopics,
                            tip = currentRoute.tip,
                            weeklyScoreTrend = viewModel.getLast7DaysScoreTrend(),
                            onRematch = { g, duel, diff -> viewModel.launchGame(g, duel, diff) },
                            onDone = { viewModel.navigateHome() }
                        )
                    }
                    AppRoute.ParentTeacher -> {
                        ParentTeacherScreen(
                            uiState = uiState,
                            weeklyMinutesData = viewModel.getLast7DaysMinutes(),
                            onVerifyOrSetPin = { pin -> viewModel.setOrVerifyParentPin(pin) },
                            onUpdateLimits = { limit, cap -> viewModel.updateParentLimits(limit, cap) },
                            onAllowExtraToday = {
                                viewModel.grantExtraSessionToday()
                                viewModel.navigateHome()
                            },
                            onResetStats = { viewModel.resetAllProgress() },
                            onBack = { viewModel.navigateBackToMain() }
                        )
                    }
                }
            }
        }
    }

    if (uiState.showTimeLimitDialog) {
        TimeLimitGateDialog(
            limitMinutes = uiState.profile.dailyLimitMinutes,
            onDismiss = { viewModel.dismissDialogs() },
            onOpenParent = {
                viewModel.dismissDialogs()
                viewModel.openParentTeacherView()
            }
        )
    }

    if (uiState.showPuzzleCapDialog) {
        PuzzleCapGateDialog(
            capCount = uiState.profile.puzzleCapPerDay,
            onDismiss = { viewModel.dismissDialogs() },
            onPlayMathInstead = {
                viewModel.dismissDialogs()
                viewModel.launchGame(GameId.SPEED_SPRINT, isBotDuel = true)
            }
        )
    }
}
