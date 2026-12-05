package ru.pizzamenu.anchor;

import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuStyle;
import ru.pizzamenu.menu.SlotConfig;
import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.program.MacroRunner;
import ru.pizzamenu.resonance.ResonanceCamera;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/** A virtual staff overlay. Mouse look stays active; no inventory item is substituted. */
public final class ClientAnchors {
    private static final ConcurrentLinkedQueue<AnchorWire.Reply> REPLIES=new ConcurrentLinkedQueue<AnchorWire.Reply>();
    private static long session,lastQuery,started;
    private static boolean active,waiting;
    private static AnchorEditorScreen editor;
    private static boolean binding;
    private static int dimension;
    private static java.util.List<AnchorInfo> anchors=Collections.emptyList();
    private static AnchorInfo selected;
    private static String status="";
    private static NativeAnchorOverlay nativeOverlay;
    public static boolean active(){return active;}
    public static void accept(AnchorWire.Reply reply){REPLIES.add(reply);}
    public static void reset(){ResonanceCamera.clear();session++;active=false;waiting=false;editor=null;anchors=Collections.emptyList();selected=null;REPLIES.clear();}
    public static void start(AnchorEditorScreen source,boolean bind){
        Minecraft mc=Minecraft.getMinecraft();
        if(!AnchorWire.supported){if(source!=null)source.status("pizzamenu.anchor.unavailable");else message("pizzamenu.anchor.unavailable");return;}
        editor=source;binding=bind;active=true;waiting=false;anchors=Collections.emptyList();selected=null;status="pizzamenu.anchor.searching";
        dimension=mc.thePlayer.dimension;session++;started=System.currentTimeMillis();lastQuery=0;
        mc.displayGuiScreen(null);if(!bind)ResonanceCamera.begin();query();
    }
    public static void bound(SlotConfig slot){
        if(!AnchorWire.supported){message("pizzamenu.anchor.unavailable");return;}
        editor=null;binding=false;active=true;waiting=true;anchors=Collections.emptyList();selected=null;session++;started=System.currentTimeMillis();
        dimension=Minecraft.getMinecraft().thePlayer.dimension;status="pizzamenu.anchor.traveling";
        ServerBridge.NET.sendToServer(new AnchorWire.Choose(session,new AnchorInfo(slot.dimension,(int)slot.x,(int)slot.y,(int)slot.z,"",""),true));
    }
    private static void query(){lastQuery=System.currentTimeMillis();ServerBridge.NET.sendToServer(new AnchorWire.Query(session));}
    private static void message(String key){Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer!=null)mc.thePlayer.addChatMessage(new ChatComponentTranslation(key));}
    private static void stop(String error){
        MacroRunner.dismissCalculator();
        ResonanceCamera.clear();
        AnchorEditorScreen returnTo=editor;active=false;waiting=false;selected=null;anchors=Collections.emptyList();editor=null;session++;
        if(returnTo!=null){if(!error.isEmpty())returnTo.status(error);Minecraft.getMinecraft().displayGuiScreen(returnTo);}else if(!error.isEmpty())message(error);
    }
    public static void tick(){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.thePlayer==null||mc.theWorld==null){if(active)reset();return;}
        AnchorWire.Reply reply;
        while((reply=REPLIES.poll())!=null){
            if(!active||reply.token!=session)continue;
            if(!reply.error.isEmpty()||!reply.available){stop(reply.error.isEmpty()?"pizzamenu.anchor.unavailable":reply.error);continue;}
            if(reply.kind==0){anchors=reply.anchors;status=anchors.isEmpty()?"pizzamenu.anchor.none":"";}
            else{
                if(reply.kind==1&&!reply.anchors.isEmpty()&&editor!=null){
                    AnchorEditorScreen linked=editor;editor=null;
                    if(!linked.link(reply.anchors.get(0)))editor=linked;
                }
                stop("");
            }
        }
        if(!active)return;
        if(mc.thePlayer.dimension!=dimension||mc.currentScreen!=null||Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)){stop("");return;}
        if(System.currentTimeMillis()-started>30000&&waiting){stop("pizzamenu.anchor.timeout");return;}
        if(!waiting&&System.currentTimeMillis()-lastQuery>2000)query();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public void world(RenderWorldLastEvent event){
        if(!active||waiting)return;
        try{
            if(nativeOverlay==null)nativeOverlay=new NativeAnchorOverlay();
            selected=nativeOverlay.render(event,anchors);
        }catch(ReflectiveOperationException|LinkageError error){
            cpw.mods.fml.common.FMLLog.log(org.apache.logging.log4j.Level.ERROR,error,"Pizza Menu: Ender IO anchor renderer failed");
            nativeOverlay=null;stop("pizzamenu.anchor.unavailable");
        }
    }
    @SubscribeEvent public void mouse(MouseEvent event){
        if(!active)return;
        if(event.button<0)return;event.setCanceled(true);
        if(!event.buttonstate)return;
        if(event.button==1){stop("");return;}
        if(event.button==0&&!waiting&&selected!=null){waiting=true;started=System.currentTimeMillis();status="pizzamenu.anchor.traveling";ServerBridge.NET.sendToServer(new AnchorWire.Choose(session,selected,!binding));}
    }
    @SubscribeEvent public void overlay(RenderGameOverlayEvent.Post event){
        if(!active||event.type!=RenderGameOverlayEvent.ElementType.ALL)return;
        Minecraft mc=Minecraft.getMinecraft();int w=event.resolution.getScaledWidth(),h=event.resolution.getScaledHeight();
        MenuStyle.centered(Text.tr(binding?"pizzamenu.anchor.overlay.bind":"pizzamenu.anchor.overlay.travel"),w/2,15,MenuStyle.TEXT);
        if(!status.isEmpty())MenuStyle.centered(Text.tr(status),w/2,h-40,MenuStyle.TEXT);
        MenuStyle.centered(Text.tr("pizzamenu.anchor.overlay.controls"),w/2,h-24,MenuStyle.TEXT);
    }
}
