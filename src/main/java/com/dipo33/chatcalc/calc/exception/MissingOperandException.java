package com.dipo33.chatcalc.calc.exception;

/**
 * Thrown when an operator or a function is missing one of its operands, e.g. {@code 1 +} or
 * {@code sqrt}.
 */
public class MissingOperandException extends CalcException {

    private static final long serialVersionUID = 1L;

    public MissingOperandException() {
        super("chatcalc.error.missingOperand");
    }
}
