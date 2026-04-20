package year2015.day16

import runMain
import utils.parse
import java.util.Objects

data class Input(val aunts: List<AuntSue>)
data class AuntSue(val number: Int, val gifts: Map<String, Int>)

data class ParseResult(
    val number: Int,
    val gift1: String,
    val count1: Int,
    val gift2: String,
    val count2: Int,
    val gift3: String,
    val count3: Int
)

fun parseAntSue(s: String) = s.parse("""Sue (\d+): (.*): (\d+), (.*): (\d+), (.*): (\d+)""") { res: ParseResult ->
    AuntSue(
        res.number, mapOf(
            res.gift1 to res.count1,
            res.gift2 to res.count2,
            res.gift3 to res.count3
        )
    )
}

val toSearch = mapOf(
    "children" to 3,
    "cats" to 7,
    "samoyeds" to 2,
    "pomeranians" to 3,
    "akitas" to 0,
    "vizslas" to 0,
    "goldfish" to 5,
    "trees" to 3,
    "cars" to 2,
    "perfumes" to 1,
)

fun greater(a: Int, b: Int) = a > b
fun less(a: Int, b: Int) = a < b

val ops = mapOf(
    "cats" to ::greater,
    "trees" to ::greater,
    "pomeranians" to ::less,
    "goldfish" to ::less
).withDefault { Objects::equals }

fun solveEasy(input: Input) = input.aunts.single { aunt -> aunt.gifts.all { toSearch[it.key] == it.value } }.number
fun solveHard(input: Input) = input.aunts.single { aunt ->
    aunt.gifts.all {
        ops.getValue(it.key).invoke(it.value, toSearch.getValue(it.key))
    }
}.number

fun main() {
    runMain {
        readInput { Input(file.readLines().map { parseAntSue(it) }) }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}