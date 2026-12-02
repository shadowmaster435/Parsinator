package net.shadowmaster435.parsinator.util

import kotlin.jvm.JvmInline

@JvmInline
value class ByteParsinatorParserOutput(private val output: Pair<ByteArray?, IntRange>) {
    operator fun component1() = output.first
    operator fun component2() = output.second
}
