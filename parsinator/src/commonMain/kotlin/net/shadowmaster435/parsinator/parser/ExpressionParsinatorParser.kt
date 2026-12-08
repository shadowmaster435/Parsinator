package net.shadowmaster435.parsinator.parser

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.ParsinatorErrorType

class ExpressionParsinatorParser(
    optional: Boolean,
    excludeFromChains: Boolean,
    private val shouldParseFunc: Parsinator.() -> Boolean,
    val groupStartParser: AbstractParsinatorParser,
    val groupEndParser: AbstractParsinatorParser,
    val unaryLeftParser: AbstractParsinatorParser,
    val unaryRightParser: AbstractParsinatorParser,
    val binaryParser: AbstractParsinatorParser,
    val valueParser: AbstractParsinatorParser,
    val identifierParser: AbstractParsinatorParser,
    val terminatorParser: AbstractParsinatorParser,
) : AbstractParsinatorParser(optional, excludeFromChains) {
    private var started = false

    var currentPrecedence = 0; private set
    var state: State = State.EXPRESSION_START; private set
    var lastState = State.EXPRESSION_START; private set



    fun updatePrecedence(value: Int) {
        currentPrecedence = value
    }

    override fun shouldParse(parsinator: Parsinator) = parsinator.shouldParseFunc()

    override fun parse(parsinator: Parsinator): ParsinatorErrorType? {
        currentPrecedence = 0
        state = State.EXPRESSION_START
        lastState = State.EXPRESSION_START
        var start = parsinator.index
        var depth = 0
        started = true
        var current = tryAllParsers(start, parsinator)
        while (current.third != State.FAIL && current.third != State.TERMINATED) {
            start = parsinator.index
            current = tryAllParsers(start, parsinator)
            when(current.third) {
                State.AFTER_GROUP_START -> depth++
                State.AFTER_GROUP_END -> {
                    depth--
                    if (depth < 0) return ParsinatorErrorType.EXPRESSION_NEGATIVE_GROUP_DEPTH
                }
                else -> {}
            }
        }


        started = false
        return ParsinatorErrorType.EXPRESSION_FAIL
    }

    private fun tryAllParsers(start: Int, parsinator: Parsinator): Triple<ParsinatorErrorType?, Any?, State> {
        fun attempt(parser: AbstractParsinatorParser) = parser.parse(parsinator)
        attempt(groupStartParser) ?: return Triple(null, groupStartParser.storage, State.AFTER_GROUP_START)
        parsinator.goto(start)
        attempt(groupEndParser) ?: return Triple(null, groupStartParser.storage, State.AFTER_GROUP_END)
        parsinator.goto(start)
        attempt(unaryLeftParser) ?: return Triple(null, groupStartParser.storage, State.AFTER_UNARY_LEFT)
        parsinator.goto(start)
        attempt(unaryRightParser) ?: return Triple(null, groupStartParser.storage, State.AFTER_UNARY_RIGHT)
        parsinator.goto(start)
        attempt(binaryParser) ?: return Triple(null, groupStartParser.storage, State.AFTER_BINARY)
        parsinator.goto(start)
        attempt(identifierParser) ?: return Triple(null, groupStartParser.storage, State.AFTER_IDENTIFIER)
        parsinator.goto(start)
        attempt(valueParser) ?: return Triple(null, groupStartParser.storage, State.AFTER_VALUE)
        parsinator.goto(start)
        attempt(terminatorParser) ?: return Triple(null, groupStartParser.storage, State.TERMINATED)
        parsinator.goto(start)
        return Triple(ParsinatorErrorType.EXPRESSION_FAIL, null, State.FAIL)
    }


    enum class State(vararg val transitionPerms: StatePermissions) {
        EXPRESSION_START(
            StatePermissions.VALUE,
            StatePermissions.GROUP_START,
            StatePermissions.IDENTIFIER,
            StatePermissions.UNARY_LEFT
        ),
        AFTER_BINARY(
            StatePermissions.VALUE,
            StatePermissions.GROUP_START,
            StatePermissions.IDENTIFIER,
            StatePermissions.UNARY_LEFT
        ),
        AFTER_GROUP_START(
            StatePermissions.VALUE,
            StatePermissions.GROUP_START,
            StatePermissions.IDENTIFIER,
            StatePermissions.UNARY_LEFT
        ),
        AFTER_GROUP_END(
            StatePermissions.BINARY,
            StatePermissions.UNARY_RIGHT,
            StatePermissions.GROUP_END,
        ),
        AFTER_VALUE(
            StatePermissions.UNARY_RIGHT,
            StatePermissions.BINARY,
            StatePermissions.GROUP_END,
        ),
        AFTER_UNARY_LEFT(
            StatePermissions.GROUP_START,
            StatePermissions.VALUE,
            StatePermissions.IDENTIFIER,
        ),
        AFTER_UNARY_RIGHT(
            StatePermissions.GROUP_START,
            StatePermissions.VALUE,
            StatePermissions.BINARY,
            StatePermissions.IDENTIFIER,
            StatePermissions.GROUP_END,
        ),
        AFTER_IDENTIFIER(StatePermissions.GROUP_START),
        TERMINATED,
        FAIL;
        private fun Parsinator.checkState() {

        }

    }
    enum class StatePermissions {
        VALUE,
        UNARY_LEFT,
        UNARY_RIGHT,
        BINARY,
        GROUP_END,
        GROUP_START,
        TERMINATION,
        FAIL,
        IDENTIFIER;
    }
}