package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendFloat
import net.shadowmaster435.parsinator.util.appendLong
import net.shadowmaster435.parsinator.util.getFloat

class ValFloatParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
) : AbstractValByteParser<Float>(
    optional, excludeFromChains,
    true, stride
) {
    override val byteCount = 4
    override fun ByteArray.getVal() = getFloat(0)
    override fun ByteArray.putVal(v: Float) = appendFloat(v)
}