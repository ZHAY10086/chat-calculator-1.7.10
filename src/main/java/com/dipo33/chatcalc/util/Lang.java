package com.dipo33.chatcalc.util;

import net.minecraft.util.StatCollector;

/**
 * Thin wrapper around Minecraft's localization so that every player facing string can live in the
 * {@code assets/dipochatcalc/lang/*.lang} files instead of being hard coded in Java.
 */
public final class Lang {

    private Lang() {}

    /**
     * Translates a key without arguments.
     *
     * @param key translation key
     * @return the localized text, or the key itself when no translation is available
     */
    public static String get(String key) {
        return StatCollector.translateToLocal(key);
    }

    /**
     * Translates a key and substitutes {@code %s} placeholders.
     *
     * @param key  translation key
     * @param args values for the placeholders
     * @return the localized and formatted text
     */
    public static String format(String key, Object... args) {
        if (args == null || args.length == 0) {
            return get(key);
        }

        return StatCollector.translateToLocalFormatted(key, args);
    }
}
