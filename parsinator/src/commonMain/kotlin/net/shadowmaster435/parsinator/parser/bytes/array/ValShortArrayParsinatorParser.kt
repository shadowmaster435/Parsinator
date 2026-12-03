package net.shadowmaster435.parsinator.parser.bytes.array

import net.shadowmaster435.parsinator.util.appendDouble
import net.shadowmaster435.parsinator.util.appendShort
import net.shadowmaster435.parsinator.util.getShort

class ValShortArrayParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
    size: Int
) : AbstractArrayByteParser<ShortArray>(
    optional, excludeFromChains, stride, size
) {
    override val byteCount: Int = 2
    override fun ShortArray.set(index: Int, v: Any) { this[index] = v as Short }
    override fun make(size: Int) = ShortArray(size)
    override fun getVal(bytes: ByteArray) = bytes.getShort(0)
    override fun getVals(bytes: ByteArray, v: ShortArray): ByteArray {
        var result = bytes
        v.forEach {
            result = result.appendShort(it)
        }
        return result
    }
}