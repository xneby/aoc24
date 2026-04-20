package year2024.day1

import java.io.File
import kotlin.math.abs

private data class Input(val lefts: List<Int>, val rights: List<Int>)

private fun readInput() = File("tests/easy-1.txt").useLines { lines ->
    val lefts = mutableListOf<Int>()
    val rights = mutableListOf<Int>()

    for (line in lines) {
        val (l, r) = line.split("\\s+".toRegex()).map { it.toInt() }
        lefts.add(l)
        rights.add(r)
    }

    Input(lefts, rights)
}

private fun solveEasy(input: Input) = input.lefts.sorted().zip(input.rights.sorted()).sumOf { (l, r) -> abs(l - r) }

private fun solveHard(input: Input): Int {
    val counts = input.rights.groupBy {it}.mapValues { it.value.size }
    return input.lefts.sumOf { it * counts.getOrDefault(it, 0)}
}

fun main() {
    val input = readInput()
    println(solveEasy(input))
    println(solveHard(input))
}