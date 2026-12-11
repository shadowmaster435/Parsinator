package net.shadowmaster435.parsinator.util.nested

import net.shadowmaster435.parsinator.util.ListReference
import kotlin.jvm.JvmInline
import kotlin.jvm.JvmSynthetic

@JvmInline
value class NestedListEntry<T>(private val v: Pair<T?, ListReference<*>?>) {
    val valueOrThrow get() = v.first!!
    val listValueOrThrow get() = v.second!!
    val value get() = v.first
    val listValue get() = v.second
    val isList get() = listValue != null

    @JvmSynthetic
    internal fun wrap(fromList: List<*>) = object : AbstractNestedList<T>() {
        override val rootList = fromList
    }

    @Suppress("UNCHECKED_CAST")
    constructor(v: Any?) : this(
        if (v !is MutableNestList) null to ListReference(v as List<Any?>)
        else v as T to null
    )
}