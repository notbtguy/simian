package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameId
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SimianFooter
import com.example.ui.components.WeeklyTrendChart
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCoral
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint
import com.example.viewmodel.SimianUiState
import kotlin.math.roundToInt

@Composable
fun ParentTeacherScreen(
    uiState: SimianUiState,
    weeklyMinutesData: List<Pair<String, Int>>,
    onVerifyOrSetPin: (String) -> Unit,
    onUpdateLimits: (dailyLimitMinutes: Int, puzzleCapPerDay: Int) -> Unit,
    onAllowExtraToday: () -> Unit,
    onResetStats: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val profile = uiState.profile
    val hasExistingPin = profile.parentPinHash.isNotEmpty()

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("parent_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Parent / Teacher View", style = MaterialTheme.typography.headlineMedium)
        }

        if (!uiState.parentPinUnlocked) {
            var pinInput by remember { mutableStateOf("") }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = SimianCyan,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (hasExistingPin) "Enter 4-digit PIN" else "Create a 4-digit PIN",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (hasExistingPin) {
                                "Unlocks healthy screen-time controls and student progress."
                            } else {
                                "Stored safely on this device as a salted hash. Use it to manage limits."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            textAlign = TextAlign.Center
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { s -> pinInput = s.filter { it.isDigit() }.take(4) },
                            label = { Text("4-digit PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_pin_input")
                        )
                        if (uiState.pendingPinError.isNotEmpty()) {
                            Text(
                                text = uiState.pendingPinError,
                                style = MaterialTheme.typography.bodySmall.copy(color = SimianCoral)
                            )
                        }
                        GradientPrimaryButton(
                            text = if (hasExistingPin) "Unlock" else "Save PIN & Open",
                            onClick = { onVerifyOrSetPin(pinInput) },
                            enabled = pinInput.length == 4,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "parent_pin_submit"
                        )
                    }
                }
            }
            SimianFooter()
            return
        }

        // Unlocked dashboard
        var limitSlider by remember(profile.dailyLimitMinutes) {
            mutableFloatStateOf(profile.dailyLimitMinutes.toFloat())
        }
        var capSlider by remember(profile.puzzleCapPerDay) {
            mutableFloatStateOf(profile.puzzleCapPerDay.toFloat())
        }
        var showResetDialog by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SimianMint.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, SimianMint.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = SimianMint)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "All data stays offline on this device. No ads, chat, or external tracking.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SimianMint)
                    )
                }
            }

            // Today's time & 7-day chart
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daily Play Time (min)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Today: ${uiState.todayActivity.secondsPlayed / 60} min · ${uiState.todayActivity.puzzlesPlayed} puzzles · ${uiState.todayActivity.matchesPlayed} rounds",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    WeeklyTrendChart(data = weeklyMinutesData, accentColor = SimianCyan, unitSuffix = "m")
                }
            }

            // Limits control
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Healthy-Use Limits", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Daily time limit: ${limitSlider.roundToInt()} min (default 15)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = MonoFontFamily,
                            color = SimianAmber
                        )
                    )
                    Slider(
                        value = limitSlider,
                        onValueChange = { limitSlider = it },
                        valueRange = 5f..60f,
                        steps = 10
                    )
                    Text(
                        "Daily puzzle feed cap: ${capSlider.roundToInt()} puzzles (default 10)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = MonoFontFamily,
                            color = SimianCyan
                        )
                    )
                    Slider(
                        value = capSlider,
                        onValueChange = { capSlider = it },
                        valueRange = 3f..25f,
                        steps = 21
                    )
                    GradientPrimaryButton(
                        text = "Save Limits",
                        onClick = { onUpdateLimits(limitSlider.roundToInt(), capSlider.roundToInt()) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "parent_save_limits_button"
                    )
                    OutlinedButton(
                        onClick = onAllowExtraToday,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Allow extra session today")
                    }
                }
            }

            // Per-game progress summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Student Progress (${profile.nickname}, Grade ${profile.grade})", style = MaterialTheme.typography.titleMedium)
                    if (uiState.ratings.isEmpty()) {
                        Text(
                            "No games recorded yet.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    } else {
                        uiState.ratings.values.sortedByDescending { it.played }.forEach { r ->
                            val g = GameId.fromId(r.gameId)
                            val acc = if (r.totalQuestions > 0) (r.totalCorrect * 100) / r.totalQuestions else 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(g.title, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${r.played} plays · $acc% acc · Elo ${r.elo}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        color = SimianMint
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Reset progress
            OutlinedButton(
                onClick = { showResetDialog = true },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SimianCoral),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = SimianCoral)
                Spacer(Modifier.width(8.dp))
                Text("Reset All Progress", color = SimianCoral, fontWeight = FontWeight.Bold)
            }

            SimianFooter()
        }

        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Reset all local stats?") },
                text = { Text("Clears match history, streaks, and Elo ratings back to 1000 on this device.") },
                confirmButton = {
                    TextButton(onClick = {
                        onResetStats()
                        showResetDialog = false
                    }) {
                        Text("Reset", color = SimianCoral)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}
