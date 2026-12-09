@file:JvmName("StackUtil")
package net.shadowmaster435.parsinator.util.ext

import net.shadowmaster435.parsinator.util.Stack
import kotlin.jvm.JvmName

fun <T> Stack<T>.popPeek(): T {
    pop()
    return peek()
}