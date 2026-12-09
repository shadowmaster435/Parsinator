package net.shadowmaster435.parsinator.util

import kotlin.jvm.JvmSynthetic

class ListReference<T>(@JvmSynthetic internal val list: List<T>) : List<T> {
    override val size get() = list.size
    override fun isEmpty() = list.isEmpty()
    override fun contains(element: T) = list.contains(element)
    override fun iterator(): Iterator<T> = Iter(list.iterator())
    override fun containsAll(elements: Collection<T>) = list.containsAll(elements)
    override fun get(index: Int) = list[index]
    override fun indexOf(element: T) = list.indexOf(element)
    override fun lastIndexOf(element: T) = list.lastIndexOf(element)
    override fun listIterator(): ListIterator<T> = ListIter(list.listIterator())
    override fun listIterator(index: Int): ListIterator<T> = ListIter(list.listIterator(index))
    override fun subList(fromIndex: Int, toIndex: Int) = list.subList(fromIndex, toIndex)
    private class Iter<T>(val iterator: Iterator<T>): Iterator<T> {
        override fun next() = iterator.next()
        override fun hasNext() = iterator.hasNext()
    }
    private class ListIter<T>(val iterator: ListIterator<T>): ListIterator<T> {
        override fun next() = iterator.next()
        override fun hasNext() = iterator.hasNext()
        override fun hasPrevious() = iterator.hasPrevious()
        override fun previous() = iterator.previous()
        override fun nextIndex() = iterator.nextIndex()
        override fun previousIndex() = iterator.previousIndex()
    }
}