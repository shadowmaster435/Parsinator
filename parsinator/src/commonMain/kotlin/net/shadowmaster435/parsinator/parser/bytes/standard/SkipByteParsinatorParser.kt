package net.shadowmaster435.parsinator.parser.bytes.standard

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.parser.AbstractParsinatorParser
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmField
import kotlin.jvm.JvmSynthetic

class SkipByteParsinatorParser(@JvmField val incBy: Int, @JvmField val incUntil: ((byte: Byte) -> Boolean)? = null) : AbstractByteParsinatorParser(false, true) {
    @JvmSynthetic
    var hasMakes: Boolean = false

    override fun shouldParse(parsinator: ByteParsinator) = true
    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        start = parsinator.index
        relock(parsinator) {
            if (incUntil != null) while (
                parsinator.byte != null && !incUntil(parsinator.byte!!)
            ) relock(parsinator) {parsinator.inc()}
            else relock(parsinator) {parsinator.inc(incBy)}
        }
        if (hasMakes) {
            finish(parsinator.bytes, start..parsinator.index)
            storage = construct(parsinator)
        }
        return null
    }

    override fun write(
        parsinator: ByteParsinator,
        input: Any?
    ) = ByteParsinatorWriteResult(byteArrayOf())
}