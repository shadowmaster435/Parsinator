package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.util.appendLong

class ValByteParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean
) : AbstractValByteParser<Byte>(
    optional, excludeFromChains, true, 0
) {
    override val byteCount = 1
    override fun ByteArray.getVal() = this[0]
    override fun ByteArray.putVal(v: Byte) = this + v
}