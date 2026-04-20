package year2015.day10

import runMain
import utils.iterate

fun lookAndSay(s: String) = buildString {
    var idx = 0
    while (idx < s.length) {
        var count = 1
        while (idx + count < s.length && s[idx + count] == s[idx]) count++
        append(count)
        append(s[idx])
        idx += count
    }
}

fun solveEasy(s: String, count: Int) = iterate(s, count, ::lookAndSay).length

fun main() {
    runMain {
        readInput { file.readText() }
        test("input")
        solver { solveEasy(it, 40) }
        solver { solveEasy(it, 50) }
    }
}