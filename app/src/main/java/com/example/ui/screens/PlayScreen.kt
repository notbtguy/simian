package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BotDifficulty
import com.example.data.EloCalculator
import com.example.data.GameCategory
import com.example.data.GameId
import com.example.ui.components.BotChip
import com.example.ui.components.SimianFooter
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.SimianUiState

/**
 * Sequential, distraction-free game library organized cleanly:
 *   01 Math -> 02 Puzzle -> 03 Memory -> 04 Strategy
 */
@Composable
fun PlayScreen(
    uiState: SimianUiState,
    onSelectBotDifficulty: (BotDifficulty) -> Unit,
    onLaunchGame: (GameId, Boolean, BotDifficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedBot = BotDifficulty.fromId(uiState.profile.preferredBotDifficulty)

    val sections = listOf(
        Triple("01", "Math", GameCategory.MATH),
        Triple("02", "Puzzle", GameCategory.PUZZLE),
        Triple("03", "Memory", GameCategory.MEMORY),
        Triple("04", "Strategy", GameCategory.STRATEGY)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Text("Play", style = MaterialTheme.typography.displayMedium)
            Text(
                "Grade ${uiState.profile.grade} · Puzzles today ${uiState.todayActivity.puzzlesPlayed}/${uiState.profile.puzzleCapPerDay}",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        // Clean segmented bot difficulty bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "BOT DIFFICULTY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    BotChip(label = selectedBot.botName.uppercase())
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BotDifficulty.entries.forEach { diff ->
                            val isSel = selectedBot == diff
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectBotDifficulty(diff) }
                                    .testTag("bot_diff_${diff.id}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) MaterialTheme.colorScheme.surface else Color.Transparent,
                                border = if (isSel) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = diff.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sequential category sections
        sections.forEach { (num, title, category) ->
            val games = GameId.entries.filter { it.category == category }
            item(key = category.name) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = num,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column {
                            games.forEachIndexed { idx, game ->
                                val rating = uiState.ratings[game.id]
                                val elo = rating?.elo ?: EloCalculator.STARTING_ELO
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onLaunchGame(game, game.supportsBotDuel, selectedBot) }
                                        .padding(horizontal = 18.dp, vertical = 16.dp)
                                        .testTag("play_game_${game.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = game.title,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                            if (game.supportsBotDuel) {
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = "$elo",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = MonoFontFamily,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = game.subtitle,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Play ${game.title}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (idx < games.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SimianFooter()
            Spacer(Modifier.height(4.dp))
        }
    }
}
