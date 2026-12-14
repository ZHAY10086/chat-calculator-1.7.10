package com.dipo33.chatcalc.calc.element;

public interface IFormulaElement {

    Type getType();

    enum Type {
        NUMBER,
        OPERATOR,
        FUNCTION,
        LEFT_BRACKET,
        RIGHT_BRACKET,
        /** Argument separator of a function call, e.g. the comma in {@code round(10/3, 2)}. */
        SEPARATOR
    }
}
