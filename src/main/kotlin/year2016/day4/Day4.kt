package year2016.day4

import runMain
import utils.parse

data class Room(val name: String, val sector: Int, val checksum: String) {
    fun isValid() =
        name.filter { it.isLetter() }.groupBy { it }.toList().sortedWith(compareBy({ -it.second.size }, { it.first }))
            .take(5).joinToString("") { it.first.toString() } == checksum

    fun decryptName() = name.toList().joinToString("") { rotate(it, sector).toString() }

    fun rotate(c: Char, n: Int) = when (c) {
        '-' -> ' '
        else -> {
            val newCode = c.code + (n % 26)
            if (newCode > 'z'.code) Char(newCode - 26)
            else Char(newCode)
        }
    }
}

fun parseLine(s: String) = s.parse<Room>("""(.*)-(\d+)\[(.{5})\]""")

fun easySolver(lines: List<String>) = lines.map { parseLine(it) }.filter { it.isValid() }.sumOf { it.sector }
fun hardSolver(lines: List<String>) =
    lines.map { parseLine(it) }.singleOrNull { "northpole" in it.decryptName() }?.sector

fun main() {
    runMain {
        readInput { file.readLines() }
        test("example")
        test("input")
        solver(::easySolver)
        solver(::hardSolver)
    }
}