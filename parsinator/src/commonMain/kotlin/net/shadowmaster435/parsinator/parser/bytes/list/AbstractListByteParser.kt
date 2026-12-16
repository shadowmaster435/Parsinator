package net.shadowmaster435.parsinator.parser.bytes.list

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import net.shadowmaster435.parsinator.util.varLengthWithLength
import kotlin.math.min

sealed class AbstractListByteParser<T>(
    optional: Boolean,
    excludeFromChains: Boolean,
    val stride: Int,
) : AbstractByteParsinatorParser(
    optional, excludeFromChains
) {
    abstract val byteCount: Int
    protected abstract val name: String

    protected abstract fun T.set(index: Int, v: Any)
    protected abstract fun make(size: Int): T
    protected abstract fun getVal(bytes: ByteArray): Any
    protected abstract fun getVals(v: T): ByteArray

    override fun shouldParse(parsinator: ByteParsinator) = true

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        storage = null
        return if (stride > 1) withNoStride(parsinator) else withStride(parsinator)
    }


    private fun withStride(parsinator: ByteParsinator): ParsinatorErrorType? {
        val len = parsinator.bytes.varLengthWithLength(parsinator.index)
        val inc = len.second
        val size = min(len.first, Int.MAX_VALUE.toLong()).toInt()
        parsinator.inc(inc)
        if (!parsinator.inbounds(stride * byteCount * size - 1)) return ParsinatorErrorType.EOF
        val bytes = ByteArray(byteCount) {0}
        val values = make(size)
        repeat(size) {
            repeat(byteCount) { i ->
                bytes[i] = parsinator.bytes[parsinator.index + (it + i) * stride]
            }
            values.set(it, getVal(bytes))
        }
        storage = values
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        parsinator.inc(byteCount)
        return null
    }

    private fun withNoStride(parsinator: ByteParsinator): ParsinatorErrorType? {
        val len = parsinator.bytes.varLengthWithLength(parsinator.index)
        val inc = len.second
        val size = min(len.first, Int.MAX_VALUE.toLong()).toInt()
        parsinator.inc(inc)
        if (!parsinator.inbounds(size * byteCount - 1)) return ParsinatorErrorType.EOF
        val values = make(size)
        val bytes = ByteArray(byteCount) {0}
        var ofs = 0
        repeat(size) {
            repeat(byteCount) { i ->
                ofs++
                bytes[i] = parsinator.bytes[parsinator.index + (it + i)]
            }
            values.set(it, getVal(bytes))
        }
        storage = values
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        parsinator.inc(ofs)
        return null
    }

    @Suppress("UNCHECKED_CAST")
    override fun write(parsinator: ByteParsinator, input: Any?) = (input as? T)?.let {
        ByteParsinatorWriteResult(getVals(it))
    } ?: ByteParsinatorWriteResult("Input value must be a ${name}List, got '${input?.let { it::class.simpleName } ?: "null"}'")
}