package com.example.engine

import kotlin.math.abs
import kotlin.random.Random

// 1. MINI SUDOKU (4x4 for grades 4-6, 6x6 for grades 7-12)
data class MiniSudokuPuzzle(
    val size: Int,
    val boxRows: Int,
    val boxCols: Int,
    val solution: List<List<Int>>,
    val givens: List<List<Int>> // 0 means empty
)

// 2. CROSS-MATH (2x2 grid with row and column equation results)
data class CrossMathPuzzle(
    val solution: List<Int>, // [a, b, c, d] for top-left, top-right, bottom-left, bottom-right
    val rowOps: List<String>, // [op0, op1]
    val rowTargets: List<Int>,
    val colOps: List<String>, // [op0, op1]
    val colTargets: List<Int>,
    val prefilledIndex: Int,
    val choices: List<Int>
)

// 3. CAGE ARITHMETIC (KenKen-style 4x4)
data class ArithmeticCage(
    val id: Int,
    val label: String, // e.g., "6+", "2−", "12×", "2÷", "3"
    val cells: List<Pair<Int, Int>>, // (row, col)
    val colorIndex: Int
)

data class CageArithmeticPuzzle(
    val size: Int,
    val solution: List<List<Int>>,
    val cages: List<ArithmeticCage>
)

// 4. NUMBER MAZE (reach target from start in exact/max steps using operations)
data class MazeOp(val label: String, val apply: (Int) -> Int?)

data class NumberMazePuzzle(
    val start: Int,
    val target: Int,
    val maxSteps: Int,
    val operations: List<MazeOp>,
    val optimalPath: List<String>
)

object PuzzleEngine {

    fun generateMiniSudoku(grade: Int, seed: Long? = null): MiniSudokuPuzzle {
        val random = if (seed != null) Random(seed) else Random.Default
        val isLarge = grade >= 7
        val size = if (isLarge) 6 else 4
        val boxRows = 2
        val boxCols = if (isLarge) 3 else 2

        val base: List<List<Int>> = if (isLarge) {
            listOf(
                listOf(1, 2, 3, 4, 5, 6),
                listOf(4, 5, 6, 1, 2, 3),
                listOf(2, 3, 1, 5, 6, 4),
                listOf(5, 6, 4, 2, 3, 1),
                listOf(3, 1, 2, 6, 4, 5),
                listOf(6, 4, 5, 3, 1, 2)
            )
        } else {
            listOf(
                listOf(1, 2, 3, 4),
                listOf(3, 4, 1, 2),
                listOf(2, 1, 4, 3),
                listOf(4, 3, 2, 1)
            )
        }

        // Permute digits & swap rows/cols within bands to keep Sudoku rules valid
        val digitPerm = (1..size).shuffled(random)
        var grid = base.map { row -> row.map { v -> digitPerm[v - 1] }.toMutableList() }.toMutableList()

        // Shuffle bands of rows (size/boxRows bands)
        for (band in 0 until (size / boxRows)) {
            val start = band * boxRows
            if (random.nextBoolean()) {
                val tmp = grid[start]
                grid[start] = grid[start + 1]
                grid[start + 1] = tmp
            }
        }
        // Shuffle columns within each box-col stack
        for (stack in 0 until (size / boxCols)) {
            val start = stack * boxCols
            val cols = (start until start + boxCols).shuffled(random)
            val copy = grid.map { it.toList() }
            for (r in 0 until size) {
                for (i in 0 until boxCols) {
                    grid[r][start + i] = copy[r][cols[i]]
                }
            }
        }

        val solution = grid.map { it.toList() }
        val givens = grid.map { it.toMutableList() }
        val removeCount = if (isLarge) {
            when {
                grade <= 8 -> 14
                grade <= 10 -> 17
                else -> 19
            }
        } else {
            if (grade <= 4) 6 else 8
        }

        val coords = (0 until size).flatMap { r -> (0 until size).map { c -> r to c } }.shuffled(random)
        coords.take(removeCount).forEach { (r, c) -> givens[r][c] = 0 }

        return MiniSudokuPuzzle(
            size = size,
            boxRows = boxRows,
            boxCols = boxCols,
            solution = solution,
            givens = givens.map { it.toList() }
        )
    }

    fun generateCrossMath(grade: Int, seed: Long? = null): CrossMathPuzzle {
        val random = if (seed != null) Random(seed) else Random.Default
        val maxVal = when {
            grade <= 5 -> 9
            grade <= 8 -> 14
            else -> 19
        }
        val nums = List(4) { random.nextInt(2, maxVal + 1) }
        val opsPool = if (grade <= 5) listOf("+", "+", "−", "×") else listOf("+", "−", "×")

        fun eval(x: Int, y: Int, op: String): Int = when (op) {
            "+" -> x + y
            "−" -> x - y
            else -> x * y
        }

        val rOp0 = opsPool[random.nextInt(opsPool.size)]
        val rOp1 = opsPool[random.nextInt(opsPool.size)]
        val cOp0 = opsPool[random.nextInt(opsPool.size)]
        val cOp1 = opsPool[random.nextInt(opsPool.size)]

        val rT0 = eval(nums[0], nums[1], rOp0)
        val rT1 = eval(nums[2], nums[3], rOp1)
        val cT0 = eval(nums[0], nums[2], cOp0)
        val cT1 = eval(nums[1], nums[3], cOp1)

        val prefilled = random.nextInt(4)
        val missingValues = nums.filterIndexed { index, _ -> index != prefilled }
        val choicesSet = missingValues.toMutableList()
        while (choicesSet.size < 6) {
            val extra = random.nextInt(1, maxVal + 4)
            if (extra !in choicesSet || choicesSet.size >= 5) {
                choicesSet.add(extra)
            }
        }

        return CrossMathPuzzle(
            solution = nums,
            rowOps = listOf(rOp0, rOp1),
            rowTargets = listOf(rT0, rT1),
            colOps = listOf(cOp0, cOp1),
            colTargets = listOf(cT0, cT1),
            prefilledIndex = prefilled,
            choices = choicesSet.shuffled(random)
        )
    }

    fun generateCageArithmetic(seed: Long? = null): CageArithmeticPuzzle {
        val random = if (seed != null) Random(seed) else Random.Default
        val base = listOf(
            listOf(1, 2, 3, 4),
            listOf(2, 4, 1, 3),
            listOf(3, 1, 4, 2),
            listOf(4, 3, 2, 1)
        )
        val perm = (1..4).shuffled(random)
        val rowsOrder = listOf(0, 1, 2, 3).shuffled(random)
        val solution = rowsOrder.map { r -> base[r].map { perm[it - 1] } }

        // Fixed well-balanced partition patterns of 4x4 into 7-8 cages
        val templates = listOf(
            listOf(
                listOf(0 to 0, 0 to 1),
                listOf(0 to 2, 1 to 2),
                listOf(0 to 3, 1 to 3),
                listOf(1 to 0, 2 to 0),
                listOf(1 to 1, 2 to 1),
                listOf(2 to 2, 2 to 3),
                listOf(3 to 0, 3 to 1),
                listOf(3 to 2, 3 to 3)
            ),
            listOf(
                listOf(0 to 0, 1 to 0),
                listOf(0 to 1, 0 to 2),
                listOf(0 to 3),
                listOf(1 to 1, 1 to 2),
                listOf(1 to 3, 2 to 3),
                listOf(2 to 0, 3 to 0),
                listOf(2 to 1, 2 to 2),
                listOf(3 to 1, 3 to 2, 3 to 3)
            )
        )
        val chosen = templates[random.nextInt(templates.size)]
        val cages = chosen.mapIndexed { idx, cells ->
            val values = cells.map { (r, c) -> solution[r][c] }
            val label = when (values.size) {
                1 -> "${values[0]}"
                2 -> {
                    val a = maxOf(values[0], values[1])
                    val b = minOf(values[0], values[1])
                    val canDiv = (b != 0 && a % b == 0 && a / b > 1)
                    when {
                        canDiv && random.nextInt(100) < 35 -> "${a / b}÷"
                        random.nextInt(100) < 35 -> "${a - b}−"
                        random.nextInt(100) < 50 -> "${a * b}×"
                        else -> "${a + b}+"
                    }
                }
                else -> {
                    if (random.nextBoolean()) "${values.sum()}+"
                    else "${values.reduce { acc, v -> acc * v }}×"
                }
            }
            ArithmeticCage(
                id = idx,
                label = label,
                cells = cells,
                colorIndex = idx % 4
            )
        }

        return CageArithmeticPuzzle(size = 4, solution = solution, cages = cages)
    }

    fun generateNumberMaze(grade: Int, seed: Long? = null): NumberMazePuzzle {
        val random = if (seed != null) Random(seed) else Random.Default
        val opsPool = if (grade <= 5) {
            listOf(
                MazeOp("+2") { it + 2 },
                MazeOp("+3") { it + 3 },
                MazeOp("+5") { it + 5 },
                MazeOp("−1") { if (it > 1) it - 1 else null },
                MazeOp("−2") { if (it > 2) it - 2 else null },
                MazeOp("×2") { if (it <= 45) it * 2 else null }
            )
        } else {
            listOf(
                MazeOp("+3") { it + 3 },
                MazeOp("+7") { it + 7 },
                MazeOp("−4") { if (it > 4) it - 4 else null },
                MazeOp("×2") { if (it <= 60) it * 2 else null },
                MazeOp("×3") { if (it <= 35) it * 3 else null },
                MazeOp("÷2") { if (it % 2 == 0 && it > 2) it / 2 else null }
            )
        }

        val chosenOps = opsPool.shuffled(random).take(4)
        val steps = when {
            grade <= 5 -> 3
            grade <= 8 -> 4
            else -> 4
        }

        var current = random.nextInt(2, 10)
        val start = current
        val path = mutableListOf<String>()
        repeat(steps) {
            val valid = chosenOps.filter { it.apply(current) != null && abs((it.apply(current) ?: current) - current) > 0 }
            val pick = valid.randomOrNull(random) ?: chosenOps.first()
            current = pick.apply(current) ?: (current + 2)
            path.add(pick.label)
        }

        val target = if (current == start) start + 6 else current
        return NumberMazePuzzle(
            start = start,
            target = target,
            maxSteps = steps + 1,
            operations = chosenOps,
            optimalPath = path
        )
    }

    fun daySeed(dayKey: String): Long = dayKey.hashCode().toLong() * 31L + 7919L
}
