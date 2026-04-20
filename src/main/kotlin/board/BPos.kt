package board

data class BPos(val r: Int, val c: Int) {
    operator fun plus(v: BVec) = BPos(r + v.dr, c + v.dc)
    operator fun minus(v: BVec) = BPos(r - v.dr, c - v.dc)
}