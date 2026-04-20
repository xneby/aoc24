package year2024.day9

import runMain
import java.io.File
import kotlin.math.min

data class Input(val files: List<DiskFile>) {
    val usedSpace by lazy { files.sumOf { it.length } }
}

data class DiskFile(val id: Int, val length: Int, val freeSpace: Int)

fun parseInput(input: String) =
    Input(input.chunked(2).mapIndexed { idx, s -> DiskFile(idx, s[0].digitToInt(), s.getOrNull(1)?.digitToInt() ?: 0) })

fun solveEasy(input: Input): Long {
    var checksum = 0L
    var idx = 0

    var ridx = input.files.size
    var remaining = 0

    for (f in input.files) {
        repeat(min(f.length, input.usedSpace - idx)) {
            checksum += f.id * idx
            idx += 1
        }
        var used = 0
        while (used < f.freeSpace && idx < input.usedSpace) {
            if (remaining == 0) {
                ridx --
                remaining = input.files[ridx].length
            }
            checksum += input.files[ridx].id * idx
            remaining --
            used ++
            idx ++
        }
        if (idx >= input.usedSpace) break
    }

    return checksum
}

fun calcChecksum(id: Int, start: Int, length: Int) = (start ..< (start+length)).sum().toLong() * id

fun solveHard(input: Input): Long {
    data class FreeSpace(var length: Int, var startsAt: Int)
    val freeSpace = buildList {
        var start = 0
        for (f in input.files) {
            add(FreeSpace(f.freeSpace, start + f.length))
            start += f.length + f.freeSpace
        }
    }

    val originalStarts = input.files.runningFold(0) { acc, f ->acc + f.length + f.freeSpace}

    var checksum = 0L
    for ((idx, f) in input.files.withIndex().reversed()) {
        val toPut = freeSpace.take(idx).firstOrNull { fs -> fs.length >= f.length }
        val fileStart = if (toPut == null) {
            originalStarts[idx]
        } else {
            val res = toPut.startsAt
            toPut.length -= f.length
            toPut.startsAt += f.length
            res
        }

        checksum += calcChecksum(f.id, fileStart, f.length)
    }

    return checksum
}

fun main() {
    runMain {
        readInput { parseInput(file.readText().trim()) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}