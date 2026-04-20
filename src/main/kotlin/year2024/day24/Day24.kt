package year2024.day24

import runMain
import utils.blocks
import java.io.File

enum class LogicalBinaryOperator(val apply: (Boolean, Boolean) -> Boolean) {
    OR(Boolean::or),
    XOR(Boolean::xor),
    AND(Boolean::and)
}

data class Expression(val lhs: String, val rhs: String, val op: LogicalBinaryOperator) {
    val reversed get() = Expression(rhs, lhs, op)
}

data class Input(val initialState: Map<String, Boolean>, val operations: Map<String, Expression>)

fun parseInput(lines: List<String>): Input {
    val (initial, ops) = lines.blocks()
    val initialState = initial.associate { line ->
        val (name, strValue) = line.split(": ")
        name to (strValue == "1")
    }

    val operations = ops.associate { line ->
        val (lhs, strOp, rhs, _, name) = line.split(" ")
        val op = when (strOp) {
            "OR" -> LogicalBinaryOperator.OR
            "AND" -> LogicalBinaryOperator.AND
            "XOR" -> LogicalBinaryOperator.XOR
            else -> error("invalid operation")
        }
        name to Expression(lhs, rhs, op)
    }

    return Input(initialState, operations)
}

class EasySolver(private val input: Input) {
    private val memory = mutableMapOf<String, Boolean>()

    private fun getValue(name: String): Boolean = memory.getOrPut(name) {
        val initialValue = input.initialState[name]
        if (initialValue != null) return initialValue

        val expr = input.operations.getValue(name)
        return expr.op.apply(getValue(expr.lhs), getValue(expr.rhs))
    }

    fun solve() = input.operations.keys.filter { it.startsWith("z") }.sortedDescending()
        .fold(0L) { acc, name -> 2 * acc + if (getValue(name)) 1 else 0 }
}

class HardSolver(private val inp: Input) {
    private val replaces = listOf(
        "nbc" to "svm",
        "kqk" to "z15",
        "z23" to "cgq",
        "z39" to "fnr"
    )

    private val replaceMap = (replaces + replaces.map { it.second to it.first }).toMap()
    fun replace(x: String) = replaceMap[x] ?: x

    private fun x(n: Int) = String.format("x%02d", n)
    private fun y(n: Int) = String.format("y%02d", n)
    private fun z(n: Int) = String.format("z%02d", n)

    private fun xor(lhs: String, rhs: String) = Expression(lhs, rhs, LogicalBinaryOperator.XOR)
    private fun or(lhs: String, rhs: String) = Expression(lhs, rhs, LogicalBinaryOperator.OR)
    private fun and(lhs: String, rhs: String) = Expression(lhs, rhs, LogicalBinaryOperator.AND)

    private fun search(cond: Expression) =
        replace(inp.operations.entries.single { it.value == cond || it.value == cond.reversed }.key)

    fun solve(): String {
        var carryIn = search(and(x(0), y(0)))
        if (search(xor(x(0), y(0))) != z(0)) error("invalid output(0)")

        for (i in 1..44) {
            val k = search(and(x(i), y(i)))
            val l = search(xor(x(i), y(i)))
            val m = search(and(l, carryIn))
            val carryOut = search(or(k, m))
            val output = search(xor(l, carryIn))

            println(String.format("%02d: %3s %3s %3s %3s %3s", i, carryOut, k, l, m, output))
            if (output != z(i)) error("invalid output($i)")
            carryIn = carryOut
        }

        if (carryIn != z(45)) error("invalid output(45)")

        return replaces.flatMap { listOf(it.first, it.second) }.sorted().joinToString(",")
    }

}

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        //test("example")
        //test("example2")
        test("input")
        solver { EasySolver(it).solve() }
        solver { HardSolver(it).solve() }
    }
}