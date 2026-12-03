package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendLong
import net.shadowmaster435.parsinator.util.getLong
import net.shadowmaster435.parsinator.util.toBytes

class ValLongParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    requireAllBytes: Boolean,
    stride: Int,
) : AbstractValByteParser(
    optional, excludeFromChains,
    requireAllBytes, stride
) {
    override val name: String get() = "Long"
    override val byteCount = 8
    override fun ByteArray.getVal() = getLong(0)
    override fun convertVal(v: Number) = v.toLong().toBytes()
}