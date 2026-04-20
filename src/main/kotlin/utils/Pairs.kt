package utils

fun <T : Comparable<T>, U : Comparable<U>> comparePairs() = compareBy<Pair<T, U>> { it.first }.thenBy { it.second }