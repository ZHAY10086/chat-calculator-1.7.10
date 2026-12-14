package com.dipo33.chatcalc;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A client only chat calculator. Nothing is registered on a dedicated server, so the mod can be
 * installed on the client alone.
 */
@Mod(
    modid = ChatCalcMod.MOD_ID,
    version = Tags.VERSION,
    name = ChatCalcMod.MOD_NAME,
    acceptableRemoteVersions = "*",
    acceptedMinecraftVersions = "[1.7.10]")
public class ChatCalcMod {

    public static final String MOD_ID = "DipoChatCalc";
    public static final String MOD_NAME = "Chat Calculator";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @SidedProxy(clientSide = "com.dipo33.chatcalc.ClientProxy", serverSide = "com.dipo33.chatcalc.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
