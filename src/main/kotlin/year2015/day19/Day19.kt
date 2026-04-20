package year2015.day19

import runMain
import utils.blocks
import utils.parse
import utils.size
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

data class ReplaceRule(val what: String, val to: String) {
    fun applyAll(text: String) = text.indices.mapNotNull {
        if (text.substring(it)
                .startsWith(what)
        ) text.substring(0..<it) + to + text.substring(it + what.length) else null
    }

    fun reversed() = ReplaceRule(to, what)
    fun toElementRules(): List<ElementRule> {
        val elems = toElements(to)
        return if (elems.size <= 2) listOf(ElementRule(Element(what), elems[0], elems.getOrNull(1), 1))
        else {
            buildList {
                add(ElementRule(Element(what), elems[0], Element(what + "1"), 1))
                for (x in 1..elems.size - 3) {
                    add(ElementRule(Element(what + x.toString()), elems[x], Element(what + (x + 1).toString()), 0))
                }
                add(ElementRule(Element(what + (elems.size - 2).toString()), elems[elems.lastIndex - 1], elems.last(), 0))
            }
        }
    }
}

private fun toElements(s: String) =
    (s.indices.filter { s[it].isUpperCase() } + s.length).zipWithNext { a, b -> Element(s.substring(a..<b)) }

data class ElementRule(val what: Element, val lhs: Element, val rhs: Element?, val cost: Int)

@JvmInline
value class Element(val name: String) {
    override fun toString() = name
}

data class Input(val rules: List<ReplaceRule>, val text: String) {
    val elementRules = rules.flatMap { it.toElementRules() }
    val elementText = toElements(text)
}

fun parseInput(lines: List<String>): Input {
    val (ruleLines, textLines) = lines.blocks()
    return Input(
        ruleLines.map { it.parse("""(.*) => (.*)""") },
        textLines.single()
    )
}

fun solveEasy(input: Input) = input.rules.flatMap { it.applyAll(input.text) }.distinct().size

class HardSolver(private val input: Input) {
    private val rules = input.elementRules.groupBy { it.what }
    private val segmentMemory = mutableMapOf<SegmentMemoryKey, Optional<Int>>()

    fun tryRule(range: IntRange, rule: ElementRule): Int? {
        return if (rule.rhs == null) {
            solveSegment(range, rule.lhs)
        } else {
            (range.first + 1..range.last).mapNotNull {
                val lhs = solveSegment(range.first..<it, rule.lhs)
                val rhs = solveSegment(it..range.last, rule.rhs)
                if (lhs != null && rhs != null) lhs + rhs
                else null
            }.minOrNull()
        }
    }

    fun solveSegment(range: IntRange, el: Element): Int? =
        segmentMemory.getOrPut(SegmentMemoryKey(range.first, range.last, el)) {
            Optional.ofNullable(if (range.size == 0) null
            else if (range.size == 1 && input.elementText[range.first] == el) {
                0
            } else {
                rules[el]?.mapNotNull { tryRule(range, it)?.plus(it.cost) }?.minOrNull()
            })
        }.getOrNull()

    fun solve() = solveSegment(input.elementText.indices, Element("e"))

    private data class SegmentMemoryKey(val first: Int, val last: Int, val element: Element)
}


fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver { HardSolver(it).solve() }
    }
}