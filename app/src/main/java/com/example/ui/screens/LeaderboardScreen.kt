package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LeagueTier
import com.example.data.LocalBotRoster
import com.example.ui.components.BotChip
import com.example.ui.components.SimianFooter
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.SimianUiState

private data class MinimalLadderEntry(
    val name: String,
    val isPlayer: Boolean,
    val elo: Int,
    val subtitle: String
)

@Composable
fun LeaderboardScreen(
    uiState: SimianUiState,
    modifier: Modifier = Modifier
) {
    val playerElo = uiState.overallElo
    val tier = LeagueTier.fromElo(playerElo)
    val nextTier = LeagueTier.nextTier(playerElo)
    val progress = if (nextTier != null) {
        ((playerElo - tier.minElo).toFloat() / (nextTier.minElo - tier.minElo).coerceAtLeast(1)).coerceIn(0f, 1f)
    } else 1f

    val ladder = (LocalBotRoster.map {
        MinimalLadderEntry(
            name = it.name,
            isPlayer = false,
            elo = it.elo,
            subtitle = "${it.difficulty.label} bot · ${it.specialty}"
        )
    } + MinimalLadderEntry(
        name = uiState.profile.nickname,
        isPlayer = true,
        elo = playerElo,
        subtitle = "You · Grade ${uiState.profile.grade}"
    )).sortedByDescending { it.elo }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ranks", style = MaterialTheme.typography.displayMedium)
                BotChip(label = "LOCAL BOTS")
            }
            Text(
                "Offline Elo ladder (starts at 1000, K=32 on bot duels).",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        // Current League card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "YOUR LEAGUE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = tier.color, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tier.label, style = MaterialTheme.typography.headlineMedium)
                        }
                        Text(
                            "$playerElo",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (nextTier != null) "${nextTier.minElo - playerElo} Elo to ${nextTier.label}" else "Highest league reached",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }

        // Clean hairline table of bots + player
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    ladder.forEachIndexed { idx, entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = if (entry.isPlayer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (entry.isPlayer) FontWeight.Bold else FontWeight.Normal
                                ),
                                modifier = Modifier.width(26.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = entry.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (entry.isPlayer) FontWeight.Bold else FontWeight.Medium,
                                            color = if (entry.isPlayer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    if (!entry.isPlayer) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "BOT",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = entry.subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            Text(
                                text = "${entry.elo}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (entry.isPlayer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                        if (idx < ladder.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
