package net.shadowmaster435.parsinator.parser.bytes.table

import net.shadowmaster435.parsinator.ByteParsinator
import net.shadowmaster435.parsinator.parser.bytes.AbstractByteParsinatorParser
import net.shadowmaster435.parsinator.util.ByteParsinatorWriteResult
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import net.shadowmaster435.parsinator.util.varLengthBytes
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
        storage = null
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
    ) = (input as? Collection<V>)?.let {
        val set = linkedSetOf<V>()
        val indexes = mutableListOf<Long>()
        for (any in input) {
            if (set.contains(any)) indexes.add(set.indexOf(any).toLong())
            else any?.let { any ->
                indexes.add(set.size.toLong())
                set.add(any)
            } ?: ByteParsinatorWriteResult("Collection value must be a $name, got '${any?.let { any -> any::class.simpleName } ?: "null"}'")
        }
        val valLenBytes = set.size.toLong().varLengthBytes()
        val indexLenBytes = indexes.size.toLong().varLengthBytes()
        ByteParsinatorWriteResult(valLenBytes + indexLenBytes + buildList {
            for (index in indexes) for (byte in index.varLengthBytes()) {
                add(byte)
            }
        }.toByteArray())
    } ?: ByteParsinatorWriteResult("Input value must be a Collection<$name>, got '${input?.let { it::class.simpleName } ?: "null"}'")
}