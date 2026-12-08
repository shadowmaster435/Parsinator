package net.shadowmaster435.parsinator.util.nested

import net.shadowmaster435.parsinator.util.Stack
import kotlin.jvm.JvmName

@Suppress("unused")
class MutableNestedList<T> {
    private val rootList = MutableNestList(mutableListOf())
    private val listStack = Stack<MutableNestList>()

    private var currentList = rootList
    private var needsRecaching = false
    private var cachedFlatSize = 0

    val rootSize get() = rootList.size
    val currentSize get() = currentList.size
    val flatSize: Int get() {
        if (needsRecaching) calcFlatSize()
        return cachedFlatSize
    }
    var depth = 0; private set
    var currentPath = listOf<Int>(); private set

    operator fun iterator() = NestedListIterator<T>(currentList.iterator())
    fun rootIterator() = NestedListIterator<T>(rootList.iterator())

    fun increaseDepth() {
        val list = MutableNestList(mutableListOf())
        currentPath += currentList.size
        currentList.add(list)
        currentList = list
        listStack.push(list)
        depth++
    }

    fun decreaseDepth() {
        depth--
        if (depth < 0) throw IllegalStateException("Negative nesting depth.")
        listStack.pop()
        currentList = listStack.peek()
        currentPath = currentPath.dropLast(1)
    }

    @Suppress("UNCHECKED_CAST")
    private fun iter(list: List<*>, consumer: (T) -> Unit) {
        list.forEach {
            if (it is MutableNestList) iter(list, consumer)
            else consumer(it as T)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun iterPath(list: List<*>, path: List<Int>, consumer: (T, List<Int>) -> Unit) {
        list.forEachIndexed { i, it ->
            if (it is MutableNestList) iterPath(list, path + i, consumer)
            else consumer(it as T, path + i)
        }
    }

    fun flatForEach(consumer: (T) -> Unit) = iter(rootList, consumer)
    fun flatForEach(consumer: (obj: T, path: List<Int>) -> Unit) = iterPath(rootList, listOf(), consumer)
    fun currentFlatForEach(consumer: (T) -> Unit) = iter(currentList, consumer)
    fun currentFlatForEach(consumer: (obj: T, path: List<Int>) -> Unit) =
        iterPath(currentList, currentPath.toList(), consumer)
    fun flatten() = buildList {
        flatForEach {add(it)}
    }

    private fun calcFlatSize() {
        var i = 0
        needsRecaching = false
        flatForEach { _ -> i++ }
        cachedFlatSize = i
    }
    //region Finders
    @Suppress("UNCHECKED_CAST")
    fun find(predicate: (T) -> Boolean) = currentList.find {
        if (it is List<*>) false
        else predicate(it as T)
    }
    fun flatFind(predicate: (T) -> Boolean): T? {
        var result: T? = null
        flatForEach {
            if (predicate(it)) {
                result = it
                return@flatForEach
            }
        }
        return result
    }
    fun indexOf(v: T) = currentList.indexOf(v)
    fun pathOf(v: T): List<Int>? {
        var result: List<Int>? = null
        flatForEach { obj, path ->
            if (obj == v) {
                result = path
                return@flatForEach
            }
        }
        return result
    }
    fun pathsOf(predicate: (T) -> Boolean) = buildList {
        flatForEach { obj, path ->
            if (predicate(obj)) add(path)
        }
    }

    fun firstPathOf(predicate: (T) -> Boolean): List<Int>? {
        var result: List<Int>? = null
        flatForEach { obj, path ->
            if (predicate(obj)) {
                result = path
                return@flatForEach
            }
        }
        return result
    }
    fun lastPathOf(predicate: (T) -> Boolean): List<Int>? {
        var result: List<Int>? = null
        flatForEach { obj, path ->
            if (predicate(obj)) result = path
        }
        return result
    }
    //endregion
    //region goto
    @JvmName("gotoVararg")
    @Suppress("UNCHECKED_CAST")
    fun goto(vararg path: Int) {
        var list = rootList
        path.forEach {list = MutableNestList(list[it] as MutableList<Any?>) }
        currentPath = path.toMutableList()
    }
    @Suppress("UNCHECKED_CAST")
    fun goto(path: Array<Int>) {
        var list = rootList
        path.forEach {list = MutableNestList(list[it] as MutableList<Any?>) }
        currentPath = path.toMutableList()
    }
    @Suppress("UNCHECKED_CAST")
    fun goto(path: IntArray) {
        var list = rootList
        path.forEach {list = MutableNestList(list[it] as MutableList<Any?>) }
        currentPath = path.toMutableList()
    }
    @Suppress("UNCHECKED_CAST")
    fun goto(path: List<Int>) {
        var list = rootList
        path.forEach {list = MutableNestList(list[it] as MutableList<Any?>) }
        currentPath = path.toMutableList()
    }
    //endregion

    //region getAt
    @JvmName("gotoVararg")
    @Suppress("UNCHECKED_CAST")
    fun getAt(vararg path: Int): NestedListEntry<T>? {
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
    fun getAt(path: IntArray): NestedListEntry<T>? {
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
    fun getAt(path: Array<Int>): NestedListEntry<T>? {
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
    fun getAt(path: List<Int>): NestedListEntry<T>? {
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
    @JvmName("gotoVararg")
    @Suppress("UNCHECKED_CAST")
    fun hasPath(vararg path: Int): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return i == path.size - 1)
        }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    fun hasPath(path: Array<Int>): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return i == path.size - 1)
        }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    fun hasPath(path: IntArray): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return i == path.size - 1)
        }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    fun hasPath(path: List<Int>): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list =
            MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return i == path.size - 1)
        }
        return true
    }
    @JvmName("isListAtVararg")
    @Suppress("UNCHECKED_CAST")
    fun isListAt(vararg path: Int): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list = MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return false) }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    fun isListAt(path: Array<Int>): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list = MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return false) }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    fun isListAt(path: IntArray): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list = MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return false) }
        return true
    }
    @Suppress("UNCHECKED_CAST")
    fun isListAt(path: List<Int>): Boolean {
        var list = rootList
        path.forEachIndexed {i, it -> list = MutableNestList(list.getOrNull(it) as? MutableList<Any?> ?: return false) }
        return true
    }
    //endregion

    @Suppress("UNCHECKED_CAST")
    operator fun get(index: Int) = NestedListEntry<T>(currentList[index])

    //region setters
    operator fun set(index: Int, element: T): NestedListEntry<T> {
        val v = currentList.set(index, element)
        if (v is MutableNestList) cachedFlatSize += 1 - v.size
        return NestedListEntry(currentList.set(index, element))
    }
    operator fun set(index: Int, element: Collection<T>): NestedListEntry<T> {
        val v = currentList.set(index, element)
        cachedFlatSize += if (v is MutableNestList) element.size - v.size else element.size - 1
        return NestedListEntry(currentList.set(index, MutableNestList(element.toMutableList())))
    }
    operator fun set(index: Int, element: MutableNestedList<T>): NestedListEntry<T> {
        val v = currentList.set(index, element)
        cachedFlatSize += if (v is MutableNestList) element.flatSize - v.size else element.flatSize - 1
        return NestedListEntry(currentList.set(index, element))
    }
    //endregion
    //region adders
    fun add(element: T) {
        cachedFlatSize += 1
        currentList.add(element)
    }
    fun add(index: Int, element: T) {
        cachedFlatSize += 1
        currentList.add(index, element)
    }
    fun add(element: Collection<T>) {
        cachedFlatSize += element.size
        currentList.add(element)
    }
    fun add(index: Int, element: Collection<T>) {
        cachedFlatSize += element.size
        currentList.add(index, element)
    }
    fun add(element: MutableNestedList<T>) {
        cachedFlatSize += element.flatSize
        currentList.add(element.rootList.toMutableList())
    }
    fun add(index: Int, element: MutableNestedList<T>) {
        cachedFlatSize += element.flatSize
        currentList.add(index, element.rootList.toMutableList())
    }
    fun addAll(element: Collection<T>) {
        cachedFlatSize += element.size
        currentList.addAll(element)
    }
    //endregion
    fun clear() {
        cachedFlatSize -= currentList.size
        currentList.clear()
    }
    fun clearAll() {
        cachedFlatSize = 0
        rootList.clear()
        currentList = rootList
        currentPath = listOf()
    }

    @Suppress("UNCHECKED_CAST")
    fun removeAt(index: Int): NestedListEntry<T> {
        val v = currentList.removeAt(index)
        if (v is MutableNestList) needsRecaching = true
        else cachedFlatSize -= 1
        return NestedListEntry(v)
    }
}
