package ru.pizzamenu.dimension;

import ru.pizzamenu.menu.SlotConfig;

import ru.pizzamenu.dimension.TeleportRequest;

import net.minecraft.client.Minecraft;

public final class TeleportActions {
    public static void activate(SlotConfig c) {
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.thePlayer==null||c==null) return;
        TeleportRequest request=new TeleportRequest(c.x,c.y,c.z,c.dimension,
                c.captureRotation?c.yaw:mc.thePlayer.rotationYaw,
                c.captureRotation?c.pitch:mc.thePlayer.rotationPitch);
        mc.thePlayer.sendChatMessage(request.command(mc.thePlayer.getCommandSenderName()));
    }
}
