package year2024.day19

import runMain
import utils.blocks
import java.io.File

data class Input(val towels: List<String>, val patterns: List<String>)

fun parseInput(lines: List<String>): Input {
    val (towels, patterns) = lines.blocks()
    return Input(towels.single().split(", "), patterns)
}

class ConcatenationChecker(private val superString: String, private val subStrings: List<String>) {
    private val memory = mutableMapOf(0 to 1L)
    private fun count(l: Int): Long = memory.getOrPut(l) {
        subStrings.filter { substring ->
            l >= substring.length && superString.substring(l - substring.length, l) == substring
        }.sumOf { substring -> count(l - substring.length) }
    }

    fun count() = count(superString.length)
    fun check() = count() != 0L
}

fun String.isConcatenationOf(substrings: List<String>) = ConcatenationChecker(this, substrings).check()
fun String.countConcatenationsOf(substrings: List<String>) = ConcatenationChecker(this, substrings).count()

fun solveEasy(input: Input) = input.patterns.count { it.isConcatenationOf(input.towels) }
fun solveHard(input: Input) = input.patterns.sumOf { it.countConcatenationsOf(input.towels) }

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}