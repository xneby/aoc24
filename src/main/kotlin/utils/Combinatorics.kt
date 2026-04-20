package utils

fun <T> permutations(elems: List<T>) = buildList {
    val indices = elems.indices.toMutableList()

    do {
        add(indices.map { elems[it] })
    } while (nextPermutation(indices))
}

private fun nextPermutation(idxs: MutableList<Int>): Boolean {
    var pivot = (0..<idxs.lastIndex).lastOrNull { idxs[it] < idxs[it + 1] }
    if (pivot == null) {
        idxs.reverse()
        return false
    } else {
        idxs.swap(pivot, (idxs.lastIndex downTo pivot).first { idxs[it] > idxs[pivot] })
        idxs.reverseSubList(pivot + 1, idxs.size)
        return true
    }
}

