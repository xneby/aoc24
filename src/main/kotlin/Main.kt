import java.io.File

data class ReadInputContext(val name: String, val file: File)

interface MainDescBuilder<InputT, OutputT> {
    fun test(name: String)
    fun readInput(fn: ReadInputContext.() -> InputT)
    fun solver(fn: (InputT) -> OutputT)
}

private data class MainDesc<InputT, OutputT>(
    val tests: List<String>,
    val readInput: ReadInputContext.() -> InputT,
    val solvers: List<(InputT) -> OutputT>,
)

private class MainDescCreator<InputT, OutputT> : MainDescBuilder<InputT, OutputT> {
    private val tests = mutableListOf<String>()
    override fun test(name: String) {
        tests.add(name)
    }

    var readInput: (ReadInputContext.() -> InputT)? = null
    override fun readInput(fn: ReadInputContext.() -> InputT) {
        readInput = fn
    }

    val solvers = mutableListOf<(InputT) -> OutputT>()
    override fun solver(fn: (InputT) -> OutputT) {
        solvers.add(fn)
    }

    fun build() = MainDesc(tests, readInput ?: error("no readInput"), solvers)
}

private data class YearAndDay(val year: Int, val date: Int)

private val packageRegex = """^year(\d+).*\.day(\d+)\..*$""".toRegex()
private fun getYearAndDate(s: String): YearAndDay? {
    val match = packageRegex.matchEntire(s)
    if (match != null) {
        val groups = match.groupValues
        return YearAndDay(groups[1].toInt(), groups[2].toInt())
    } else {
        return null
    }
}

fun <InputT, OutputT> runMain(desc: MainDescBuilder<InputT, OutputT>.() -> Unit) {
    val config = MainDescCreator<InputT, OutputT>().apply(desc).build()
    val tests = config.tests.associateWith { name ->
        val (year, day) = Exception().stackTrace.firstNotNullOf { getYearAndDate(it.className) }
        val file = File("tests/$year/$name-$day.txt")
        config.readInput(ReadInputContext(name, file))
    }
    for ((name, test) in tests) {
        println("=== $name ===")
        for (solver in config.solvers) {
            println(solver(test))
        }
    }
}