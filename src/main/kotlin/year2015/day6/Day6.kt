package year2015.day6

import board.BPos
import board.BRect
import runMain
import utils.cartesianProduct
import utils.parseAny
import utils.parseCase
import kotlin.math.max

enum class CommandOp(val apply: (Boolean) -> Boolean, val applyHard: (Int) -> Int) {
    TURN_ON({ true }, { it + 1 }), TOGGLE({ !it }, { it + 2 }), TURN_OFF({ false }, { max(it - 1, 0) })
}

data class Command(val op: CommandOp, val rect: BRect)

fun parseCommand(s: String) = s.parseAny {
    parseCase("""turn on (\d+),(\d+) through (\d+),(\d+)""") { Command(CommandOp.TURN_ON, it) }
    parseCase("""turn off (\d+),(\d+) through (\d+),(\d+)""") { Command(CommandOp.TURN_OFF, it) }
    parseCase("""toggle (\d+),(\d+) through (\d+),(\d+)""") { Command(CommandOp.TOGGLE, it) }
}

private const val areaSize = 1000
fun solveEasy(commands: List<Command>) = cartesianProduct(0..<areaSize, 0..<areaSize) { r, c ->
    val pos = BPos(r, c)
    commands.filter { pos in it.rect }.fold(false) { acc, cmd -> cmd.op.apply(acc) }
}.count { it }

fun solveHard(commands: List<Command>) = cartesianProduct(0..<areaSize, 0..<areaSize) { r, c ->
    val pos = BPos(r, c)
    commands.filter { pos in it.rect }.fold(0) { acc, cmd -> cmd.op.applyHard(acc) }
}.sumOf { it }

fun main() {
    runMain {
        readInput { file.readLines().map { parseCommand(it) } }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}