package net.shadowmaster435.parsinator.util.parse_tree

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.nested.AbstractNestedList

class ParseTree(parsinator: Parsinator, override val list: AbstractNestedList<Triple<String, Int, Any?>>) : AbstractParseTree(parsinator) {
}