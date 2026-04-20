package math

open class Pos<T>(val x: T, val y: T) {
    override fun toString() = "Pos($x, $y)"

    override fun equals(other: Any?): Boolean {
        if (other !is Pos<T>) return false
        return x == other.x && y == other.y
    }

    override fun hashCode(): Int {
        var result = x?.hashCode() ?: 0
        result = 31 * result + (y?.hashCode() ?: 0)
        return result
    }
}