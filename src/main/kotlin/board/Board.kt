package board

data class Board<SquareT>(private val rows: List<List<SquareT>>) {
    val height by lazy { rows.size }
    val width by lazy { rows[0].size }

    operator fun get(r: Int, c: Int) = getOrNull(r, c) ?: error("out of bounds")
    operator fun get(p: BPos) = get(p.r, p.c)
    operator fun contains(p: BPos) = p.r in 0..<height && p.c in 0..<width
    fun getOrNull(r: Int, c: Int) = if (r in 0..<height && c in 0..<width) IndexedSquare(r, c) else null
    fun getOrNull(p: BPos) = getOrNull(p.r, p.c)

    fun getAll() = List(height) { x -> List(width) { y -> get(x, y) } }.flatten()
    fun corners() = listOf(get(0, 0), get(0, width - 1), get(height - 1, width - 1), get(height - 1, 0))

    fun print(squareFn: (SquareT) -> String) =
        rows.joinToString(separator = "\n") { it.joinToString("", transform = squareFn) }

    fun <NewSquareT> map(fn: (IndexedSquare) -> NewSquareT) = alike(this) { r, c -> fn(get(r, c)) }

    inner class IndexedSquare(val r: Int, val c: Int) {
        val value get() = rows[r][c]

        fun position() = BPos(r, c)
        fun relative(dr: Int, dc: Int) = get(r + dr, c + dc)
        fun relative(v: BVec) = relative(v.dr, v.dc)
        fun relativeOrNull(dr: Int, dc: Int) = getOrNull(r + dr, c + dc)
        fun relativeOrNull(v: BVec) = relativeOrNull(v.dr, v.dc)

        fun eightWaysNeighbours() = neighbours(eightWays)
        fun eightWaysNeighboursWithNulls() = neighboursWithNulls(eightWays)
        fun fourWaysNeighbours() = neighbours(fourWays)
        fun fourWaysNeighboursWithNulls() = neighboursWithNulls(fourWays)
        private fun neighbours(vs: List<BVec>) = neighboursWithNulls(vs).filterNotNull()
        private fun neighboursWithNulls(vs: List<BVec>) = vs.map { getOrNull(r + it.dr, c + it.dc) }

        override fun toString() = "Ix[$r, $c]"
    }

    companion object {
        fun <SquareT> create(values: List<Iterable<SquareT>>) = Board(values.map { it.toList() })
        fun <SquareT> create(height: Int, width: Int, fn: (Int, Int) -> SquareT) =
            create(List(height) { x -> List(width) { y -> fn(x, y) } })

        fun <SquareT> alike(template: List<String>, fn: (Int, Int) -> SquareT) =
            create(template.size, template[0].length, fn)

        fun <SquareT> alike(template: Board<*>, fn: (Int, Int) -> SquareT) =
            create(template.height, template.width, fn)

        private val eightWays = BVec.eightWays
        private val fourWays = eightWays.filter { it.dr == 0 || it.dc == 0 }
    }
}