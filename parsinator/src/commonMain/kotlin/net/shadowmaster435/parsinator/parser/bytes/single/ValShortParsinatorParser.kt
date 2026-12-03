package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendShort
import net.shadowmaster435.parsinator.util.getShort
import net.shadowmaster435.parsinator.util.toBytes

class ValShortParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    requireAllBytes: Boolean,
    stride: Int,
) : AbstractValByteParser(
    optional, excludeFromChains,
    requireAllBytes, stride
) {
    override val name: String get() = "Short"
    override val byteCount = 2
    override fun ByteArray.getVal() = getShort(0)
    override fun convertVal(v: Number) = v.toShort().toBytes()
}