package year2024.day15

import board.BPos
import board.BVec
import math.intsFrom
import runMain
import utils.blocks
import java.io.File

data class Input(val robot: BPos, val boxes: List<BPos>, val walls: List<BPos>, val moves: List<BVec>)

fun parseInput(lines: List<String>): Input {
    val (board, moves) = lines.blocks()

    var robot: BPos? = null
    val boxes = mutableListOf<BPos>()
    val walls = mutableListOf<BPos>()

    for ((r, row) in board.withIndex()) {
        for ((c, ch) in row.withIndex()) {
            when (ch) {
                '#' -> walls.add(BPos(r, c))
                'O' -> boxes.add(BPos(r, c))
                '@' -> robot = BPos(r, c)
                '.' -> {}
                else -> error("invalid char")
            }
        }
    }

    val vecs = moves.flatMap { line ->
        line.map { c ->
            when (c) {
                '<' -> BVec.LEFT
                '^' -> BVec.UP
                '>' -> BVec.RIGHT
                'v' -> BVec.DOWN
                else -> error("invalid move")
            }
        }
    }

    return Input(
        robot = robot ?: error("no robot"),
        walls = walls,
        boxes = boxes,
        moves = vecs
    )
}

fun solveEasy(input: Input): Int {
    val walls = input.walls.toSet()
    val boxes = input.boxes.toMutableSet()
    var robot = input.robot

    for (m in input.moves) {
        val notABox = intsFrom(1).map { robot + m * it }.first { it !in boxes }
        if (robot + m !in boxes && robot + m !in walls) {
            robot += m
        } else if (notABox !in walls) {
            robot += m
            boxes.remove(robot)
            boxes.add(notABox)
        }
    }

    return boxes.sumOf { 100 * it.r + it.c }
}

class HardSolver(private val input: Input) {
    private val walls = input.walls.flatMap { listOf(BPos(it.r, it.c * 2), BPos(it.r, it.c * 2 + 1)) }.toSet()
    private val boxes = input.boxes.map { BPos(it.r, it.c * 2) }.toMutableSet()
    private var robot = BPos(input.robot.r, input.robot.c * 2)

    private fun debug() {
        val height = maxOf(walls.maxOf { it.r }, boxes.maxOf { it.r }, robot.r) + 1
        val width = maxOf(walls.maxOf { it.c }, boxes.maxOf { it.c + 1 }, robot.c) + 1

        for (r in 0..height) {
            println(buildString {
                for (c in 0..width) {
                    if (BPos(r, c) in walls) append('#')
                    else if (BPos(r, c) in boxes) append('[')
                    else if (BPos(r, c - 1) in boxes) append(']')
                    else if (BPos(r, c) == robot) append('@')
                    else append('.')
                }
            })
        }
    }

    private fun isEmpty(pos: BPos) = pos != robot && pos !in walls && pos !in boxes && (pos + BVec.LEFT) !in boxes
    private fun isWall(pos: BPos) = pos in walls
    private fun isBox(pos: BPos) = pos in boxes || (pos + BVec.LEFT) in boxes

    private fun border(pos: BPos, move: BVec) = when ((pos in boxes) to move) {
        true to BVec.LEFT -> listOf(pos)
        true to BVec.UP -> listOf(pos, pos + BVec.RIGHT)
        true to BVec.RIGHT -> listOf(pos + BVec.RIGHT)
        true to BVec.DOWN -> listOf(pos, pos + BVec.RIGHT)
        false to BVec.LEFT -> listOf(pos + BVec.LEFT)
        false to BVec.UP -> listOf(pos, pos + BVec.LEFT)
        false to BVec.RIGHT -> listOf(pos)
        false to BVec.DOWN -> listOf(pos, pos + BVec.LEFT)
        else -> error("invalid combination")
    }

    private fun canPush(box: BPos, move: BVec): Boolean {
        if (isEmpty(box)) return true
        if (isWall(box)) return false
        return border(box, move).all { canPush(it + move, move) }
    }

    private fun canPush(move: BVec) = canPush(robot + move, move)

    private fun push(box: BPos, move: BVec) {
        if (isBox(box)) {
            for (b in border(box, move)) push(b + move, move)
            if (box in boxes) {
                boxes.remove(box)
                boxes.add(box + move)
            } else {
                boxes.remove(box + BVec.LEFT)
                boxes.add(box + BVec.LEFT + move)
            }
        }
    }

    private fun push(move: BVec) {
        push(robot + move, move)
        robot += move
    }

    fun solve(): Int {
        for (move in input.moves) {
            if (canPush(move)) {
                push(move)
            }
        }
        return boxes.sumOf { it.r * 100 + it.c}
    }
}

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("example2")
        test("example3")
        test("input")
        solver(::solveEasy)
        solver { HardSolver(it).solve() }
    }
}