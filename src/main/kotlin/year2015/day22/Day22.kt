package year2015.day22

import runMain
import utils.Dijkstra
import utils.GraphEdge
import utils.parse
import utils.withCost
import kotlin.math.max

data class Input(val hp: Int, val damage: Int)

fun parseInput(s: String) = s.parse<Input>("""Hit Points: (\d+)\nDamage: (\d+)""")

enum class TurnOwner { PLAYER, BOSS }

@ConsistentCopyVisibility
data class FightState private constructor(
    val isPreTurn: Boolean,
    val whoToTurn: TurnOwner,
    val playerHp: Int,
    val playerMana: Int,
    val bossHp: Int,
    val bossDamage: Int,
    val shieldTimer: Int,
    val poisonTimer: Int,
    val rechargeTimer: Int
) {
    private val playerShield get() = if (shieldTimer > 0) 7 else 0
    private val manaRecharge get() = if (rechargeTimer > 0) 101 else 0
    private val poisonDamage get() = if (poisonTimer > 0) 3 else 0

    fun whoWon() = when {
        playerHp <= 0 -> TurnOwner.BOSS
        bossHp <= 0 -> TurnOwner.PLAYER
        else -> null
    }

    fun applyHardMode() = copy(playerHp = playerHp - 1)

    fun preTurn(hardMode: Boolean) = if (hardMode && whoToTurn == TurnOwner.PLAYER) {
        val hardState = applyHardMode()
        if (hardState.whoWon() != null) hardState
        else hardState.normalPreTurn()
    } else normalPreTurn()

    fun normalPreTurn() = FightState(
        false,
        whoToTurn,
        playerHp,
        playerMana + manaRecharge,
        bossHp - poisonDamage,
        bossDamage,
        max(0, shieldTimer - 1),
        max(0, poisonTimer - 1),
        max(0, rechargeTimer - 1)
    )

    fun playerTurn(
        manaCost: Int,
        playerHpChange: Int = 0,
        bossHpChange: Int = 0,
        shield: Int? = null,
        poison: Int? = null,
        recharge: Int? = null
    ) = (FightState(
        true,
        TurnOwner.BOSS,
        playerHp + playerHpChange,
        playerMana - manaCost,
        bossHp + bossHpChange,
        bossDamage,
        shield ?: shieldTimer,
        poison ?: poisonTimer,
        recharge ?: rechargeTimer
    ) withCost manaCost).takeIf {
        playerMana >= manaCost && (shield == null || shieldTimer == 0) && (poison == null || poisonTimer == 0) && (recharge == null || rechargeTimer == 0)
    }


    fun playerMagicMissile() = playerTurn(53, bossHpChange = -4)

    fun playerDrain() = playerTurn(73, playerHpChange = +2, bossHpChange = -2)

    fun playerShield() = playerTurn(113, shield = 6)

    fun playerPoison() = playerTurn(173, poison = 6)

    fun playerRecharge() = playerTurn(229, recharge = 5)

    fun playerTurns() =
        listOfNotNull(playerMagicMissile(), playerDrain(), playerShield(), playerPoison(), playerRecharge())

    fun bossTurn() = FightState(
        true,
        TurnOwner.PLAYER,
        playerHp - max(1, bossDamage - playerShield),
        playerMana,
        bossHp,
        bossDamage,
        shieldTimer,
        poisonTimer,
        rechargeTimer
    )

    companion object {
        fun create(playerHp: Int, playerMana: Int, bossHp: Int, bossDamage: Int) =
            FightState(true, TurnOwner.PLAYER, playerHp, playerMana, bossHp, bossDamage, 0, 0, 0)
    }
}

class Solver(private val input: Input, private val hardMode: Boolean) {
    private val playerHp = 50
    private val playerMana = 500

    private inner class LowestMana : Dijkstra<FightState>() {
        override fun initialStates() = listOf(FightState.create(playerHp, playerMana, input.hp, input.damage))

        override fun neighbours(state: FightState): List<GraphEdge<FightState>> = when {
            state.whoWon() != null -> emptyList()
            state.isPreTurn -> listOf(state.preTurn(hardMode) withCost 0)
            state.whoToTurn == TurnOwner.PLAYER -> state.playerTurns()
            else -> listOf(state.bossTurn() withCost 0)
        }

        fun bestCost() = getAllCosts().filterKeys { it.whoWon() == TurnOwner.PLAYER }.minOf { it.value }
    }

    private val lowestMana = LowestMana()
    fun solve() = lowestMana.bestCost()
}


fun main() {
    runMain {
        readInput { parseInput(file.readText()) }
        test("input")
        solver { Solver(it, false).solve() }
        solver { Solver(it, true).solve() }
    }
}