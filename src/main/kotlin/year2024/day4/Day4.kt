package year2024.day4

import board.Board
import runMain
import java.io.File

typealias Input = Board<Char>

fun countPaths(idx: Board<Char>.IndexedSquare, word: String, dir: Pair<Int, Int>): Int {
    if (word[0] != idx.value) return 0
    if (word.length == 1) return 1
    return countPaths(idx.relativeOrNull(dir.first, dir.second) ?: return 0, word.substring(1), dir)
}

val easyDirections = listOf(-1 to -1, -1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to -1, 1 to 0, 1 to 1)

fun solveEasy(input: Input) = input.getAll().sumOf { easyDirections.sumOf { dir -> countPaths(it, "XMAS", dir) } }

fun hasXmas(idx: Board<Char>.IndexedSquare): Boolean {
    if (idx.value != 'A') return false
    val corners = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1).mapNotNull { (dx, dy) -> idx.relativeOrNull(dx, dy) }
    if (corners.size != 4) return false
    val correct = listOf("MMSS", "MSMS", "SMSM", "SSMM")
    return correct.any { corners.zip(it.toList()).all {(s, l) -> s.value == l} }
}

fun solveHard(input: Input) = input.getAll().count { hasXmas(it) }
fun main() {
    runMain {
        readInput {
            file.useLines { seq -> Input.create(seq.toList().map { it.trim().toList() }) }
        }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}