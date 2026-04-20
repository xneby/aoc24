package year2024.day14

import runMain
import java.io.File

data class Input(val robots: List<Robot>)
data class Pos(val x: Int, val y: Int) {
    operator fun plus(v: Vec) = Pos(x + v.dx, y + v.dy)
    fun spanTo(area: Size) = Pos(x.mod(area.width), y.mod(area.height))
}

data class Vec(val dx: Int, val dy: Int) {
    operator fun times(c: Int) = Vec(dx * c, dy * c)
}

data class Size(val width: Int, val height: Int)
data class Robot(val pos: Pos, val speed: Vec)

val robotRegex = """p=(-?\d+),(-?\d+) v=(-?\d+),(-?\d+)""".toRegex()
fun parseRobot(robot: String): Robot {
    val match = robotRegex.matchEntire(robot) ?: error("no match")
    return Robot(
        Pos(
            match.groupValues[1].toInt(),
            match.groupValues[2].toInt()
        ),
        Vec(
            match.groupValues[3].toInt(),
            match.groupValues[4].toInt()
        )
    )
}

fun parseInput(lines: List<String>) = Input(
    lines.map { parseRobot(it) }
)

fun getQuadrant(p: Pos, s: Size) = when {
    p.x < s.width / 2 && p.y < s.height / 2 -> 0
    p.x < s.width / 2 && p.y > s.height / 2 -> 1
    p.x > s.width / 2 && p.y < s.height / 2 -> 2
    p.x > s.width / 2 && p.y > s.height / 2 -> 3
    else -> null
}

fun solveEasy(input: Input, area: Size) =
    input.robots.mapNotNull { getQuadrant((it.pos + it.speed * 100).spanTo(area), area) }
        .groupBy { it }.values.fold(1) { acc, l -> acc * l.size }


fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver { input -> solveEasy(input, Size(11, 7)) }
        solver { input -> solveEasy(input, Size(101, 103)) }
    }

    val input = parseInput(File("tests/input-14.txt").readLines())
    val size = Size(101, 103)
    var time = 0
    while(true) {
        time ++
        val positions = input.robots.map { (it.pos + it.speed * time).spanTo(size)}.toSet()
        val lines = List(size.height) { y ->
            buildString {
                repeat(size.width) { x ->
                    if (Pos(x, y) in positions) {
                        append("*")
                    } else {
                        append(".")
                    }
                }
            }
        }

        if (lines.any { "*******" in it}) {
            println("After $time")
            for (line in lines) {
                println(line)
            }
            println()
            readlnOrNull()
        }
    }
}