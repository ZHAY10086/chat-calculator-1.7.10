package com.dipo33.chatcalc;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/**
 * Opens the chat bar with the trigger prefix already typed in, so pressing the key and writing an
 * expression is enough to calculate something.
 */
public final class ClientKeyHandler {

    private static final ClientKeyHandler INSTANCE = new ClientKeyHandler();

    private static KeyBinding calculatorKey;

    private ClientKeyHandler() {}

    public static void init() {
        calculatorKey = new KeyBinding("key.chatcalc.open", Keyboard.KEY_EQUALS, "key.chatcalc.category");
        ClientRegistry.registerKeyBinding(calculatorKey);
        FMLCommonHandler.instance()
            .bus()
            .register(INSTANCE);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (calculatorKey == null || !calculatorKey.isPressed()) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null || minecraft.currentScreen != null) {
            return;
        }

        minecraft.displayGuiScreen(new GuiChat(Config.getTriggerPrefix()));
    }
}
