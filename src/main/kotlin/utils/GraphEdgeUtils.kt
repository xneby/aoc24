package utils

infix fun <StateT> StateT.withCost(cost: Int) = GraphEdge(this, cost)