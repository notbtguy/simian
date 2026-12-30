package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AvatarPresets
import com.example.data.LeagueTier
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint

/**
 * Minimal Simian monkey logo mark using the user's supplied caricature,
 * adapting seamlessly between warm alabaster light mode and matte charcoal dark mode.
 */
@Composable
fun SimianLogoMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val logoRes = if (isDark) R.drawable.img_simian_mark_dark else R.drawable.img_simian_mark
    val previewPainter = if (LocalInspectionMode.current) painterResource(logoRes) else null

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = if (isDark) Color(0xFF1A1B19) else Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        AsyncImage(
            model = logoRes,
            contentDescription = "Simian logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

/**
 * Mandatory minimal footer rendered on every main screen:
 *  - "a bt production" linked to https://notbtguy.vercel.app
 *  - Instagram icon only (inline vector Canvas) linked to https://instagram.com/thatbtmedico
 */
@Composable
fun SimianFooter(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "a bt production",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.2.sp
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://notbtguy.vercel.app"))
                        )
                    }
                }
                .padding(horizontal = 10.dp, vertical = 14.dp)
                .testTag("footer_bt_link")
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/thatbtmedico"))
                        )
                    }
                }
                .semantics { contentDescription = "Instagram" }
                .testTag("footer_instagram_link"),
            contentAlignment = Alignment.Center
        ) {
            InstagramGlyph(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun InstagramGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.11f
        val pad = stroke / 2f
        val dim = size.minDimension - stroke
        drawRoundRect(
            color = color,
            topLeft = Offset(pad, pad),
            size = Size(dim, dim),
            cornerRadius = CornerRadius(dim * 0.28f, dim * 0.28f),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = size.minDimension * 0.23f,
            center = center,
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = size.minDimension * 0.06f,
            center = Offset(size.width * 0.74f, size.height * 0.26f)
        )
    }
}

/**
 * Refined, calm primary button — crisp solid ink / primary fill with zero neon glow.
 */
@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "gradient_button"
) {
    val bgColor = if (enabled) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceContainerHigh
    val fgColor = if (enabled) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = fgColor,
                    fontSize = 15.sp
                )
            )
        }
    }
}

@Composable
fun AvatarBadge(
    avatarIndex: Int,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val preset = AvatarPresets.getOrElse(avatarIndex) { AvatarPresets.first() }
    val icon = when (preset.id) {
        0 -> Icons.Rounded.Bolt
        1 -> Icons.Rounded.Explore
        2 -> Icons.Rounded.Stars
        3 -> Icons.Rounded.Psychology
        4 -> Icons.Rounded.AutoAwesome
        else -> Icons.Rounded.Memory
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(preset.color.copy(alpha = 0.12f))
            .border(1.dp, preset.color.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = preset.label,
            tint = preset.color,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

@Composable
fun BotChip(label: String = "BOT", modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.SmartToy,
                contentDescription = "Bot opponent",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(11.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                )
            )
        }
    }
}

@Composable
fun LeagueBadge(elo: Int, modifier: Modifier = Modifier) {
    val tier = LeagueTier.fromElo(elo)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "${tier.label} league",
                tint = tier.color,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "${tier.label} · $elo",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
fun StreakPill(streakDays: Int, freezeAvailable: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Daily streak",
                tint = if (streakDays > 0) SimianAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "${streakDays}d",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            )
            if (freezeAvailable) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "· 1 freeze",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
fun WeeklyTrendChart(
    data: List<Pair<String, Int>>,
    accentColor: Color = SimianMint,
    unitSuffix: String = "",
    modifier: Modifier = Modifier
) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            if (data.all { it.second == 0 }) {
                Text(
                    text = "Play a round to start your 7-day trend",
                    style = MaterialTheme.typography.bodySmall.copy(color = textColor),
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize().padding(top = 8.dp, bottom = 4.dp)) {
                    val slotW = size.width / data.size.coerceAtLeast(1)
                    val barW = slotW * 0.44f
                    val points = mutableListOf<Offset>()
                    data.forEachIndexed { idx, (_, value) ->
                        val ratio = value.toFloat() / maxVal.toFloat()
                        val barH = (size.height * ratio).coerceAtLeast(if (value > 0) 6f else 2f)
                        val x = idx * slotW + (slotW - barW) / 2f
                        val y = size.height - barH
                        drawRoundRect(
                            color = if (value > 0) accentColor.copy(alpha = 0.22f) else trackColor,
                            topLeft = Offset(x, y),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        points.add(Offset(x + barW / 2f, y))
                    }
                    val path = Path()
                    points.forEachIndexed { idx, pt ->
                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = path,
                        color = accentColor,
                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                    )
                    points.forEachIndexed { idx, pt ->
                        if (data[idx].second > 0) {
                            drawCircle(color = accentColor, radius = 4.5f, center = pt)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            data.forEach { (dayLabel, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = textColor,
                            fontSize = 10.sp
                        )
                    )
                    if (value > 0) {
                        Text(
                            text = "$value$unitSuffix",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = accentColor,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimeLimitGateDialog(
    limitMinutes: Int,
    onDismiss: () -> Unit,
    onOpenParent: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = SimianAmber,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Good session today",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Text(
                text = "You reached your $limitMinutes-min daily limit. Take a breather and come back tomorrow, or ask a parent or teacher to adjust limits.",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Sounds good", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onOpenParent) {
                Text("Parent / Teacher")
            }
        }
    )
}

@Composable
fun PuzzleCapGateDialog(
    capCount: Int,
    onDismiss: () -> Unit,
    onPlayMathInstead: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.HourglassTop,
                contentDescription = null,
                tint = SimianCyan,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "$capCount/$capCount puzzles done",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Text(
                text = "You hit today's puzzle cap — no endless feed here. You can still play a quick math match or wrap up for the day.",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            TextButton(onClick = onPlayMathInstead) {
                Text("Play Math", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Take a break")
            }
        }
    )
}
