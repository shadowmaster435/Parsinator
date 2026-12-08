package net.shadowmaster435.parsinator.util.nested

// just a type wrapper for safety with "is" statements
internal class MutableNestList(private val list: MutableList<Any?>) : MutableList<Any?> {
    override val size: Int get() = list.size
    override fun isEmpty() = list.isEmpty()
    override fun contains(element: Any?) = list.contains(element)
    override fun iterator() = list.iterator()
    override fun containsAll(elements: Collection<Any?>) = list.containsAll(elements)
    override fun get(index: Int) = list.get(index)
    override fun indexOf(element: Any?) = list.indexOf(element)
    override fun lastIndexOf(element: Any?) = list.lastIndexOf(element)
    override fun add(element: Any?) = list.add(element)
    override fun remove(element: Any?) = list.remove(element)
    override fun addAll(elements: Collection<Any?>) = list.addAll(elements)
    override fun addAll(index: Int, elements: Collection<Any?>) = list.addAll(index, elements)
    override fun removeAll(elements: Collection<Any?>) = list.removeAll(elements)
    override fun retainAll(elements: Collection<Any?>) = list.retainAll(elements)
    override fun clear() = list.clear()
    override fun set(index: Int, element: Any?) = list.set(index, element)
    override fun add(index: Int, element: Any?) = list.add(index, element)
    override fun removeAt(index: Int) = list.removeAt(index)
    override fun listIterator() = list.listIterator()
    override fun listIterator(index: Int) = list.listIterator(index)
    override fun subList(fromIndex: Int, toIndex: Int) = MutableNestList(list.subList(fromIndex, toIndex))
}
