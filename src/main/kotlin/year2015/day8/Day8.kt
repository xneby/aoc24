package year2015.day8

import runMain

fun getMemorySize(s: String) = getMemorySizeFrom(s.dropLast(1), 1)

fun getMemorySizeFrom(s: String, idx: Int): Int = when {
    idx >= s.length -> 0
    s[idx] == '\\' && s[idx + 1] == 'x' -> 1 + getMemorySizeFrom(s, idx + 4)
    s[idx] == '\\' -> 1 + getMemorySizeFrom(s, idx + 2)
    else -> 1 + getMemorySizeFrom(s, idx + 1)
}

fun solveEasy(input: List<String>) = input.sumOf { it.length - getMemorySize(it) }
fun solveHard(input: List<String>) = input.sumOf {  it.count { it in "\\\"" } + 2 }

fun main() {
    runMain {
        readInput { file.readLines() }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}