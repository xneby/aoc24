package utils

enum class BSTResult { BEFORE, EXACT, AFTER };
sealed interface BSResult

data object BeforeFirst : BSResult
data class Between(val before: Int, val after: Int) : BSResult
data class Exact(val value: Int) : BSResult
data object AfterLast : BSResult

fun binarySearch(first: Int, last: Int, testFun: (Int) -> BSTResult): BSResult {
    when (testFun(first)) {
        BSTResult.BEFORE -> return BeforeFirst
        BSTResult.EXACT -> return Exact(first)
        else -> {
            var begin = first
            var end = last + 1
            while (end - begin > 1) {
                var middle = (begin + end) / 2
                when (testFun(middle)) {
                    BSTResult.BEFORE -> end = middle
                    BSTResult.EXACT -> return Exact(middle)
                    BSTResult.AFTER -> begin = middle
                }
            }

            if (testFun(begin) == BSTResult.EXACT) return Exact(begin)
            else if (begin + 1 == last) return AfterLast
            return Between(begin, begin + 1)
        }
    }
}