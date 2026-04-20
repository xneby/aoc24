package year2015.day2

import reader.Reader
import runMain
import java.io.File

data class PresentSize(val l: Int, val w: Int, val h: Int) {
    fun wrappingPaperArea() = 2 * (l * w + w * h + h * l) + slackArea()
    fun slackArea(): Int {
        val (lo, mi) = listOf(l, w, h).sorted()
        return lo * mi
    }

    fun ribbonLength(): Int {
        val (lo, mi) = listOf(l, w, h).sorted()
        return l * w * h + 2 * (lo + mi)
    }
}

fun parseInput(lines: List<String>) = lines.map { line ->
    Reader.read(line) {
        val l = int()
        literal("x")
        val w = int()
        literal("x")
        val h = int()

        PresentSize(l, w, h)
    }
}

fun solveEasy(input: List<PresentSize>) = input.sumOf { it.wrappingPaperArea() }
fun solveHard(input: List<PresentSize>) = input.sumOf { it.ribbonLength() }

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}