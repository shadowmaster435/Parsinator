package net.shadowmaster435.parsinator

import kotlinx.cinterop.ExperimentalForeignApi
import net.shadowmaster435.parsinator.exception.ParsinatorIllegalIndexException
import net.shadowmaster435.parsinator.exception.ParsinatorParseException
import net.shadowmaster435.parsinator.util.ParsinatorError
import platform.posix.fprintf
import platform.posix.stderr
import kotlin.math.min

@OptIn(ExperimentalForeignApi::class)
internal actual fun ByteParsinator.multiplatformParse(bytes: ByteArray): Any? {
    locked = true
    this.actualBytes = bytes
    index = 0
    parser.parse(this)?.let {
        // this block is triggered when a parser returns an error
        if (debugFlags.parserHardThrow) throw ParsinatorParseException(bytes.contentToString(), ParsinatorError(index, it))
        if (debugFlags.reportParserErrors) {
            fprintf(
                stderr, "%s\n", ParsinatorParseException.makeMessage(
                    bytes.contentToString(), ParsinatorError(
                        min(
                            index,
                            bytes.size - 1
                        ), it
                    )
                )
            )
            index = bytes.size
        }
        this.actualBytes = null
        locked = false
        return parser.storage
    }
    return null
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun ByteParsinator.multiplatformBoundsDebug(newIndex: Int): Boolean {
    if (debugFlags.indexHardThrow) throw ParsinatorIllegalIndexException(bytes.size, newIndex)
    if (debugFlags.reportIndexBoundsErrors && newIndex !in 0..bytes.size) {
        fprintf(stderr, "%s\n", "Index just went too far out of bounds. Max safe index [${bytes.size}], Invalid index [$newIndex]")
        if (debugFlags.indexBoundsStackTrace) RuntimeException().printStackTrace()
        return true
    }
    return false
}