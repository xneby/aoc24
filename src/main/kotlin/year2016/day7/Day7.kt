package year2016.day7

import runMain
import utils.isSimilarTo
import utils.substringOrNull

fun supportsTLS(s: String): Boolean {
    var abbaOutside = false
    var inBrackets = false
    for (i in s.indices) {
        if (s[i] == '[') inBrackets = true
        else if (s[i] == ']') inBrackets = false
        if (s.substringOrNull(i..<i + 4)?.isSimilarTo("abba") == true) {
            if (inBrackets) return false
            else abbaOutside = true
        }
    }
    return abbaOutside
}

fun supportsSSL(s: String): Boolean {
    val inside = mutableSetOf<String>()
    val outside = mutableSetOf<String>()
    var inBrackets = false
    for (i in s.indices) {
        if (s[i] == '[') inBrackets = true
        else if (s[i] == ']') inBrackets = false
        val substring = s.substringOrNull(i..<i + 3) ?: continue
        if (substring.isSimilarTo("aba") == true) {
            if (inBrackets) inside += substring
            else outside += substring
        }
    }

    return inside.any {
        val (a,b) = it.toList()
        "$b$a$b" in outside
    }
}

fun solveEasy(strings: List<String>) = strings.count { supportsTLS(it) }
fun solveHard(strings: List<String>) = strings.count { supportsSSL(it) }

fun main() {
    runMain {
        readInput { file.readLines() }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}