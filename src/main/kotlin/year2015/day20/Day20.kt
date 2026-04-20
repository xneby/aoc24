package year2015.day20

import math.intsFrom
import runMain

fun sumOfDivisors(n: Int) = intsFrom(1).takeWhile { it * it <= n }.filter { n % it == 0 }.sumOf {
    if (it * it == n) it
    else it + n / it
}

fun sumOf50Divisors(n: Int) = (1..50).filter { n % it == 0 }.sumOf { n / it }

fun solveEasy(threshold: Int) = intsFrom(2).first { 10 * sumOfDivisors(it) >= threshold }
fun solveHard(threshold: Int) = intsFrom(2).first { 11 * sumOf50Divisors(it) >= threshold }

fun main() {
    runMain {
        readInput { file.readText().toInt() }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}