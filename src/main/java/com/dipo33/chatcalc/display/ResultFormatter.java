package com.dipo33.chatcalc.display;

import com.dipo33.chatcalc.calc.NumberValue;
import com.dipo33.chatcalc.util.Lang;
import com.dipo33.chatcalc.util.NumberFormatting;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Turns a numeric result into the human readable Minecraft oriented representations (item stacks,
 * fluid amounts, real time and game ticks). All labels and units come from the language files.
 */
public final class ResultFormatter {

    private static final BigInteger STACK_SIZE = BigInteger.valueOf(64);
    private static final BigInteger FLUID_PER_BUCKET = BigInteger.valueOf(144);
    private static final BigInteger TICKS_PER_SECOND = BigInteger.valueOf(20);
    private static final BigInteger SECONDS_PER_MINUTE = BigInteger.valueOf(60);
    private static final BigInteger MINUTES_PER_HOUR = BigInteger.valueOf(60);
    private static final BigInteger HOURS_PER_DAY = BigInteger.valueOf(24);
    private static final BigInteger DAYS_PER_YEAR = BigInteger.valueOf(365);

    private ResultFormatter() {}

    public static String stacks(NumberValue value) {
        BigInteger amount = value.asInteger();
        BigInteger stacks = amount.divide(STACK_SIZE);
        BigInteger leftover = amount.mod(STACK_SIZE);

        return Lang.format("chatcalc.format.stacks", NumberFormatting.group(stacks), NumberFormatting.group(leftover));
    }

    public static String fluid(NumberValue value) {
        BigInteger amount = value.asInteger();
        BigInteger buckets = amount.divide(FLUID_PER_BUCKET);
        BigInteger leftover = amount.mod(FLUID_PER_BUCKET);

        return Lang.format("chatcalc.format.fluid", NumberFormatting.group(buckets), NumberFormatting.group(leftover));
    }

    /**
     * Formats a number of seconds as years/days/hours/minutes/seconds.
     */
    public static String duration(NumberValue value) {
        return durationFromSeconds(value.asInteger());
    }

    static String durationFromSeconds(BigInteger totalSeconds) {
        BigInteger remaining = totalSeconds;
        BigInteger seconds = remaining.mod(SECONDS_PER_MINUTE);
        remaining = remaining.divide(SECONDS_PER_MINUTE);

        BigInteger minutes = remaining.mod(MINUTES_PER_HOUR);
        remaining = remaining.divide(MINUTES_PER_HOUR);

        BigInteger hours = remaining.mod(HOURS_PER_DAY);
        remaining = remaining.divide(HOURS_PER_DAY);

        BigInteger days = remaining.mod(DAYS_PER_YEAR);
        BigInteger years = remaining.divide(DAYS_PER_YEAR);

        List<String> parts = new ArrayList<>();
        addPart(parts, "chatcalc.unit.years", years);
        addPart(parts, "chatcalc.unit.days", days);
        addPart(parts, "chatcalc.unit.hours", hours);
        addPart(parts, "chatcalc.unit.minutes", minutes);
        addPart(parts, "chatcalc.unit.seconds", seconds);

        if (parts.isEmpty()) {
            return Lang.format("chatcalc.unit.seconds", BigInteger.ZERO);
        }

        return join(parts);
    }

    /**
     * Formats a number of game ticks, splitting it into seconds and leftover ticks.
     */
    public static String ticks(NumberValue value) {
        BigInteger totalTicks = value.asInteger();
        BigInteger ticks = totalTicks.mod(TICKS_PER_SECOND);
        BigInteger seconds = totalTicks.divide(TICKS_PER_SECOND);

        String tickText = Lang.format("chatcalc.unit.ticks", NumberFormatting.group(ticks));
        if (seconds.signum() == 0) {
            return tickText;
        }

        String duration = durationFromSeconds(seconds);
        if (ticks.signum() == 0) {
            return duration;
        }

        return duration + Lang.get("chatcalc.format.listSeparator") + tickText;
    }

    private static void addPart(List<String> parts, String unitKey, BigInteger amount) {
        if (amount.signum() > 0) {
            parts.add(Lang.format(unitKey, NumberFormatting.group(amount)));
        }
    }

    private static String join(List<String> parts) {
        String separator = Lang.get("chatcalc.format.listSeparator");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) {
                builder.append(separator);
            }
            builder.append(part);
        }

        return builder.toString();
    }
}
