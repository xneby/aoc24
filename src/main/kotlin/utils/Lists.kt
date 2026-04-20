package utils

fun <T, U, R> cartesianProduct(ts: Iterable<T>, us: Iterable<U>, fn: (T, U) -> R) =
    ts.flatMap { t -> us.map { u -> fn(t, u) } }

fun <T, U> cartesianProduct(ts: Iterable<T>, us: Iterable<U>) = cartesianProduct(ts, us, ::Pair)

fun MutableList<*>.reverseSubList(fromIndex: Int, toIndex: Int) {
    var begin = fromIndex
    var end = toIndex - 1
    while (begin < end) {
        swap(begin, end)
        begin++
        end--
    }
}

fun <T> MutableList<T>.swap(idxA: Int, idxB: Int) {
    val elem = get(idxA)
    set(idxA, get(idxB))
    set(idxB, elem)
}

fun <T, R> Iterable<T>.zipWithNextCyclic(transform: (T, T) -> R): List<R> {
    val iterator = iterator()
    if (!iterator.hasNext()) return emptyList()
    val result = mutableListOf<R>()
    var current = iterator.next()
    val first = current
    while (iterator.hasNext()) {
        val next = iterator.next()
        result.add(transform(current, next))
        current = next
    }
    result.add(transform(current, first))
    return result
}

fun <T> Iterable<T>.zipWithNextCyclic() = zipWithNextCyclic(::Pair)

fun Iterable<Int>.product() = fold(1) { acc, curr -> acc * curr }
fun Iterable<Long>.product() = fold(1L) { acc, curr -> acc * curr }

fun <T> Iterable<T>.productOf(transform: (T) -> Int) = fold(1) { acc, curr -> acc * transform(curr) }
fun <T> Iterable<T>.productOf(transform: (T) -> Long) = fold(1L) { acc, curr -> acc * transform(curr) }

fun <T> Iterable<T>.firstRepetition() = firstRepetitionOrNull() ?: error("no repetitions")
fun <T> Iterable<T>.firstRepetitionOrNull(): T? {
    val elems = mutableSetOf<T>()
    for (elem in this) {
        if (elem in elems) return elem
        elems.add(elem)
    }
    return null
}