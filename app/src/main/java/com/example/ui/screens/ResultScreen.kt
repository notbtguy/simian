package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BotDifficulty
import com.example.data.GameId
import com.example.data.MatchRecordEntity
import com.example.ui.components.BotChip
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SimianFooter
import com.example.ui.components.WeeklyTrendChart
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCoral
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    record: MatchRecordEntity,
    gameId: GameId,
    correctCount: Int,
    totalQuestions: Int,
    weakTopics: List<String>,
    tip: String,
    weeklyScoreTrend: List<Pair<String, Int>>,
    onRematch: (GameId, Boolean, BotDifficulty) -> Unit,
    onDone: () -> Unit
) {
    BackHandler { onDone() }

    val outcomeTitle = when (record.outcome) {
        "win" -> "Bot Beaten!"
        "loss" -> "Close Duel"
        "draw" -> "Dead Heat"
        else -> "Round Complete"
    }
    val outcomeColor = when (record.outcome) {
        "win" -> SimianMint
        "loss" -> SimianCoral
        else -> SimianCyan
    }
    val botDiff = BotDifficulty.fromId(record.botDifficulty.ifEmpty { BotDifficulty.ADAPTIVE.id })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = gameId.title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = outcomeTitle,
                style = MaterialTheme.typography.displayMedium.copy(color = outcomeColor),
                textAlign = TextAlign.Center
            )
            if (record.isBotDuel) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${record.score}  vs  ${record.botScore} ${botDiff.botName} ",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily)
                    )
                    BotChip()
                }
            }
        }

        // Core metrics grid: Score, Accuracy, Speed, Rating Change
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricBox(
                label = "SCORE",
                value = "${record.score}",
                color = SimianMint,
                modifier = Modifier.weight(1f)
            )
            MetricBox(
                label = "ACCURACY",
                value = "${record.accuracy}%",
                color = SimianCyan,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricBox(
                label = "AVG SPEED",
                value = if (record.avgSpeedMs > 0L) String.format("%.1fs", record.avgSpeedMs / 1000f) else "—",
                color = SimianAmber,
                modifier = Modifier.weight(1f)
            )
            val ratingValue = if (record.isBotDuel) {
                val sign = if (record.eloDelta >= 0) "+" else ""
                "$sign${record.eloDelta} (${record.eloAfter})"
            } else {
                "Solo"
            }
            MetricBox(
                label = if (record.isBotDuel) "ELO (K=32)" else "PRACTICE",
                value = ratingValue,
                color = if (!record.isBotDuel || record.eloDelta >= 0) SimianMint else SimianCoral,
                modifier = Modifier.weight(1f)
            )
        }

        // Weak topics + One tip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Topics to sharpen",
                    style = MaterialTheme.typography.titleMedium
                )
                if (weakTopics.isEmpty()) {
                    Text(
                        "Clean run! $correctCount/$totalQuestions solved with no standout weak spot.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SimianMint)
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        weakTopics.forEach { topic ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SimianCoral.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, SimianCoral.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = topic,
                                    style = MaterialTheme.typography.labelMedium.copy(color = SimianCoral),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SimianAmber.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = SimianAmber
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "One tip for next time",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SimianAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                tip,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        // Weekly Trend
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Weekly Score Trend", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                WeeklyTrendChart(data = weeklyScoreTrend, accentColor = SimianMint)
            }
        }

        // Actions
        GradientPrimaryButton(
            text = "Play Again",
            icon = Icons.Rounded.Replay,
            onClick = { onRematch(gameId, record.isBotDuel, botDiff) },
            modifier = Modifier.fillMaxWidth(),
            testTag = "result_rematch_button"
        )
        OutlinedButton(
            onClick = onDone,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("result_home_button")
        ) {
            Text("Back to Home", style = MaterialTheme.typography.labelLarge)
        }

        SimianFooter()
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoFontFamily,
                    color = color,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}
