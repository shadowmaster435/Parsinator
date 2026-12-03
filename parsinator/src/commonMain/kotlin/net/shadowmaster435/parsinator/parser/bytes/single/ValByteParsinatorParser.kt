package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendLong

class ValByteParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean
) : AbstractValByteParser(
    optional, excludeFromChains, true, 0
) {
    override val name: String get() = "Byte"
    override val byteCount = 1
    override fun ByteArray.getVal() = this[0]
    override fun convertVal(v: Number) = byteArrayOf(v.toByte())
}