package net.shadowmaster435.parsinator.util.nested

import net.shadowmaster435.parsinator.util.Stack

@Suppress("unused")
abstract class AbstractMutableNestedList<T>: AbstractNestedList<T>() {
    abstract override val rootList: MutableList<Any?>
    protected open val listStack = Stack<MutableList<Any?>>()

    protected open var currentList = rootList
    protected open var needsRecaching = false
    protected open var cachedFlatSize = 0

    open val rootSize get() = rootList.size
    open val currentSize get() = currentList.size
    open val flatSize: Int get() {
        if (needsRecaching) calcFlatSize()
        return cachedFlatSize
    }
    open var depth = 0; protected set
    open var currentPath = listOf<Int>(); protected set
    override fun rootCopy() = rootList.toMutableList()

    open fun increaseDepth() {
        val list = MutableNestList(mutableListOf())
        currentPath += currentList.size
        currentList.add(list)
        currentList = list
        listStack.push(list)
        depth++
    }

    open fun increaseDepthOf(fromIndex: Int, toIndexExclusive: Int) {
        val values = currentList.subList(fromIndex, toIndexExclusive)
        val flatSize = flatSize
        for (i in fromIndex..<toIndexExclusive) removeAt(i)
        needsRecaching = false
        cachedFlatSize = flatSize
        currentList.add(fromIndex, values)
    }

    open fun decreaseDepth() {
        depth--
        if (depth < 0) throw IllegalStateException("Negative nesting depth.")
        listStack.pop()
        currentList = listStack.peek()
        currentPath = currentPath.dropLast(1)
    }
    protected fun calcFlatSize() {
        var i = 0
        needsRecaching = false
        flatForEach { _ -> i++ }
        cachedFlatSize = i
    }

    //region goto
    @Suppress("UNCHECKED_CAST")
    open fun goto(vararg path: Int) {
        var list = rootList
        path.forEach {list = MutableNestList(list[it] as MutableList<Any?>) }
        currentPath = path.toMutableList()
    }
    @Suppress("UNCHECKED_CAST")
    open fun goto(path: IntArray) {
        var list = rootList
        path.forEach {list = MutableNestList(list[it] as MutableList<Any?>) }
        currentPath = path.toMutableList()
    }
    @Suppress("UNCHECKED_CAST")
    open fun goto(path: List<Int>) {
        var list = rootList
        path.forEach {list = MutableNestList(list[it] as MutableList<Any?>) }
        currentPath = path.toMutableList()
    }
    //endregion
    open fun currentFlatForEach(consumer: (T) -> Unit) = iter(currentList, consumer)
    open fun currentFlatForEach(consumer: (obj: T, path: List<Int>) -> Unit) =
        iterPath(currentList, currentPath.toList(), consumer)

    //region setters
    open operator fun set(index: Int, element: T): NestedListEntry<T> {
        val v = currentList.set(index, element)
        if (v is MutableNestList) cachedFlatSize += 1 - v.size
        return NestedListEntry(currentList.set(index, element))
    }
    open operator fun set(index: Int, element: Collection<T>): NestedListEntry<T> {
        val v = currentList.set(index, element)
        cachedFlatSize += if (v is MutableNestList) element.size - v.size else element.size - 1
        return NestedListEntry(currentList.set(index, MutableNestList(element.toMutableList())))
    }
    open operator fun set(index: Int, element: AbstractMutableNestedList<T>): NestedListEntry<T> {
        val v = currentList.set(index, element)
        cachedFlatSize += if (v is MutableNestList) element.flatSize - v.size else element.flatSize - 1
        return NestedListEntry(currentList.set(index, element))
    }
    //endregion
    //region adders
    open fun add(element: T) {
        cachedFlatSize += 1
        currentList.add(element)
    }
    open fun add(index: Int, element: T) {
        cachedFlatSize += 1
        currentList.add(index, element)
    }
    open fun add(element: Collection<T>) {
        cachedFlatSize += element.size
        currentList.add(element)
    }
    open fun add(index: Int, element: Collection<T>) {
        cachedFlatSize += element.size
        currentList.add(index, element)
    }
    open fun add(element: AbstractMutableNestedList<T>) {
        cachedFlatSize += element.flatSize
        currentList.add(element.rootList.toMutableList())
    }
    open fun add(index: Int, element: AbstractMutableNestedList<T>) {
        cachedFlatSize += element.flatSize
        currentList.add(index, element.rootList.toMutableList())
    }
    open fun addAll(element: Collection<T>) {
        cachedFlatSize += element.size
        currentList.addAll(element)
    }
    //endregion
    open fun clear() {
        cachedFlatSize -= currentList.size
        currentList.clear()
    }
    open fun clearAll() {
        cachedFlatSize = 0
        depth = 0
        rootList.clear()
        currentList = rootList
        currentPath = listOf()
    }

    @Suppress("UNCHECKED_CAST")
    open fun removeAt(index: Int): NestedListEntry<T> {
        val v = currentList.removeAt(index)
        if (v is MutableNestList) needsRecaching = true
        else cachedFlatSize -= 1
        return NestedListEntry(v)
    }
}