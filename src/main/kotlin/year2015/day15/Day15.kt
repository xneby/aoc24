package year2015.day15

import runMain
import utils.parse

data class Ingredient(
    val name: String,
    val capacity: Int,
    val durability: Int,
    val flavor: Int,
    val texture: Int,
    val calories: Int
) {
    val properties get() = Properties(capacity, durability, flavor, texture, calories)
}

data class Properties(val capacity: Int, val durability: Int, val flavor: Int, val texture: Int, val calories: Int) {
    operator fun plus(other: Properties) = Properties(
        capacity + other.capacity,
        durability + other.durability,
        flavor + other.flavor,
        texture + other.texture,
        calories + other.calories
    )

    operator fun times(coef: Int) = Properties(
        coef * capacity,
        coef * durability,
        coef * flavor,
        coef * texture,
        coef * calories
    )

    val score get() = if (capacity >= 0 && durability >= 0 && flavor >= 0 && texture >= 0) capacity * durability * flavor * texture else 0

    companion object {
        val ZERO = Properties(0, 0, 0, 0, 0)
    }
}

data class Input(val ingredients: List<Ingredient>)

fun parseIngredient(s: String) =
    s.parse<Ingredient>("""(.*): capacity (-?\d+), durability (-?\d+), flavor (-?\d+), texture (-?\d+), calories (-?\d+)""")

fun getAllProperties(ingredients: List<Ingredient>, props: Properties, teaspoons: Int): List<Properties> {
    return if (ingredients.isEmpty()) if (teaspoons == 0) listOf(props) else emptyList()
    else (0..teaspoons).flatMap { it ->
        getAllProperties(
            ingredients.drop(1),
            props + (ingredients.first().properties * it),
            teaspoons - it
        )
    }
}

fun solveEasy(input: Input) = getAllProperties(input.ingredients, Properties.ZERO, 100).maxOf { it.score }
fun solveHard(input: Input) =
    getAllProperties(input.ingredients, Properties.ZERO, 100).filter { it.calories == 500 }.maxOf { it.score }

fun main() {
    runMain {
        readInput { Input(file.readLines().map { parseIngredient(it) }) }
        test("example")
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}