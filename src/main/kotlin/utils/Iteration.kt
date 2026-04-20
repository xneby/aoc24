package utils

fun <T> iterate(initialValue: T, count: Int, fn: (T) -> T): T {
    var value = initialValue
    repeat(count) {
        value = fn(value)
    }

    return value
}