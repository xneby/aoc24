package year2024.day5

import runMain
import java.io.File

data class OrderRequirement(val before: Int, val after: Int)
data class Manual(val pages: List<Int>) {
    val middlePage get() = pages[pages.size / 2]
    fun holdsRequirements(requirements: List<OrderRequirement>): Boolean {
        val indices = pages.mapIndexed { idx, page -> page to idx }.toMap()
        return requirements.all { req ->
            val left = indices[req.before]
            val right = indices[req.after]
            left == null || right == null || left < right
        }
    }

    fun sort(requirements: List<OrderRequirement>) = Manual(buildList {
        val values = pages.toMutableSet()
        while (values.isNotEmpty()) {
            val first = values.first { page -> requirements.all { req -> req.after != page || req.before !in values}}
            add(first)
            values.remove(first)
        }
    })
}

data class Input(val requirements: List<OrderRequirement>, val manuals: List<Manual>)

fun parseRequirements(lines: List<String>) = lines.map {
    val (leftStr, rightStr) = it.split("|")
    OrderRequirement(leftStr.toInt(), rightStr.toInt())
}

fun parseManuals(lines: List<String>) = lines.map { line ->
    Manual(line.split(",").map { it.toInt() })
}

fun parseInput(lines: List<String>): Input {
    val emptyLineIndex = lines.indexOfFirst { it.isBlank() }
    val requirementsPart = lines.subList(0, emptyLineIndex)
    val manualsPart = lines.subList(emptyLineIndex + 1, lines.size)
    return Input(parseRequirements(requirementsPart), parseManuals(manualsPart))
}

fun solveEasy(input: Input) = input.manuals.filter { it.holdsRequirements(input.requirements) }.sumOf { it.middlePage }

fun solveHard(input: Input) = input.manuals.filter { !(it.holdsRequirements(input.requirements)) }
    .sumOf { it.sort(input.requirements).middlePage }

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}