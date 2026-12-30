package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateKeys
import com.example.data.GameId
import com.example.engine.PuzzleEngine
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SimianAmber
import com.example.ui.theme.SimianCoral
import com.example.ui.theme.SimianCyan
import com.example.ui.theme.SimianMint
import com.example.ui.theme.SimianViolet
import com.example.util.SoundEffects

@Composable
fun PuzzleGameScreen(
    gameId: GameId,
    grade: Int,
    isDailyPuzzle: Boolean,
    soundEnabled: Boolean,
    onExit: () -> Unit,
    onFinish: (
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        avgSpeedMs: Long,
        durationSeconds: Int,
        weakTopics: List<String>
    ) -> Unit
) {
    BackHandler { onExit() }
    val seed = remember(isDailyPuzzle, gameId) {
        if (isDailyPuzzle) PuzzleEngine.daySeed(DateKeys.todayKey()) else null
    }
    val startMs = remember { System.currentTimeMillis() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onExit, modifier = Modifier.testTag("puzzle_exit_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        if (isDailyPuzzle) "Daily · ${gameId.title}" else gameId.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "Grade $grade · Solo Puzzle",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        when (gameId) {
            GameId.MINI_SUDOKU -> MiniSudokuBoard(grade, seed, soundEnabled) { ok, mistakes ->
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                val score = (120 - mistakes * 12).coerceAtLeast(40)
                onFinish(score, if (ok) 1 else 0, 1, sec * 1000L, sec, if (mistakes > 1) listOf("Sudoku Logic") else emptyList())
            }
            GameId.CROSS_MATH -> CrossMathBoard(grade, seed, soundEnabled) { ok, mistakes ->
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                val score = (110 - mistakes * 15).coerceAtLeast(35)
                onFinish(score, if (ok) 1 else 0, 1, sec * 1000L, sec, if (mistakes > 0) listOf("Algebra") else emptyList())
            }
            GameId.CAGE_ARITHMETIC -> CageArithmeticBoard(seed, soundEnabled) { ok, mistakes ->
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                val score = (130 - mistakes * 12).coerceAtLeast(40)
                onFinish(score, if (ok) 1 else 0, 1, sec * 1000L, sec, if (mistakes > 1) listOf("Multiplication") else emptyList())
            }
            else -> NumberMazeBoard(grade, seed, soundEnabled) { ok, stepsUsed ->
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                val score = if (ok) (120 - stepsUsed * 8).coerceAtLeast(50) else 25
                onFinish(score, if (ok) 1 else 0, 1, sec * 1000L, sec, if (!ok) listOf("Addition") else emptyList())
            }
        }
    }
}

@Composable
private fun MiniSudokuBoard(
    grade: Int,
    seed: Long?,
    soundEnabled: Boolean,
    onSolved: (Boolean, Int) -> Unit
) {
    val puzzle = remember(grade, seed) { PuzzleEngine.generateMiniSudoku(grade, seed) }
    var grid by remember(puzzle) { mutableStateOf(puzzle.givens) }
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var mistakes by remember { mutableIntStateOf(0) }
    var hintText by remember { mutableStateOf("Tap an empty cell, then pick a number 1–${puzzle.size}.") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            for (r in 0 until puzzle.size) {
                if (r > 0 && r % puzzle.boxRows == 0) Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (c in 0 until puzzle.size) {
                        if (c > 0 && c % puzzle.boxCols == 0) Spacer(Modifier.width(4.dp))
                        val isGiven = puzzle.givens[r][c] != 0
                        val value = grid[r][c]
                        val isSel = selected == (r to c)
                        val isWrong = value != 0 && !isGiven && value != puzzle.solution[r][c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isSel -> SimianMint.copy(alpha = 0.25f)
                                        isWrong -> SimianCoral.copy(alpha = 0.22f)
                                        isGiven -> MaterialTheme.colorScheme.surfaceContainerHighest
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                )
                                .border(
                                    if (isSel) 2.dp else 1.dp,
                                    if (isSel) SimianMint else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable(enabled = !isGiven) { selected = r to c },
                            contentAlignment = Alignment.Center
                        ) {
                            if (value != 0) {
                                Text(
                                    text = "$value",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = MonoFontFamily,
                                        color = when {
                                            isWrong -> SimianCoral
                                            isGiven -> MaterialTheme.colorScheme.onSurface
                                            else -> SimianMint
                                        },
                                        fontWeight = if (isGiven) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    Text(
        text = "$hintText  ·  Mistakes: $mistakes",
        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..puzzle.size).forEach { digit ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        val cell = selected ?: return@clickable
                        val (r, c) = cell
                        if (puzzle.givens[r][c] != 0) return@clickable
                        grid = grid.mapIndexed { ri, row ->
                            if (ri != r) row else row.mapIndexed { ci, v -> if (ci == c) digit else v }
                        }
                        if (digit == puzzle.solution[r][c]) {
                            SoundEffects.playCorrect(soundEnabled)
                            hintText = "Nice placement!"
                            if (grid == puzzle.solution) {
                                SoundEffects.playWin(soundEnabled)
                                onSolved(true, mistakes)
                            }
                        } else {
                            mistakes++
                            SoundEffects.playWrong(soundEnabled)
                            hintText = "Check row, column & box — try another digit."
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "$digit",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily)
                    )
                }
            }
        }
    }
}

@Composable
private fun CrossMathBoard(
    grade: Int,
    seed: Long?,
    soundEnabled: Boolean,
    onSolved: (Boolean, Int) -> Unit
) {
    val puzzle = remember(grade, seed) { PuzzleEngine.generateCrossMath(grade, seed) }
    var filled by remember(puzzle) {
        mutableStateOf(List(4) { i -> if (i == puzzle.prefilledIndex) puzzle.solution[i] else null })
    }
    var activeSlot by remember { mutableIntStateOf((0..3).first { it != puzzle.prefilledIndex }) }
    var mistakes by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Tap a blank box, then pick a number below.") }

    @Composable
    fun CellBox(index: Int, modifier: Modifier = Modifier) {
        val isPrefilled = index == puzzle.prefilledIndex
        val isSelected = activeSlot == index && !isPrefilled
        val v = filled[index]
        Box(
            modifier = modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    when {
                        isSelected -> SimianMint.copy(alpha = 0.22f)
                        isPrefilled -> MaterialTheme.colorScheme.surfaceContainerHighest
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    }
                )
                .border(
                    if (isSelected) 2.dp else 1.dp,
                    if (isSelected) SimianMint else MaterialTheme.colorScheme.outline,
                    RoundedCornerShape(16.dp)
                )
                .clickable(enabled = !isPrefilled) { activeSlot = index },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = v?.toString() ?: "?",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = MonoFontFamily,
                    color = if (isPrefilled) MaterialTheme.colorScheme.onSurface else SimianMint
                )
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 0
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CellBox(0)
                Text(puzzle.rowOps[0], style = MaterialTheme.typography.headlineMedium.copy(color = SimianCyan))
                CellBox(1)
                Text("=", style = MaterialTheme.typography.headlineMedium)
                Text("${puzzle.rowTargets[0]}", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily, color = SimianAmber))
            }
            // Col operators
            Row(horizontalArrangement = Arrangement.spacedBy(92.dp)) {
                Text(puzzle.colOps[0], style = MaterialTheme.typography.headlineMedium.copy(color = SimianCyan))
                Text(puzzle.colOps[1], style = MaterialTheme.typography.headlineMedium.copy(color = SimianCyan))
            }
            // Row 1
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CellBox(2)
                Text(puzzle.rowOps[1], style = MaterialTheme.typography.headlineMedium.copy(color = SimianCyan))
                CellBox(3)
                Text("=", style = MaterialTheme.typography.headlineMedium)
                Text("${puzzle.rowTargets[1]}", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily, color = SimianAmber))
            }
            // Col equals
            Row(horizontalArrangement = Arrangement.spacedBy(96.dp)) {
                Text("=", style = MaterialTheme.typography.titleLarge)
                Text("=", style = MaterialTheme.typography.titleLarge)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(82.dp)) {
                Text("${puzzle.colTargets[0]}", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily, color = SimianAmber))
                Text("${puzzle.colTargets[1]}", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily, color = SimianAmber))
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    Text(message, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(12.dp))

    // Number choices
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        puzzle.choices.chunked(3).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { num ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (activeSlot == puzzle.prefilledIndex) return@clickable
                                val updated = filled.toMutableList()
                                updated[activeSlot] = num
                                filled = updated
                                val nextEmpty = (0..3).firstOrNull { updated[it] == null && it != puzzle.prefilledIndex }
                                if (nextEmpty != null) activeSlot = nextEmpty
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("$num", style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily))
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    GradientPrimaryButton(
        text = "Check Grid",
        enabled = filled.all { it != null },
        onClick = {
            if (filled.mapNotNull { it } == puzzle.solution) {
                SoundEffects.playWin(soundEnabled)
                onSolved(true, mistakes)
            } else {
                mistakes++
                SoundEffects.playWrong(soundEnabled)
                message = "One or more lines don't match yet — check again!"
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CageArithmeticBoard(
    seed: Long?,
    soundEnabled: Boolean,
    onSolved: (Boolean, Int) -> Unit
) {
    val puzzle = remember(seed) { PuzzleEngine.generateCageArithmetic(seed) }
    val cageColors = listOf(SimianMint, SimianCyan, SimianAmber, SimianViolet)
    var grid by remember(puzzle) { mutableStateOf(List(4) { List(4) { 0 } }) }
    var selected by remember { mutableStateOf(0 to 0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var hint by remember { mutableStateOf("No repeats in any row/column. Each colored cage hits its target.") }

    val cellToCage = remember(puzzle) {
        buildMap {
            puzzle.cages.forEach { cage ->
                cage.cells.forEach { cell -> put(cell, cage) }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            for (r in 0 until 4) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (c in 0 until 4) {
                        val cage = cellToCage[r to c]
                        val tint = cageColors[(cage?.colorIndex ?: 0) % cageColors.size]
                        val isAnchor = cage?.cells?.first() == (r to c)
                        val isSel = selected == (r to c)
                        val value = grid[r][c]
                        val isWrong = value != 0 && value != puzzle.solution[r][c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tint.copy(alpha = if (isSel) 0.30f else 0.13f))
                                .border(
                                    if (isSel) 2.5.dp else 1.5.dp,
                                    if (isSel) MaterialTheme.colorScheme.onSurface else tint.copy(alpha = 0.7f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selected = r to c }
                        ) {
                            if (isAnchor && cage != null) {
                                Text(
                                    text = cage.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        color = tint,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(5.dp)
                                )
                            }
                            if (value != 0) {
                                Text(
                                    text = "$value",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        color = if (isWrong) SimianCoral else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    Text(
        "$hint · Mistakes: $mistakes",
        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        (1..4).forEach { digit ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        val (r, c) = selected
                        grid = grid.mapIndexed { ri, row ->
                            if (ri != r) row else row.mapIndexed { ci, v -> if (ci == c) digit else v }
                        }
                        if (digit == puzzle.solution[r][c]) {
                            SoundEffects.playCorrect(soundEnabled)
                            hint = "Matches cage logic!"
                            if (grid == puzzle.solution) {
                                SoundEffects.playWin(soundEnabled)
                                onSolved(true, mistakes)
                            }
                        } else {
                            mistakes++
                            SoundEffects.playWrong(soundEnabled)
                            hint = "Try a different number for this cage."
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("$digit", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily))
                }
            }
        }
    }
}

@Composable
private fun NumberMazeBoard(
    grade: Int,
    seed: Long?,
    soundEnabled: Boolean,
    onSolved: (Boolean, Int) -> Unit
) {
    val puzzle = remember(grade, seed) { PuzzleEngine.generateNumberMaze(grade, seed) }
    var current by remember(puzzle) { mutableIntStateOf(puzzle.start) }
    var steps by remember(puzzle) { mutableIntStateOf(0) }
    var history by remember(puzzle) { mutableStateOf(listOf(puzzle.start.toString())) }
    var status by remember { mutableStateOf("Reach ${puzzle.target} in ${puzzle.maxSteps} moves or fewer!") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TARGET: ${puzzle.target}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = SimianAmber))
                Text("MOVES: $steps/${puzzle.maxSteps}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = SimianCyan))
            }
            Text(
                text = "$current",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = 62.sp,
                    color = if (current == puzzle.target) SimianMint else MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = history.joinToString(" → "),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall.copy(color = SimianCyan),
                textAlign = TextAlign.Center
            )
        }
    }

    Spacer(Modifier.height(18.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        puzzle.operations.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { op ->
                    val nextVal = op.apply(current)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = nextVal != null && steps < puzzle.maxSteps) {
                                val v = nextVal ?: return@clickable
                                current = v
                                steps++
                                history = history + "$v"
                                if (v == puzzle.target) {
                                    SoundEffects.playWin(soundEnabled)
                                    onSolved(true, steps)
                                } else if (steps >= puzzle.maxSteps) {
                                    SoundEffects.playWrong(soundEnabled)
                                    status = "Out of moves — tap Reset to try again!"
                                } else {
                                    SoundEffects.playTick(soundEnabled)
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = if (nextVal != null) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = op.label,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = if (nextVal != null) SimianMint else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    OutlinedButton(
        onClick = {
            current = puzzle.start
            steps = 0
            history = listOf(puzzle.start.toString())
            status = "Hint: start with ${puzzle.optimalPath.firstOrNull() ?: ""}"
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp)
    ) {
        Icon(Icons.Rounded.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Reset Path")
    }
}
