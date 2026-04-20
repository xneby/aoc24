package year2024.day3

import java.io.File

fun readInput(name: String) = File("tests/2024/$name-3.txt").readText().trim()

fun solveEasy(s: String) = """mul\((\d+),(\d+)\)""".toRegex().findAll(s).sumOf { match -> match.groupValues[1].toInt() * match.groupValues[2].toInt() }

data class State(val sum: Int, val enabled: Boolean)
fun solveHard(s: String)="""mul\((\d+),(\d+)\)|do\(\)|don't\(\)""".toRegex().findAll(s).fold(State(0, true)) { s, match ->
    when(match.value) {
        "do()" -> State(s.sum, true)
        "don't()" -> State(s.sum, false)
        else -> if (s.enabled) {
            State(s.sum + match.groupValues[1].toInt() * match.groupValues[2].toInt(), true)
        } else {
         s
        }
    }
}.sum

fun main() {
    val tests = listOf("example",  "input").associateWith { name -> readInput(name) }
    for ((name, input) in tests) {
        println("=== $name ===")
        println(solveEasy(input))
        println(solveHard(input))
    }
}