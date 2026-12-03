package net.shadowmaster435.parsinator.parser.bytes.array

class ValByteArrayParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    stride: Int,
    size: Int
) : AbstractArrayByteParser<ByteArray>(
    optional, excludeFromChains, stride, size
) {
    override val name: String get() = "Byte"
    override val byteCount: Int = 1
    override fun ByteArray.set(index: Int, v: Any) {this[index] = v as Byte}
    override fun make(size: Int) = ByteArray(size)
    override fun getVal(bytes: ByteArray) = bytes[0]
    override fun getVals(v: ByteArray) = v
}