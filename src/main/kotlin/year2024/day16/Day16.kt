package year2024.day16

import board.BPos
import board.BVec
import board.Board
import runMain
import utils.Dijkstra
import utils.withCost
import java.io.File

enum class Square { WALL, EMPTY, START, END }

fun parseInput(lines: List<String>) = Board.alike(lines) { r, c ->
    when (lines[r][c]) {
        '#' -> Square.WALL
        '.' -> Square.EMPTY
        'S' -> Square.START
        'E' -> Square.END
        else -> error("invalid character")
    }
}

fun Board<Square>.initialSquare() = getAll().single { it.value == Square.START }
fun Board<Square>.finalSquare() = getAll().single { it.value == Square.END }

data class DState(val position: BPos, val direction: BVec)

abstract class AbstractDijkstra(val board: Board<Square>) : Dijkstra<DState>() {
    protected fun neighbours(state: DState, op: (BPos, BVec) -> BPos) = buildList {
        val forwardPos = op(state.position, state.direction)
        if (board.getOrNull(forwardPos)?.value != Square.WALL) {
            add(DState(forwardPos, state.direction) withCost 1)
        }
        add(DState(state.position, state.direction.rotateLeft()) withCost 1000)
        add(DState(state.position, state.direction.rotateRight()) withCost 1000)
    }
}

class ForwardDijkstra(board: Board<Square>) : AbstractDijkstra(board) {
    override fun initialStates() = listOf(DState(board.initialSquare().position(), BVec.E))

    override fun neighbours(state: DState) = neighbours(state, BPos::plus)

    fun solve(): Int {
        val final = board.finalSquare().position()
        return getAllCosts().entries.filter { (s, _) -> s.position == final }.minOf { (_, c) -> c }
    }
}

class BackwardsDijkstra(board: Board<Square>) : AbstractDijkstra(board) {
    override fun initialStates() = BVec.fourWays.map { dir -> DState(board.finalSquare().position(), dir) }

    override fun neighbours(state: DState) = neighbours(state, BPos::minus)
}

fun solveEasy(input: Board<Square>) = ForwardDijkstra(input).solve()
fun solveHard(input: Board<Square>): Int {
    val fwd = ForwardDijkstra(input)
    val bwd = BackwardsDijkstra(input)

    val minCost = fwd.solve()

    return fwd.visitedStates().filter { state ->
        val fc = fwd.getCost(state)
        val bc = bwd.getCost(state)

        fc != null && bc != null && fc + bc == minCost
    }.map { it.position }.toSet().count()
}

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("example2")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}