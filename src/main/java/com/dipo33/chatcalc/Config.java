package com.dipo33.chatcalc;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

/**
 * Client side configuration. Loaded from {@code config/DipoChatCalc.cfg} and applied without a
 * restart through {@code /calc reload}.
 */
public final class Config {

    private static final String CATEGORY = "general";

    /** Evaluate chat messages that start with the trigger prefix instead of sending them. */
    public static boolean chatShortcutEnabled = true;

    /** Prefix that marks a chat message as an expression, also pre-filled by the calculator key. */
    public static String triggerPrefix = "=";

    /** Maximum number of decimal places shown for non-integer results. */
    public static int decimalPlaces = 44;

    public static boolean showStacks = true;
    public static boolean showFluid = true;
    public static boolean showDuration = true;
    public static boolean showTicks = true;

    private static Configuration configuration;

    private Config() {}

    public static void load(File file) {
        configuration = new Configuration(file);
        configuration.load();

        chatShortcutEnabled = configuration.getBoolean(
            "chatShortcut",
            CATEGORY,
            chatShortcutEnabled,
            "Evaluate chat messages that start with the trigger prefix locally and never send them to the server.");

        triggerPrefix = configuration.getString(
            "triggerPrefix",
            CATEGORY,
            triggerPrefix,
            "Prefix that marks a chat message as an expression. The calculator key pre-fills it, e.g. '=' turns '=1+1' into 2.");

        decimalPlaces = configuration.getInt(
            "decimalPlaces",
            CATEGORY,
            decimalPlaces,
            1,
            100,
            "Maximum number of decimal places shown for non-integer results.");

        showStacks = configuration.getBoolean(
            "showStacks",
            CATEGORY,
            showStacks,
            "Show the result as item stacks (64 per stack).");

        showFluid = configuration.getBoolean(
            "showFluid",
            CATEGORY,
            showFluid,
            "Show the result as fluid amounts (144 mB per bucket).");

        showDuration = configuration.getBoolean(
            "showDuration",
            CATEGORY,
            showDuration,
            "Show the result as real time (years, days, hours, minutes, seconds).");

        showTicks = configuration.getBoolean(
            "showTicks",
            CATEGORY,
            showTicks,
            "Show the result as Minecraft ticks (20 ticks per second).");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    public static void reload() {
        if (configuration != null) {
            load(configuration.getConfigFile());
        }
    }

    /**
     * @return the trigger prefix, trimmed, never {@code null}
     */
    public static String getTriggerPrefix() {
        return triggerPrefix == null ? "" : triggerPrefix.trim();
    }
}
