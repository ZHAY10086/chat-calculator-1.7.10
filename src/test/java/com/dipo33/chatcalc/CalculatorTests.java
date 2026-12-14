package com.dipo33.chatcalc;

import com.dipo33.chatcalc.calc.Calculator;
import com.dipo33.chatcalc.calc.NumberValue;
import com.dipo33.chatcalc.calc.exception.CalcException;
import com.dipo33.chatcalc.calc.exception.MissingOperandException;
import com.dipo33.chatcalc.util.NumberFormatting;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CalculatorTests {

    @Test
    @DisplayName("Operator precedence is respected")
    public void operatorPrecedence() {
        assertEquals(new BigInteger("13"), Calculator.evaluate("5+4*(3-1)")
            .asInteger());
    }

    @Test
    @DisplayName("Power binds tighter than multiplication")
    public void powerPrecedence() {
        assertEquals(new BigInteger("1024"), Calculator.evaluate("2^10")
            .asInteger());
    }

    @Test
    @DisplayName("Negation is applied before the power")
    public void negationPrecedence() {
        assertEquals(new BigInteger("-2401"), Calculator.evaluate("-7^4*(1-2)")
            .asInteger());
    }

    @Test
    @DisplayName("Fractional results keep their fraction")
    public void fractionalResult() {
        NumberValue result = Calculator.evaluate("7/2");
        assertEquals("7/2", result.asFractionString());
        assertEquals("3.5", result.asDecimalString(44));
    }

    @Test
    @DisplayName("Thousand separators are added to the integer part")
    public void thousandSeparators() {
        assertEquals("1,234,567", Calculator.evaluate("1234567")
            .asDecimalString(44));
        assertEquals("-1,234", NumberFormatting.group("-1234"));
    }

    @Test
    @DisplayName("The previous result is available through '$'")
    public void previousResult() {
        Calculator.evaluate("2+3");
        assertEquals(new BigInteger("10"), Calculator.evaluate("$*2")
            .asInteger());
    }

    @Test
    @DisplayName("Division by zero is reported as a calculator error")
    public void divisionByZero() {
        assertThrows(CalcException.class, () -> Calculator.evaluate("1/0"));
    }

    @Test
    @DisplayName("Dangling operators report a missing operand")
    public void missingOperand() {
        assertThrows(MissingOperandException.class, () -> Calculator.evaluate("1+"));
    }

    @Test
    @DisplayName("Leftover operands are rejected instead of silently ignored")
    public void unexpectedTokens() {
        assertThrows(CalcException.class, () -> Calculator.evaluate("1(2)"));
    }

    @Test
    @DisplayName("Empty input is rejected")
    public void emptyInput() {
        assertThrows(CalcException.class, () -> Calculator.evaluate("   "));
    }

    @Test
    @DisplayName("Unbalanced brackets are rejected")
    public void unbalancedBrackets() {
        assertThrows(CalcException.class, () -> Calculator.evaluate("(1+2"));
        assertThrows(CalcException.class, () -> Calculator.evaluate("1+2)"));
    }

    @Test
    @DisplayName("Functions evaluate their operands")
    public void functions() {
        assertEquals(new BigInteger("4"), Calculator.evaluate("sqrt(16)")
            .asInteger());
        assertEquals(new BigInteger("120"), Calculator.evaluate("fact(5)")
            .asInteger());
        assertEquals(new BigInteger("3"), Calculator.evaluate("floor(10/3)")
            .asInteger());
        assertEquals(new BigInteger("16"), Calculator.evaluate("root(256, 2)")
            .asInteger());
    }

    @Test
    @DisplayName("Unknown functions are rejected")
    public void unknownFunction() {
        assertThrows(CalcException.class, () -> Calculator.evaluate("nope(1)"));
    }

    @Test
    @DisplayName("Rounding keeps the requested precision")
    public void rounding() {
        assertEquals("3.33", Calculator.evaluate("round(10/3, 2)")
            .asDecimalString(44));
        assertThrows(CalcException.class, () -> Calculator.evaluate("round(10/3, -1)"));
    }

    @Test
    @DisplayName("Rational results stay rational")
    public void rationalResults() {
        assertInstanceOf(
            com.dipo33.chatcalc.calc.RationalNumber.class,
            Calculator.evaluate("1/3"));
    }
}
