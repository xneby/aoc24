package year2016.day3

import runMain
import utils.parse

data class Triangle(val a: Int, val b: Int, val c: Int) {
    fun isCorrect() = a < b + c && b < a + c && c < a + b
}

fun parseTriangle(s: String) = s.parse<Triangle>("""\s*(\d+)\s+(\d+)\s+(\d+)""")

fun transpose(input: List<Triangle>) = listOf(Triangle::a, Triangle::b, Triangle::c).flatMap { getter ->
    val nums = input.map { getter(it) }
    (0..<nums.size step 3).map { first ->
        Triangle(nums[first], nums[first + 1], nums[first + 2])
    }
}

fun solveEasy(triangles: List<Triangle>) = triangles.count { it.isCorrect() }
fun solveHard(triangles: List<Triangle>) = transpose(triangles).count { it.isCorrect() }

fun main() {
    runMain {
        readInput { file.readLines().map { parseTriangle(it) } }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}