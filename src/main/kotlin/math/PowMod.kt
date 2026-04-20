package math


fun powmod(base: Long, exponent: Long, mod: Long): Long = when {
    exponent == 0L -> 1L % mod
    exponent % 2 == 0L -> powmod(base * base % mod, exponent / 2L, mod)
    else -> base * powmod(base, exponent - 1L, mod) % mod
}