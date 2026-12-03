package net.shadowmaster435.parsinator.parser.bytes.list

import net.shadowmaster435.parsinator.util.appendFloat
import net.shadowmaster435.parsinator.util.getFloat

class ValFloatListParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int
) : AbstractListByteParser<FloatArray>(
    optional, excludeFromChains, stride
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