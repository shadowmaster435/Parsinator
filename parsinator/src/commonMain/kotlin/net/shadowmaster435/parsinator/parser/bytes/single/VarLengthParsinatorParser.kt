package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.math.abs
import kotlin.math.absoluteValue

class VarLengthParsinatorParser (
    optional: Boolean,
    excludeFromChains: Boolean,
    val stride: Int
) : AbstractByteParsinatorParser<Long>(optional, excludeFromChains) {
    override fun shouldParse(parsinator: ByteParsinator) = true

    override fun parse(parsinator: ByteParsinator) =
        if (stride > 1) withNoStride(parsinator) else withStride(parsinator)

    override fun write(
        parsinator: ByteParsinator,
        input: Long,
        byteArray: ByteArray
    ): ByteArray {
        var result = ByteArray(0)
        var v = input.absoluteValue
        while (v != 0L) {
            var byte = v.absoluteValue and 0xff
            val hasMore = byte > 127
            if (hasMore) byte = -(byte - 128)
            result += byte.toByte()
            v = v ushr 8
        }
        return byteArray + result.reversed()
    }

    private fun withStride(parsinator: ByteParsinator): ParsinatorErrorType? {
        var v = 0L
        var i = 0
        while (i < 9) {
            parsinator.byte?.let {
                v += abs(it.toLong() + (if (it < 0) 1 else 0))
                if (i < 7) v = v shl 7
            } ?: break
            parsinator.inc(stride)
            i++
        }
        storage = v
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        return null
    }


    private fun withNoStride(parsinator: ByteParsinator): ParsinatorErrorType? {
        var v = 0L
        var i = 0
        while (i < 9) {
            parsinator.byte?.let {
                v += abs(it.toLong() + (if (it < 0) 1 else 0))
                if (i < 7) v = v shl 7
            } ?: break
            parsinator.inc()
            i++
        }
        storage = v
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        return null
    }
}