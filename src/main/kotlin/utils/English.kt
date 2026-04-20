package utils

fun String.fromCardinal() = when (this) {
    "first" -> 1
    "second" -> 2
    "third" -> 3
    "fourth" -> 4
    else ->error("unknown cardinal $this")
}