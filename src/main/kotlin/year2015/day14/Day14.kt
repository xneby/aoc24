package year2015.day14

import runMain
import utils.parse
import kotlin.math.min

data class Reindeer(val name: String, val speed: Int, val flyingTime: Int, val restingTime: Int) {
    fun distance(time: Int): Int {
        val totalCycleTime = flyingTime + restingTime
        val cycleCount = time / totalCycleTime
        val distanceInCycles = speed * flyingTime * cycleCount
        val remainingTime = time % totalCycleTime
        val remainingDistance = speed * min(remainingTime, flyingTime)

        return distanceInCycles + remainingDistance
    }
}

data class Input(val reindeers: List<Reindeer>, val raceTime: Int)

fun parseReindeer(s: String) =
    s.parse<Reindeer>("""(.*) can fly (\d+) km/s for (\d+) seconds, but then must rest for (\d+) seconds.""")

fun solveEasy(input: Input) = input.reindeers.maxOf { it.distance(input.raceTime) }
fun solveHard(input: Input) = (1..input.raceTime).flatMap { t ->
    val distances = input.reindeers.associateWith { it.distance(t) }
    val maxDistance = distances.values.max()
    distances.filterValues { it == maxDistance }.keys
}.groupBy { it }.maxOf { it.value.size }

fun main() {
    runMain {
        val raceTime = mapOf("example" to 1000, "input" to 2503)
        readInput { Input(file.readLines().map { parseReindeer(it) }, raceTime.getValue(name)) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}