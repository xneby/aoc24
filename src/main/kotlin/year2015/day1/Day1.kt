package year2015.day1

import runMain
import java.io.File

fun floorSequence(input: String) = input.runningFold(0) { acc, c ->
    acc + when (c) {
        '(' -> 1
        ')' -> -1
        else -> error("invalid character")
    }
}

fun solveEasy(input: String) = floorSequence(input).last()

fun solveHard(input: String) = floorSequence(input).indexOf(-1)


fun main() {
    runMain {
        readInput { file.readText() }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}