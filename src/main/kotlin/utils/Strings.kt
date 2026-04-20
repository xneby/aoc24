package utils

fun List<String>.blocks(): List<List<String>> {
    val emptyLineIndices = mapIndexedNotNull { idx, line -> idx.takeIf { line.isEmpty() } }
    return sequence {
        yield(-1)
        yieldAll(emptyLineIndices)
        yield(size)
    }.zipWithNext { be, af -> subList(be + 1, af) }.toList()
}

const val VOWELS = "aeiou"
fun String.countVowels() = count { it in VOWELS }

fun String.similarityClass() = buildString {
    var nextChar = 'a'
    val mapping = mutableMapOf<Char, Char>()
    for (c in this@similarityClass) {
        val mapped = mapping.getOrPut(c) { nextChar++ }
        append(mapped)
    }
}

fun String.isSimilarTo(other: String) = similarityClass() == other.similarityClass()

fun String.substringOrNull(range: IntRange) = if (range.start >= 0 && range.last < length) substring(range) else null