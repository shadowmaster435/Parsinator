package net.shadowmaster435.parsinator.util

import kotlin.math.abs
import kotlin.math.absoluteValue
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
fun Short.toBytes() = ByteArray(0).appendShort(this)
fun Int.toBytes() = ByteArray(0).appendInt(this)
fun Long.toBytes() = ByteArray(0).appendLong(this)
fun Float.toBytes() = ByteArray(0).appendFloat(this)
fun Double.toBytes() = ByteArray(0).appendDouble(this)

fun Long.varLengthBytes() =
    varLengthBytesWithLength().second


fun Long.varLengthBytesWithLength(): Pair<Int, ByteArray> {
    var result = byteArrayOf()
    var v = this.absoluteValue
    var i = 0
    while (v != 0L) {
        var byte = v.absoluteValue and 0xff
        val hasMore = byte > 127
        if (hasMore) byte = -(byte - 128)
        result += byte.toByte()
        v = v ushr 8
        i++
    }
    return i to result.reversedArray()
}

fun ByteArray.varLengthWithLength(at: Int): Pair<Long, Int> {
    var v = 0L
    var i = 0
    while (i < 9) {
        val byte = getOrNull(at + i)
        byte?.let {
            v += abs(it.toLong() + (if (it < 0) 1 else 0))
            if (i < 7) v = v shl 7
        } ?: break
        i++
    }
    return v to i
}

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
