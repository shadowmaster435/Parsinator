package net.shadowmaster435.parsinator.util.parse_tree

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.nested.MutableNestedList
import kotlin.jvm.JvmSynthetic

class MutableParseTree(parsinator: Parsinator) : AbstractParseTree(parsinator) {
    override val list = MutableNestedList<Triple<String, Int, Any?>>()

    fun enter(name: String, metadata: Any? = null) {
        list.add(Triple("${0.toChar()}$name", parsinator.index, metadata))
        list.increaseDepth()
    }
    fun exit(name: String, metadata: Any? = null) {
        list.add(Triple("${1.toChar()}$name", parsinator.index, metadata))
        list.decreaseDepth()
    }
    fun mark(name: String, metadata: Any? = null) {
        list.add(Triple("${2.toChar()}$name", parsinator.index, metadata))
    }
    @JvmSynthetic internal fun clear() = list.clearAll()
    @JvmSynthetic internal fun immutable() = ParseTree(parsinator, list.immutable())
}