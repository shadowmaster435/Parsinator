package net.shadowmaster435.parsinator.parser.bytes.list

import net.shadowmaster435.parsinator.util.appendDouble
import net.shadowmaster435.parsinator.util.getDouble

class ValDoubleListParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int
) : AbstractListByteParser<DoubleArray>(
    optional, excludeFromChains, stride
) {
    override val name: String get() = "Double"
    override val byteCount: Int = 4
    override fun DoubleArray.set(index: Int, v: Any) {this[index] = v as Double}
    override fun make(size: Int) = DoubleArray(size)
    override fun getVal(bytes: ByteArray) = bytes.getDouble(0)
    override fun getVals(v: DoubleArray): ByteArray {
        var result = byteArrayOf()
        v.forEach {result = result.appendDouble(it)}
        return result
    }
}