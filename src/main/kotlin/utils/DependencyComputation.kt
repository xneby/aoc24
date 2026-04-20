package utils


class DependencyComputation<KeyT, ValueT> {
    private val cache = mutableMapOf<KeyT, ValueT>()
    private val computations = mutableMapOf<KeyT, Context.() -> ValueT>()
    private val beingComputed = mutableSetOf<KeyT>()
    private val context = Context()

    fun addComputation(key: KeyT, computation: Context.() -> ValueT) {
        computations[key] = computation
    }

    fun compute(key: KeyT) = cache.getOrPut(key) {
        check(key !in beingComputed)
        beingComputed.add(key)
        computations[key]?.invoke(context) ?: error("no computation")
    }

    inner class Context {
        fun get(key: KeyT) = compute(key)
    }
}