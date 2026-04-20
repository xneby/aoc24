package year2015.day11

import runMain
import utils.iterate

fun increase(password: String, index: Int): String = if (password[index] == 'z')
    increase(password, index - 1)
else
    password.take(index) + (password[index] + 1) + "a".repeat(password.length - index - 1)

fun satisfiesRequirements(password: String): Boolean {
    val increasing =
        (0..password.length - 3).any { idx -> password[idx + 1] - password[idx] == 1 && password[idx + 2] - password[idx + 1] == 1 }
    val noIOL = "iol".none { it in password }
    val nonOverlappingPair =
        (0..password.length - 4).any { firstPair -> password[firstPair] == password[firstPair + 1] && (firstPair + 2..password.length - 2).any { secondPair -> password[secondPair] == password[secondPair + 1] } }
    return increasing && noIOL && nonOverlappingPair
}

fun next(password: String): String {
    val firstIOL = password.indexOfFirst { it in "iol" }
    if (firstIOL != -1) {
        return increase(password, firstIOL)
    }
    return increase(password, password.lastIndex)
}

fun solveEasy(initial: String): String {
    var password = initial
    while (!satisfiesRequirements(password)) {
        password = next(password)
    }
    return password
}

fun solveHard(initial: String) = solveEasy(next(solveEasy(initial)))

fun main() {
    runMain {
        readInput { file.readText() }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}