package net.shadowmaster435.parsinator.util

import kotlin.jvm.JvmInline
import kotlin.jvm.JvmSynthetic

@JvmInline
value class ParsinatorConstructor<T>(@JvmSynthetic internal val func: ParsinatorContext.(obj: Any?) -> T)

@JvmInline
value class ByteParsinatorReader<T>(@JvmSynthetic internal val func: ByteParsinatorContext.(obj: Any?) -> T)
@JvmInline
value class ByteParsinatorWriter<T, O>(private val func: ByteParsinatorContext.(obj: T) -> O) {
    @Suppress("UNCHECKED_CAST")
    fun write(ctx: ByteParsinatorContext, obj: Any?) = (obj as? T)?.let { ctx.func(it) }

}