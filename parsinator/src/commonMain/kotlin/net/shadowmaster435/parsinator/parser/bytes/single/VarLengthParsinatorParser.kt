package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.math.abs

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
        TODO("Not yet implemented")
    }

    private fun withStride(parsinator: ByteParsinator): ParsinatorErrorType? {
        var v = 0L
        var i = 0
        while (i < 9) {
            parsinator.byte?.let {
                val hasMore = it < 0
                v += abs(it.toLong() + (if (hasMore) 1 else 0))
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
                val hasMore = it < 0
                v += abs(it.toLong() + (if (hasMore) 1 else 0))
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