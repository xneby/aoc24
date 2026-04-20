package math

data class OrthoDir(val dx: Int, val dy: Int) {
    fun rotateClockwise() = OrthoDir(dy, -dx)
    fun rotateCounterClockwise() = OrthoDir(-dy, dx)
    fun toIVec() = IVec(dx, dy)

    companion object {
        val RIGHT = OrthoDir(1, 0)
        val LEFT = OrthoDir(-1, 0)
        val DOWN = OrthoDir(0, -1)
        val UP = OrthoDir(0, 1)
    }
}