package year2016.day8

import board.Board
import runMain
import utils.parseAny
import utils.parseCase

data class Input(val commands: List<Command>, val boardSize: Size)

sealed interface Command
data class DrawRect(val columns: Int, val rows: Int) : Command
data class RotateRow(val row: Int, val count: Int) : Command
data class RotateColumn(val column: Int, val count: Int) : Command
data class Size(val rows: Int, val columns: Int)

fun parseCommand(s: String) = s.parseAny {
    parseCase<DrawRect>("""rect (\d+)x(\d+)""")
    parseCase<RotateRow>("""rotate row y=(\d+) by (\d+)""")
    parseCase<RotateColumn>("""rotate column x=(\d+) by (\d+)""")
}

fun executeCommands(input: Input) =
    input.commands.fold(Board.create(input.boardSize.rows, input.boardSize.columns) { r, c -> false }) { acc, cmd ->
        when (cmd) {
            is DrawRect -> acc.map { sq -> sq.r < cmd.rows && sq.c < cmd.columns || sq.value }
            is RotateColumn -> acc.map { sq -> if (sq.c == cmd.column) acc[(sq.r - cmd.count).mod(acc.height), sq.c].value else sq.value }
            is RotateRow -> acc.map { sq -> if (sq.r == cmd.row) acc[sq.r, (sq.c - cmd.count).mod(acc.width)].value else sq.value }
        }
    }

fun solveEasy(input: Input) =executeCommands(input).getAll().count()
fun solveHard(input: Input) = executeCommands(input).print { if (it) "#" else " "}

fun main() {
    runMain {
        val sizes = mapOf(
            "example" to Size(3, 7),
            "input" to Size(6, 50)
        )
        readInput { Input(file.readLines().map { parseCommand(it) }, sizes.getValue(name)) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}