package net.shadowmaster435.parsinator.parser.bytes.array

import net.shadowmaster435.parsinator.util.appendDouble
import net.shadowmaster435.parsinator.util.appendFloat
import net.shadowmaster435.parsinator.util.getFloat

class ValFloatArrayParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
    size: Int
) : AbstractArrayByteParser<FloatArray>(
    optional, excludeFromChains, stride, size
) {
    override val name: String get() = "Float"
    override val byteCount: Int = 4
    override fun FloatArray.set(index: Int, v: Any) {this[index] = v as Float}
    override fun make(size: Int) = FloatArray(size)
    override fun getVal(bytes: ByteArray) = bytes.getFloat(0)
    override fun getVals(v: FloatArray): ByteArray {
        var result = byteArrayOf()
        v.forEach {result = result.appendFloat(it)}
        return result
    }
}