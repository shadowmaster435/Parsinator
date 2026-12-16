package net.shadowmaster435.parsinator.parser.bytes.standard

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmField

class ChainByteParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    @JvmField vararg val chain: AbstractByteParsinatorParser,
) : AbstractByteParsinatorParser(optional, excludeFromChains) {
    init {
        if (chain.isEmpty()) throw IllegalArgumentException("A chain must contain at least one value.")
    }
    val minRequiredLength = chain.count {
        !it.optional && !(it is WrapperByteParsinatorParser && it.isTrailing) && !(
            it is BranchByteParsinatorParser || it is BranchByteParsinatorParser
        )
    }

    override fun shouldParse(parsinator: ByteParsinator) = chain.first().shouldParse(parsinator)

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        storage = null
        val chainStorage = mutableListOf<Any?>()
        var length = 0 // amount of successfully parsed things
        var index = 0 // chain index
        start = parsinator.index
        var first = true
        while (true) {
            if (index >= chain.size ) {
                if (!optional && length < minRequiredLength) return ParsinatorErrorType.CHAIN_INCORRECT_LENGTH
                storage = chainStorage
                finish(parsinator.bytes, start..parsinator.index)
                storage = construct(parsinator)
                return null
            }
            val entry = chain[index]
            // we do checks for trailing entries passed by a repeat block here
            val trailing = (entry is WrapperByteParsinatorParser) && (entry.isTrailing)
            if (trailing && parsinator.eof) {
                if (!optional && length < minRequiredLength) return ParsinatorErrorType.CHAIN_INCORRECT_LENGTH
                storage = chainStorage
                finish(null, start..parsinator.index)
                storage = construct(parsinator)
                return null
            }
            if (first || entry.shouldParse(parsinator)) {
                val parsed = entry.parse(parsinator)
                if (trailing && parsed != null) {
                    storage = chainStorage
                    finish(null, start..parsinator.index)
                    storage = construct(parsinator)
                    return null
                }
                if (parsed == null || parsed == ParsinatorErrorType.CHAIN_EOF || parsed == ParsinatorErrorType.EOF || entry.optional) {
                    if (!entry.optional) length++
                    if (parsed != ParsinatorErrorType.EOF) {
                        if (!entry.excludeFromChains)
                            chainStorage.add(entry.storage)
                    } else if (parsinator.eof) return ParsinatorErrorType.CHAIN_EOF
                    else if (!optional) return ParsinatorErrorType.CHAIN_FAIL
                    index++
                }
                else return parsed
                first = false
            } else return (if (entry.optional) null else ParsinatorErrorType.CHAIN_FAIL)
        }
    }

    override fun write(
        parsinator: ByteParsinator,
        input: Any?,
    ): ByteParsinatorWriteResult {
        var result: ByteArray = byteArrayOf()
        var i = 0
        for (it in chain) {
            if (!it.excludeFromChains) {
                val bytes = it.write(parsinator, input)
                if (!it.optional && bytes.isError)
                    return ByteParsinatorWriteResult("Chain failed to write")
                result += bytes.bytes!!
            }
            i++
        }
        return ByteParsinatorWriteResult(result)
    }
}