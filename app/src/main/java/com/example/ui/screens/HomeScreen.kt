package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BotDifficulty
import com.example.data.GameCategory
import com.example.data.GameId
import com.example.ui.components.BotChip
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SimianFooter
import com.example.ui.components.SimianLogoMark
import com.example.ui.components.StreakPill
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.SimianUiState

/**
 * Calm, minimalist editorial Home screen:
 *  1. Simian logo mark + friendly greeting + streak pill
 *  2. Single calm primary focus card (Quick Bot Match + daily goal bar)
 *  3. Sequential "Today" list (Daily Puzzle, Weekly Challenge, Quests)
 *  4. Sequential "Play by Category" list (01 Math, 02 Puzzle, 03 Memory, 04 Strategy)
 *  5. Subtle footer
 */
@Composable
fun HomeScreen(
    uiState: SimianUiState,
    onLaunchGame: (GameId, Boolean, BotDifficulty) -> Unit,
    onOpenDailyPuzzle: () -> Unit,
    onOpenPlayTab: () -> Unit,
    onOpenParentView: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val minutesToday = uiState.todayActivity.secondsPlayed / 60
    val goalProgress = (uiState.todayActivity.secondsPlayed.toFloat() / (profile.dailyGoalMinutes * 60f)).coerceIn(0f, 1f)
    val preferredBot = BotDifficulty.fromId(profile.preferredBotDifficulty)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Calm editorial header with Simian monkey mark
        item {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    SimianLogoMark(size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (uiState.recentMatches.isNotEmpty()) {
                                "Welcome back, ${profile.nickname}"
                            } else {
                                "Hi, ${profile.nickname}"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Text(
                            text = "Grade ${profile.grade} · Elo ${uiState.overallElo}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                StreakPill(streakDays = profile.streakDays, freezeAvailable = profile.freezeAvailable)
            }
            if (uiState.usedFreezeToday) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Your streak freeze kept things warm — glad you're back.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // 2. Single calm primary action card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TODAY'S SESSION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        BotChip(label = "${preferredBot.botName.uppercase()} BOT")
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${minutesToday} of ${profile.dailyGoalMinutes} min",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = MonoFontFamily
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Puzzles ${uiState.todayActivity.puzzlesPlayed}/${profile.puzzleCapPerDay}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = "${profile.dailyLimitMinutes}m daily cap",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    GradientPrimaryButton(
                        text = "Start Quick Duel",
                        onClick = { onLaunchGame(GameId.SPEED_SPRINT, true, preferredBot) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "home_quick_duel_button"
                    )
                }
            }
        }

        // 3. Sequential "Today" section
        item {
            SectionHeading(label = "TODAY")
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    MinimalListRow(
                        title = "Daily Puzzle",
                        subtitle = if (uiState.isDailyPuzzleDone) "Completed today — tap to replay" else "One calm offline logic puzzle",
                        trailing = if (uiState.isDailyPuzzleDone) "Done" else "Play",
                        accentTrailing = uiState.isDailyPuzzleDone,
                        onClick = onOpenDailyPuzzle,
                        testTag = "home_daily_puzzle_card"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MinimalListRow(
                        title = "Weekly Challenge",
                        subtitle = "Mixed Ability duel against Mirror bot",
                        trailing = "${profile.weeklyChallengeScore} pts",
                        accentTrailing = false,
                        onClick = { onLaunchGame(GameId.MIXED_ABILITY, true, BotDifficulty.ADAPTIVE) },
                        testTag = "home_weekly_challenge_card"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MinimalListRow(
                        title = "Parent / Teacher View",
                        subtitle = "PIN-protected time logs and limits",
                        trailing = "Open",
                        accentTrailing = false,
                        onClick = onOpenParentView,
                        testTag = "home_parent_link"
                    )
                }
            }
        }

        // 4. Sequential "Play" categories (01 Math -> 04 Strategy)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeading(label = "START PLAYING")
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenPlayTab() }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag("home_all_games_button")
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    val rows = listOf(
                        Triple("01", "Math", "Sprint, Mixed, Fastest, Flash") to GameId.SPEED_SPRINT,
                        Triple("02", "Puzzle", "Mini Sudoku, Cross-Math, Cages, Maze") to GameId.MINI_SUDOKU,
                        Triple("03", "Memory", "Grid Pattern & Ball Positions") to GameId.GRID_PATTERN,
                        Triple("04", "Strategy", "Hex board duel vs bot") to GameId.HEX
                    )
                    rows.forEachIndexed { idx, (info, targetGame) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLaunchGame(
                                        targetGame,
                                        targetGame.supportsBotDuel,
                                        preferredBot
                                    )
                                }
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                                .testTag("home_cat_${targetGame.category.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = info.first,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(info.second, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    info.third,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open ${info.second}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (idx < rows.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        // 5. Quiet Daily Quests checklist
        item {
            SectionHeading(label = "DAILY QUESTS")
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    uiState.dailyQuests.forEachIndexed { idx, quest ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (quest.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (quest.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = quest.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = if (quest.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${quest.current}/${quest.target}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    color = if (quest.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        if (idx < uiState.dailyQuests.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        // Mandatory minimal footer
        item {
            SimianFooter()
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SectionHeading(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
    )
}

@Composable
private fun MinimalListRow(
    title: String,
    subtitle: String,
    trailing: String,
    accentTrailing: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = MonoFontFamily,
                color = if (accentTrailing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
