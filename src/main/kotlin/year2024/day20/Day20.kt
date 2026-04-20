package year2024.day20

import board.BPos
import board.BVec
import board.Board
import runMain
import utils.BFS
import java.io.File

enum class Square { EMPTY, OBSTACLE, START, END }

fun parseInput(lines: List<String>) = Board.alike(lines) { x, y ->
    when (lines[x][y]) {
        '.' -> Square.EMPTY
        '#' -> Square.OBSTACLE
        'S' -> Square.START
        'E' -> Square.END
        else -> error("invalid character")
    }
}

fun Board<Square>.startPosition() = getAll().single { it.value == Square.START }.position()
fun Board<Square>.endPosition() = getAll().single { it.value == Square.END }.position()

class EasyBFS(val board: Board<Square>, val startPos: BPos) : BFS<BPos>() {
    override fun initialStates() = listOf(startPos)

    override fun neighbours(state: BPos) = BVec.fourWays.map { state + it }.filter {
        val sq = board.getOrNull(it)
        sq != null && sq.value != Square.OBSTACLE
    }
}

data class Cheat(val startPos: BPos, val endPos: BPos, val savedTime: Int)

fun generateVecs(length: Int): Set<Pair<BVec, Int>> = when (length) {
    0 -> setOf(BVec.ZERO to 0)
    else -> buildSet {
        for ((v1, t) in generateVecs(length - 1)) {
            add(v1 to t)
            for (v2 in BVec.fourWays) {
                add(v1 + v2 to t + 1)
            }
        }
    }.groupBy { it.first }.mapValues { it.value.minOf { it.second } }.toList().toSet()
}

fun listCheats(input: Board<Square>, cheatTime: Int): List<Cheat> {
    val start = input.startPosition()
    val end = input.endPosition()

    val fromStart = EasyBFS(input, start)
    val fromEnd = EasyBFS(input, end)

    val vecs = generateVecs(cheatTime)

    val bestTime = fromStart.getCost(end) ?: error("no path")

    return buildList {
        for (start in input.getAll()) {
            if (start.value == Square.OBSTACLE) continue
            for ((v, vt) in vecs) {
                val end = input.getOrNull(start.position() + v) ?: continue
                if (end.value == Square.OBSTACLE) continue

                val fromStartToJump = fromStart.getCost(start.position()) ?: continue
                val fromLandToEnd = fromEnd.getCost(end.position()) ?: continue
                val savedTime = bestTime - (fromStartToJump + fromLandToEnd + vt)
                if (savedTime > 0) {
                    add(Cheat(start.position(), end.position(), savedTime))
                }
            }
        }
    }
}

fun solveEasy(input: Board<Square>) = listCheats(input, 2).count { it.savedTime >= 100 }
fun solveHard(input: Board<Square>) = listCheats(input, 20).count { it.savedTime >= 100 }

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}