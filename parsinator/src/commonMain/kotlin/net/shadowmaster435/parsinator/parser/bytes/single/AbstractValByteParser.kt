package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import net.shadowmaster435.parsinator.util.safeSlice

// If your wondering why the names are like this
// blame autocomplete for prioritizing your own class names over native ones
sealed class AbstractValByteParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    val requireAllBytes: Boolean,
    val stride: Int
) : AbstractByteParsinatorParser(optional, excludeFromChains) {
    abstract val byteCount: Int
    protected abstract val name: String
    protected abstract fun ByteArray.getVal(): Number
    protected abstract fun convertVal(v: Number): ByteArray
    override fun shouldParse(parsinator: ByteParsinator) = true

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        storage = null
        return if (stride > 1) withNoStride(parsinator) else withStride(parsinator)
    }

    private fun withStride(parsinator: ByteParsinator): ParsinatorErrorType? {
        if (requireAllBytes && !parsinator.inbounds((byteCount - 1) * stride)) return ParsinatorErrorType.EOF
        val bytes = ByteArray(byteCount) {0}
        var remainingLength = byteCount
        repeat(byteCount) {
            if (parsinator.eof) return@repeat
            bytes[it] = parsinator.bytes[parsinator.index + it * stride]
            remainingLength--
        }
        storage = (ByteArray(byteCount - remainingLength) {0} + bytes.sliceArray(remainingLength..byteCount)).getVal()
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        parsinator.inc(byteCount)
        return null
    }

    private fun withNoStride(parsinator: ByteParsinator): ParsinatorErrorType? {
        if (requireAllBytes && !parsinator.inbounds(byteCount - 1)) return ParsinatorErrorType.EOF
        var bytes = parsinator.bytes.safeSlice(parsinator.index..<(parsinator.index + byteCount))
        if (bytes.size < byteCount) bytes = ByteArray(byteCount - bytes.size) {0} + bytes
        storage = bytes.getVal()
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        parsinator.inc(byteCount)
        return null
    }

    override fun write(parsinator: ByteParsinator, input: Any?) = (input as? Number)?.let {
        ByteParsinatorWriteResult(convertVal(it))
    } ?: ByteParsinatorWriteResult("Input value must be a $name, got '${input?.let { it::class } ?: "null"}'")
}