package net.shadowmaster435.parsinator.util

import kotlin.jvm.JvmInline

@JvmInline
value class ByteParsinatorWriteResult private constructor(private val v: Pair<ByteArray?, String?>) {
    val bytes get() = v.first
    val error get() = v.second
    val isError get() = v.first == null

    operator fun component1() = v.first
    operator fun component2() = v.second
    constructor(bytes: ByteArray) : this(bytes to null)
    constructor(error: String) : this(null to error)
}