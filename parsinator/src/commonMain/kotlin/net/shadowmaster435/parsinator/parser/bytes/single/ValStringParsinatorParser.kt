package net.shadowmaster435.parsinator.parser.bytes.single

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ParsinatorErrorType

class ValStringParsinatorParser(
    optional: Boolean, excludeFromChains: Boolean
) : AbstractByteParsinatorParser<String>(optional, excludeFromChains) {
    override fun shouldParse(parsinator: ByteParsinator) = true

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        val builder = StringBuilder()
        var i = 0
        while (!parsinator.eof && parsinator.byte != 0.toByte()) {
            builder.append(parsinator.byte!!.toInt().toChar())
            parsinator.inc()
            i++
            if (parsinator.byte == 0.toByte()) parsinator.inc()
        }
        storage = builder.toString()
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        parsinator.inc(i)
        return null
    }

    override fun write(
        parsinator: ByteParsinator,
        input: String,
        byteArray: ByteArray
    ) = byteArray + input.encodeToByteArray() + 0
}