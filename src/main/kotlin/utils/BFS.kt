package utils

abstract class BFS<StateT> {
    protected val costs by lazy { computeCosts() }

    protected abstract fun initialStates(): List<StateT>
    protected abstract fun neighbours(state: StateT): Iterable<StateT>

    fun getCost(state: StateT) = costs[state]
    fun visitedStates() = costs.keys
    fun isVisitable(state: StateT) = state in costs

    private fun computeCosts(): Map<StateT, Int> {
        val initialStates = initialStates()
        val costs = mutableMapOf<StateT, Int>()
        val queue = ArrayDeque<StateT>()
        for (initialState in initialStates) {
            queue.add(initialState)
            costs[initialState] = 0
        }

        while (queue.isNotEmpty()) {
            val state = queue.removeFirst()
            val newCost = costs.getValue(state) + 1
            for (neighbour in neighbours(state)) {
                if (neighbour !in costs) {
                    costs[neighbour] = newCost
                    queue.add(neighbour)
                }
            }
        }

        return costs
    }
}