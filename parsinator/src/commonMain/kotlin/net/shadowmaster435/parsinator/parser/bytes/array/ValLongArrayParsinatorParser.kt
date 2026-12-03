package net.shadowmaster435.parsinator.parser.bytes.array

import net.shadowmaster435.parsinator.util.appendDouble
import net.shadowmaster435.parsinator.util.appendLong
import net.shadowmaster435.parsinator.util.getLong

class ValLongArrayParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
    size: Int
) : AbstractArrayByteParser<LongArray>(
    optional, excludeFromChains, stride, size
) {
    override val name: String get() = "Long"
    override val byteCount: Int = 8
    override fun LongArray.set(index: Int, v: Any) {this[index] = v as Long}
    override fun make(size: Int) = LongArray(size)
    override fun getVal(bytes: ByteArray) = bytes.getLong(0)
    override fun getVals(v: LongArray): ByteArray {
        var result = byteArrayOf()
        v.forEach {result = result.appendLong(it)}
        return result
    }
}