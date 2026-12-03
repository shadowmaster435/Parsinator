package net.shadowmaster435.parsinator

import net.shadowmaster435.parsinator.dsl.ByteParsinatorBuilder
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.dsl.ParsinatorBuilder
import net.shadowmaster435.parsinator.exception.ParsinatorLockedException
import net.shadowmaster435.parsinator.util.ByteParsinatorWriter
import net.shadowmaster435.parsinator.util.ByteParsinatorContext
import net.shadowmaster435.parsinator.util.ByteParsinatorReader
import net.shadowmaster435.parsinator.util.ParsinatorDebugFlags
import kotlin.jvm.JvmSynthetic
import kotlin.math.min
import kotlin.reflect.KClass


class ByteParsinator(
    val debugFlags: ParsinatorDebugFlags,
    private val readers: Map<AbstractByteParsinatorParser, ByteParsinatorReader<*>>,
    private val writers: Map<AbstractByteParsinatorParser, ByteParsinatorWriter<*, *>>,
    @JvmSynthetic internal val parser: AbstractByteParsinatorParser
) {
    @JvmSynthetic internal var actualBytes: ByteArray? = null
    @JvmSynthetic internal val data = hashMapOf<KClass<*>, Any>()


    val bytes: ByteArray get() {
        if (actualBytes == null) throw IllegalStateException("Cannot get bytes while not parsing")
        return actualBytes!!
    }
    var index = 0; @JvmSynthetic internal set
    var locked = false; @JvmSynthetic internal set
    val byte get() = bytes.getOrNull(index)
    val eof get() = byte == null
    val last get() = bytes.getOrNull(index - 1)

    fun inc(by: Int = 1): Int {
        if (locked) throw ParsinatorLockedException()
        val prev = index
        if (multiplatformBoundsDebug(index + by)) return prev
        index += by
        return prev
    }

    fun atOffset(by: Int) = bytes.getOrNull(by) ?.toString()

    fun dec(by: Int = 1): Int {
        if (locked) throw ParsinatorLockedException()
        val prev = index
        if (multiplatformBoundsDebug(index - by)) return prev
        index -= by
        return prev
    }

    fun goto(i: Int): Int {
        if (locked) throw ParsinatorLockedException()
        val prev = this.index
        if (multiplatformBoundsDebug(i)) return prev
        this.index = i
        return prev
    }
    fun substring(offset: Int) = bytes.sliceArray(index..<(min(bytes.size, index + offset)))
    fun parse(string: ByteArray) = multiplatformParse(string)
    inline fun <reified T : Any> getData() = getData(T::class)
    inline fun <reified T : Any> getDataOrElse(ifAbsent: T) = getDataOrElse(T::class, ifAbsent)
    inline fun <reified T : Any> putDataIfAbsent(value: T) = putDataIfAbsent(T::class, value)
    inline fun <reified T : Any> putData(value: T) = putData(T::class, value)
    inline fun <reified T : Any> hasData() = hasData(T::class)
    inline fun <reified T : Any> ifDataPresent(noinline func: T.() -> Unit) = ifDataPresent(T::class, func)
    @Suppress("UNCHECKED_CAST") fun <T : Any> getData(klass: KClass<T>): T? = data[klass] as? T
    fun <T : Any> getDataOrElse(klass: KClass<T>, ifAbsent: T): T = getData(klass) ?: run {
        data[klass] = ifAbsent
        ifAbsent
    }
    fun <T : Any> putData(klass: KClass<T>, value: T) = data.put(klass, value)
    fun <T : Any> putDataIfAbsent(klass: KClass<T>, value: T) = data.getOrPut(klass) {value}
    fun <T : Any> hasData(klass: KClass<T>) = data.containsKey(klass)
    fun <T : Any> ifDataPresent(klass: KClass<T>, func: T.() -> Unit) = getData(klass)?.let { it.func() }
    // call a parser's "makes" block (if it exists, else just return v) and return what the block returns for storage
    @JvmSynthetic
    internal fun construct(parser: AbstractByteParsinatorParser, v: Any?, start: Int) = readers[parser]?.func(
        ByteParsinatorContext(Triple(bytes, start..index, this)), v
    ) ?: v
    @JvmSynthetic
    internal fun convert(parser: AbstractByteParsinatorParser, input: Any?) = writers[parser]?.write(
        ByteParsinatorContext(Triple(bytes, bytes.indices, this)), input
    )

    fun inbounds(srcIndex: Int, offset: Int) = srcIndex + offset < bytes.size
    fun inbounds(offset: Int) = index + offset < bytes.size

    companion object {
        operator fun invoke(flags: ParsinatorDebugFlags = ParsinatorDebugFlags.NONE, init: ByteParsinatorBuilder.() -> Unit) =
            ByteParsinatorBuilder(flags, init)
    }
}

internal expect fun ByteParsinator.multiplatformParse(bytes: ByteArray): Any?
internal expect fun ByteParsinator.multiplatformBoundsDebug(newIndex: Int): Boolean
