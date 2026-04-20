package year2024.day2

import java.io.File
import kotlin.collections.iterator
import kotlin.math.abs

data class Report(val levels: List<Int>)
data class Input(val reports: List<Report>)

fun readReport(line: String) = Report(line.split(" ").map { it.toInt() })
fun readInput(name: String) =
    File("tests/2024/$name-2.txt").useLines { lines -> Input(lines.toList().map { readReport(it) }) }

fun Report.isSafe() = (levels.zipWithNext().all { (prev, next) -> prev < next } || levels.zipWithNext().all { (prev, next) -> prev > next}) && levels.zipWithNext().all { (prev, next) -> abs(prev - next) <= 3}
fun Report.isSafeAfterRemovingOneLevel() = levels.indices.any { toRemove -> Report(levels.take(toRemove) + levels.takeLast(levels.lastIndex - toRemove)).isSafe()}

fun solveEasy(input: Input) = input.reports.count { report -> report.isSafe() }
fun solveHard(input: Input) = input.reports.count { report -> report.isSafeAfterRemovingOneLevel() }

fun main() {
    val inputs = listOf("example", "input").associateWith { readInput(it) }

    for ((name, input) in inputs) {
        println("== $name ==")
        println(solveEasy(input))
        println(solveHard(input))
    }
}