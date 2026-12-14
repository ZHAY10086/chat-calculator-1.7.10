package com.dipo33.chatcalc.calc;

import com.dipo33.chatcalc.calc.element.FormulaBracket;
import com.dipo33.chatcalc.calc.element.FormulaFunction;
import com.dipo33.chatcalc.calc.element.FormulaNumber;
import com.dipo33.chatcalc.calc.element.FormulaOperator;
import com.dipo33.chatcalc.calc.element.FormulaSeparator;
import com.dipo33.chatcalc.calc.element.IFormulaElement;
import com.dipo33.chatcalc.calc.exception.CalcException;

import java.util.ArrayList;
import java.util.List;

public class Parser {

    private Parser() {}

    /**
     * Turns an infix expression into a flat list of formula elements.
     *
     * @param formulaString expression typed by the player, e.g. {@code 5+4*(3-1)}
     * @return the parsed elements
     * @throws CalcException when the expression contains an illegal character or uses {@code $}
     *                       before any calculation has been made
     */
    public static List<IFormulaElement> parse(String formulaString) {
        formulaString = formulaString == null ? "" : formulaString.replaceAll("\\s+", "");
        if (formulaString.isEmpty()) {
            throw new CalcException("chatcalc.error.emptyExpression");
        }

        List<IFormulaElement> elements = new ArrayList<>();

        int i = 0;
        while (i < formulaString.length()) {
            char c = formulaString.charAt(i);
            if (isNumber(c)) {
                int begin = i;
                while (i + 1 < formulaString.length() && isNumber(formulaString.charAt(i + 1))) {
                    ++i;
                }

                String number = formulaString.substring(begin, i + 1);
                elements.add(new FormulaNumber(RationalNumber.fromString(number)));
            } else if (isFunction(c)) {
                int begin = i;
                while (i + 1 < formulaString.length() && isFunction(formulaString.charAt(i + 1))) {
                    ++i;
                }

                String fun = formulaString.substring(begin, i + 1);
                elements.add(FormulaFunction.from(fun));
            } else {
                switch (c) {
                    case '+':
                        elements.add(new FormulaOperator(FormulaOperator.OperatorType.ADDITION));
                        break;
                    case '-':
                        if (i == 0 || formulaString.charAt(i - 1) == '(') {
                            elements.add(new FormulaOperator(FormulaOperator.OperatorType.NEGATION));
                        } else {
                            elements.add(new FormulaOperator(FormulaOperator.OperatorType.SUBTRACTION));
                        }
                        break;
                    case '*':
                        elements.add(new FormulaOperator(FormulaOperator.OperatorType.MULTIPLICATION));
                        break;
                    case '/':
                        elements.add(new FormulaOperator(FormulaOperator.OperatorType.DIVISION));
                        break;
                    case '%':
                        elements.add(new FormulaOperator(FormulaOperator.OperatorType.MODULO));
                        break;
                    case '^':
                        elements.add(new FormulaOperator(FormulaOperator.OperatorType.POWER));
                        break;
                    case '(':
                        elements.add(new FormulaBracket(true));
                        break;
                    case ')':
                        elements.add(new FormulaBracket(false));
                        break;
                    case '$':
                        if (ShuntingYard.lastResult == null) {
                            throw new CalcException("chatcalc.error.noPreviousResult");
                        }
                        elements.add(new FormulaNumber(ShuntingYard.lastResult));
                        break;
                    case ',':
                        elements.add(new FormulaSeparator());
                        break;
                    default:
                        throw new CalcException("chatcalc.error.illegalCharacter", String.valueOf(c));
                }
            }

            ++i;
        }

        return elements;
    }

    private static boolean isNumber(char c) {
        return Character.isDigit(c) || c == '.';
    }

    private static boolean isFunction(char c) {
        return Character.isAlphabetic(c);
    }
}
