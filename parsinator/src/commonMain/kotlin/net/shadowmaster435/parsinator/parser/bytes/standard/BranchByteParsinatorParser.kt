package net.shadowmaster435.parsinator.parser.bytes.standard

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmField

class BranchByteParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    @JvmField vararg val branches: AbstractByteParsinatorParser,
) : AbstractByteParsinatorParser(optional, excludeFromChains) {
    init {
        if (branches.size < 2) throw IllegalArgumentException("A branch must contain at least two values.")
    }

    override fun shouldParse(parsinator: ByteParsinator) = true

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        storage = null
        var index = 0
        start = parsinator.index
        var error: ParsinatorErrorType? = null
        while (true) {
            if (index >= branches.size)
                return error ?: ParsinatorErrorType.BRANCH_FAIL
            val entry = branches[index]
            if (entry.shouldParse(parsinator)) {
                val parsed = entry.parse(parsinator)
                if (parsed != null) relock(parsinator) {
                    parsinator.goto(start)
                } else {
                    storage = entry.storage
                    finish(parsinator.bytes, start..parsinator.index)
                    storage = construct(parsinator)
                    return null
                }
            } else error = ParsinatorErrorType.BRANCH_FAIL
            index++
        }
    }

    override fun write(
        parsinator: ByteParsinator,
        input: Any?,
    ): ByteParsinatorWriteResult {
        for (parser in branches) {
            val result = parser.write(parsinator, input)
            if (!result.isError) return result
        }
        return ByteParsinatorWriteResult("No branch could be written")
    }
}