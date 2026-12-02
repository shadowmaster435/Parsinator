package net.shadowmaster435.parsinator.util

import kotlin.math.max
import kotlin.math.min


expect fun ByteArray.getShort(index: Int): Short
expect fun ByteArray.getInt(index: Int): Int
expect fun ByteArray.getLong(index: Int): Long
expect fun ByteArray.getFloat(index: Int): Float
expect fun ByteArray.getDouble(index: Int): Double
expect fun ByteArray.appendShort(short: Short): ByteArray
expect fun ByteArray.appendInt(int: Int): ByteArray
expect fun ByteArray.appendLong(long: Long): ByteArray
expect fun ByteArray.appendFloat(float: Float): ByteArray
expect fun ByteArray.appendDouble(double: Double): ByteArray


fun ByteArray.getBoolean(byteIndex: Int, bitIndex: Int): Boolean {
    val i = this[byteIndex].toInt()
    return if (bitIndex > 6) i < 0
    else (i and (1 shl bitIndex)) != 0
}


fun ByteArray.safeSlice(indexRange: IntRange): ByteArray {
    val mi = max(indexRange.first, 0)
    val mx = min(indexRange.last, size - 1)
    return sliceArray(mi..mx)
}
