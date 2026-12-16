package net.shadowmaster435.parsinator.parser

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmField

class UntilParsinatorParser internal constructor(
    @JvmField val stops: List<String>,
    optional: Boolean,
    excludeFromChains: Boolean,
) : AbstractParsinatorParser(optional, excludeFromChains) {
    override fun shouldParse(parsinator: Parsinator) = true

    override fun parse(parsinator: Parsinator): ParsinatorErrorType? {
        storage = null
        val start = parsinator.index
        relock(parsinator) {
            while (!parsinator.eof && stops.none {
                parsinator.substring(it.length) == it
            }) parsinator.inc()
        }
        val index = parsinator.index
        if (parsinator.eof || !parsinator.string.startsWith(stops[0], index))
            return ParsinatorErrorType.UNTIL_EOF
        storage = parsinator.string.substring(start, index)
        finish(parsinator.string, start..index)
        storage = construct(parsinator)
        return null
    }
}