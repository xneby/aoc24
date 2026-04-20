package year2024.day17

import reader.Reader
import runMain
import java.io.File

data class Input(val registerA: Long, val registerB: Long, val registerC: Long, val program: List<Int>) {
    fun initialState() = ComputerState(registerA, registerB, registerC, 0, mutableListOf())
}

data class ComputerState(var A: Long, var B: Long, var C: Long, var IP: Int, val output: MutableList<Int>) {
    fun execute(program: List<Int>) {
        while (IP in program.indices) {
            opcodes.getValue(program[IP]).execute(program[IP + 1], this)
        }
    }
}

sealed interface Opcode {
    fun execute(arg: Int, state: ComputerState)
}

abstract class ComboOpcode : Opcode {
    abstract fun executeCombo(arg: Long, state: ComputerState)
    override fun execute(arg: Int, state: ComputerState) {
        executeCombo(getCombo(arg, state), state)
    }

    private fun getCombo(v: Int, state: ComputerState) = when (v) {
        in 0..3 -> v.toLong()
        4 -> state.A
        5 -> state.B
        6 -> state.C
        else -> error("invalid combo arg")
    }
}

abstract class DivisionOpcode : ComboOpcode() {
    abstract fun saveResult(state: ComputerState, result: Long)
    override fun executeCombo(arg: Long, state: ComputerState) {
        saveResult(state, state.A.div(1L shl arg.toInt()))
        state.IP += 2
    }
}

object ADV : DivisionOpcode() {
    override fun saveResult(state: ComputerState, result: Long) {
        state.A = result
    }
}

object BDV : DivisionOpcode() {
    override fun saveResult(state: ComputerState, result: Long) {
        state.B = result
    }
}

object CDV : DivisionOpcode() {
    override fun saveResult(state: ComputerState, result: Long) {
        state.C = result
    }
}

object BXL : Opcode {
    override fun execute(arg: Int, state: ComputerState) {
        state.B = state.B xor arg.toLong()
        state.IP += 2
    }
}

object BST : ComboOpcode() {
    override fun executeCombo(arg: Long, state: ComputerState) {
        state.B = arg.mod(8L)
        state.IP += 2
    }
}


object JNZ : Opcode {
    override fun execute(arg: Int, state: ComputerState) {
        if (state.A == 0L) {
            state.IP += 2
        } else {
            state.IP = arg
        }
    }
}

object BXC : Opcode {
    override fun execute(arg: Int, state: ComputerState) {
        state.B = state.B xor state.C
        state.IP += 2
    }
}

object OUT : ComboOpcode() {
    override fun executeCombo(arg: Long, state: ComputerState) {
        state.output.add(arg.mod(8))
        state.IP += 2
    }
}

val opcodes = mapOf(
    0 to ADV, 1 to BXL, 2 to BST, 3 to JNZ, 4 to BXC, 5 to OUT, 6 to BDV, 7 to CDV
)

fun parseInput(contents: String) = Reader.read(contents) {
    literal("Register A:")
    val a = long()
    literal("Register B:")
    val b = long()
    literal("Register C:")
    val c = long()
    literal("Program:")
    val prog = string().split(",").map { it.toInt() }
    Input(a, b, c, prog)
}


fun solveEasy(input: Input): String {
    val state = input.initialState()
    state.execute(input.program)
    return state.output.joinToString(separator = ",")
}

fun solveHard(input: Input): Long {
    fun rec(soFar: Long, exLength: Int): Long? {
        if (exLength > input.program.size) return soFar
        return (0..7).mapNotNull { d ->
            val state = input.initialState()
            state.A = soFar * 8 + d
            state.execute(input.program)
            if (state.output == input.program.takeLast(exLength)) {
                rec(soFar * 8 +d, exLength + 1)
            } else null
        }.minOrNull()
    }

    return rec(0L, 1) ?: error("no program")
}


fun main() {
    runMain {
        readInput { parseInput(file.readText()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}