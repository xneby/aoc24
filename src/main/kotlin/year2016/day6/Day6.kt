package year2016.day6

import runMain

fun solveEasy(strings: List<String>) = strings.first().indices.joinToString("") {idx ->
    strings.map { it[idx] }.groupBy { it }.maxBy { it.value.size }.key.toString()
}

fun solveHard(strings: List<String>) = strings.first().indices.joinToString("") {idx ->
    strings.map { it[idx] }.groupBy { it }.minBy { it.value.size }.key.toString()
}

fun main() {
    runMain {
        readInput { file.readLines() }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}