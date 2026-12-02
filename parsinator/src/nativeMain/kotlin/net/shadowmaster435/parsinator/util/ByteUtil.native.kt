package net.shadowmaster435.parsinator.util

import kotlin.experimental.ExperimentalNativeApi

@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.getShort(index: Int) = getShortAt(index)
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.getInt(index: Int) = getIntAt(index)
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.getLong(index: Int) = getLongAt(index)
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.getFloat(index: Int) = getFloatAt(index)
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.getDouble(index: Int) = getDoubleAt(index)
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.appendShort(short: Short): ByteArray {
    val new = this + ByteArray(2) {0}
    new.setShortAt(size, short)
    return new
}
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.appendInt(int: Int): ByteArray {
    val new = this + ByteArray(4) {0}
    new.setIntAt(size, int)
    return new
}
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.appendLong(long: Long): ByteArray {
    val new = this + ByteArray(8) {0}
    new.setLongAt(size, long)
    return new
}
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.appendFloat(float: Float): ByteArray {
    val new = this + ByteArray(4) {0}
    new.setFloatAt(size, float)
    return new
}
@OptIn(ExperimentalNativeApi::class)
actual fun ByteArray.appendDouble(double: Double): ByteArray {
    val new = this + ByteArray(8) {0}
    new.setDoubleAt(size, double)
    return new
}