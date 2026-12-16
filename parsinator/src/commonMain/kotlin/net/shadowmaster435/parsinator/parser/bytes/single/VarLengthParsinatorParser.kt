package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import net.shadowmaster435.parsinator.util.varLengthBytes
import kotlin.math.abs

class VarLengthParsinatorParser (
    optional: Boolean,
    excludeFromChains: Boolean,
    val stride: Int
) : AbstractByteParsinatorParser(optional, excludeFromChains) {
    override fun shouldParse(parsinator: ByteParsinator) = true
    
    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        storage = null
        return if (stride > 1) withNoStride(parsinator) else withStride(parsinator)
    }

    override fun write(
        parsinator: ByteParsinator,
        input: Any?,
    ) = (input as? Long)?.let {
        ByteParsinatorWriteResult(it.varLengthBytes())
    } ?: ByteParsinatorWriteResult("Input value must be a Long(varLen), got '${input?.let { it::class.simpleName } ?: "null"}'")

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