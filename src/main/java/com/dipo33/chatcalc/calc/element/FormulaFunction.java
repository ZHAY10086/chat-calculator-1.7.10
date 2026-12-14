package com.dipo33.chatcalc.calc.element;

import com.dipo33.chatcalc.calc.NumberValue;
import com.dipo33.chatcalc.calc.RationalNumber;
import com.dipo33.chatcalc.calc.exception.CalcException;
import com.dipo33.chatcalc.calc.exception.MissingOperandException;

import java.util.Deque;
import java.util.Locale;

public class FormulaFunction implements IFormulaElement {

    private final FunctionType type;

    public FormulaFunction(final FunctionType type) {
        this.type = type;
    }

    public static FormulaFunction from(final String fun) {
        return switch (fun.toLowerCase(Locale.ROOT)) {
            case "abs" -> new FormulaFunction(FunctionType.ABSOLUTE_VALUE);
            case "sgn" -> new FormulaFunction(FunctionType.SIGN);
            case "sqrt" -> new FormulaFunction(FunctionType.SQUARE_ROOT);
            case "root" -> new FormulaFunction(FunctionType.ROOT);
            case "floor" -> new FormulaFunction(FunctionType.FLOOR);
            case "ceil" -> new FormulaFunction(FunctionType.CEIL);
            case "round" -> new FormulaFunction(FunctionType.ROUND);
            case "fact" -> new FormulaFunction(FunctionType.FACTORIAL);
            default -> throw new CalcException("chatcalc.error.unknownFunction", fun);
        };
    }

    public FunctionType getValue() {
        return type;
    }

    /**
     * Pops the arguments of this function from the evaluation stack.
     *
     * @param stack operand stack
     * @return the function result
     * @throws MissingOperandException when the stack does not hold enough operands
     */
    public NumberValue evaluate(Deque<NumberValue> stack) {
        return switch (getValue()) {
            case ABSOLUTE_VALUE -> pop(stack).abs();
            case SIGN -> pop(stack).signum();
            case SQUARE_ROOT -> pop(stack).sqrt();
            case ROOT -> {
                NumberValue root = pop(stack);
                NumberValue a = pop(stack);
                yield a.power(root.power(new RationalNumber(-1)));
            }
            case FLOOR -> pop(stack).floor();
            case CEIL -> pop(stack).ceil();
            case ROUND -> {
                NumberValue precision = pop(stack);
                NumberValue a = pop(stack);
                yield a.round(precision);
            }
            case FACTORIAL -> pop(stack).fact();
        };
    }

    private static NumberValue pop(Deque<NumberValue> stack) {
        if (stack.isEmpty()) {
            throw new MissingOperandException();
        }

        return stack.pop();
    }

    @Override
    public Type getType() {
        return Type.FUNCTION;
    }

    public enum FunctionType {
        ABSOLUTE_VALUE,
        SIGN,
        SQUARE_ROOT,
        ROOT,
        FLOOR,
        CEIL,
        ROUND,
        FACTORIAL
    }
}
