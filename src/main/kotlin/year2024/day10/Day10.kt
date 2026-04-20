package year2024.day10

import board.Board
import board.BPos
import runMain
import java.io.File

fun parseInput(lines: List<String>) = Board.alike(lines) { x, y -> lines[x][y].digitToInt() }

fun countDestinations(square: Board<Int>.IndexedSquare): Int {
    val destinations = mutableSetOf<BPos>()
    countDestinations(destinations, square)
    return destinations.size
}

fun countDestinations(
    destinations: MutableSet<BPos>, square: Board<Int>.IndexedSquare
) {
    if (square.value == 9) destinations.add(square.position())
    else {
        for (n in square.fourWaysNeighbours()) {
            if (n.value == square.value + 1) {
                countDestinations(destinations, n)
            }
        }
    }
}

fun getScore(start: Board<Int>.IndexedSquare) = if (start.value == 0) countDestinations(start) else 0

class RatingCalculator(private val board: Board<Int>) {
    private val memory = mutableMapOf<BPos, Int>()
    fun sumAll() = board.getAll().filter { it.value == 0 }.sumOf { calcRating(it) }

    private fun calcRating(square: Board<Int>.IndexedSquare): Int = memory.getOrPut(square.position()) {
        if (square.value == 9) 1
        else square.fourWaysNeighbours().filter { neigh -> neigh.value == square.value + 1 }.sumOf { calcRating(it) }
    }
}

fun solveEasy(input: Board<Int>) = input.getAll().sumOf { getScore(it) }
fun solveHard(input: Board<Int>) = RatingCalculator(input).sumAll()

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}