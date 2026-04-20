package year2024.day6

import board.Board
import runMain
import java.io.File

enum class FieldType { BLANK, GUARD, OBSTACLE }

fun parseInput(lines: List<String>): Board<FieldType> = Board.create(lines.size, lines[0].length) { x, y ->
    when (lines[x][y]) {
        '.' -> FieldType.BLANK
        '#' -> FieldType.OBSTACLE
        '^' -> FieldType.GUARD
        else -> error("unknown field ${lines[x][y]}")
    }
}

fun Board<FieldType>.findGuard() = getAll().single { it.value == FieldType.GUARD }

data class Direction(val dx: Int, val dy: Int) {
    fun rotateRight() = Direction(dy, -dx)
}

data class VisitedSquare(val x: Int, val y: Int, val dir: Direction)

sealed interface PathLength {
    data class Finite(val value: Int, val visitedFields: Set<VisitedSquare>) : PathLength
    data object Infinite : PathLength
}

fun getPathLength(input: Board<FieldType>): PathLength {
    var guard: Board<FieldType>.IndexedSquare? = input.findGuard()
    var direction = Direction(-1, 0)

    val visited = buildSet {
        while (guard != null) {
            val toAdd = VisitedSquare(guard.r, guard.c, direction)
            if (toAdd in this) return PathLength.Infinite
            add(toAdd)

            val lookingAt = guard.relativeOrNull(direction.dx, direction.dy)
            if (lookingAt?.value == FieldType.OBSTACLE) {
                direction = direction.rotateRight()
            } else {
                guard = lookingAt
            }
        }
    }

    return PathLength.Finite(visited.map { vis -> vis.x to vis.y }.toSet().size, visited)
}

fun solveEasy(input: Board<FieldType>) = when (val path = getPathLength(input)) {
    is PathLength.Finite -> path.value
    PathLength.Infinite -> error("infinite path")
}

fun solveHard(input: Board<FieldType>): Int {
    val path = getPathLength(input) as? PathLength.Finite ?: error("infinite initial path")
    return path.visitedFields.mapNotNull { vis ->
        val toBlock = (vis.x + vis.dir.dx) to (vis.y + vis.dir.dy)
        if (toBlock.first in 0..<input.height && toBlock.second in 0..<input.width && input[toBlock.first, toBlock.second].value == FieldType.BLANK && getPathLength(
            Board.create(input.height, input.width) { x, y ->
                if (x == toBlock.first && y == toBlock.second) FieldType.OBSTACLE
                else input[x, y].value
            }) is PathLength.Infinite) toBlock
        else null
    }.toSet().size
}

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}