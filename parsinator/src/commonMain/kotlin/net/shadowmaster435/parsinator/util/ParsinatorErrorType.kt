package net.shadowmaster435.parsinator.util

enum class ParsinatorErrorType(val message: String) {
    EOF("Reached end of file"),
    EXPRESSION_FAIL("Expression failed to parse"),
    EXPRESSION_NEGATIVE_GROUP_DEPTH("Group depth went below 0"),
    UNTIL_EOF("Until reached end of file"),
    CHAIN_FAIL("Invalid syntax for chain"),
    CHAIN_EOF("Chain reached end of file"),
    CHAIN_INCORRECT_LENGTH("Not enough entries for chain"),
    BRANCH_FAIL("No valid branch"),
    EMPTY_REPEAT("Repeat must contain at least one entry"),
    ILLEGAL_START_CHAR("Illegal start char"),
    EMPTY_NAME("Empty name"),
    INTENTIONAL("Caused by error parser"),
}