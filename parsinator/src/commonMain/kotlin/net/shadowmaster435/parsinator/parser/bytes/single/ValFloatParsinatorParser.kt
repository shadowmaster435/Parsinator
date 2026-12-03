package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendFloat
import net.shadowmaster435.parsinator.util.getFloat
import net.shadowmaster435.parsinator.util.toBytes

class ValFloatParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
) : AbstractValByteParser(
    optional, excludeFromChains,
    true, stride
) {
    override val name: String get() = "Float"
    override val byteCount = 4
    override fun ByteArray.getVal() = getFloat(0)
    override fun convertVal(v: Number) = v.toFloat().toBytes()
}