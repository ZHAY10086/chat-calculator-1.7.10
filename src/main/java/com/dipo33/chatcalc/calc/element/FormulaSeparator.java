package com.dipo33.chatcalc.calc.element;

import java.util.Objects;

/**
 * Separates the arguments of a function call. It never reaches the output queue: the shunting yard
 * uses it to flush the operators of the argument that was read so far.
 */
public class FormulaSeparator implements IFormulaElement {

    @Override
    public Type getType() {
        return Type.SEPARATOR;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof FormulaSeparator;
    }

    @Override
    public int hashCode() {
        return Objects.hash(Type.SEPARATOR);
    }
}
