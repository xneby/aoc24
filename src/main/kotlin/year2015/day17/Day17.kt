package year2015.day17

import runMain

class Solver(private val containers: List<Int>) {
    private val memory = mutableMapOf<Pair<Int, Int>, List<List<Int>>>()
    private fun allCombinations(volume: Int, idx: Int): List<List<Int>> = memory.getOrPut(volume to idx) {
        if (idx == containers.size) if (volume == 0) listOf(emptyList()) else emptyList()
        else if (containers[idx] > volume) allCombinations(volume, idx + 1)
        else allCombinations(volume, idx + 1) + allCombinations(volume - containers[idx], idx + 1).map { it + idx}
    }

    fun solveEasy() = allCombinations(150, 0).size
    fun solveHard() = allCombinations(150, 0).groupBy { it.size }.minBy { it.key }.value.size
}

fun main() {
    runMain {
        readInput { file.readLines().map { it.toInt() } }
        test("input")
        solver { Solver(it).solveEasy() }
        solver { Solver(it).solveHard() }
    }
}