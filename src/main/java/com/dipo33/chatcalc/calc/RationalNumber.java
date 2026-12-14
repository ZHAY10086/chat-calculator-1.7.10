package com.dipo33.chatcalc.calc;

import com.dipo33.chatcalc.calc.exception.CalcException;
import com.dipo33.chatcalc.util.NumberFormatting;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Objects;

public class RationalNumber implements NumberValue {

    /** Guard so a single expression cannot lock up the client with an astronomically large power. */
    private static final int MAX_EXPONENT = 512;

    private final BigInteger numerator;
    private final BigInteger denominator;

    public RationalNumber(int number) {
        this.numerator = BigInteger.valueOf(number);
        this.denominator = BigInteger.ONE;
    }

    public RationalNumber(BigInteger numerator, BigInteger denominator) {
        BigInteger simplifier = gcd(numerator, denominator);
        if (denominator.compareTo(BigInteger.ZERO) < 0) {
            simplifier = simplifier.negate();
        }
        this.numerator = numerator.divide(simplifier);
        this.denominator = denominator.divide(simplifier);
    }

    public RationalNumber(int numerator, int denominator) {
        this(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
    }

    public static RationalNumber fromString(String number) {
        if (!validate(number)) {
            throw new NumberFormatException("Invalid number format: " + number);
        }
        return new RationalNumber(parseNumerator(number), parseDenominator(number));
    }

    public RationalNumber add(RationalNumber other) {
        BigInteger newDenominator = lcm(denominator, other.denominator);
        BigInteger newNumerator = newDenominator.divide(denominator)
            .multiply(numerator)
            .add(newDenominator.divide(other.denominator)
                .multiply(other.numerator));

        return new RationalNumber(newNumerator, newDenominator);
    }

    @Override
    public NumberValue add(final NumberValue other) {
        if (other instanceof final RationalNumber that) {
            return this.add(that);
        }

        return this.asIrrational()
            .add(other);
    }

    public RationalNumber subtract(RationalNumber other) {
        BigInteger newDenominator = lcm(denominator, other.denominator);
        BigInteger newNumerator = newDenominator.divide(denominator)
            .multiply(numerator)
            .subtract(newDenominator.divide(other.denominator)
                .multiply(other.numerator));

        return new RationalNumber(newNumerator, newDenominator);
    }

    @Override
    public NumberValue subtract(final NumberValue other) {
        if (other instanceof final RationalNumber that) {
            return this.subtract(that);
        }

        return this.asIrrational()
            .subtract(other);
    }

    public RationalNumber multiply(RationalNumber other) {
        return new RationalNumber(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
    }

    @Override
    public NumberValue multiply(final NumberValue other) {
        if (other instanceof final RationalNumber that) {
            return this.multiply(that);
        }

        return this.asIrrational()
            .multiply(other);
    }

    public RationalNumber divide(RationalNumber other) {
        if (other.numerator.signum() == 0) {
            throw new CalcException("chatcalc.error.divisionByZero");
        }

        return multiply(new RationalNumber(other.denominator, other.numerator));
    }

    @Override
    public NumberValue divide(final NumberValue other) {
        if (other instanceof final RationalNumber that) {
            return this.divide(that);
        }

        return this.asIrrational()
            .divide(other);
    }

    public RationalNumber modulo(RationalNumber other) {
        var repeats = this.divide(other)
            .floor();
        return this.subtract(repeats.multiply(other));
    }

    @Override
    public NumberValue modulo(final NumberValue other) {
        if (other instanceof final RationalNumber that) {
            return this.modulo(that);
        }

        return this.asIrrational()
            .modulo(other);
    }

    public NumberValue power(RationalNumber other) {
        if (!other.isInteger()) {
            return asIrrational().power(other);
        }

        int pow = other.asInteger()
            .intValueExact();

        if (pow < 0) {
            if (numerator.signum() == 0) {
                throw new CalcException("chatcalc.error.divisionByZero");
            }
            return new RationalNumber(denominator, numerator).power(other.multiply(new RationalNumber(-1, 1)));
        }
        if (pow > MAX_EXPONENT) {
            throw new CalcException("chatcalc.error.exponentTooLarge", MAX_EXPONENT);
        }

        return new RationalNumber(numerator.pow(pow), denominator.pow(pow));
    }

    @Override
    public NumberValue power(final NumberValue other) {
        if (other instanceof final RationalNumber that) {
            return this.power(that);
        }

        return this.asIrrational()
            .power(other);
    }

    @Override
    public NumberValue abs() {
        return new RationalNumber(numerator.abs(), denominator.abs());
    }

    @Override
    public NumberValue signum() {
        var comparison = this.asBigDecimal()
            .compareTo(BigDecimal.ZERO);
        return new RationalNumber(BigInteger.valueOf(comparison), BigInteger.ONE);
    }

    @Override
    public NumberValue sqrt() {
        return power(new RationalNumber(1, 2));
    }

    @Override
    public RationalNumber floor() {
        return new RationalNumber(this.asBigDecimal()
            .setScale(0, RoundingMode.FLOOR)
            .toBigInteger(), BigInteger.ONE);
    }

    @Override
    public NumberValue ceil() {
        return new RationalNumber(this.asBigDecimal()
            .setScale(0, RoundingMode.CEILING)
            .toBigInteger(), BigInteger.ONE);
    }

    @Override
    public NumberValue round(final NumberValue precisionValue) {
        if (!precisionValue.isInteger()) {
            throw new CalcException("chatcalc.error.roundPrecisionNotInteger");
        }

        var precision = precisionValue.asInteger()
            .intValueExact();
        if (precision < 0) {
            throw new CalcException("chatcalc.error.roundPrecisionNegative");
        }

        var result = this.asBigDecimal()
            .setScale(precision, RoundingMode.HALF_UP);
        return new RationalNumber(result.movePointRight(precision)
            .toBigInteger(), BigInteger.TEN.pow(precision));
    }

    @Override
    public NumberValue fact() {
        if (!isInteger()) {
            throw new CalcException("chatcalc.error.factorialNotInteger");
        }

        var n = this.asInteger()
            .intValueExact();
        if (n < 0) {
            throw new CalcException("chatcalc.error.factorialNegative");
        }

        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }

        return new RationalNumber(result, BigInteger.ONE);
    }

    @Override
    public BigDecimal asBigDecimal() {
        return new BigDecimal(numerator).divide(new BigDecimal(denominator), 100, RoundingMode.HALF_UP);
    }

    public IrrationalNumber asIrrational() {
        return new IrrationalNumber(asBigDecimal());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RationalNumber that = (RationalNumber) o;
        return numerator.equals(that.numerator) && denominator.equals(that.denominator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numerator, denominator);
    }

    public BigInteger getNumerator() {
        return numerator;
    }

    public BigInteger getDenominator() {
        return denominator;
    }

    @Override
    public boolean isInteger() {
        return denominator.equals(BigInteger.ONE);
    }

    @Override
    public BigInteger asInteger() {
        return numerator.divide(denominator);
    }

    @Override
    public String toString() {
        return numerator + "/" + denominator;
    }

    @Override
    public String asFractionString() {
        return toString();
    }

    @Override
    public String asDecimalString(int maxDecimalPlaces) {
        BigDecimal decimalNumerator = new BigDecimal(numerator.toString());
        BigDecimal decimalDenominator = new BigDecimal(denominator.toString());

        String res = decimalNumerator.divide(decimalDenominator, maxDecimalPlaces, RoundingMode.DOWN)
            .toPlainString();
        res = res.contains(".") ? res.replaceAll("0*$", "")
            .replaceAll("\\.$", "") : res;
        if (res.contains(".")) {
            String intPart = res.substring(0, res.indexOf("."));
            res = NumberFormatting.group(intPart) + res.substring(res.indexOf("."));
        } else {
            res = NumberFormatting.group(res);
        }

        return res;
    }

    @Override
    public NumberValue displayRound() {
        return this;
    }

    private static BigInteger lcm(BigInteger a, BigInteger b) {
        return a.abs()
            .multiply(b.abs())
            .divide(gcd(a, b));
    }

    private static BigInteger gcd(BigInteger a, BigInteger b) {
        return recursiveGcd(a.abs(), b.abs());
    }

    private static BigInteger recursiveGcd(BigInteger a, BigInteger b) {
        return b.equals(BigInteger.ZERO) ? a : recursiveGcd(b, a.mod(b));
    }

    private static BigInteger parseNumerator(String num) {
        return new BigInteger(num.replaceAll("\\.", ""));
    }

    private static BigInteger parseDenominator(String num) {
        if (!num.contains(".")) {
            return BigInteger.ONE;
        }

        int decimalLength = num.length() - num.indexOf('.') - 1;
        return BigInteger.TEN.pow(decimalLength);
    }

    private static boolean validate(final String number) {
        return number.matches("^(-)?\\d+(\\.\\d+)?$");
    }
}
