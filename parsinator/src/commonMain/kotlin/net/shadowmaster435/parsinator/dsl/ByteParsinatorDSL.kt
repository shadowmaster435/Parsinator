package net.shadowmaster435.parsinator.dsl

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.parser.bytes.array.*
import net.shadowmaster435.parsinator.parser.bytes.list.*
import net.shadowmaster435.parsinator.parser.bytes.single.*
import net.shadowmaster435.parsinator.parser.bytes.standard.*
import net.shadowmaster435.parsinator.parser.bytes.table.TableStringParsinatorParser
import net.shadowmaster435.parsinator.util.*
import kotlin.jvm.JvmField
import kotlin.jvm.JvmInline
import kotlin.jvm.JvmSynthetic


@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
private annotation class ByteMarker

@JvmInline
@ByteMarker
value class ByteParsinatorTemplate( // exists to prevent autocomplete from trying to add a code block
    @JvmSynthetic @JvmField internal val init: @ByteMarker ByteParsinatorBuilder.() -> Unit
) {
    fun wrap(
        debugFlags: ParsinatorDebugFlags = ParsinatorDebugFlags.NONE
    ) = ByteParsinator(debugFlags, init)

}

@ByteMarker
open class ByteParsinatorBuilder protected constructor(protected val isRoot: Boolean = false, protected val isTemplate: Boolean = false) : ByteParsers {
    @JvmField protected val entries = mutableListOf<ByteParsinatorHolder>()
    @JvmField protected val handlerEntries = mutableListOf<ByteParsinatorHolder>()
    @JvmField protected var rootEntry: ByteParsinatorHolder? = null
    override val handlerGetter: MutableList<ByteParsinatorHolder>
        get() = handlerEntries
    fun template(init: @ByteMarker ByteParsinatorBuilder.() -> Unit) =
        ByteParsinatorTemplate(init)
    private fun ByteParsinatorHolder.checkRoot(): ByteParsinatorHolder {
        this@ByteParsinatorBuilder.entries.add(this)
        this@ByteParsinatorBuilder.handlerEntries.add(this)
        if (this@ByteParsinatorBuilder.rootEntry == null) this@ByteParsinatorBuilder.rootEntry = this else this@ByteParsinatorBuilder.checkThrow()
        return this
    }

    override fun checker() {}
    override fun rootChecker(holder: ByteParsinatorHolder) = holder.checkRoot()
    /**
     * Works exactly like a chain of if and else if statements would. Any sub parsers defined here will act as a branch.
     * Passes whatever the first successful branch's makes function returns to its own.
     *
     * Exclusive to this parser type is [BranchByteParsinatorBuilder.exit], these allow you to go a certain point in a string
     * without an error returned (For specifics see [BranchByteParsinatorBuilder.exit]).
     * These must be defined last or an exception will be thrown.
     *
     * If not optional, an [BranchByteParsinatorBuilder.exit] is not defined, and no branches succeeded it will return a
     * [ParsinatorErrorType.BRANCH_FAIL] error.
     */
    open fun branch(optional: Boolean, excludeFromChains: Boolean = false, init: @ByteMarker BranchByteParsinatorBuilder.() -> Unit): ByteParsinatorHolder {
        val builder = BranchByteParsinatorBuilder.create()
        val list = mutableListOf<AbstractByteParsinatorParser>()
        builder.init()
        for (holder in builder.entries) {
            list.add(holder.parser)
        }
        builder.handlerEntries.forEach {
            if (it.reader != null) handlerEntries.add(it)
        }
        return ByteParsinatorHolder(
            BranchByteParsinatorParser(
                optional, excludeFromChains,
                *list.toTypedArray()
            )
        ).checkRoot()
    }

    protected open fun repeatingChain(optional: Boolean, excludeFromChains: Boolean = false, init: @ByteMarker RepeatingByteParsinatorBuilder.() -> Unit): ByteParsinatorHolder {
        val builder = RepeatingByteParsinatorBuilder.create()
        builder.init()
        builder.handlerEntries.forEach {
            if (it.reader != null) handlerEntries.add(it)
        }
        return ByteParsinatorHolder(
            ChainByteParsinatorParser(
                optional, excludeFromChains,
                *buildList {
                    for (holder in builder.entries) {
                        this@ByteParsinatorBuilder.entries.add(holder)
                        add(holder.parser)
                    }
                }.toTypedArray()
            )
        )
    }

    /**
     * Simply uses a template defined elsewhere or by [template] best thought as a function call for parsers.
     */
    open fun use(template: ByteParsinatorTemplate): ByteParsinatorHolder {
        val builder = ByteParsinatorBuilder(isRoot = true, isTemplate = true)
        template.init.invoke(builder)
        builder.handlerEntries.forEach {
            if (it.reader != null) handlerEntries.add(it)
        }
        if (builder.entries.isEmpty())
            throw IllegalStateException("Template cannot be empty")
        entries.add(builder.rootEntry!!)
        return builder.rootEntry!!.checkRoot()
    }

    /**
     * Uses a sequence of sub parsers defined in [init]. Passes a list of whatever the makes functions
     * of contained sub parsers return in defined order (top to bottom) to its own makes function.
     * If a sub parser is optional it will be skipped if it fails but no list entry will be substituted,
     * thus, changing the length of the list. Make sure to account for this.
     */
    open fun chain(optional: Boolean, excludeFromChains: Boolean = false, init: @ByteMarker ByteParsinatorBuilder.() -> Unit): ByteParsinatorHolder {
        val builder = ByteParsinatorBuilder()
        builder.init()
        builder.handlerEntries.forEach {
            if (it.reader != null) handlerEntries.add(it)
        }
        return ByteParsinatorHolder(
            ChainByteParsinatorParser(
                optional, excludeFromChains,
                *buildList {
                    for (holder in builder.entries) {
                        this@ByteParsinatorBuilder.entries.add(holder)
                        add(holder.parser)
                    }
                }.toTypedArray()
            )
        ).checkRoot()
    }

    /**
     * Return null for no error, passes [ManualByteParsinatorParser.held] to a makes function.
     * Incrementing [ByteParsinator.index] is not automatically incremented and must be handled.
     * If an error is return and [optional] is true, [ByteParsinator.index] is set back to where parsing started.
     *
     */
    open fun <T> manual(
        optional: Boolean,
        canParse: (parsinator: ByteParsinator) -> Boolean = {true},
        excludeFromChains: Boolean = false,
        writeFunc: ManualByteParsinatorParser<T>.(input: T, parsinator: ByteParsinator) -> ByteParsinatorWriteResult = {_, _ ->throw RuntimeException("No writer defined for manual parser") },
        parseFunc: ManualByteParsinatorParser<T>.(parsinator: ByteParsinator) -> ParsinatorErrorType?
    ) =
        ByteParsinatorHolder(
            ManualByteParsinatorParser(
                optional, excludeFromChains, writeFunc,
                parseFunc,
            )
        ).checkRoot()

    /**
     * Similar to a [chain], a repeating parser will attempt to parse a sequence of sub parsers. Where this differs is
     * once a sequence is complete, it will start again until it fails, at which point it will pass a list of whatever
     * the sub parser's makes functions return to its own. Repetitions in said list are not separated in their own lists
     * so make sure to account for this.
     *
     * If not [optional], [canBeEmpty] is false, and no single attempt succeeds.
     * A [ParsinatorErrorType.EMPTY_REPEAT] error will be returned.
     * Otherwise, if it can be empty it will simply return an empty list regardless of the state of [optional]
     */
    open fun repeating(optional: Boolean, canBeEmpty: Boolean, excludeFromChains: Boolean = false, init: @ByteMarker RepeatingByteParsinatorBuilder.() -> Unit) =
        ByteParsinatorHolder(
            RepeatByteParsinatorParser(
                canBeEmpty,
                repeatingChain(optional, excludeFromChains, init).parser as ChainByteParsinatorParser,
                optional,
                excludeFromChains
            )
        ).checkRoot()


    protected open fun checkThrow() {
        if (isRoot)
            if (isTemplate) throw IllegalArgumentException("Templates passed to a use block may only contain one parser")
            else throw IllegalArgumentException("Root block may only contain one parser")
    }
    companion object {
        @JvmSynthetic
        internal operator fun invoke(flags: ParsinatorDebugFlags, init: @ByteMarker ByteParsinatorBuilder.() -> Unit): ByteParsinator {
            val builder = ByteParsinatorBuilder(true)
            builder.init()
            val rootEntry =
                builder.rootEntry ?: throw NullPointerException("Root block must contain at least one parser")
            val readers = buildMap {
                builder.handlerEntries.forEach {
                    it.reader?.let { v ->
                        put(it.parser, v)
                    }
                }
            }
            val writers = buildMap {
                builder.handlerEntries.forEach {
                    it.writer?.let { v ->
                        put(it.parser, v)
                    }
                }
            }
            return ByteParsinator(flags, readers, writers, rootEntry.parser)
        }
    }
}
@ByteMarker
class RecursiveByteParsinatorBuilder private constructor(): ByteParsinatorBuilder(false) {
    override fun checkThrow() {
        if (isRoot) throw IllegalArgumentException("Recursion subParser block may only contain one parser")
    }
    companion object {
        @JvmSynthetic
        internal fun create() = RecursiveByteParsinatorBuilder()
    }
}


@ByteMarker
class BranchByteParsinatorBuilder private constructor(isRoot: Boolean = false): ByteParsinatorBuilder(isRoot), ByteParsers {
    private var exited = false
    override val handlerGetter: MutableList<ByteParsinatorHolder>
        get() = handlerEntries
    private fun ByteParsinatorHolder.checkRoot(): ByteParsinatorHolder {
        this@BranchByteParsinatorBuilder.entries.add(this)
        this@BranchByteParsinatorBuilder.handlerEntries.add(this)
        return this
    }
    /**
     * When encountered, increment [ByteParsinator.index] by [incBy].
     */
    fun exit(incBy: Int = 1): ByteParsinatorHolder {
        check()
        exited = true
        return ByteParsinatorHolder(SkipByteParsinatorParser(incBy)).checkRoot()
    }
    /**
     * When encountered, increment [ByteParsinator.index] until [incUntil] returns true or the end of a string is reached
     */
    fun exit(incUntil: (byte: Byte) -> Boolean) {
        check()
        exited = true
        ByteParsinatorHolder(SkipByteParsinatorParser(1, incUntil)).checkRoot()
    }

    override fun rootChecker(holder: ByteParsinatorHolder) = holder.checkRoot()
    override fun checker() = check()
    private fun check() {
        if (exited) throw IllegalStateException("Cannot add more branches after exiting.")
    }
    override fun branch(
        optional: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (BranchByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        val v = super.branch(optional, excludeFromChains, init)
        v.parser.optional = false
        return v
    }

    override fun use(template: ByteParsinatorTemplate): ByteParsinatorHolder {
        check()
        val v = super.use(template)
        v.parser.optional = false
        return v
    }
    override fun repeatingChain(
        optional: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (RepeatingByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        val v = super.repeatingChain(optional, excludeFromChains, init)
        v.parser.optional = false
        return v
    }
    override fun chain(
        optional: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (ByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        val v = super.chain(optional, excludeFromChains, init)
        v.parser.optional = false
        return v
    }

    override fun repeating(
        optional: Boolean,
        canBeEmpty: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (RepeatingByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        val v = super.repeating(optional, canBeEmpty, excludeFromChains, init)
        v.parser.optional = false
        return v
    }

    override fun <T> manual(
        optional: Boolean,
        canParse: (parsinator: ByteParsinator) -> Boolean,
        excludeFromChains: Boolean,
        writeFunc: ManualByteParsinatorParser<T>.(input: T, parsinator: ByteParsinator) -> ByteParsinatorWriteResult ,
        parseFunc: ManualByteParsinatorParser<T>.(parsinator: ByteParsinator) -> ParsinatorErrorType?
    ): ByteParsinatorHolder {
        check()
        val v = super.manual(optional, canParse, excludeFromChains, writeFunc, parseFunc)
        v.parser.optional = false
        return v
    }


    companion object {
        @JvmSynthetic
        internal fun create(isRoot: Boolean = false) =
            BranchByteParsinatorBuilder(isRoot)
    }
}
@ByteMarker
class RepeatingByteParsinatorBuilder private constructor(isRoot: Boolean = false): ByteParsinatorBuilder(isRoot), ByteParsers {
    private var exited = false
    override val handlerGetter: MutableList<ByteParsinatorHolder>
        get() = handlerEntries
    private fun ByteParsinatorHolder.checkRoot(): ByteParsinatorHolder {
        this@RepeatingByteParsinatorBuilder.entries.add(this)
        this@RepeatingByteParsinatorBuilder.handlerEntries.add(this)
        return this
    }

    override fun checker() = check()
    override fun rootChecker(holder: ByteParsinatorHolder) = holder.checkRoot()
    private fun check() {
        if (exited) throw IllegalStateException("Cannot add more entries after trailing.")
    }
    override fun branch(
        optional: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (BranchByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        return super.branch(optional, excludeFromChains, init)
    }
    override fun repeatingChain(
        optional: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (RepeatingByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        return super.repeatingChain(optional, excludeFromChains, init)
    }
    override fun chain(
        optional: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (ByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        return super.chain(optional, excludeFromChains, init)
    }

    override fun use(template: ByteParsinatorTemplate): ByteParsinatorHolder {
        check()
        return super.use(template)
    }

    override fun <T> manual(
        optional: Boolean,
        canParse: (parsinator: ByteParsinator) -> Boolean,
        excludeFromChains: Boolean,
        writeFunc: ManualByteParsinatorParser<T>.(input: T, parsinator: ByteParsinator) -> ByteParsinatorWriteResult ,
        parseFunc: ManualByteParsinatorParser<T>.(parsinator: ByteParsinator) -> ParsinatorErrorType?
    ): ByteParsinatorHolder {
        check()
        return super.manual(optional, canParse, excludeFromChains, writeFunc, parseFunc)
    }

    override fun repeating(
        optional: Boolean,
        canBeEmpty: Boolean,
        excludeFromChains: Boolean,
        init: @ByteMarker (RepeatingByteParsinatorBuilder.() -> Unit)
    ): ByteParsinatorHolder {
        check()
        return super.repeating(optional, canBeEmpty, excludeFromChains, init)
    }

    override fun checkThrow() {
        if (isRoot) throw IllegalArgumentException("Trailing branch block may only contain one parser")
    }
    companion object {
        @JvmSynthetic
        internal fun create(isRoot: Boolean = false) =
            RepeatingByteParsinatorBuilder(isRoot)
    }
}

@ByteMarker
class ByteParsinatorHolder(@JvmSynthetic @JvmField internal val parser: AbstractByteParsinatorParser) {
    @JvmSynthetic internal var writer: ByteParsinatorWriter<*, *>? = null
    @JvmSynthetic internal var reader: ByteParsinatorReader<*>? = null

    infix fun <T> read(handler: @ByteMarker ByteParsinatorContext.(Any?) -> T) = parser.apply {
        if (this is SkipByteParsinatorParser) this.hasMakes = true
        this@ByteParsinatorHolder.reader = ByteParsinatorReader(handler)
    }.let { this }
    infix fun <T, O> write(handler: @ByteMarker ByteParsinatorContext.(obj: T) -> O) = parser.apply {
        this@ByteParsinatorHolder.writer = ByteParsinatorWriter(handler)
    }.let { this }
}

@ByteMarker
sealed interface ByteParsers {
    val handlerGetter: MutableList<ByteParsinatorHolder>

    fun checker()
    fun rootChecker(holder: ByteParsinatorHolder): ByteParsinatorHolder

    fun array(size: Int, excludeFromChains: Boolean = false, stride: Int = 1) = ArrayParams(this, size, excludeFromChains, stride)
    fun list(excludeFromChains: Boolean = false, stride: Int = 1) = ListParams(this, excludeFromChains, stride)
    fun value(excludeFromChains: Boolean = false, requireAllBytes: Boolean = true, stride: Int = 1) = ValueParams(this, excludeFromChains, requireAllBytes, stride)
    fun table(excludeFromChains: Boolean) = TableParams(this, excludeFromChains)

    fun a() {
        value() of int8(true) read {
            it as Byte
            it - 1
        } write { a: Byte ->
            a + 1
        }
    }

    @ByteMarker
    class ArrayParams(val builder: ByteParsers, val size: Int, val excludeFromChains: Boolean, val stride: Int): Params {
        override infix fun of(v: Val): ByteParsinatorHolder {
            val params = ArrayParsers(builder, size, excludeFromChains, stride)
            return when(v) {
                is ValByte -> params.int8(v.optional)
                is ValShort -> params.int16(v.optional)
                is ValInt -> params.int32(v.optional)
                is ValLong -> params.int64(v.optional)
                is ValFloat -> params.float32(v.optional)
                is ValDouble -> params.float64(v.optional)
                else -> throw IllegalArgumentException("Invalid value type")
            }
        }
    }
    @ByteMarker
    class ListParams(val builder: ByteParsers, val excludeFromChains: Boolean, val stride: Int): Params {
        override infix fun of(v: Val): ByteParsinatorHolder {
            val params = ListParsers(builder, excludeFromChains, stride)
            return when(v) {
                is ValByte -> params.int8(v.optional)
                is ValShort -> params.int16(v.optional)
                is ValInt -> params.int32(v.optional)
                is ValLong -> params.int64(v.optional)
                is ValFloat -> params.float32(v.optional)
                is ValDouble -> params.float64(v.optional)
                else -> throw IllegalArgumentException("Invalid value type")
            }
        }
    }
    @ByteMarker
    class ValueParams(val builder: ByteParsers, val excludeFromChains: Boolean, val requireAllBytes: Boolean, val stride: Int): Params {
        override infix fun of(v: Val): ByteParsinatorHolder {
            val params = ValueParsers(builder, excludeFromChains, requireAllBytes, stride)
            return when(v) {
                is ValByte -> params.int8(v.optional)
                is ValShort -> params.int16(v.optional)
                is ValInt -> params.int32(v.optional)
                is ValLong -> params.int64(v.optional)
                is ValFloat -> params.float32(v.optional)
                is ValDouble -> params.float64(v.optional)
                is ValStr -> params.str(v.optional)
                is ValVarLen -> params.varLen(v.optional)
            }
        }
    }
    @ByteMarker
    class TableParams(val builder: ByteParsers, val excludeFromChains: Boolean): Params {
        override infix fun of(v: Val): ByteParsinatorHolder {
            val params = TableParsers(builder, excludeFromChains)
            return when(v) {
                is ValStr -> params.str(v.optional)
                else -> throw IllegalArgumentException("Invalid value type")
            }
        }
    }


    @ByteMarker
    sealed interface Params {
        infix fun of(v: Val): ByteParsinatorHolder
    }

    @ByteMarker
    sealed interface Val {
        val optional: Boolean
    }


    @ByteMarker class ValByte(override val optional: Boolean): Val
    @ByteMarker class ValShort(override val optional: Boolean): Val
    @ByteMarker class ValInt(override val optional: Boolean): Val
    @ByteMarker class ValLong(override val optional: Boolean): Val
    @ByteMarker class ValFloat(override val optional: Boolean): Val
    @ByteMarker class ValDouble(override val optional: Boolean): Val
    @ByteMarker class ValStr(override val optional: Boolean): Val
    @ByteMarker class ValVarLen(override val optional: Boolean): Val


    fun int8(optional: Boolean) = ValByte(optional)
    fun int16(optional: Boolean) = ValShort(optional)
    fun int32(optional: Boolean) = ValInt(optional)
    fun int64(optional: Boolean) = ValLong(optional)
    fun float32(optional: Boolean) = ValFloat(optional)
    fun float64(optional: Boolean) = ValDouble(optional)
    fun varLen(optional: Boolean) = ValVarLen(optional)
    fun str(optional: Boolean) = ValStr(optional)

    @ByteMarker
    class ArrayParsers internal constructor(private val builder: ByteParsers, val size: Int, val excludeFromChains: Boolean = false, val stride: Int = 1) {
        fun int8(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValByteArrayParsinatorParser(optional, excludeFromChains, stride, size))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int16(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValShortArrayParsinatorParser(optional, excludeFromChains, stride, size))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int32(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValIntArrayParsinatorParser(optional, excludeFromChains, stride, size))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int64(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValLongArrayParsinatorParser(optional, excludeFromChains, stride, size))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun float32(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValFloatArrayParsinatorParser(optional, excludeFromChains, stride, size))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun float64(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValDoubleArrayParsinatorParser(optional, excludeFromChains, stride, size))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
    }
    @ByteMarker
    class ListParsers internal constructor(private val builder: ByteParsers, val excludeFromChains: Boolean = false, val stride: Int = 1) {
        fun int8(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValByteListParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int16(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValShortListParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int32(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValIntListParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int64(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValLongListParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun float32(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValFloatListParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun float64(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValDoubleListParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
    }
    @ByteMarker
    class ValueParsers internal constructor(private val builder: ByteParsers, val excludeFromChains: Boolean = false, val requireAllBytes: Boolean, val stride: Int = 1) {
        fun int8(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValByteParsinatorParser(optional, excludeFromChains))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int16(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValShortParsinatorParser(optional, excludeFromChains, requireAllBytes, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int32(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValIntParsinatorParser(optional, excludeFromChains, requireAllBytes, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun int64(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValLongParsinatorParser(optional, excludeFromChains, requireAllBytes, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun float32(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValFloatParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun float64(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValDoubleParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun str(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(ValStringParsinatorParser(optional, excludeFromChains))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
        fun varLen(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(VarLengthParsinatorParser(optional, excludeFromChains, stride))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
    }
    class TableParsers internal constructor(private val builder: ByteParsers, private val excludeFromChains: Boolean) {
        fun str(optional: Boolean): ByteParsinatorHolder {
            builder.checker()
            val holder = ByteParsinatorHolder(TableStringParsinatorParser(optional, excludeFromChains))
            builder.handlerGetter.add(holder)
            return builder.rootChecker(holder)
        }
    }
}