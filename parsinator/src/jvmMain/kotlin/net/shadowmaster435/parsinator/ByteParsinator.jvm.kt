package net.shadowmaster435.parsinator

import net.shadowmaster435.parsinator.exception.ParsinatorIllegalIndexException
import net.shadowmaster435.parsinator.exception.ParsinatorParseException
import net.shadowmaster435.parsinator.util.ParsinatorError
import kotlin.math.min

internal actual fun ByteParsinator.multiplatformParse(bytes: ByteArray): Any? {
    locked = true
    this.actualBytes = bytes
    index = 0
    parser.parse(this)?.let {
        // this block is triggered when a parser returns an error
        if (debugFlags.parserHardThrow) throw ParsinatorParseException(bytes.contentToString(), ParsinatorError(index, it))
        if (debugFlags.reportParserErrors) {
            System.err.println(ParsinatorParseException.makeMessage(bytes.contentToString(), ParsinatorError(
                min(
                    index,
                    bytes.size - 1
                ), it)))
            if (debugFlags.parserStackTrace) Thread.dumpStack()
        }
        index = bytes.size
    }
    this.actualBytes = null
    locked = false
    return parser.storage
}

internal actual fun ByteParsinator.multiplatformBoundsDebug(newIndex: Int): Boolean {
    if (debugFlags.indexHardThrow) throw ParsinatorIllegalIndexException(bytes.size, newIndex)
    if (debugFlags.reportIndexBoundsErrors && newIndex !in 0..bytes.size) {
        System.err.println("Index just went too far out of bounds. Max safe index [${bytes.size}], Invalid index [$newIndex]")
        if (debugFlags.indexBoundsStackTrace) Thread.dumpStack()
        return true
    }
    return false
}