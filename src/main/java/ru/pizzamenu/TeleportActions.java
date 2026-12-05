package ru.pizzamenu;

import net.minecraft.client.Minecraft;

public final class TeleportActions {
    public static void activate(SlotConfig c) {
        Minecraft mc=Minecraft.func_71410_x();
        if(mc.field_71439_g==null||c==null) return;
        TeleportRequest request=new TeleportRequest(c.x,c.y,c.z,c.dimension,
                c.captureRotation?c.yaw:mc.field_71439_g.field_70177_z,
                c.captureRotation?c.pitch:mc.field_71439_g.field_70125_A);
        mc.field_71439_g.func_71165_d(request.command(mc.field_71439_g.func_70005_c_()));
    }
}
