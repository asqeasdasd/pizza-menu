package ru.pizzamenu;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentTranslation;

public final class SectorActions {
    public static void activate(SlotConfig slot) {
        if(slot==null)return;
        if(slot.isProgram()){MacroRunner.start(slot);return;}
        if(slot.isAnchor()){if(slot.anchorResonant)ClientAnchors.start(null,false);else ClientAnchors.bound(slot);return;}
        if(!slot.isCommand()){TeleportActions.activate(slot);return;}
        Minecraft mc=Minecraft.func_71410_x();if(mc.field_71439_g==null)return;
        if(!CommandText.valid(slot.command))return;
        for(String command:CommandText.commands(slot.command)){
            if(net.minecraftforge.client.ClientCommandHandler.instance.func_71556_a(mc.field_71439_g,command)!=0)continue;
            if(ServerBridge.serverAvailable)ServerBridge.NET.sendToServer(new ServerBridge.Execute(command));
            else if(command.length()<=100)mc.field_71439_g.func_71165_d(command);
            else mc.field_71439_g.func_145747_a(new ChatComponentTranslation("pizzamenu.command.server.required"));
        }
    }
}
