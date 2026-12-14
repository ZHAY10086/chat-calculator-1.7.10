package com.dipo33.chatcalc;

import com.dipo33.chatcalc.command.CalcCommand;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.client.ClientCommandHandler;

/**
 * Client side half of the mod: loads the config, registers the local {@code /calc} command and the
 * calculator key binding.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        Config.load(event.getSuggestedConfigurationFile());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        ClientCommandHandler.instance.registerCommand(new CalcCommand());
        ClientKeyHandler.init();

        ChatCalcMod.LOG.info(
            "Chat Calculator ready: use /calc <expression>, or press the calculator key to open chat prefilled with '{}'.",
            Config.getTriggerPrefix());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {}
}
