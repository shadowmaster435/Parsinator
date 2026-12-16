package net.shadowmaster435.parsinator.parser.bytes.standard

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmField

class RepeatByteParsinatorParser(
    @JvmField val canBeEmpty: Boolean,
    @JvmField val chain: ChainByteParsinatorParser,
    optional: Boolean,
    excludeFromChains: Boolean,

) : AbstractByteParsinatorParser(optional, excludeFromChains) {

    override fun shouldParse(parsinator: ByteParsinator) = chain.shouldParse(parsinator)

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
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
                        finish(null, start..parsinator.index)
                        storage = construct(parsinator)
                        null
                    } else ParsinatorErrorType.EMPTY_REPEAT
                if (!canBeEmpty && first && !optional) {
                    if (parsinator.eof) {
                        storage = repeatStorage
                        finish(parsinator.bytes, start..parsinator.index)
                        storage = construct(parsinator)
                        return null
                    }
                    return ParsinatorErrorType.EMPTY_REPEAT
                }
                if (parsinator.byte != null) relock(parsinator) {parsinator.goto(start)}
                storage = repeatStorage
                finish(null, start..parsinator.index)
                storage = construct(parsinator)
                return null
            } else chain.storage?.let { repeatStorage.addAll(it as Collection<Any?>) }

            if (parsinator.eof) {
                storage = repeatStorage
                finish(parsinator.bytes, start..parsinator.index)
                storage = construct(parsinator)
                return null
            }
            first = false
        }
    }

    override fun write(
        parsinator: ByteParsinator,
        input: Any?
    ): ByteParsinatorWriteResult {
        var result = byteArrayOf()
        var current = chain.write(parsinator, input)
        if (canBeEmpty && current.isError) return ByteParsinatorWriteResult(byteArrayOf())
        while (!current.isError) {
            result += current.bytes!!
            current = chain.write(parsinator, input)
        }
        return ByteParsinatorWriteResult(result)
    }
}