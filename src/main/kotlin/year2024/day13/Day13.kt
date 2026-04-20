package year2024.day13

import runMain
import java.io.File

const val MAX_PRESSES = 100
const val HARD_DISPLACEMENT = 10000000000000L

fun det(a: Long, b: Long, c: Long, d: Long) =
    (a.toBigDecimal() * d.toBigDecimal() - b.toBigDecimal() * c.toBigDecimal()).longValueExact()

data class Button(val dx: Int, val dy: Int)
data class Machine(val buttonA: Button, val buttonB: Button, val prizeX: Int, val prizeY: Int) {
    fun minCost() = (0..MAX_PRESSES).flatMap { ax ->
        (0..MAX_PRESSES).mapNotNull { bx -> if (buttonA.dx * ax + buttonB.dx * bx == prizeX && buttonA.dy * ax + buttonB.dy * bx == prizeY) 3 * ax + bx else null }
    }.minOrNull()

    fun minCostHard(): Long? {
        val a11 = buttonA.dx.toLong()
        val a12 = buttonB.dx.toLong()
        val b1 = prizeX.toLong() + HARD_DISPLACEMENT
        val a21 = buttonA.dy.toLong()
        val a22 = buttonB.dy.toLong()
        val b2 = prizeY.toLong() + HARD_DISPLACEMENT

        val u = det(a11, a12, a21, a22)
        val ux = det(b1, a12, b2, a22)
        val uy = det(a11, b1, a21, b2)

        if (u == 0L) error("zero det")
        if (ux.mod(u) != 0L || uy.mod(u) != 0L) return null
        val ax = ux / u
        val bx = uy / u
        return 3 * ax + bx
    }
}

val machineRegex =
    """Button A: X\+(\d+), Y\+(\d+)\r?\nButton B: X\+(\d+), Y\+(\d+)\r?\nPrize: X=(\d+), Y=(\d+)""".toRegex()

fun parseInput(input: String) = machineRegex.findAll(input).toList().map { match ->
    val g = match.groupValues
    Machine(
        Button(g[1].toInt(), g[2].toInt()),
        Button(g[3].toInt(), g[4].toInt()),
        g[5].toInt(),
        g[6].toInt()
    )
}

fun solveEasy(input: List<Machine>) = input.mapNotNull { it.minCost() }.sum()
fun solveHard(input: List<Machine>) = input.mapNotNull { it.minCostHard() }.sum()

fun main() {
    runMain {
        readInput { parseInput(file.readText()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}