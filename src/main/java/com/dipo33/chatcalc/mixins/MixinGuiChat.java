package com.dipo33.chatcalc.mixins;

import com.dipo33.chatcalc.ChatTrigger;

import net.minecraft.client.gui.GuiChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts messages sent from the chat bar. Anything starting with the trigger prefix (for
 * example {@code =1+1}) is evaluated locally and never reaches the server.
 */
@Mixin(GuiChat.class)
public abstract class MixinGuiChat {

    @Inject(method = "func_146403_a", at = @At("HEAD"), cancellable = true)
    private void chatcalc$handleTriggerPrefix(String message, CallbackInfo callback) {
        if (ChatTrigger.handleMessage(message)) {
            callback.cancel();
        }
    }
}
