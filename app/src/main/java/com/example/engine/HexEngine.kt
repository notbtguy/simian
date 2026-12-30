package com.example.engine

import com.example.data.BotDifficulty
import java.util.PriorityQueue
import kotlin.random.Random

/**
 * Hex board game engine:
 *  - 0 = empty, 1 = Player (Mint: connect LEFT col 0 to RIGHT col size-1)
 *  - 2 = Bot (Amber: connect TOP row 0 to BOTTOM row size-1)
 */
object HexEngine {
    const val EMPTY = 0
    const val PLAYER = 1
    const val BOT = 2

    private val hexDirs = listOf(
        -1 to 0, -1 to 1,
        0 to -1, 0 to 1,
        1 to -1, 1 to 0
    )

    fun neighbors(r: Int, c: Int, size: Int): List<Pair<Int, Int>> =
        hexDirs.map { (dr, dc) -> (r + dr) to (c + dc) }
            .filter { (nr, nc) -> nr in 0 until size && nc in 0 until size }

    fun checkWinner(board: List<List<Int>>): Int {
        val size = board.size
        // Check Player: Left (c=0) -> Right (c=size-1)
        val visitedP = Array(size) { BooleanArray(size) }
        val queueP = ArrayDeque<Pair<Int, Int>>()
        for (r in 0 until size) {
            if (board[r][0] == PLAYER) {
                visitedP[r][0] = true
                queueP.add(r to 0)
            }
        }
        while (queueP.isNotEmpty()) {
            val (r, c) = queueP.removeFirst()
            if (c == size - 1) return PLAYER
            for ((nr, nc) in neighbors(r, c, size)) {
                if (!visitedP[nr][nc] && board[nr][nc] == PLAYER) {
                    visitedP[nr][nc] = true
                    queueP.add(nr to nc)
                }
            }
        }

        // Check Bot: Top (r=0) -> Bottom (r=size-1)
        val visitedB = Array(size) { BooleanArray(size) }
        val queueB = ArrayDeque<Pair<Int, Int>>()
        for (c in 0 until size) {
            if (board[0][c] == BOT) {
                visitedB[0][c] = true
                queueB.add(0 to c)
            }
        }
        while (queueB.isNotEmpty()) {
            val (r, c) = queueB.removeFirst()
            if (r == size - 1) return BOT
            for ((nr, nc) in neighbors(r, c, size)) {
                if (!visitedB[nr][nc] && board[nr][nc] == BOT) {
                    visitedB[nr][nc] = true
                    queueB.add(nr to nc)
                }
            }
        }
        return EMPTY
    }

    /**
     * Computes shortest virtual distance for a side using 0-1 Dijkstra:
     * own stone costs 0, empty costs 1, opponent stone is blocked.
     */
    private fun shortestDistance(board: List<List<Int>>, side: Int): Int {
        val size = board.size
        val inf = 999
        val dist = Array(size) { IntArray(size) { inf } }
        val pq = PriorityQueue<Triple<Int, Int, Int>>(compareBy { it.first })

        if (side == PLAYER) {
            for (r in 0 until size) {
                val cost = when (board[r][0]) {
                    PLAYER -> 0
                    EMPTY -> 1
                    else -> continue
                }
                dist[r][0] = cost
                pq.add(Triple(cost, r, 0))
            }
        } else {
            for (c in 0 until size) {
                val cost = when (board[0][c]) {
                    BOT -> 0
                    EMPTY -> 1
                    else -> continue
                }
                dist[0][c] = cost
                pq.add(Triple(cost, 0, c))
            }
        }

        while (pq.isNotEmpty()) {
            val (d, r, c) = pq.poll() ?: break
            if (d > dist[r][c]) continue
            if (side == PLAYER && c == size - 1) return d
            if (side == BOT && r == size - 1) return d

            for ((nr, nc) in neighbors(r, c, size)) {
                val step = when (board[nr][nc]) {
                    side -> 0
                    EMPTY -> 1
                    else -> continue
                }
                val nd = d + step
                if (nd < dist[nr][nc]) {
                    dist[nr][nc] = nd
                    pq.add(Triple(nd, nr, nc))
                }
            }
        }
        return inf
    }

    fun chooseBotMove(
        board: List<List<Int>>,
        difficulty: BotDifficulty,
        random: Random = Random.Default
    ): Pair<Int, Int> {
        val size = board.size
        val empties = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (board[r][c] == EMPTY) empties.add(r to c)
            }
        }
        if (empties.isEmpty()) return 0 to 0

        // Immediate winning move check (all difficulties except occasionally easy)
        if (difficulty != BotDifficulty.EASY || random.nextBoolean()) {
            for ((r, c) in empties) {
                val test = copyWith(board, r, c, BOT)
                if (checkWinner(test) == BOT) return r to c
            }
        }
        // Immediate block player win
        if (difficulty != BotDifficulty.EASY) {
            for ((r, c) in empties) {
                val test = copyWith(board, r, c, PLAYER)
                if (checkWinner(test) == PLAYER) return r to c
            }
        }

        if (difficulty == BotDifficulty.EASY && random.nextInt(100) < 55) {
            return empties[random.nextInt(empties.size)]
        }

        val center = (size - 1) / 2.0
        val scored = empties.map { (r, c) ->
            val withBot = copyWith(board, r, c, BOT)
            val botDist = shortestDistance(withBot, BOT)
            val playerDist = shortestDistance(withBot, PLAYER)
            val centerBonus = (size - (kotlin.math.abs(r - center) + kotlin.math.abs(c - center))) * 0.18
            val noise = when (difficulty) {
                BotDifficulty.EASY -> random.nextDouble(-1.8, 1.8)
                BotDifficulty.MEDIUM -> random.nextDouble(-0.7, 0.7)
                BotDifficulty.ADAPTIVE -> random.nextDouble(-0.45, 0.45)
                BotDifficulty.HARD -> random.nextDouble(-0.15, 0.15)
            }
            val score = (playerDist - botDist * 1.15) + centerBonus + noise
            (r to c) to score
        }.sortedByDescending { it.second }

        return scored.first().first
    }

    fun copyWith(board: List<List<Int>>, r: Int, c: Int, value: Int): List<List<Int>> {
        return board.mapIndexed { ri, row ->
            if (ri != r) row else row.mapIndexed { ci, cell -> if (ci == c) value else cell }
        }
    }
}
