package com.dipo33.chatcalc;

import com.dipo33.chatcalc.calc.Calculator;
import com.dipo33.chatcalc.calc.NumberValue;
import com.dipo33.chatcalc.calc.exception.CalcException;
import com.dipo33.chatcalc.display.ResultFormatter;
import com.dipo33.chatcalc.util.Lang;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

/**
 * Builds the chat lines shown for a calculation. The result is returned as components so both the
 * client command and the {@code =} chat shortcut can reuse the exact same output.
 */
public final class ChatCalcService {

    /** Above this many seconds the time representation stops being useful, so it is skipped. */
    private static final BigInteger MAX_DURATION_SECONDS = BigInteger.valueOf(630720000000L);

    private ChatCalcService() {}

    /**
     * Evaluates an expression and returns the chat lines to display.
     *
     * @param expression expression typed after {@code /calc} or the trigger prefix
     * @return chat lines to display, never {@code null}
     */
    public static List<IChatComponent> calculate(String expression) {
        String trimmed = expression == null ? "" : expression.trim();
        List<IChatComponent> lines = new ArrayList<>();

        if (trimmed.isEmpty()) {
            lines.add(text("chatcalc.chat.hint", Config.getTriggerPrefix(), Config.getTriggerPrefix() + "1+1"));
            return lines;
        }

        lines.add(text("chatcalc.chat.separator"));
        lines.add(text("chatcalc.chat.formula", trimmed));

        try {
            appendResult(lines, Calculator.evaluate(trimmed));
        } catch (CalcException e) {
            lines.add(text("chatcalc.chat.error", e.getLocalizedMessage()));
        } catch (NumberFormatException e) {
            lines.add(text("chatcalc.chat.error", Lang.get("chatcalc.error.invalidNumber")));
        } catch (ArithmeticException e) {
            lines.add(text("chatcalc.chat.error", Lang.format("chatcalc.error.arithmetic", describe(e))));
        } catch (RuntimeException e) {
            lines.add(text("chatcalc.chat.error", describe(e)));
        }

        return lines;
    }

    /**
     * Sends the result of an expression to a command sender (used by {@code /calc}).
     */
    public static void send(ICommandSender sender, String expression) {
        for (IChatComponent line : calculate(expression)) {
            sender.addChatMessage(line);
        }
    }

    private static void appendResult(List<IChatComponent> lines, NumberValue result) {
        if (!result.isInteger()) {
            lines.add(text("chatcalc.chat.fraction", result.asFractionString()));
        }
        lines.add(text("chatcalc.chat.decimal", result.asDecimalString(Config.decimalPlaces)));

        BigInteger integer = result.asInteger();
        if (!result.isInteger() || integer.signum() <= 0) {
            return;
        }

        if (Config.showStacks) {
            lines.add(text("chatcalc.chat.stacks", ResultFormatter.stacks(result)));
        }
        if (Config.showFluid) {
            lines.add(text("chatcalc.chat.fluid", ResultFormatter.fluid(result)));
        }
        if (Config.showDuration && integer.compareTo(MAX_DURATION_SECONDS) <= 0) {
            lines.add(text("chatcalc.chat.duration", ResultFormatter.duration(result)));
            if (Config.showTicks) {
                lines.add(text("chatcalc.chat.ticks", ResultFormatter.ticks(result)));
            }
        }
    }

    private static IChatComponent text(String key, Object... args) {
        return new ChatComponentText(Lang.format(key, args));
    }

    private static String describe(Throwable throwable) {
        String message = throwable.getMessage();
        return message == null ? throwable.getClass()
            .getSimpleName() : message;
    }
}
