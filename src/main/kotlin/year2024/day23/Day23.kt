package year2024.day23

import runMain
import java.io.File
import java.util.function.BinaryOperator.maxBy

data class Edge(val u: String, val v: String) {
    val reversed get() = Edge(v, u)
}

data class Input(val edges: List<Edge>) {
    fun adjacency() =
        (edges + edges.map { it.reversed }).groupBy({ it.u }, { it.v }).mapValues { it.value.toSet() }

}

fun parseInput(lines: List<String>) = Input(lines.map { line ->
    val (lhs, rhs) = line.split("-")
    Edge(lhs, rhs)
})

data class Triangle(val u: String, val v: String, val w: String) {
    fun isChief() = listOf(u, v, w).any { it.startsWith("t") }
}

fun getTriangles(input: Input): List<Triangle> {
    val adjacency = input.adjacency()
    return input.edges.flatMap { (u, v) ->
        (adjacency.getValue(u).intersect(adjacency.getValue(v))).map { Triangle(u, v, it) }
    }
}

fun solveEasy(input: Input) = getTriangles(input).count { it.isChief() } / 3

class HardSolver(private val input: Input) {
    val adjacency = input.adjacency()
    val vertices = adjacency.keys
    val memory = mutableMapOf<Set<String>, Set<String>>()

    fun greatestClique(vs: Set<String>): Set<String> = memory.getOrPut(vs) {
        if (vs.isEmpty()) emptySet()
        else maxBy(compareBy { it: Set<String> -> it.size }).apply(
            greatestClique(
                adjacency.getValue(vs.first()).intersect(vs)
            ) + vs.first(), greatestClique(vs - vs.first())
        )
    }

    fun solve() = greatestClique(vertices).sorted().joinToString(",")
}


fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver { input -> HardSolver(input).solve() }
    }
}