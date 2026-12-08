package net.shadowmaster435.parsinator.util.nested

import net.shadowmaster435.parsinator.util.ListReference
import kotlin.jvm.JvmInline

@JvmInline
value class NestedListIterator<T> internal constructor(val iter: Iterator<Any?>): Iterator<NestedListEntry<T>> {
    @Suppress("UNCHECKED_CAST")
    override fun next(): NestedListEntry<T> = iter.next().let {
        if (it !is MutableList<*>) NestedListEntry(null to ListReference(it as List<Any?>))
        else NestedListEntry(it as T to null)
    }
    override fun hasNext() = iter.hasNext()
}
