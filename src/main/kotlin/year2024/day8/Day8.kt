package year2024.day8

import board.Board
import math.intsFrom
import runMain
import java.io.File

sealed interface Square {
    data object Empty : Square
    data class Antenna(val frequency: Char) : Square
}

fun parseInput(lines: List<String>) = Board.alike(lines) { x, y ->
    when (lines[x][y]) {
        '.' -> Square.Empty
        else -> Square.Antenna(lines[x][y])
    }
}

data class Coords(val x: Int, val y: Int)

fun solveEasy(input: Board<Square>) = input.getAll().groupBy { square -> square.value }
    .filterKeys { k -> k is Square.Antenna }.values.fold(emptySet<Coords>()) { antinodes, squares ->
    antinodes + buildSet {
        fun add(x: Int, y: Int) {
            if (x in 0..<input.height && y in 0..<input.width)
                add(Coords(x, y))
        }
        for (s1 in squares) {
            for (s2 in squares) {
                if (s1 != s2) {
                    add(2 * s1.r - s2.r, 2 * s1.c - s2.c)
                }
            }
        }
    }
}.size

fun solveHard(input: Board<Square>) = input.getAll().groupBy { square -> square.value }
    .filterKeys { k -> k is Square.Antenna }.values.fold(emptySet<Coords>()) { antinodes, squares ->
    antinodes + buildSet {
        for (s1 in squares) {
            for (s2 in squares) {
                if (s1 != s2) {
                    intsFrom(0).map { it -> Coords((it + 1) * s1.r - it * s2.r, (it + 1) * s1.c - it * s2.c) }
                        .takeWhile { coords -> coords.x in 0..<input.height && coords.y in 0..<input.width }
                        .forEach { add(it) }
                }
            }
        }
    }
}.size

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}