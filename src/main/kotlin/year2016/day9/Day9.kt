package year2016.day9

import runMain
import utils.parse

data class Marker(val length: Int, val repeat: Int)

fun decompress(s: String) = buildString {
    var idx = 0
    while (idx < s.length) {
        if (s[idx] == '(') {
            val closeParen = s.indexOf(')', idx + 1)
            val marker = s.substring(idx + 1..<closeParen).parse<Marker>("""(\d+)x(\d+)""")
            repeat(marker.repeat) {
                append(s.substring(closeParen + 1..closeParen + marker.length))
            }
            idx = closeParen + marker.length + 1
        } else {
            append(s[idx])
            idx++
        }
    }
}

fun decompressV2(s: String): Long = when {
    s.isEmpty() -> 0
    s.first() == '(' -> {
        val closeParen = s.indexOf(')', 1)
        val marker = s.substring(1..<closeParen).parse<Marker>("""(\d+)x(\d+)""")
        marker.repeat * decompressV2(s.substring(closeParen + 1..closeParen + marker.length)) + decompressV2(
            s.substring(
                closeParen + marker.length + 1
            )
        )
    }

    else -> 1 + decompressV2(s.substring(1))
}

fun solveEasy(s: String) = decompress(s).length
fun solveHard(s: String) = decompressV2(s)

fun main() {
    runMain {
        readInput { file.readText().trim() }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}