package year2015.day24

import runMain
import utils.SubsetSum
import utils.comparePairs
import utils.product

fun canBeDividedEqually(nums: List<Int>) = SubsetSum.create(nums).isObtainable(nums.sum() / 2)

fun solveEasy(packages: List<Int>) =
    SubsetSum.create(packages).getAllPossibilities(packages.sum() / 3).groupBy { it.size }.toList()
        .sortedBy { it.first }.asSequence()
        .map { it.second.filter { canBeDividedEqually(packages - it) } }.first { it.isNotEmpty() }
        .minOf { it.map { it.toLong() }.product() }


fun solveHard(packages: List<Int>) =
    SubsetSum.create(packages).getAllPossibilities(packages.sum() / 2)
        .mapNotNull { SubsetSum.create(it).getAllPossibilities(it.sum() / 2).minByOrNull { it.size }?.to(it) }
        .filter { canBeDividedEqually(packages - it.second) }
        .map { it.first.size to it.first.map { it.toLong() }.product() }.minWith(comparePairs()).second

fun main() {
    runMain {
        readInput { file.readLines().map { it.toInt() } }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}