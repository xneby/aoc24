package year2024.day18

import board.BPos
import board.BVec
import reader.Reader
import runMain
import utils.BFS
import utils.BSTResult
import utils.Between
import utils.binarySearch
import java.io.File

data class Input(val size: Int, val obstacles: List<BPos>, val easyThreshold: Int)

fun parseInput(lines: List<String>, size: Int, easyThreshold: Int) = Input(
    size, lines.map {
        Reader.read(it) {
            val r = int()
            literal(",")
            val c = int()
            BPos(r, c)
        }
    }, easyThreshold
)

class EasyBFS(private val boardSize: Int, private val obstacles: Set<BPos>) : BFS<BPos>() {
    override fun initialStates() = listOf(BPos(0, 0))
    override fun neighbours(state: BPos) = BVec.fourWays.mapNotNull { dir ->
        (state + dir).takeIf { newState -> newState.r in 0..<boardSize && newState.c in 0..<boardSize && newState !in obstacles }
    }
}


fun solveEasy(input: Input) =
    EasyBFS(input.size, input.obstacles.take(input.easyThreshold).toSet()).getCost(BPos(input.size - 1, input.size - 1))
        ?: error("no path")

fun solveHard(input: Input): String {
    val bsResult = binarySearch(0, input.obstacles.size) { len ->
        if (EasyBFS(input.size, input.obstacles.take(len).toSet()).isVisitable(BPos(input.size - 1, input.size - 1))) {
            BSTResult.AFTER
        } else {
            BSTResult.BEFORE
        }
    }

    val idx = when (bsResult) {
        is Between -> bsResult.after - 1
        else -> error("something went wrong")
    }

    return "${input.obstacles[idx].r},${input.obstacles[idx].c}"
}

fun main() {
    val inputSize = mapOf(
        "example" to 7, "input" to 71
    )
    val easyThresholds = mapOf(
        "example" to 12, "input" to 1024
    )
    runMain {
        readInput {
            parseInput(
                file.readLines(),
                inputSize.getValue(name),
                easyThresholds.getValue(name)
            )
        }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}