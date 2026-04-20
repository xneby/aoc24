package year2015.day18

import board.Board
import runMain
import utils.iterate

data class Input(val board: Board<LightState>, val iterations: Int)
enum class LightState { LIGHT, DARK }

fun parseInput(lines: List<String>, iterations: Int) = Input(Board.alike(lines) { r, c ->
    when (lines[r][c]) {
        '#' -> LightState.LIGHT
        '.' -> LightState.DARK
        else -> error("invalid character")
    }
}, iterations)

fun nextBoard(board: Board<LightState>) = Board.alike(board) { r, c ->
    val state = board[r, c].value
    val neighbourCount = board[r, c].eightWaysNeighbours().count { it.value == LightState.LIGHT }
    when (state) {
        LightState.LIGHT -> if (neighbourCount == 2 || neighbourCount == 3) LightState.LIGHT else LightState.DARK
        LightState.DARK -> if (neighbourCount == 3) LightState.LIGHT else LightState.DARK
    }
}

fun fourCorners(board: Board<LightState>) = board.map {
    if (it.position() in board.corners().map { it.position() }) LightState.LIGHT
    else it.value
}

fun solveEasy(input: Input) =
    iterate(input.board, input.iterations) { nextBoard(it) }.getAll().count { it.value == LightState.LIGHT }

fun solveHard(input: Input) =
    iterate(input.board, input.iterations) { fourCorners(nextBoard(it)) }.getAll()
        .count { it.value == LightState.LIGHT }

fun main() {
    runMain {
        val iterations = mapOf("example" to 4, "input" to 100)
        readInput { parseInput(file.readLines(), iterations.getValue(name)) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}