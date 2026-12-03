package net.shadowmaster435.parsinator.parser.bytes

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.util.ByteParsinatorParserOutput
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmSynthetic

abstract class AbstractByteParsinatorParser(optional: Boolean, val excludeFromChains: Boolean) {
    var optional = optional; @JvmSynthetic internal set
    var start: Int = 0
    @JvmSynthetic internal open var storage: Any? = null
    abstract fun shouldParse(parsinator: ByteParsinator): Boolean
    abstract fun parse(parsinator: ByteParsinator): ParsinatorErrorType?
    abstract fun write(parsinator: ByteParsinator, input: Any?): ByteParsinatorWriteResult
    protected fun relock(parsinator: ByteParsinator, block: () -> Unit) {
        parsinator.locked = false
        block()
        parsinator.locked = true
    }
    internal var inlinerCallback: ((ByteParsinatorParserOutput) -> Unit)? = null

    // convenience function
    protected fun construct(parsinator: ByteParsinator) =
        parsinator.construct(this, storage, start)

    protected fun finish(bytes: ByteArray?, range: IntRange) {
        val output = ByteParsinatorParserOutput(bytes to range)
        inlinerCallback?.invoke(output)
    }
}