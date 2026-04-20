package year2015.day13

import runMain
import utils.parse
import utils.permutations
import utils.zipWithNextCyclic

data class ParseResult(val who: String, val gainLose: String, val value: Int, val byWhom: String)
data class HappinessChange(val who: String, val byWhom: String, val change: Int)
data class Input(val changes: List<HappinessChange>) {
    val people get() = changes.map { it.who }.distinct()
    fun getChange(who: String, byWhom: String) = changes.single { it.who == who && it.byWhom == byWhom }.change
    fun totalChangeCyclic(ordering: List<String>) = ordering.zipWithNextCyclic(this::getChange).sum() + ordering.reversed().zipWithNextCyclic(this::getChange).sum()
    fun totalChange(ordering: List<String>) = ordering.zipWithNext(this::getChange).sum() + ordering.reversed().zipWithNext(this::getChange).sum()
}

fun parseHappiness(s: String) =
    s.parse("""(.*) would ([a-z]*) (\d+) happiness units by sitting next to (.*).""") { res: ParseResult ->
        HappinessChange(
            res.who,
            res.byWhom,
            res.value * if (res.gainLose == "gain") 1 else -1
        )
    }

fun solveEasy(input: Input) = permutations(input.people).maxOf { input.totalChangeCyclic(it) }
fun solveHard(input: Input) = permutations(input.people).maxOf { input.totalChange(it) }

fun main() {
    runMain {
        readInput { Input(file.readLines().map { parseHappiness(it) }) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}