package net.shadowmaster435.parsinator.parser

import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.dsl.BuiltExpressionParser
import net.shadowmaster435.parsinator.dsl.Marker
import net.shadowmaster435.parsinator.dsl.ParsinatorBuilder
import net.shadowmaster435.parsinator.util.ParsinatorErrorType
import net.shadowmaster435.parsinator.util.nested.MutableNestedList
import kotlin.jvm.JvmSynthetic

@Marker
class ExpressionParsinatorParser internal constructor(
    optional: Boolean,
    excludeFromChains: Boolean,
) : AbstractParsinatorParser(optional, excludeFromChains) {
    @JvmSynthetic
    internal var parent: ParsinatorBuilder? = null
    private var finished = false

    private var started = false
    private val expression = MutableNestedList<Any?>()
    var currentPrecedence = 0; private set
    var state: State = State.EXPRESSION_START; private set
    var lastState = State.EXPRESSION_START; private set

    @JvmSynthetic internal lateinit var built: BuiltExpressionParser

    private val groupStartParser by lazy { built.groupStartParser }
    private val groupEndParser by lazy { built.groupEndParser }
    private val separatorParser by lazy { built.separatorParser }
    private val unaryLeftParser by lazy { built.unaryLeftParser }
    private val unaryRightParser by lazy { built.unaryRightParser }
    private val binaryParser by lazy { built.binaryParser }
    private val valueParser by lazy { built.valueParser }
    private val identifierParser by lazy { built.identifierParser }
    private val terminateIf by lazy { built.terminateIf }

    fun updatePrecedence(new: Int) {
        if (new < 0) throw IllegalArgumentException("Precedence cannot be negative")
        if (new < currentPrecedence)
            if (expression.depth == 0) expression.increaseDepthOf(0, expression.currentSize)
            else expression.decreaseDepth()
        if (new > currentPrecedence) expression.increaseDepth()
        currentPrecedence = new
    }

    override fun shouldParse(parsinator: Parsinator) = true

    override fun parse(parsinator: Parsinator): ParsinatorErrorType? {
        storage = null
        expression.clearAll()
        currentPrecedence = 0
        state = State.EXPRESSION_START
        lastState = State.EXPRESSION_START
        var start = parsinator.index
        val realStart = parsinator.index
        var depth = 0
        started = true
        var first = true
        var current = tryAllParsers(start, parsinator)
        while (current.third != State.FAIL) {
            start = parsinator.index
            if (!first) current = tryAllParsers(start, parsinator)
            first = false
            when(current.third) {
                State.AFTER_GROUP_START -> {
                    depth++
                    expression.increaseDepth()
                }
                State.AFTER_GROUP_END -> {
                    depth--
                    if (depth < 0 || expression.depth == 0) return ParsinatorErrorType.EXPRESSION_NEGATIVE_GROUP_DEPTH
                    else expression.decreaseDepth()
                }
                State.AFTER_SEPARATOR -> {
                    expression.decreaseDepth()
                    expression.increaseDepth()
                }
                else -> expression.add(
                    current.second
                )
            }
            if (parsinator.eof || terminateIf(parsinator)) {
                storage = expression.immutable()
                finish(parsinator.string, start..parsinator.index)
                storage = construct(parsinator)
                return null
            }
        }
        relock(parsinator) {
            parsinator.goto(realStart)
        }
        started = false
        return ParsinatorErrorType.EXPRESSION_FAIL
    }

    fun build(
        groupStartParser: @Marker ParsinatorBuilder.() -> Unit,
        groupEndParser: @Marker ParsinatorBuilder.() -> Unit,
        separatorParser: @Marker ParsinatorBuilder.() -> Unit,
        unaryLeftParser: @Marker ParsinatorBuilder.() -> Unit,
        unaryRightParser: @Marker ParsinatorBuilder.() -> Unit,
        binaryParser: @Marker ParsinatorBuilder.() -> Unit,
        valueParser: @Marker ParsinatorBuilder.() -> Unit,
        identifierParser: @Marker ParsinatorBuilder.() -> Unit,
        terminateIf: ExpressionParsinatorParser.(Parsinator) -> Boolean
    ): BuiltExpressionParser {
        if (finished) throw IllegalStateException("finish statement may only be defined onece")
        finished = true
        fun build(parser: ParsinatorBuilder.() -> Unit): AbstractParsinatorParser {
            val builder = ParsinatorBuilder(false)
            builder.parser()
            val root = builder.getRoot() ?: throw IllegalArgumentException("Block must contain 1 parser")
            parent!!.entries().addAll(builder.entries())
            parent!!.handlerEntries().addAll(builder.handlerEntries())
            return root.parser
        }
        return BuiltExpressionParser(
            build(groupStartParser),
            build(groupEndParser),
            build(separatorParser),
            build(unaryLeftParser),
            build(unaryRightParser),
            build(binaryParser),
            build(valueParser),
            build(identifierParser),
            terminateIf
        )
    }

    private fun tryAllParsers(start: Int, parsinator: Parsinator): Triple<ParsinatorErrorType?, Any?, State> {
        fun attempt(parser: AbstractParsinatorParser, state: State): ParsinatorErrorType? {
            lastState = this.state
            this.state = state
            if (!state.validState()) return ParsinatorErrorType.EXPRESSION_FAIL
            parsinator.locked = false
            val errorType = parser.parse(parsinator)
            parsinator.locked = false
            return errorType
        }
        attempt(groupStartParser, State.AFTER_GROUP_START) ?: return Triple(null, groupStartParser.storage, State.AFTER_GROUP_START)
        parsinator.goto(start)
        attempt(groupEndParser, State.AFTER_GROUP_END) ?: return Triple(null, groupEndParser.storage, State.AFTER_GROUP_END)
        parsinator.goto(start)
        attempt(separatorParser, State.AFTER_SEPARATOR) ?: return Triple(null, separatorParser.storage, State.AFTER_SEPARATOR)
        parsinator.goto(start)
        attempt(unaryLeftParser, State.AFTER_UNARY_LEFT) ?: return Triple(null, unaryLeftParser.storage, State.AFTER_UNARY_LEFT)
        parsinator.goto(start)
        attempt(unaryRightParser, State.AFTER_UNARY_RIGHT) ?: return Triple(null, unaryRightParser.storage, State.AFTER_UNARY_RIGHT)
        parsinator.goto(start)
        attempt(binaryParser, State.AFTER_BINARY) ?: return Triple(null, binaryParser.storage, State.AFTER_BINARY)
        parsinator.goto(start)
        attempt(valueParser, State.AFTER_VALUE) ?:
            return Triple(null, valueParser.storage, State.AFTER_VALUE)
        parsinator.goto(start)
//        attempt(identifierParser, State.AFTER_IDENTIFIER) ?: return Triple(null, identifierParser.storage, State.AFTER_IDENTIFIER)
//        parsinator.goto(start)

        parsinator.locked = true
        return Triple(ParsinatorErrorType.EXPRESSION_FAIL, null, State.FAIL)
    }

    private fun State.validState(): Boolean {
        transitionPerms.forEach {
            if (state.transitionPerms.contains(it)) return true
        }
        return false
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
            StatePermissions.SEPARATOR
        ),
        AFTER_SEPARATOR(
            StatePermissions.VALUE,
            StatePermissions.GROUP_START,
            StatePermissions.IDENTIFIER,
            StatePermissions.UNARY_LEFT
        ),
        AFTER_VALUE(
            StatePermissions.UNARY_RIGHT,
            StatePermissions.BINARY,
            StatePermissions.GROUP_END,
            StatePermissions.SEPARATOR,
        ),
        AFTER_UNARY_LEFT(
            StatePermissions.GROUP_START,
            StatePermissions.VALUE,
            StatePermissions.IDENTIFIER,
        ),
        AFTER_UNARY_RIGHT(
            StatePermissions.BINARY,
            StatePermissions.GROUP_END,
            StatePermissions.SEPARATOR,
        ),
        AFTER_IDENTIFIER(
            StatePermissions.UNARY_RIGHT,
            StatePermissions.BINARY,
            StatePermissions.GROUP_END,
            StatePermissions.SEPARATOR,
        ),
        FAIL;
    }
    enum class StatePermissions {
        VALUE,
        UNARY_LEFT,
        UNARY_RIGHT,
        SEPARATOR,
        BINARY,
        GROUP_END,
        GROUP_START,
        IDENTIFIER;
    }
}