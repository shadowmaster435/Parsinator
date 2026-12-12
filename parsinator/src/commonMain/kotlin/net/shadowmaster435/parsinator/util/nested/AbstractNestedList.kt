package net.shadowmaster435.parsinator.util.nested

import kotlin.jvm.JvmSynthetic

@Suppress("unused")
abstract class AbstractNestedList<T> {
    protected abstract val rootList: List<Any?>
    protected open val flatSize get() = calcFlatSize()
    open val rootSize get() = rootList.size

    @Suppress("UNCHECKED_CAST")
    protected open fun iter(list: List<*>, consumer: (T) -> Unit) {
        list.forEach {
            if (it is MutableNestList) iter(list, consumer)
            else consumer(it as T)
        }
    }

    @Suppress("UNCHECKED_CAST")
    protected open fun iterPath(list: List<*>, path: List<Int>, consumer: (T, List<Int>) -> Unit) {
        list.forEachIndexed { i, it ->
            if (it is MutableNestList) iterPath(list, path + i, consumer)
            else consumer(it as T, path + i)
        }
    }
    protected open fun calcFlatSize(): Int {
        var i = 0
        flatForEach { _ -> i++ }
        return i
    }
    open fun flatForEach(consumer: (T) -> Unit) = iter(rootList, consumer)
    open fun flatForEach(consumer: (obj: T, path: List<Int>) -> Unit) = iterPath(rootList, listOf(), consumer)

    @Suppress("UNCHECKED_CAST")
    open fun <O : Any> resolve(consumer: Resolver<T>.(listValue: T, lastResult: O?) -> O?): O {
        val resolver = Resolver<T>()

        if (rootList.isEmpty()) throw IllegalStateException("cannot resolve an empty list")
        fun subResolve(list: List<*>): O {
            var i = 0
            var value: O? = null
            while (i < list.size) {
                if (resolver.skip) {
                    resolver.skip = false
                    i++
                    continue
                }
                val entry = list[i++]
                value = if (entry is MutableNestList) subResolve(entry)
                    else resolver.consumer(entry as T, value)
            }
            return value ?: throw NullPointerException("Failed to resolve nested list.")
        }
        return subResolve(rootList)
    }

    override fun toString() = rootList.toString()

    open fun rootCopy() = rootList.toList()

    open fun flatten() = buildList {
        flatForEach {add(it)}
    }

    //region Finders
    //i wanna do some code deduplication here but i cant be bothered lol
    open fun flatFind(predicate: (T) -> Boolean): T? {
        var result: T? = null
        flatForEach {
            if (predicate(it)) {
                result = it
                return@flatForEach
            }
        }
        return result
    }
    open fun pathOf(v: T): List<Int>? {
        var result: List<Int>? = null
        flatForEach { obj, path ->
            if (obj == v) {
                result = path
                return@flatForEach
            }
        }
        return result
    }
    open fun pathsOf(predicate: (T) -> Boolean) = buildList {
        flatForEach { obj, path ->
            if (predicate(obj)) add(path)
        }
    }

    open fun firstPathOf(predicate: (T) -> Boolean): List<Int>? {
        var result: List<Int>? = null
        flatForEach { obj, path ->
            if (predicate(obj)) {
                result = path
                return@flatForEach
            }
        }
        return result
    }
    open fun lastPathOf(predicate: (T) -> Boolean): List<Int>? {
        var result: List<Int>? = null
        flatForEach { obj, path ->
            if (predicate(obj)) result = path
        }
        return result
    }
    //endregion


    //region getAt
    @Suppress("UNCHECKED_CAST")
    open fun getAt(vararg path: Int): NestedListEntry<T>? {
        var list = rootList
        path.forEachIndexed {i, it ->
            val v = list.getOrNull(it)
            val lst = v as? MutableList<Any?>
            if (lst != null) list = MutableNestList(lst)
            if (i == path.size - 1) return NestedListEntry(v)
        }
        return null
    }
    @Suppress("UNCHECKED_CAST")
    open fun getAt(path: List<Int>): NestedListEntry<T>? {
        var list = rootList
        path.forEachIndexed {i, it ->
            val v = list.getOrNull(it)
            val lst = v as? MutableList<Any?>
            if (lst != null) list = MutableNestList(lst)
            if (i == path.size - 1) return NestedListEntry(v)
        }
        return null
    }
    //endregion

    //region Checks
    @Suppress("UNCHECKED_CAST")
    open fun hasPath(vararg path: Int): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return i == path.size - 1)
        }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    open fun hasPath(path: List<Int>): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return i == path.size - 1)
        }
        return true
    }

    @Suppress("UNCHECKED_CAST")
    open fun isListAt(vararg path: Int): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return false)
        }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    open fun isListAt(path: List<Int>): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return false)
        }
        return true
    }
    //endregion
    class Resolver<T> internal constructor() {
        var skip = false
        @JvmSynthetic internal var i = 0

        @JvmSynthetic internal lateinit var currentList: List<*>
        fun atOffset(offset: Int) = currentList.getOrNull(i + offset)?.let {
            NestedListEntry<T>(it)
        }
    }
    companion object {
        /**
         * Make sure the list only contains a single type of object and/or nested lists of said object type
         * or class casting exceptions will become a big concern.
         */
        fun <T> wrap(list: List<*>) = object : AbstractNestedList<T>() {
            override val rootList = list
        }
    }
}