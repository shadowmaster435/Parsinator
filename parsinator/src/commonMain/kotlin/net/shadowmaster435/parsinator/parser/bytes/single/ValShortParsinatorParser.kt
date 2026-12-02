package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendShort
import net.shadowmaster435.parsinator.util.getShort

class ValShortParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    requireAllBytes: Boolean,
    stride: Int,
) : AbstractValByteParser<Short>(
    optional, excludeFromChains,
    requireAllBytes, stride
) {
    override val byteCount = 2
    override fun ByteArray.getVal() = getShort(0)
    override fun ByteArray.putVal(v: Short) = appendShort(v)
}