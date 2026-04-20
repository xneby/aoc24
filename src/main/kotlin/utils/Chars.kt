package utils

fun Int.toHexDigit() = when (this) {
    in 0..9 -> Char('0'.code + this)
    in 10 .. 15 -> Char('a'.code + this - 10)
    else -> error("invalid value")
}