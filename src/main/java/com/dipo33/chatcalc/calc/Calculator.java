package com.dipo33.chatcalc.calc;

import com.dipo33.chatcalc.calc.element.IFormulaElement;
import com.dipo33.chatcalc.calc.exception.CalcException;

import java.util.List;

/**
 * Entry point of the calculator core: infix string in, {@link NumberValue} out.
 */
public final class Calculator {

    private Calculator() {}

    /**
     * Evaluates an expression such as {@code 5 + 4 * (3 - 1)}.
     *
     * @param expression infix expression
     * @return the rounded result
     * @throws CalcException when the expression cannot be evaluated
     */
    public static NumberValue evaluate(String expression) {
        if (expression == null || expression.trim()
            .isEmpty()) {
            throw new CalcException("chatcalc.error.emptyExpression");
        }

        List<IFormulaElement> elements = Parser.parse(expression);
        NumberValue result = ShuntingYard.evaluatePrefix(ShuntingYard.shuntingYard(elements));
        return result.displayRound();
    }

    /**
     * @return the result of the last successful calculation, or {@code null} when there is none
     */
    public static NumberValue getLastResult() {
        return ShuntingYard.lastResult;
    }
}
