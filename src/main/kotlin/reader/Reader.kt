package reader

class Reader(private val buffer: String) {
    var idx = 0

    fun literal(exp: String) {
        skipWhitespaces()
        for (c in exp) {
            if (idx >= buffer.length || buffer[idx] != c) error("'$exp' not found")
            idx++
        }
    }

    fun string(): String {
        skipWhitespaces()
        if (idx >= buffer.length) error("eof")

        var newIdx = idx + 1
        while (newIdx < buffer.length && !(buffer[newIdx].isWhitespace())) newIdx++
        return buffer.substring(idx, newIdx).also { idx = newIdx }
    }

    fun skipWhitespaces() {
        while (idx < buffer.length && buffer[idx].isWhitespace()) {
            idx++
        }
    }

    fun digits(): String {
        skipWhitespaces()
        if (idx >= buffer.length) error("eof")
        if (!buffer[idx].isDigit()) error("not a number")

        var newIdx = idx + 1
        while (newIdx < buffer.length && buffer[newIdx].isDigit()) newIdx++
        return buffer.substring(idx, newIdx).also { idx = newIdx }
    }

    fun int() = digits().toInt()
    fun long() = digits().toLong()

    fun eof(): Boolean {
        skipWhitespaces()
        return idx >= buffer.length
    }

    companion object {
        fun <T> read(buffer: String, fn: Reader.() -> T) = fn(Reader(buffer))
    }
}