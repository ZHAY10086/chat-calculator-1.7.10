package com.dipo33.chatcalc.calc.exception;

import com.dipo33.chatcalc.util.Lang;

/**
 * RuntimeException that carries a localization key instead of a hard coded English message.
 * <p>
 * The key is only translated when the message is actually shown to a player, so the calculator
 * core stays usable in plain unit tests where Minecraft's language manager is not initialized.
 */
public class CalcException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String translationKey;
    private final transient Object[] translationArgs;

    public CalcException(String translationKey, Object... translationArgs) {
        super(translationKey);
        this.translationKey = translationKey;
        this.translationArgs = translationArgs;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    @Override
    public String getLocalizedMessage() {
        return Lang.format(translationKey, translationArgs);
    }
}
