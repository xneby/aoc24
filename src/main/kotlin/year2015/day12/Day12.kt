package year2015.day12

import runMain

sealed interface JSON {
    fun visit(visitor: Visitor)
}

data class NumberLiteral(val num: Int) : JSON {
    override fun visit(visitor: Visitor) {
        visitor.visitNumber(num)
    }
}

data class StringLiteral(val str: String) : JSON {
    override fun visit(visitor: Visitor) {
        visitor.visitString(str)
    }
}

data class Array(val members: List<JSON>) : JSON {
    override fun visit(visitor: Visitor) {
        visitor.visitArray(members)
    }
}

data class Object(val members: Map<String, JSON>) : JSON {
    override fun visit(visitor: Visitor) {
        visitor.visitObject(members)
    }
}

abstract class Visitor {
    open fun visitNumber(num: Int) {}
    open fun visitString(str: String) {}
    open fun visitArray(members: List<JSON>) {
        for (member in members) {
            member.visit(this)
        }
    }

    open fun visitObject(members: Map<String, JSON>) {
        for (member in members.values) {
            member.visit(this)
        }
    }
}

object Parser {
    fun parse(s: String) = parse(s, 0).result
    private fun parse(s: String, idx: Int) = when (s[idx]) {
        in '0'..'9' -> parseNum(s, idx)
        '-' -> parseNum(s, idx)
        '{' -> parseObject(s, idx)
        '[' -> parseArray(s, idx)
        '"' -> parseString(s, idx).map(::StringLiteral)
        else -> error("unknown character")
    }

    private fun parseNum(s: String, idx: Int): Result<NumberLiteral> {
        var nextIdx = idx
        if (s[nextIdx] == '-') nextIdx++
        while (nextIdx < s.length && s[nextIdx].isDigit()) nextIdx++
        return Result(NumberLiteral(s.substring(idx..<nextIdx).toInt()), nextIdx)
    }

    private fun parseString(s: String, idx: Int): Result<String> {
        check(s[idx] == '"')
        var nextQuote = idx + 1
        while (nextQuote < s.length && s[nextQuote] != '"') {
            if (s[nextQuote] == '\\') nextQuote++
            nextQuote++
        }
        return Result(s.substring(idx + 1..nextQuote - 1), nextQuote + 1)
    }

    private fun parseArray(s: String, idx: Int): Result<Array> {
        check(s[idx] == '[')
        var nextIdx = idx
        val members = buildList {
            while (nextIdx < s.length && s[nextIdx] != ']') {
                val res = parse(s, nextIdx + 1)
                add(res.result)
                nextIdx = res.nextIdx
            }
        }

        return Result(Array(members), nextIdx + 1)
    }

    private fun parseObject(s: String, idx: Int): Result<Object> {
        check(s[idx] == '{')
        var nextIdx = idx
        val members = buildMap {
            while (nextIdx < s.length && s[nextIdx] != '}') {
                val key = parseString(s, nextIdx + 1)
                check(s[key.nextIdx] == ':')
                val value = parse(s, key.nextIdx + 1)
                put(key.result, value.result)
                nextIdx = value.nextIdx
            }
        }

        return Result(Object(members), nextIdx + 1)
    }

    private data class Result<T>(val result: T, val nextIdx: Int) {
        fun <U> map(fn: (T) -> (U)) = Result(fn(result), nextIdx)
    }
}

open class EasyVisitor : Visitor() {
    var counter = 0
        private set

    override fun visitNumber(num: Int) {
        counter += num
    }
}

class HardVisitor : EasyVisitor() {
    override fun visitObject(members: Map<String, JSON>) {
        if (members.values.none { it == StringLiteral("red") }) super.visitObject(members)
    }
}

fun solveEasy(s: String): Int {
    val visitor = EasyVisitor()
    Parser.parse(s).visit(visitor)
    return visitor.counter
}

fun solveHard(s: String): Int {
    val visitor = HardVisitor()
    Parser.parse(s).visit(visitor)
    return visitor.counter
}


fun main() {
    runMain {
        readInput { file.readText() }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}