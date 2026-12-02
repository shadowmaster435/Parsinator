package net.shadowmaster435.parsinator.util

import java.nio.ByteBuffer

actual fun ByteArray.getShort(index: Int) = ByteBuffer.wrap(this).getShort(index)
actual fun ByteArray.getInt(index: Int) = ByteBuffer.wrap(this).getInt(index)
actual fun ByteArray.getLong(index: Int) = ByteBuffer.wrap(this).getLong(index)
actual fun ByteArray.getFloat(index: Int) = ByteBuffer.wrap(this).getFloat(index)
actual fun ByteArray.getDouble(index: Int) = ByteBuffer.wrap(this).getDouble(index)
actual fun ByteArray.appendShort(short: Short): ByteArray =
    ByteBuffer.wrap(this + ByteArray(2){0}).position(this.size).putShort(short).array()
actual fun ByteArray.appendInt(int: Int): ByteArray =
    ByteBuffer.wrap(this + ByteArray(4){0}).position(this.size).putInt(int).array()
actual fun ByteArray.appendLong(long: Long): ByteArray =
    ByteBuffer.wrap(this + ByteArray(8){0}).position(this.size).putLong(long).array()
actual fun ByteArray.appendFloat(float: Float): ByteArray =
    ByteBuffer.wrap(this + ByteArray(4){0}).position(this.size).putFloat(float).array()
actual fun ByteArray.appendDouble(double: Double): ByteArray =
    ByteBuffer.wrap(this + ByteArray(8){0}).position(this.size).putDouble(double).array()