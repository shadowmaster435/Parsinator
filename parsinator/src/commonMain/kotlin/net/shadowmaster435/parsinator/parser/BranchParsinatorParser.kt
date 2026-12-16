package net.shadowmaster435.parsinator.parser

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import kotlin.jvm.JvmField

class BranchParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    @JvmField vararg val branches: AbstractParsinatorParser,
) : AbstractParsinatorParser(optional, excludeFromChains) {
    init {
        if (branches.size < 2) throw IllegalArgumentException("A branch must contain at least two values.")
    }

    override fun shouldParse(parsinator: Parsinator) = true

    override fun parse(parsinator: Parsinator): ParsinatorErrorType? {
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
                    // make sure not to pass null to storage to prevent cluttering chain, recursive, and repeat parsers
                    if (entry !is SkipParsinatorParser || entry.hasMakes) {
                        storage = entry.storage
                        finish(parsinator.string, start..parsinator.index)
                        storage = construct(parsinator)
                    }
                    return null
                }
            } else error = ParsinatorErrorType.BRANCH_FAIL
            index++
        }
    }
}