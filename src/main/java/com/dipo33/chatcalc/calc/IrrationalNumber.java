package com.dipo33.chatcalc.calc;

import ch.obermuhlner.math.big.BigDecimalMath;
import com.dipo33.chatcalc.calc.exception.CalcException;
import com.dipo33.chatcalc.util.Lang;
import com.dipo33.chatcalc.util.NumberFormatting;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

public class IrrationalNumber implements NumberValue {

    private static final MathContext CONTEXT = new MathContext(100, RoundingMode.HALF_UP);

    private final BigDecimal value;

    public IrrationalNumber(final BigDecimal value) {
        this.value = value;
    }

    @Override
    public NumberValue add(final NumberValue other) {
        return new IrrationalNumber(value.add(other.asBigDecimal()));
    }

    @Override
    public NumberValue subtract(final NumberValue other) {
        return new IrrationalNumber(value.subtract(other.asBigDecimal()));
    }

    @Override
    public NumberValue multiply(final NumberValue other) {
        return new IrrationalNumber(value.multiply(other.asBigDecimal()));
    }

    @Override
    public NumberValue divide(final NumberValue other) {
        BigDecimal divisor = other.asBigDecimal();
        if (divisor.signum() == 0) {
            throw new CalcException("chatcalc.error.divisionByZero");
        }

        return new IrrationalNumber(value.divide(divisor, 100, RoundingMode.HALF_UP));
    }

    @Override
    public NumberValue modulo(final NumberValue other) {
        var repeats = this.divide(other)
            .floor();
        return this.subtract(repeats.multiply(other));
    }

    @Override
    public NumberValue power(final NumberValue other) {
        return new IrrationalNumber(BigDecimalMath.pow(value, other.asBigDecimal(), CONTEXT));
    }

    @Override
    public NumberValue abs() {
        return new IrrationalNumber(value.abs());
    }

    @Override
    public NumberValue signum() {
        var comparison = value.compareTo(BigDecimal.ZERO);
        return new RationalNumber(BigInteger.valueOf(comparison), BigInteger.ONE);
    }

    @Override
    public NumberValue sqrt() {
        return power(new RationalNumber(1, 2));
    }

    @Override
    public RationalNumber floor() {
        return new RationalNumber(value.setScale(0, RoundingMode.FLOOR)
            .toBigInteger(), BigInteger.ONE);
    }

    @Override
    public NumberValue ceil() {
        return new RationalNumber(value.setScale(0, RoundingMode.CEILING)
            .toBigInteger(), BigInteger.ONE);
    }

    @Override
    public NumberValue round(final NumberValue precision) {
        if (!precision.isInteger()) {
            throw new CalcException("chatcalc.error.roundPrecisionNotInteger");
        }

        int scale = precision.asInteger()
            .intValueExact();
        if (scale < 0) {
            throw new CalcException("chatcalc.error.roundPrecisionNegative");
        }

        BigDecimal rounded = value.setScale(scale, RoundingMode.HALF_UP);
        return new RationalNumber(rounded.movePointRight(scale)
            .toBigInteger(), BigInteger.TEN.pow(scale));
    }

    @Override
    public NumberValue fact() {
        if (!isInteger()) {
            throw new CalcException("chatcalc.error.factorialNotInteger");
        }

        return asRational().fact();
    }

    @Override
    public boolean isInteger() {
        return this.value.stripTrailingZeros()
            .scale() <= 0;
    }

    @Override
    public BigInteger asInteger() {
        return value.toBigInteger();
    }

    @Override
    public String toString() {
        return value.toPlainString();
    }

    @Override
    public String asFractionString() {
        return Lang.get("chatcalc.fraction.irrational");
    }

    @Override
    public String asDecimalString(final int maxDecimalPlaces) {
        String plain = value.round(new MathContext(maxDecimalPlaces, RoundingMode.DOWN))
            .toPlainString();
        int dot = plain.indexOf('.');
        if (dot < 0) {
            return NumberFormatting.group(plain);
        }

        return NumberFormatting.group(plain.substring(0, dot)) + plain.substring(dot);
    }

    @Override
    public NumberValue displayRound() {
        return new IrrationalNumber(value.setScale(44, RoundingMode.DOWN)
            .stripTrailingZeros());
    }

    @Override
    public BigDecimal asBigDecimal() {
        return value;
    }

    public RationalNumber asRational() {
        return new RationalNumber(asInteger(), BigInteger.ONE);
    }
}
