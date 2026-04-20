package year2016.day10

import runMain
import utils.parseAny
import utils.parseCase
import utils.product
import utils.productOf
import kotlin.math.max
import kotlin.math.min

sealed interface Stmt {
    data class Value(val value: Int, val bot: Int) : Stmt
    data class Bot(val bot: Int, val low: Bucket, val high: Bucket) : Stmt
}

sealed interface Bucket {
    data class Bot(val bot: Int) : Bucket
    data class Output(val output: Int) : Bucket

    companion object {
        fun fromTypeString(type: String, id: Int) = when (type) {
            "output" -> Output(id)
            "bot" -> Bot(id)
            else -> error("unknown bucket type $type")
        }
    }
}

fun parseStmt(s: String) = s.parseAny {
    data class BotHelper(val bot: Int, val lowType: String, val lowId: Int, val highType: String, val highId: Int)
    parseCase<Stmt.Value>("""value (\d+) goes to bot (\d+)""")
    parseCase("""bot (\d+) gives low to (bot|output) (\d+) and high to (bot|output) (\d+)""") { res: BotHelper ->
        Stmt.Bot(
            res.bot,
            Bucket.fromTypeString(res.lowType, res.lowId),
            Bucket.fromTypeString(res.highType, res.highId)
        )
    }
}

data class Input(val stmts: List<Stmt>, val toCompare: Pair<Int, Int>)

class Factory(private val input: Input) {
    private val bots = input.stmts.filterIsInstance<Stmt.Bot>().associate { it.bot to Bot(it) }
    private val values = input.stmts.filterIsInstance<Stmt.Value>()
    var botComparing: Int? = null
        private set
    private val outputs = mutableMapOf<Int, Int>()

    private fun reportComparison(bot: Bot, lhs: Int, rhs: Int) {
        if (lhs to rhs == input.toCompare || rhs to lhs == input.toCompare) {
            botComparing = bot.id
        }
    }

    private fun giveTo(bucket: Bucket, value: Int) {
        when (bucket) {
            is Bucket.Bot -> bots.getValue(bucket.bot).take(value)
            is Bucket.Output -> outputs[bucket.output] = value
        }
    }

    private inner class Bot(private val desc: Stmt.Bot) {
        val id = desc.bot
        val values = mutableListOf<Int>()

        fun take(v: Int) {
            values.add(v)
            if (values.size == 2) {
                val (lhs, rhs) = values
                values.clear()
                reportComparison(this, lhs, rhs)
                giveTo(desc.low, min(lhs, rhs))
                giveTo(desc.high, max(lhs, rhs))
            }
        }
    }

    fun run() {
        for (v in values) giveTo(Bucket.Bot(v.bot), v.value)
    }

    fun outputs() = outputs.toMap()
}

fun solveEasy(input: Input): Int {
    val factory = Factory(input)
    factory.run()
    return factory.botComparing ?: error("no such bot")
}

fun solveHard(input: Input) = Factory(input).apply { run() }.outputs().filterKeys { it in 0..2 }.values.product()

fun main() {
    runMain {
        val easyComparisons = mapOf(
            "example" to (5 to 2),
            "input" to (61 to 17)
        )
        readInput { Input(file.readLines().map { parseStmt(it) }, easyComparisons.getValue(name)) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}