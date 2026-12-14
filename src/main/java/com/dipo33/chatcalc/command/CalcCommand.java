package com.dipo33.chatcalc.command;

import com.dipo33.chatcalc.ChatCalcService;
import com.dipo33.chatcalc.Config;
import com.dipo33.chatcalc.util.Lang;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;

/**
 * Local {@code /calc} command. It is registered on the client only and never touches the server, so
 * it works on servers without the mod and does not need any permission.
 */
public class CalcCommand extends CommandBase {

    private static final String NAME = "calc";

    @Override
    public String getCommandName() {
        return NAME;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/" + NAME + " <expression>";
    }

    /**
     * The command runs entirely on the client, so everyone is allowed to use it. Server side
     * permission mods cannot block it because the server never sees the command.
     */
    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.addChatMessage(new ChatComponentText(Lang.format("chatcalc.command.usage", NAME)));
            sender.addChatMessage(new ChatComponentText(Lang.get("chatcalc.command.examples")));
            return;
        }

        if (args.length == 1 && "reload".equalsIgnoreCase(args[0])) {
            Config.reload();
            sender.addChatMessage(new ChatComponentText(Lang.get("chatcalc.command.reloaded")));
            return;
        }

        ChatCalcService.send(sender, String.join("", args));
    }
}
