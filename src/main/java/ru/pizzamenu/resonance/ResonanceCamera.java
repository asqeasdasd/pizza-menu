package ru.pizzamenu.resonance;

import ru.pizzamenu.anchor.ClientAnchors;
import ru.pizzamenu.menu.MenuStyle;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
/** Render-only camera offsets: no permanent aim changes or gameplay-tick mutation. */
public final class ResonanceCamera {
    private static long start;
    private static Entity view;
    private static float yaw,pitch;
    public static void begin(){restore();start=System.nanoTime();}
    public static void clear(){restore();start=0;}
    private static float strength(){
        if(start==0)return 0;
        // Keep the interference alive until ClientAnchors confirms travel or ends selection.
        // Irregular intensity avoids an obvious repeating camera motion.
        return .75f+.25f*(ResonanceEffect.cameraNoise(103)+1)*.5f;
    }
    private static void restore(){
        if(view!=null){view.rotationYaw-=yaw;view.prevRotationYaw-=yaw;view.rotationPitch-=pitch;view.prevRotationPitch-=pitch;view=null;}
    }
    @SubscribeEvent public void frame(TickEvent.RenderTickEvent event){
        if(event.phase==TickEvent.Phase.END){restore();return;}
        restore();Minecraft mc=Minecraft.getMinecraft();float power=strength();
        if(power<=0||mc.thePlayer==null||mc.currentScreen!=null)return;
        view=mc.renderViewEntity==null?mc.thePlayer:mc.renderViewEntity;
        yaw=ResonanceEffect.cameraNoise(3)*.35f*power;pitch=ResonanceEffect.cameraNoise(41)*.23f*power;
        view.rotationYaw+=yaw;view.prevRotationYaw+=yaw;view.rotationPitch+=pitch;view.prevRotationPitch+=pitch;
    }
    @SubscribeEvent public void overlay(RenderGameOverlayEvent.Post event){
        if(event.type!=RenderGameOverlayEvent.ElementType.ALL||strength()<=0)return;
        Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null||mc.currentScreen!=null)return;
        int w=event.resolution.getScaledWidth(),h=event.resolution.getScaledHeight();
        org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ALL_ATTRIB_BITS);
        try{
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
            int alpha=(int)(strength()*38);
            MenuStyle.rect(0,0,3,h,(alpha<<24)|0x48ded8);
            MenuStyle.rect(w-3,0,3,h,(alpha<<24)|0xe15b6e);
            ResonanceEffect.glitch(0,0,w,h,132);
            if(ResonanceEffect.cameraNoise(81)>.35f){
                int y=(int)((ResonanceEffect.cameraNoise(72)+1)*.5f*(h-3));
                MenuStyle.rect(0,y,w,2,(alpha<<24)|0x79d6ce);
            }
        }finally{org.lwjgl.opengl.GL11.glPopAttrib();}
    }
}
