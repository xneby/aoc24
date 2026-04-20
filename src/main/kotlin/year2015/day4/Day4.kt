package year2015.day4

import math.intsFrom
import runMain
import utils.md5
import kotlin.experimental.and

fun solveEasy(s: String) = intsFrom(0).first { num ->
    val message = "$s$num"
    val result = md5(message.encodeToByteArray())
    result[0] == 0.toByte() && result[1] == 0.toByte() && result[2] and 0xf0.toByte() == 0.toByte()
}

fun solveHard(s: String) = intsFrom(0).first { num ->
    val message = "$s$num"
    val result = md5(message.encodeToByteArray())
    result[0] == 0.toByte() && result[1] == 0.toByte() && result[2] == 0.toByte()
}

fun main() {
    runMain {
        readInput { file.readText() }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}