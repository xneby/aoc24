package board

data class BRect(val top: Int, val left: Int, val bottom: Int, val right: Int) {
    val rows get() = top..bottom
    val columns get() = left..right

    operator fun contains(pos: BPos) = pos.r in rows && pos.c in columns
}