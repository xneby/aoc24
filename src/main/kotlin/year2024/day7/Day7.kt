package year2024.day7

import runMain
import java.io.File

data class Equation(val result: Long, val numbers: List<Long>) {
    fun canBeSolved(ops: List<(Long, Long) -> Long>) = result in possibleResults(ops, numbers, result)
}

data class Input(val equations: List<Equation>)

fun possibleResults(ops: List<(Long, Long) -> Long>, numbers: List<Long>, limit: Long) = buildSet {
    addPossibleResults(ops, numbers[0], 1, numbers, limit)
}

fun MutableSet<Long>.addPossibleResults(ops: List<(Long, Long) -> Long>, lhs: Long, idx: Int, rhs: List<Long>, limit: Long) {
    if (lhs > limit) return
    if (idx >= rhs.size) add(lhs)
    else {
        for (op in ops) {
            addPossibleResults(ops, op(lhs, rhs[idx]), idx + 1, rhs, limit)
        }
    }
}


fun parseEquation(line: String): Equation {
    val (resultStr, numbersStr) = line.split(":")
    return Equation(resultStr.toLong(), numbersStr.trim().split(" ").map { it.toLong() })
}

fun parseInput(lines: List<String>) = Input(lines.map { parseEquation(it) })

fun sum(a: Long, b: Long) = a + b
fun product(a: Long, b: Long) = a * b
fun concat(a: Long, b: Long) = (a.toString() + b.toString()).toLong()

fun solveEasy(input: Input) = input.equations.filter { it.canBeSolved(listOf(::sum, ::product)) }.sumOf { it.result }
fun solveHard(input: Input) = input.equations.filter { it.canBeSolved(listOf(::sum, ::product, ::concat)) }.sumOf { it.result }

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}