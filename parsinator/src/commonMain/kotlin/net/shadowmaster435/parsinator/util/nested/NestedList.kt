package net.shadowmaster435.parsinator.util.nested

@Suppress("unused")
class NestedList<T>(
    from: AbstractMutableNestedList<T>
): AbstractNestedList<T>() {
    override val rootList: List<Any?> = from.rootCopy()
}
