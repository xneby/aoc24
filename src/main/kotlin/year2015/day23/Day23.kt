package year2015.day23

import runMain
import utils.isEven
import utils.parseAny
import utils.parseCase

enum class Reg { A, B }

sealed interface Statement
data class Half(val reg: Reg) : Statement
data class Triple(val reg: Reg) : Statement
data class Increment(val reg: Reg) : Statement
data class Jump(val offset: Int) : Statement
data class JumpEven(val reg: Reg, val offset: Int) : Statement
data class JumpOne(val reg: Reg, val offset: Int) : Statement

fun parseStatement(s: String) = s.parseAny {
    parseCase<Half>("""hlf (.)""")
    parseCase<Triple>("""tpl (.)""")
    parseCase<Increment>("""inc (.)""")
    parseCase<Jump>("""jmp ([-+]\d+)""")
    parseCase<JumpEven>("""jie (.), ([-+]\d+)""")
    parseCase<JumpOne>("""jio (.), ([-+]\d+)""")
}

data class State(val regs: Map<Reg, Int>, val IP: Int)

class Computer(private val code: List<Statement>, val initialA: Int) {
    private fun updateReg(state: State, reg: Reg, code: (Int) -> Int) = State(state.regs + (reg to code(state.regs.getValue(reg))), state.IP + 1)

    private fun executeSingle(stmt: Statement, state: State) = when (stmt) {
        is Half -> updateReg(state, stmt.reg) { it / 2}
        is Triple -> updateReg(state, stmt.reg) { 3 * it}
        is Increment -> updateReg(state, stmt.reg) {it + 1}
        is Jump -> state.copy(IP = state.IP + stmt.offset)
        is JumpEven -> state.copy(IP = state.IP + if (state.regs.getValue(stmt.reg).isEven()) stmt.offset else 1)
        is JumpOne -> state.copy(IP = state.IP + if (state.regs.getValue(stmt.reg) == 1) stmt.offset else 1)
    }

    private fun initialState() = State(mapOf(Reg.A to initialA, Reg.B to 0), 0)

    fun execute() = generateSequence(initialState()) { prev ->
        val stmt = code.getOrNull(prev.IP) ?: return@generateSequence null
        executeSingle(stmt, prev)
    }.last().regs[Reg.B]

}

fun main() {
    runMain {
        readInput { file.readLines().map { parseStatement(it) } }
        test("input")
        solver { Computer(it, 0).execute() }
        solver { Computer(it, 1).execute() }
    }
}