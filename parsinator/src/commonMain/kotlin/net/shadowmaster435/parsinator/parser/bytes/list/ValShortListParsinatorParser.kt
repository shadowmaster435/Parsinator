package net.shadowmaster435.parsinator.parser.bytes.list

import net.shadowmaster435.parsinator.util.appendShort
import net.shadowmaster435.parsinator.util.getShort

class ValShortListParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int
) : AbstractListByteParser<ShortArray>(
    optional, excludeFromChains, stride
) {
    override val name: String get() = "Short"
    override val byteCount: Int = 2
    override fun ShortArray.set(index: Int, v: Any) {this[index] = v as Short}
    override fun make(size: Int) = ShortArray(size)
    override fun getVal(bytes: ByteArray) = bytes.getShort(0)
    override fun getVals(v: ShortArray): ByteArray {
        var result = byteArrayOf()
        v.forEach {
            result = result.appendShort(it)
        }
        return result
    }
}