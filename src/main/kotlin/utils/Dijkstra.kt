package utils

import java.util.PriorityQueue

abstract class Dijkstra<StateT> {
    private val costs by lazy { computeCosts() }
    private val initialStates by lazy { initialStates().toSet() }
    protected abstract fun initialStates(): List<StateT>
    protected abstract fun neighbours(state: StateT): Iterable<GraphEdge<StateT>>
    protected open fun isFinalState(state: StateT) = false

    fun getPathTo(state: StateT): List<StateT> {
        val result = mutableListOf<StateT>()
        var currentState: StateT? = state

        while (currentState != null) {
            result.add(currentState)
            currentState = costs[currentState]?.parent
        }

        return result.reversed()
    }

    fun getAllCosts() = costs.mapValues { it.value.cost }
    fun getCost(state: StateT) = costs[state]?.cost
    fun visitedStates() = costs.keys

    private fun computeCosts(): Map<StateT, Cost<StateT>> {
        val costs = mutableMapOf<StateT, Cost<StateT>>()
        val queue = PriorityQueue<QueueCost<StateT>>(compareBy { it.cost })
        for (initialState in initialStates) {
            queue.add(QueueCost(initialState, 0, null))
        }

        var totalQueue = 0
        var states = 0
        while (queue.isNotEmpty()) {
            totalQueue ++
            val (state, stateCost, stateParent) = queue.remove()
            if (!costs.containsKey(state)) {
                states ++
                costs[state] = Cost(stateCost, stateParent)
                if (isFinalState(state)) break

                for ((neighbour, edgeCost) in neighbours(state)) {
                    val newCost = stateCost + edgeCost
                    queue.add(QueueCost(neighbour, newCost, state))
                }
            }
            if (states % 100 == 0) println("total: $totalQueue, states: $states")
        }

        return costs
    }

    private data class Cost<StateT>(val cost: Int, val parent: StateT?)
    private data class QueueCost<StateT>(val state: StateT, val cost: Int, val parent: StateT?)
}