package year2016.day2

import board.BPos
import board.BVec
import board.Board
import runMain

val easyBoard = Board.create<Char?>(listOf('1'..'3', '4'..'6', '7'..'9'))
val hardBoard = Board.create(
    listOf(
        "..1..",
        ".234.",
        "56789",
        ".ABC.",
        "..D.."
    ).map { it.map { it.takeIf { it != '.' } } })

fun solve(input: List<List<BVec>>, board: Board<Char?>) = input.runningFold(board.getAll().single {it.value == '5'}.position()) { acc, dirs ->
    dirs.fold(acc) { prev, vec ->
        if (board.getOrNull(prev + vec)?.value != null) prev + vec else prev
    }
}.drop(1).joinToString("") { board[it].value.toString() }

fun solveEasy(input: List<List<BVec>>) = solve(input, easyBoard)
fun solveHard(input: List<List<BVec>>) = solve(input, hardBoard)

fun main() {
    runMain {
        readInput { file.readLines().map { it.map { BVec.fromUDLRChar(it) } } }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}