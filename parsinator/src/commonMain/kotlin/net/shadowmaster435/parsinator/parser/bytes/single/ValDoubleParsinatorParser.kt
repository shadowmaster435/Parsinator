package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendDouble
import net.shadowmaster435.parsinator.util.appendLong
import net.shadowmaster435.parsinator.util.getDouble
import net.shadowmaster435.parsinator.util.toBytes

class ValDoubleParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
) : AbstractValByteParser(
    optional, excludeFromChains,
    true, stride
) {
    override val name: String get() = "Double"
    override val byteCount = 8
    override fun ByteArray.getVal() = getDouble(0)
    override fun convertVal(v: Number) = v.toDouble().toBytes()
}