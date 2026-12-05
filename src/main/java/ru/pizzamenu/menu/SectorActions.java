package ru.pizzamenu.menu;

import ru.pizzamenu.anchor.ClientAnchors;
import ru.pizzamenu.dimension.TeleportActions;
import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.program.MacroRunner;

import ru.pizzamenu.command.CommandText;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentTranslation;

public final class SectorActions {
    public static void activate(SlotConfig slot) {
        if(slot==null)return;
        if(slot.isProgram()){MacroRunner.start(slot);return;}
        if(slot.isAnchor()){if(slot.anchorResonant)ClientAnchors.start(null,false);else ClientAnchors.bound(slot);return;}
        if(!slot.isCommand()){TeleportActions.activate(slot);return;}
        Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null)return;
        if(!CommandText.valid(slot.command))return;
        for(String command:CommandText.commands(slot.command)){
            if(net.minecraftforge.client.ClientCommandHandler.instance.executeCommand(mc.thePlayer,command)!=0)continue;
            if(ServerBridge.serverAvailable)ServerBridge.NET.sendToServer(new ServerBridge.Execute(command));
            else if(command.length()<=100)mc.thePlayer.sendChatMessage(command);
            else mc.thePlayer.addChatMessage(new ChatComponentTranslation("pizzamenu.command.server.required"));
        }
    }
}
