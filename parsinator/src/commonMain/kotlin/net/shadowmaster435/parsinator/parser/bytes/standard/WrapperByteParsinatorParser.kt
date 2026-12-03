package net.shadowmaster435.parsinator.parser.bytes.standard

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.parser.AbstractParsinatorParser
import net.shadowmaster435.parsinator.parser.WhitespaceParsinatorParser
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmInline
import kotlin.jvm.JvmField
import kotlin.jvm.JvmSynthetic
internal class WrapperByteParsinatorParser(
    @JvmField val parser: AbstractByteParsinatorParser,
    @JvmSynthetic internal val isTrailing: Boolean = false,
): AbstractByteParsinatorParser(parser.optional, parser.excludeFromChains) {
    override fun shouldParse(parsinator: ByteParsinator) = parser.shouldParse(parsinator)

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        val parsed = parser.parse(parsinator)
        if (!optional && parsed != null) return parsed
        return null
    }

    override fun write(
        parsinator: ByteParsinator,
        input: Any?,
    ) = parser.write(parsinator, input)
}