package year2015.day21

import runMain
import utils.parse
import kotlin.math.max

data class Fighter(val hp: Int, val damage: Int, val armor: Int) {
    fun hurt(other: Fighter) = Fighter(hp - max(1, other.damage - armor), damage, armor)
}

enum class ItemType {
    WEAPON, ARMOR, RING
}

data class Item(val type: ItemType, val name: String, val cost: Int, val damage: Int = 0, val armor: Int = 0)

val items = listOf(
    Item(ItemType.WEAPON, "Dagger", 8, damage = 4),
    Item(ItemType.WEAPON, "Shortsword", 10, damage = 5),
    Item(ItemType.WEAPON, "Warhammer", 25, damage = 6),
    Item(ItemType.WEAPON, "Longsword", 40, damage = 7),
    Item(ItemType.WEAPON, "Greataxe", 74, damage = 8),

    Item(ItemType.ARMOR, "Leather", 13, armor = 1),
    Item(ItemType.ARMOR, "Chainmail", 31, armor = 2),
    Item(ItemType.ARMOR, "Splintmail", 53, armor = 3),
    Item(ItemType.ARMOR, "Bandedmail", 75, armor = 4),
    Item(ItemType.ARMOR, "Platemail", 102, armor = 5),

    Item(ItemType.RING, "Damage +1", 25, damage = 1),
    Item(ItemType.RING, "Damage +2", 50, damage = 2),
    Item(ItemType.RING, "Damage +3", 100, damage = 3),
    Item(ItemType.RING, "Defense +1", 20, armor = 1),
    Item(ItemType.RING, "Defense +2", 40, armor = 2),
    Item(ItemType.RING, "Defense +3", 80, armor = 3),
)
const val playerHp = 100

fun Set<Item>.isValid() =
    count { it.type == ItemType.WEAPON } <= 1 && count { it.type == ItemType.ARMOR } <= 1 && count { it.type == ItemType.RING } <= 2

fun generateItemSets(): List<Set<Item>> {
    fun rec(possibleItems: List<Item>, selectedItems: Set<Item>): List<Set<Item>> {
        if (!selectedItems.isValid()) return emptyList()
        if (possibleItems.isEmpty()) return listOf(selectedItems)
        val head = possibleItems.first()
        val tail = possibleItems.drop(1)
        return rec(tail, selectedItems) + rec(tail, selectedItems + head)
    }

    return rec(items, emptySet()).filter { it.count {it.type == ItemType.WEAPON } == 1}
}

fun getPlayerStats(set: Set<Item>) = Fighter(playerHp, set.sumOf { it.damage }, set.sumOf { it.armor })

data class FightState(val player: Fighter, val boss: Fighter) {
    fun playerTurns() = FightState(player, boss.hurt(player))
    fun bossTurns() = FightState(player.hurt(boss), boss)

    fun fightEnded() = player.hp <= 0 || boss.hp <= 0
    fun playerWon() = player.hp > 0
}

fun turns() = sequence {
    while (true) {
        yield(FightState::playerTurns)
        yield(FightState::bossTurns)
    }
}

fun playerWins(player: Fighter, boss: Fighter) =
    turns().runningFold(FightState(player, boss)) { acc, fn -> fn(acc) }.first { it.fightEnded() }.playerWon()

fun solveEasy(boss: Fighter) =
    generateItemSets().filter { playerWins(getPlayerStats(it), boss) }.minOf { set -> set.sumOf { it.cost } }

fun solveHard(boss: Fighter) =
    generateItemSets().filter { !playerWins(getPlayerStats(it), boss) }.maxOf { set -> set.sumOf { it.cost } }

fun parseInput(s: String) = s.parse<Fighter>("""Hit Points: (\d+)\nDamage: (\d+)\nArmor: (\d+)""")

fun main() {
    runMain {
        readInput { parseInput(file.readText()) }
        test("input")
        solver(::solveEasy)
        solver(::solveHard)
    }
}