package year2015.day25

import math.powmod
import runMain
import utils.parse

data class Input(val row: Int, val column: Int)

fun parseInput(s: String) =
    s.parse<Input>("""To continue, please consult the code grid in the manual.  Enter the code at row (\d+), column (\d+).""")

fun getSeqNumber(input: Input) = (input.row + input.column - 2) * (input.row + input.column - 1) / 2 + input.column - 1

fun solveEasy(input: Input) =
    20151125L * powmod(252533L, getSeqNumber(input).toLong(), 33554393L) % 33554393L

fun main() {
    runMain {
        readInput { parseInput(file.readText()) }
        test("example")
        test("input")
        solver(::solveEasy)
    }
}