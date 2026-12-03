package net.shadowmaster435.parsinator.parser.bytes.array

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import net.shadowmaster435.parsinator.util.getShort

sealed class AbstractArrayByteParser<T>(
    optional: Boolean,
    excludeFromChains: Boolean,
    val stride: Int,
    val size: Int

) : AbstractByteParsinatorParser<T>(
    optional, excludeFromChains
) {
    abstract val byteCount: Int

    protected abstract fun T.set(index: Int, v: Any)
    protected abstract fun make(size: Int): T
    protected abstract fun getVal(bytes: ByteArray): Any
    protected abstract fun getVals(bytes: ByteArray, v: T): ByteArray

    override fun shouldParse(parsinator: ByteParsinator) = true

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        return if (stride > 1) withNoStride(parsinator) else withStride(parsinator)
    }

    private fun withStride(parsinator: ByteParsinator): ParsinatorErrorType? {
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

    override fun write(parsinator: ByteParsinator, input: T, byteArray: ByteArray) = getVals(byteArray, input)
}