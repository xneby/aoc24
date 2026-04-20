package utils

import year2015.day21.generateItemSets

class SubsetSum<T> private constructor(private val elems: List<WithValue<T>>) {
    private data class WithValue<T>(val elem: T, val value: Int)
    private enum class State { MUST_BE_TAKEN, CANNOT_BE_TAKEN, BOTH, NONE }

    private val columns = mutableListOf<List<State>>(firstColumn())

    private fun firstColumn() = List(elems.size) { State.CANNOT_BE_TAKEN }

    private fun column(sum: Int): List<State> {
        while (columns.lastIndex < sum) {
            grow()
        }
        return columns[sum]
    }

    private fun grow() {
        val sum = columns.size
        val newColumn = mutableListOf<State>()
        for ((idx, elem) in elems.withIndex()) {
            val canBeTaken =
                if (idx == 0) sum == elem.value else sum >= elem.value && columns[sum - elem.value][idx - 1] != State.NONE
            val canBeNotTaken = idx > 0 && newColumn[idx - 1] != State.NONE

            newColumn.add(
                when (canBeTaken to canBeNotTaken) {
                    false to false -> State.NONE
                    false to true -> State.CANNOT_BE_TAKEN
                    true to false -> State.MUST_BE_TAKEN
                    else -> State.BOTH
                }
            )
        }

        columns.add(newColumn)
    }

    fun isObtainable(sum: Int) = column(sum).last() != State.NONE
    fun getExample(sum: Int) = generateAllPossibilities(sum).firstOrNull()
    fun getAllPossibilities(sum: Int) = generateAllPossibilities(sum).toList()

    fun generateAllPossibilities(sum: Int): Sequence<List<T>> {
        if (column(sum).last() == State.NONE) return emptySequence()
        suspend fun SequenceScope<List<T>>.rec(sum: Int, idx: Int, curr: List<T>) {
            if (idx == -1) {
                check(sum == 0)
                yield(curr.reversed())
            } else {
                when (columns[sum][idx]) {
                    State.MUST_BE_TAKEN -> rec(sum - elems[idx].value, idx - 1, curr + elems[idx].elem)
                    State.CANNOT_BE_TAKEN -> rec(sum, idx - 1, curr)
                    State.BOTH -> {
                        rec(sum - elems[idx].value, idx - 1, curr + elems[idx].elem)
                        rec(sum, idx - 1, curr)
                    }

                    State.NONE -> error("no possibilities")
                }
            }
        }

        return sequence {
            rec(sum, elems.lastIndex, emptyList())
        }
    }

    companion object {
        fun create(elems: List<Int>) = create(elems) { it }
        fun <T> create(elems: List<T>, valueFn: (T) -> Int) = SubsetSum(elems.map { WithValue(it, valueFn(it)) })
    }
}