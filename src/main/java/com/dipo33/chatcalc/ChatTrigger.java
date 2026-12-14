package com.dipo33.chatcalc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;

/**
 * Turns chat messages that start with the trigger prefix into local calculations. Such messages are
 * never sent to the server, so the shortcut works on any server without the mod installed there.
 */
public final class ChatTrigger {

    private ChatTrigger() {}

    /**
     * Evaluates a chat message when it starts with the configured prefix.
     *
     * @param message message the player tried to send
     * @return {@code true} when the message was consumed and must not be sent to the server
     */
    public static boolean handleMessage(String message) {
        if (message == null || !Config.chatShortcutEnabled) {
            return false;
        }

        String prefix = Config.getTriggerPrefix();
        if (prefix.isEmpty() || !message.startsWith(prefix)) {
            return false;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.ingameGUI == null) {
            return false;
        }

        GuiNewChat chat = minecraft.ingameGUI.getChatGUI();
        chat.addToSentMessages(message);

        String expression = message.substring(prefix.length())
            .trim();
        for (IChatComponent line : ChatCalcService.calculate(expression)) {
            chat.printChatMessage(line);
        }

        return true;
    }
}
