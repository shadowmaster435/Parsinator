package net.shadowmaster435.parsinator.util.parse_tree

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.nested.AbstractNestedList

sealed class AbstractParseTree(protected val parsinator: Parsinator) {
    protected abstract val list: AbstractNestedList<Triple<String, Int, Any?>>



}