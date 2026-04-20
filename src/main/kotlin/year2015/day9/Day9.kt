package year2015.day9

import runMain
import utils.parse
import utils.permutations

data class Edge(val u: String, val v: String, val cost: Int)
data class Input(val edges: List<Edge>) {
    val vertices by lazy { edges.flatMap { listOf(it.v, it.u) }.toSet() }

    fun getCost(u: String, v: String) =
        (edges.singleOrNull { it.u == u && it.v == v } ?: edges.single { it.v == u && it.u == v }).cost
}

fun parseEdge(s: String) = s.parse<Edge>("""(.*) to (.*) = (.*)""")

fun solveEasy(input: Input) =
    permutations(input.vertices.toList()).minOfOrNull { path -> path.zipWithNext { u, v -> input.getCost(u, v) }.sum() }

fun solveHard(input: Input) =
    permutations(input.vertices.toList()).maxOfOrNull { path -> path.zipWithNext { u, v -> input.getCost(u, v) }.sum() }

fun main() {
    runMain {
        readInput { Input(file.readLines().map { parseEdge(it) }) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}