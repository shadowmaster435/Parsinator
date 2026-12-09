package net.shadowmaster435.parsinator.util.nested

@Suppress("unused")
class MutableNestedList<T> : AbstractMutableNestedList<T>() {
    override val rootList: MutableList<Any?> = MutableNestList(mutableListOf())

    fun immutable() = NestedList(this)
}
