package year2015.day3

import board.BPos
import board.BVec
import runMain

fun solveEasy(input: String) = input.runningFold(BPos(0, 0)) { acc, c -> acc + BVec.fromArrowChar(c) }.toSet().size
fun solveHard(input: String) = buildSet {
    val (santa, roboSanta) = input.withIndex().partition { it.index % 2 == 0 }
    for (list in listOf(santa, roboSanta)) {
        addAll(list.runningFold(BPos(0, 0)) { acc, c -> acc + BVec.fromArrowChar(c.value) })
    }
}.size

fun main() {
    runMain {
        readInput { file.readText() }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}