package year2016.day1

import math.IPos
import math.OrthoDir
import runMain
import utils.firstRepetition
import utils.parse

data class ParseResult(val c: String, val length: String)
data class Step(val rotation: (OrthoDir) -> OrthoDir, val length: Int)

fun parseStep(s: String) = s.trim().parse("""([LR])(\d+)""") { res: ParseResult ->
    Step(
        when (res.c) {
            "R" -> OrthoDir::rotateClockwise
            "L" -> OrthoDir::rotateCounterClockwise
            else -> error("invalid dir")
        }, res.length.toInt()
    )
}

fun getFullPath(steps: List<Step>, startingPos: IPos, startingDir: OrthoDir) =
    buildList {
        var pos = startingPos
        var dir = startingDir
        add(pos)
        for (step in steps) {
            dir = step.rotation(dir)
            repeat(step.length) {
                pos += dir
                add(pos)
            }
        }
    }


fun solveEasy(steps: List<Step>) = getFullPath(steps, IPos.ZERO, OrthoDir.LEFT).last().manhattanDistanceTo(IPos.ZERO)

fun solveHard(steps: List<Step>) =
    getFullPath(steps, IPos.ZERO, OrthoDir.LEFT).firstRepetition().manhattanDistanceTo(IPos.ZERO)

fun main() {
    runMain {
        readInput { file.readText().split(",").map { parseStep(it) } }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}