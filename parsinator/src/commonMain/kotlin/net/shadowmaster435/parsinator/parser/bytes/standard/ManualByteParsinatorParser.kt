package net.shadowmaster435.parsinator.parser.bytes.standard

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.parser.AbstractParsinatorParser
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType

class ManualByteParsinatorParser<T>(optional: Boolean, excludeFromChains: Boolean, private val writeFunc: ManualByteParsinatorParser<T>.(input: T, parsinator: ByteParsinator) -> ByteParsinatorWriteResult, private val parseFunc: ManualByteParsinatorParser<T>.(parsinator: ByteParsinator) -> ParsinatorErrorType?) : AbstractByteParsinatorParser(optional, excludeFromChains) {
    var held: Any? = null
    override fun shouldParse(parsinator: ByteParsinator) = true

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        held = null
        storage = null
        start = parsinator.index
        var error: ParsinatorErrorType? = null
        relock(parsinator) {
            error = parseFunc(parsinator)
        }
        if (error == null) {
            storage = held
            finish(parsinator.bytes, start..parsinator.index)
            storage = construct(parsinator)
        }
        return error
    }

    @Suppress("UNCHECKED_CAST")
    override fun write(
        parsinator: ByteParsinator,
        input: Any?,
    ) = writeFunc(input as T, parsinator)

}