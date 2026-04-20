package board

data class BVec(val dr: Int, val dc: Int) {
    operator fun plus(v: BVec) = BVec(dr + v.dr, dc + v.dc)
    operator fun times(c: Int) = BVec(dr * c, dc * c)
    fun rotateRight() = BVec(dc, -dr)
    fun rotateLeft() = BVec(-dc, dr)

    companion object {
        val ZERO = BVec(0, 0)

        val N = BVec(-1, 0)
        val NE = BVec(-1, 1)
        val E = BVec(0, 1)
        val SE = BVec(1, 1)
        val S = BVec(1, 0)
        val SW = BVec(1, -1)
        val W = BVec(0, -1)
        val NW = BVec(-1, -1)

        val UP = N
        val RIGHT = E
        val DOWN = S
        val LEFT = W

        val eightWays = listOf(N, NE, E, SE, S, SW, W, NW)
        val fourWays = listOf(N, E, S, W)

        fun fromArrowChar(c: Char) = when (c) {
            '^' -> UP
            'v' -> DOWN
            '<' -> LEFT
            '>' -> RIGHT
            else -> error("unknown arrow: $c")
        }

        fun fromUDLRChar(c: Char) = when (c) {
            'U' -> UP
            'D' -> DOWN
            'L' -> LEFT
            'R' -> RIGHT
            else -> error("unknown arrow: $c")
        }
    }
}
