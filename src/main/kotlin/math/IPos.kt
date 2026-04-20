package math

import kotlin.math.abs


class IPos(x: Int, y: Int) : Pos<Int>(x, y) {
    operator fun plus(v: IVec) = IPos(x + v.dx, y + v.dy)
    operator fun plus(v: OrthoDir) = plus(v.toIVec())
    fun manhattanDistanceTo(other: IPos) = abs(x - other.x) + abs(y - other.y)

    companion object {
        val ZERO = IPos(0, 0)
    }
}