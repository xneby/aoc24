package year2016.day11

import runMain
import utils.Dijkstra
import utils.fromCardinal
import utils.parse
import utils.parseAny
import utils.parseCase
import utils.withCost

data class Input(val floors: Map<Int, List<Item>>)
sealed interface Item {
    data class Microchip(val element: String) : Item
    data class Generator(val element: String) : Item
}

fun parseInput(lines: List<String>): Input {
    data class FloorOutline(val cardinal: String, val itemsStr: String)

    val items = lines.associate { line ->
        val outline = line.parse<FloorOutline>("""The (.*) floor contains (.*)\.""")
        val items = outline.itemsStr.split(", and |, | and ".toRegex())
        val parsedItems = if (items.singleOrNull() == "nothing relevant") emptyList() else
            items.map { itemStr ->
                itemStr.parseAny {
                    parseCase<Item.Microchip>("""an? (.*)-compatible microchip""")
                    parseCase<Item.Generator>("""an? (.*) generator""")
                }
            }

        outline.cardinal.fromCardinal() to parsedItems
    }
    return Input(items)
}

data class ItemFloors(val generator: Int, val microchip: Int)
data class State(val elevator: Int, val items: Map<String, ItemFloors>) {
    fun isValid(): Boolean {
        val floorsWithGenerators = items.values.map { it.generator }.toSet()
        return items.values.all { it.microchip == it.generator || it.microchip !in floorsWithGenerators }
    }
}

class EasyDijkstra(private val input: Input) : Dijkstra<State>() {
    private val lastFloor = input.floors.keys.max()
    private val allItems = input.floors.values.flatten()

    override fun initialStates(): List<State> {
        val itemsWithFloors = input.floors.flatMap { entry -> entry.value.map { entry.key to it } }
        val elements = allItems.filterIsInstance<Item.Generator>().map { it.element }
        val items = elements.associateWith { el ->
            ItemFloors(
                itemsWithFloors.single { it.second == Item.Generator(el) }.first,
                itemsWithFloors.single { it.second == Item.Microchip(el) }.first,
            )
        }
        return listOf(State(1, items))
    }

    override fun neighbours(state: State) = buildList {


    }.filter { it.state.isValid() }

    override fun isFinalState(state: State) = state.items.values.all { it.microchip == lastFloor && it.generator == lastFloor}

    fun getSolution(): Int? {
        val finishState = getAllCosts().filterKeys { isFinalState(it) }.minBy { it.value }.key

        return getCost(finishState)
    }
}

fun solveEasy(input: Input) = EasyDijkstra(input).getSolution()

fun main() {
    runMain {
        readInput { parseInput(file.readLines()) }
        test("example")
        test("input")
        solver(::solveEasy)
    }
}