package net.shadowmaster435.parsinator.parser

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmField

class RepeatParsinatorParser(
    @JvmField val canBeEmpty: Boolean,
    @JvmField val chain: ChainParsinatorParser,
    optional: Boolean,
    excludeFromChains: Boolean,

) : AbstractParsinatorParser(optional, excludeFromChains) {

    override fun shouldParse(parsinator: Parsinator) = chain.shouldParse(parsinator)

    override fun parse(parsinator: Parsinator): ParsinatorErrorType? {
        storage = null
        val repeatStorage = mutableListOf<Any?>()
        var first = true
        while (true) {
            start = parsinator.index
            val parsed = chain.parse(parsinator)
            if (parsed != null) {
                if (parsed == ParsinatorErrorType.EOF || parsed == ParsinatorErrorType.CHAIN_EOF)
                    return if (canBeEmpty || !canBeEmpty && repeatStorage.isNotEmpty()) {
                        relock(parsinator) {
                            parsinator.goto(start)
                        }
                        storage = repeatStorage
                        finish(parsinator.string, start..parsinator.index)
                        storage = construct(parsinator)
                        null
                    } else ParsinatorErrorType.EMPTY_REPEAT
                if (!canBeEmpty && first && !optional) {
                    if (parsinator.eof) {
                        storage = repeatStorage
                        finish(parsinator.string, start..parsinator.index)
                        storage = construct(parsinator)
                        return null
                    }
                    return ParsinatorErrorType.EMPTY_REPEAT
                }
                if (parsinator.char != null) relock(parsinator) {parsinator.goto(start)}
                storage = repeatStorage
                finish(parsinator.string, start..parsinator.index)
                storage = construct(parsinator)
                return null
            } else chain.storage?.let { repeatStorage.addAll(it as Collection<Any?>) }

            if (parsinator.eof) {
                storage = repeatStorage
                finish(parsinator.string, start..parsinator.index)
                storage = construct(parsinator)
                return null
            }
            first = false
        }
    }
}