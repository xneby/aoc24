package year2015.day5

import runMain
import utils.countVowels

fun solveEasy(input: List<String>) = input.count { str ->
    val vowels = str.countVowels() >= 3
    val consecutive = str.zipWithNext().any { (x, y) -> x == y }
    val forbidden = listOf("ab", "cd", "pq", "xy").none { it in str }
    vowels && consecutive && forbidden
}

fun solveHard(input: List<String>) = input.count { str ->
    val twice = (0..<str.lastIndex).any { idx ->
        val lastIdx = str.lastIndexOf(str.substring(idx..<idx + 2))
        lastIdx > idx + 1
    }
    val between = (0..<str.lastIndex - 1).any { idx -> str[idx] == str[idx + 2] }
    twice && between
}

fun main() {
    runMain {
        readInput { file.readLines() }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}