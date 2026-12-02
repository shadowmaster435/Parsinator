package net.shadowmaster435.parsinator.util

import kotlin.jvm.JvmInline
import kotlin.jvm.JvmSynthetic

@JvmInline
value class ParsinatorConstructor<T>(@JvmSynthetic internal val func: ParsinatorContext.(obj: Any?) -> T)

@JvmInline
value class ByteParsinatorConstructor<T>(@JvmSynthetic internal val func: ByteParsinatorContext.(obj: Any?) -> T)