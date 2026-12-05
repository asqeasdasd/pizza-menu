package ru.pizzamenu.share;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuStyle;
import ru.pizzamenu.menu.PizzaMenuScreen;
import ru.pizzamenu.menu.SlotConfig;
import ru.pizzamenu.profile.ClientProfiles;

import ru.pizzamenu.profile.ProfileFiles;
import ru.pizzamenu.profile.ProfileTransfer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.command.*;
import net.minecraft.util.ChatComponentText;
public final class ClientShares {
    private static final java.util.concurrent.ConcurrentLinkedQueue<ShareWire.Packet> replies=new java.util.concurrent.ConcurrentLinkedQueue<ShareWire.Packet>();
    private static ShareData pending;private static String requested;private static ProfileTransfer.Parts parts;private static long started;
    public static void init(){net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new CommandBase(){
        public int compareTo(Object other){return getCommandName().compareTo(((ICommand)other).getCommandName());}
        public String getCommandName(){return "pizzashare";}public String getCommandUsage(ICommandSender s){return "/pizzashare <owner> <token>";}public int getRequiredPermissionLevel(){return 0;}
        public void processCommand(ICommandSender s,String[] a){if(a.length!=2)return;try{request(UUID.fromString(a[0])+":"+UUID.fromString(a[1]));}catch(IllegalArgumentException e){notice("pizzamenu.share.error");}}
    });}
    public static void accept(ShareWire.Packet p){replies.add(p);}
    private static void notice(String key){Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer!=null)mc.thePlayer.addChatMessage(new ChatComponentText(Text.tr(key)));}
    public static void publish(ShareData data){if(!ShareWire.supported){notice("pizzamenu.share.unsupported");return;}if(data!=null)try{String json=data.json();ShareData.parse(json);ShareWire.send(0,UUID.randomUUID().toString(),json);}catch(IllegalArgumentException e){notice("pizzamenu.share.error");}}
    public static void request(String id){if(!ShareWire.supported){notice("pizzamenu.share.unsupported");return;}cancel();requested=id;started=System.currentTimeMillis();ShareWire.send(1,id,"");}
    public static void cancel(){pending=null;requested=null;parts=null;replies.clear();}
    public static boolean active(){return pending!=null;}
    public static void tick(){ShareWire.Packet p;while((p=replies.poll())!=null){if(p.mode!=2||!p.token.equals(requested))continue;try{if(parts==null)parts=new ProfileTransfer.Parts(p.count);String json=parts.add(p.index,p.count,p.bytes);if(json!=null){pending=ShareData.parse(json);requested=null;parts=null;Minecraft.getMinecraft().displayGuiScreen(new PizzaMenuScreen());}}catch(IllegalArgumentException e){cancel();notice("pizzamenu.share.error");}}
        if(requested!=null&&System.currentTimeMillis()-started>10000){cancel();notice("pizzamenu.share.error");}
    }
    public static void draw(int x,int y){if(pending==null)return;MenuStyle.rect(x-14,y-14,28,28,0xcc211b13);MenuStyle.rect(x-14,y-14,28,1,MenuStyle.GOLD);MenuStyle.rect(x-14,y+13,28,1,MenuStyle.GOLD);SlotConfig icon=pending.preview();if(icon!=null)MenuStyle.sectorIcon(icon,x,y,1);MenuStyle.centered(Text.tr(pending.menu?"pizzamenu.share.place.menu":"pizzamenu.share.place.sector"),x,y+19,MenuStyle.TEXT);}
    public static boolean place(int menu,int sector,int mini){if(pending==null)return false;if(pending.menu&&mini<0||!pending.menu&&sector<0)return true;
        try{java.io.File root=ClientProfiles.directory();if(root!=null){java.io.StringWriter out=new java.io.StringWriter();ClientProxy.state.properties().store(out,"Before share import");ProfileFiles.write(new java.io.File(root,"import-backup-"+System.currentTimeMillis()+".properties"),out.toString());}ClientProxy.state.importShare(menu,sector,mini,pending);cancel();}catch(Exception e){notice("pizzamenu.share.error");}return true;
    }
}
