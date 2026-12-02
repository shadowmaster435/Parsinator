package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendInt
import net.shadowmaster435.parsinator.util.appendLong
import net.shadowmaster435.parsinator.util.getInt

class ValIntParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    requireAllBytes: Boolean,
    stride: Int,
) : AbstractValByteParser<Int>(
    optional, excludeFromChains,
    requireAllBytes, stride
) {
    override val byteCount = 4
    override fun ByteArray.getVal() = getInt(0)
    override fun ByteArray.putVal(v: Int) = appendInt(v)
}