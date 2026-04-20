package year2024.day11

import runMain
import java.io.File

data class Input(val stones: List<Long>)

fun parseInput(text: String) = Input(text.trim().split(" ").map { it.toLong() })

class Solver(private val input: Input, private val clickCount: Int) {
    private data class Args(val stone: Long, val clicksRemaining: Int)
    private val memory = mutableMapOf<Args, Long>()
    fun solve() = input.stones.sumOf { click(it, clickCount) }

    private fun click(stone: Long, count: Int): Long = memory.getOrPut(Args(stone, count)) {
        if (count == 0) {
            1L
        }
        else succ(stone).sumOf { click(it, count - 1) }
    }

    private fun succ(stone: Long) = when {
        stone == 0L -> listOf(1L)
        numberOfDigits(stone).mod(2) == 0 -> splitNumber(stone)
        else -> listOf(stone * 2024L)
    }

    private fun splitNumber(n: Long): List<Long> {
        val digits = numberOfDigits(n)
        var power = 1L
        repeat(digits /2) {
            power *= 10L
        }

        return listOf(n / power, n % power)
    }

    private fun numberOfDigits(n: Long): Int {
        var result = 0
        var limit = 1L
        while (limit <= n) {
            limit *= 10L
            result ++
        }
        return result
    }
}

fun main() {
    runMain {
        readInput { parseInput(file.readText()) }
        test("example")
        test("input")
        solver { Solver(it, 25).solve() }
        solver { Solver(it, 75).solve() }
    }
}