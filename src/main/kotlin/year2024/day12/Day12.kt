package year2024.day12

import board.Board
import board.BPos
import board.BVec
import runMain
import java.io.File

fun parseInput(lines: List<String>) = Board.create(lines.map { it.toList() })

class Solver(private val input: Board<Char>) {
    private val visited = mutableSetOf<BPos>()
    fun solveEasy() = input.getAll().sumOf { getRegionScore(it) }
    fun solveHard() = input.getAll().sumOf { getRegionScoreHard(it) }

    private fun getRegionScore(square: Board<Char>.IndexedSquare): Int {
        if (square.position() in visited) return 0
        val result = dfs(square)
        return result.area * result.perimeter
    }

    private fun getRegionScoreHard(square: Board<Char>.IndexedSquare): Int {
        if (square.position() in visited) return 0
        val result = dfs(square)
        return result.area * result.corners
    }

    private data class DFSResult(val area: Int, val perimeter: Int, val corners: Int)
    private fun dfs(square: Board<Char>.IndexedSquare): DFSResult {
        var area = 1
        var perimeter = 0
        var corners = 0
        visited.add(square.position())

        val neighbours = square.fourWaysNeighboursWithNulls()
        for (neighbour in neighbours) {
            if (neighbour != null && neighbour.value == square.value) {
                if (neighbour.position() !in visited) {
                    val res = dfs(neighbour)
                    area += res.area
                    perimeter += res.perimeter
                    corners += res.corners
                }
            } else {
                perimeter ++
            }
        }

        for (c in acuteCorners) {
            val up = square.relativeOrNull(c.up)
            val right = square.relativeOrNull(c.right)
            if ((up == null || up.value != square.value) && (right == null || right.value != square.value)) {
                corners ++
            }
        }

        for (c in concaveCorners) {
            val up = square.relativeOrNull(c.up)
            val right = square.relativeOrNull(c.right)
            val upRight = square.relativeOrNull(c.upRight)

            if (
                (up != null && up.value == square.value) &&
                (right != null && right.value == square.value) &&
                (upRight == null || upRight.value != square.value)
            ) corners ++
        }

        return DFSResult(area, perimeter, corners)
    }

    private data class Corner(val up: BVec, val right: BVec)
    private data class ConcaveCorner(val up: BVec, val right: BVec, val upRight: BVec)

    companion object {
        private val acuteCorners = listOf(
            Corner(BVec.N, BVec.E),
            Corner(BVec.E, BVec.S),
            Corner(BVec.S, BVec.W),
            Corner(BVec.W, BVec.N)
        )

        private val concaveCorners = listOf(
            ConcaveCorner(BVec.N, BVec.E, BVec.NE),
            ConcaveCorner(BVec.E, BVec.S, BVec.SE),
            ConcaveCorner(BVec.S, BVec.W, BVec.SW),
            ConcaveCorner(BVec.W, BVec.N, BVec.NW),
        )
    }
}

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver { input -> Solver(input).solveEasy() }
        solver { input -> Solver(input).solveHard() }
    }
}