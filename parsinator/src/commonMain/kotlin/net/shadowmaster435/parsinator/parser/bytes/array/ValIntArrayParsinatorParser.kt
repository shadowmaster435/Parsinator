package net.shadowmaster435.parsinator.parser.bytes.array

import net.shadowmaster435.parsinator.util.appendDouble
import net.shadowmaster435.parsinator.util.appendInt
import net.shadowmaster435.parsinator.util.getInt

class ValIntArrayParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
    size: Int
) : AbstractArrayByteParser<IntArray>(
    optional, excludeFromChains, stride, size
) {
    override val name: String get() = "Int"
    override val byteCount: Int = 4
    override fun IntArray.set(index: Int, v: Any) {this[index] = v as Int}
    override fun make(size: Int) = IntArray(size)
    override fun getVal(bytes: ByteArray) = bytes.getInt(0)
    override fun getVals(v: IntArray): ByteArray {
        var result = byteArrayOf()
        v.forEach {result = result.appendInt(it)}
        return result
    }
}