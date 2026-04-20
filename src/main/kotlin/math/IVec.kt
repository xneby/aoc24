package math

class IVec(dx: Int, dy: Int) : Vec<Int>(dx, dy) {
    operator fun times(c: Int) = IVec(dx * c, dy * c)
}