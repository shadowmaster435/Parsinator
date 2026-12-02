package net.shadowmaster435.parsinator.util

class ParsePointTree {
    private val tree = HashMap<String, Any>()
    private var stack = Stack<HashMap<String, Any>>()
    fun enter(name: String) {
        tree[name] = HashMap<String, Any>().apply {
            stack.push(this)
        }
    }
    fun leave(name: String) {

    }

}