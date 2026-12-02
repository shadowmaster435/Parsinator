package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendLong
import net.shadowmaster435.parsinator.util.appendShort
import net.shadowmaster435.parsinator.util.getLong

class ValLongParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    requireAllBytes: Boolean,
    stride: Int,
) : AbstractValByteParser<Long>(
    optional, excludeFromChains,
    requireAllBytes, stride
) {
    override val byteCount = 8
    override fun ByteArray.getVal() = getLong(0)
    override fun ByteArray.putVal(v: Long) = appendLong(v)
}