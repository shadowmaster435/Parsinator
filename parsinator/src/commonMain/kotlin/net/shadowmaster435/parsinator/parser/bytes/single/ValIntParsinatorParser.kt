package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendInt
import net.shadowmaster435.parsinator.util.getInt
import net.shadowmaster435.parsinator.util.toBytes

class ValIntParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    requireAllBytes: Boolean,
    stride: Int,
) : AbstractValByteParser(
    optional, excludeFromChains,
    requireAllBytes, stride
) {
    override val name: String get() = "Int"
    override val byteCount = 4
    override fun ByteArray.getVal() = getInt(0)
    override fun convertVal(v: Number) = v.toInt().toBytes()
}