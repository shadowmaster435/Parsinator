package net.shadowmaster435.parsinator.parser.bytes.table

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import net.shadowmaster435.parsinator.util.varLengthWithLength
import kotlin.math.min

sealed class AbstractTableByteParser<V>(
    optional: Boolean,
    excludeFromChains: Boolean,
): AbstractByteParsinatorParser(optional, excludeFromChains) {
    abstract val name: String
    override fun shouldParse(parsinator: ByteParsinator) = true
    protected abstract fun readVal(parsinator: ByteParsinator): V
    protected abstract fun writeVal(v: V): ByteArray

    override fun parse(parsinator: ByteParsinator): ParsinatorErrorType? {
        val entries = mutableListOf<V>()
        val valLen = parsinator.bytes.varLengthWithLength(parsinator.index)
        val valInc = valLen.second
        val valCount = min(valLen.first, Int.MAX_VALUE.toLong()).toInt()
        parsinator.inc(valInc)
        val indexLen = parsinator.bytes.varLengthWithLength(parsinator.index)
        val indexInc = indexLen.second
        val indexCount = min(indexLen.first, Int.MAX_VALUE.toLong()).toInt()
        parsinator.inc(indexInc)
        repeat(valCount) {entries.add(readVal(parsinator))}
        storage = buildList {
            repeat(indexCount) {
                val indexLen = parsinator.bytes.varLengthWithLength(parsinator.index)
                val indexInc = indexLen.second
                val index = min(indexLen.first, Int.MAX_VALUE.toLong()).toInt()
                add(entries[index])
                parsinator.inc(indexInc)
            }
        }
        finish(parsinator.bytes, start..parsinator.index)
        storage = construct(parsinator)
        return null
    }

    @Suppress("UNCHECKED_CAST")
    override fun write(
        parsinator: ByteParsinator,
        input: Any?
    ) = (input as? V)?.let {
        ByteParsinatorWriteResult(writeVal(it))
    } ?: ByteParsinatorWriteResult("Input value must be a $name, got '${input?.let { it::class.simpleName } ?: "null"}'")
}