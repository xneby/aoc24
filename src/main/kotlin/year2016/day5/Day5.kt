package year2016.day5

import math.intsFrom
import runMain
import utils.md5
import utils.toHexDigit
import kotlin.experimental.and

@OptIn(ExperimentalStdlibApi::class)
fun solveEasy(prefix: String) = intsFrom(0).mapNotNull {
    md5("$prefix$it".encodeToByteArray()).toHexString(HexFormat.Default)
        .let { hex -> hex[5].takeIf { hex.startsWith("00000") } }
}.take(8).joinToString("")

fun solveHard(prefix: String) = intsFrom(0).mapNotNull {
    val hash = md5("$prefix$it".encodeToByteArray())
    if (hash[0] == 0.toByte() && hash[1] == 0.toByte() && hash[2] and 0xf0.toByte() == 0.toByte() && (hash[2] and 0x0f.toByte() < 8)) {
        (hash[2].toInt() and 0x0f) to ((hash[3].toInt() and 0xf0).shr(4)).toHexDigit()
    } else null
}.runningFold(emptyMap<Int, Char>()) { acc, (d, c) -> if (d in acc) acc else acc + (d to c) }.first { it.size == 8 }
    .toList().sortedBy { it.first }.joinToString("") { it.second.toString() }

fun main() {
    runMain {
        readInput { file.readText() }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}