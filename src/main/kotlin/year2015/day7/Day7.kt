package year2015.day7

import runMain
import utils.DependencyComputation
import utils.parseAny
import utils.parseCase

sealed interface Expr {
    val key: String
}

data class Literal(val lit: Int, override val key: String) : Expr
data class Assign(val lit: String, override val key: String) : Expr
data class Not(val wire: String, override val key: String) : Expr
data class And(val lhs: String, val rhs: String, override val key: String) : Expr
data class Or(val lhs: String, val rhs: String, override val key: String) : Expr
data class LShift(val lhs: String, val rhs: Int, override val key: String) : Expr
data class RShift(val lhs: String, val rhs: Int, override val key: String) : Expr

fun parseExpr(s: String) = s.parseAny {
    parseCase<Literal>("""(\d+) -> (.*)""")
    parseCase<Assign>("""(\S*) -> (.*)""")
    parseCase<Not>("""NOT (.*) -> (.*)""")
    parseCase<And>("""(.*) AND (.*) -> (.*)""")
    parseCase<Or>("""(.*) OR (.*) -> (.*)""")
    parseCase<LShift>("""(.*) LSHIFT (\d+) -> (.*)""")
    parseCase<RShift>("""(.*) RSHIFT (\d+) -> (.*)""")
}

fun solveEasy(exprs: List<Expr>): Int {
    val computer = DependencyComputation<String, Int>()

    for (expr in exprs) {
        computer.addComputation(expr.key) {
            fun getOrLit(s: String) = s.toIntOrNull() ?: get(s)
            when (expr) {
                is And -> getOrLit(expr.lhs) and getOrLit(expr.rhs)
                is Assign -> get(expr.lit)
                is LShift -> (getOrLit(expr.lhs) shl expr.rhs) and 0xffff
                is Literal -> expr.lit
                is Not -> (getOrLit(expr.wire).inv()) and 0xffff
                is Or -> getOrLit(expr.lhs) or getOrLit(expr.rhs)
                is RShift -> getOrLit(expr.lhs) shr expr.rhs
            }
        }
    }

    return computer.compute("a")
}

fun solveHard(exprs: List<Expr>): Any {
    val a = solveEasy(exprs)
    return solveEasy(exprs + Literal(a, "b"))
}

fun main() {
    runMain {
        readInput { file.readLines().map { parseExpr(it) } }
        // test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}