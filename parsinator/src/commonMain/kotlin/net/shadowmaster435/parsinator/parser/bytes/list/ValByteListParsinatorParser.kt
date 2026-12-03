package net.shadowmaster435.parsinator.parser.bytes.list

class ValByteListParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
) : AbstractListByteParser<ByteArray>(
    optional, excludeFromChains, stride
) {
    override val name: String get() = "Byte"
    override val byteCount: Int = 1
    override fun ByteArray.set(index: Int, v: Any) {this[index] = v as Byte}
    override fun make(size: Int) = ByteArray(size)
    override fun getVal(bytes: ByteArray) = bytes[0]
    override fun getVals(v: ByteArray) = v
}