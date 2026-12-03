package net.shadowmaster435.parsinator.parser.bytes.list

import net.shadowmaster435.parsinator.util.appendInt
import net.shadowmaster435.parsinator.util.getInt

class ValIntListParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int
) : AbstractListByteParser<IntArray>(
    optional, excludeFromChains, stride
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