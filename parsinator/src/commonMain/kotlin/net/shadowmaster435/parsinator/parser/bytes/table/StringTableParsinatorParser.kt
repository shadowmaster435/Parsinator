package net.shadowmaster435.parsinator.parser.bytes.table

import net.shadowmaster435.parsinator.ByteParsinator

class StringTableParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
) : AbstractTableByteParser<String>(optional, excludeFromChains) {
    override val name: String get() = "String"
    override fun readVal(parsinator: ByteParsinator) = buildString {
        while (parsinator.byte != null && parsinator.byte != 0.toByte()) {
            append(parsinator.byte!!.toInt().toChar())
            parsinator.inc()
            if (parsinator.byte == 0.toByte()) parsinator.inc()
        }
    }
    override fun writeVal(v: String) = v.encodeToByteArray() + 0
}