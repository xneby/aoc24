package utils

private val regexes = mutableMapOf<String, Regex>()

private fun coerce(t: Class<*>, str: String): Any? = when {
    t == Int::class.java -> str.toInt()
    t == Short::class.java -> str.toShort()
    t == String::class.java -> str
    t.isEnum -> parseEnum(t, str)
    else -> error("unknown parameter type: $t")
}

private fun <T> parseEnum(t: Class<T>, str: String) =
    t.enumConstants.single { (it as? Enum<*>)?.name.equals(str, ignoreCase = true) }

fun <ResultT> String.parseOrNull(resultClass: Class<ResultT>, regex: String): ResultT? {
    val compiledRegex = regexes.getOrPut(regex) { regex.toRegex(RegexOption.MULTILINE) }
    val match = compiledRegex.matchEntire(trim())
    if (match == null) return null
    else {
        val ctor = resultClass.constructors.first()
        val params = ctor.parameters.map { it.type }
        val strings = match.groupValues.drop(1)
        val hasMarker = params.last() == kotlin.jvm.internal.DefaultConstructorMarker::class.java

        check(params.size == strings.size + if (hasMarker) 1 else 0)

        val args = params.zip(strings) { t, str -> coerce(t, str) }.toMutableList()
        if (hasMarker) args.add(null)

        @Suppress("UNCHECKED_CAST")
        return ctor.newInstance(*args.toTypedArray()) as ResultT
    }
}

inline fun <reified ResultT> String.parseOrNull(regex: String) = parseOrNull(ResultT::class.java, regex)
inline fun <reified ResultT> String.parse(regex: String) = parseOrNull(ResultT::class.java, regex) ?: error("no parse")
inline fun <reified IntermediateT, ResultT> String.parse(regex: String, transform: (IntermediateT) -> ResultT) =
    transform(parse(regex))

interface ParserScope<ResultT> {
    fun <CaseResultT : ResultT, IntermediateT> parse(
        intermediateClass: Class<IntermediateT>,
        regex: String,
        transform: (IntermediateT) -> CaseResultT
    )
}

inline fun <reified IntermediateT, CaseResultT> ParserScope<in CaseResultT>.parseCase(
    regex: String,
    noinline transform: (IntermediateT) -> CaseResultT
) {
    parse(IntermediateT::class.java, regex, transform)
}

inline fun <reified CaseResultT> ParserScope<in CaseResultT>.parseCase(
    regex: String
) {
    parse(CaseResultT::class.java, regex) { it }
}

private interface Parser<ResultT> {
    fun parseOrNull(s: String): ResultT?
}

private class BoundParser<IntermediateT, ResultT>(
    private val intermediateClass: Class<IntermediateT>,
    private val regex: String,
    private val transform: (IntermediateT) -> ResultT
) : Parser<ResultT> {
    override fun parseOrNull(s: String) = s.parseOrNull(intermediateClass, regex)?.let { transform(it) }
}

private class Parsers<ResultT> : ParserScope<ResultT> {
    private val parsers = mutableListOf<Parser<out ResultT>>()

    override fun <CaseResultT : ResultT, IntermediateT> parse(
        intermediateClass: Class<IntermediateT>,
        regex: String,
        transform: (IntermediateT) -> CaseResultT
    ) {
        parsers.add(BoundParser(intermediateClass, regex, transform))
    }

    fun parseOrNull(s: String) = parsers.firstNotNullOfOrNull { it.parseOrNull(s) }
}

fun <ResultT> String.parseAnyOrNull(
    resultClass: Class<ResultT>,
    parseBlock: ParserScope<ResultT>.() -> Unit
) = Parsers<ResultT>().apply(parseBlock).parseOrNull(this)

inline fun <reified ResultT> String.parseAnyOrNull(noinline parseBlock: ParserScope<ResultT>.() -> Unit) =
    parseAnyOrNull(ResultT::class.java, parseBlock)

inline fun <reified ResultT> String.parseAny(noinline parseBlock: ParserScope<ResultT>.() -> Unit) =
    parseAnyOrNull(ResultT::class.java, parseBlock) ?: error("no parse")
