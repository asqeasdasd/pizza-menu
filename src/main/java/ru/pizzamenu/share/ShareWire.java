package ru.pizzamenu.share;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.network.ServerSettings;

import ru.pizzamenu.profile.ProfileFiles;
import ru.pizzamenu.profile.ProfileTransfer;
import java.io.*;
import java.util.*;
import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.*;
import net.minecraft.event.ClickEvent;
public final class ShareWire {
    private static final int MAX_PARTS = 24;
    public static volatile boolean supported;
    private static final Map<String,ProfileTransfer.Parts> uploads=new HashMap<String,ProfileTransfer.Parts>();
    private static final Map<String,Long> last=new HashMap<String,Long>();
    public static void init(){ServerBridge.NET.registerMessage(In.class,Packet.class,13,Side.SERVER);ServerBridge.NET.registerMessage(Out.class,Packet.class,14,Side.CLIENT);}
    public static void clear(){uploads.clear();last.clear();}
    public static void maintain(){for(Iterator<ProfileTransfer.Parts> i=uploads.values().iterator();i.hasNext();)if(System.currentTimeMillis()-i.next().started>10000)i.remove();}
    public static class Packet implements IMessage {
        public int mode,index,count;public String token="";public byte[] bytes=new byte[0];
        public Packet(){}public Packet(int mode,String token,int index,int count,byte[] bytes){this.mode=mode;this.token=token;this.index=index;this.count=count;this.bytes=bytes;}
        public void fromBytes(ByteBuf b){mode=b.readInt();token=ByteBufUtils.readUTF8String(b);index=b.readInt();count=b.readInt();int n=b.readInt();if(mode<0||mode>2||token.length()>80||count<1||count>MAX_PARTS||index<0||index>=count||n<1||n>ProfileTransfer.CHUNK||n>b.readableBytes())throw new IllegalArgumentException("Share packet");bytes=new byte[n];b.readBytes(bytes);}
        public void toBytes(ByteBuf b){b.writeInt(mode);ByteBufUtils.writeUTF8String(b,token);b.writeInt(index);b.writeInt(count);b.writeInt(bytes.length);b.writeBytes(bytes);}
    }
    public static void send(int mode,String token,String text){byte[][] parts=split(text);for(int i=0;i<parts.length;i++)ServerBridge.NET.sendToServer(new Packet(mode,token,i,parts.length,parts[i]));}
    static byte[][] split(String text) {
        byte[][] parts = ProfileTransfer.split(text);
        if (parts.length > MAX_PARTS) throw new IllegalArgumentException("Share too large");
        return parts;
    }

    private static File file(String owner,String token){return new File(ServerSettings.root(),"shares/"+UUID.fromString(owner)+"/"+UUID.fromString(token)+".json");}
    public static class In implements IMessageHandler<Packet,IMessage>{public IMessage onMessage(Packet p,MessageContext c){EntityPlayerMP player=c.getServerHandler().playerEntity;ServerBridge.enqueue(player,()->{
        String owner=player.getUniqueID().toString();try{
            long now=System.currentTimeMillis();Long before=last.get(owner);if(before!=null&&now-before<500)return;
            if(p.mode==0){
                UUID.fromString(p.token);String key=owner+":"+p.token;ProfileTransfer.Parts parts=uploads.get(key);if(parts==null){if(uploads.size()>=64)return;parts=new ProfileTransfer.Parts(p.count);uploads.put(key,parts);}String text=parts.add(p.index,p.count,p.bytes);if(text==null)return;uploads.remove(key);last.put(owner,now);
                ShareData data=ShareData.parse(text);File target=file(owner,p.token);File[] files=target.getParentFile().listFiles();if(files!=null&&files.length>=100)throw new IllegalArgumentException("Share limit: 100");ProfileFiles.write(target,data.json());
                IChatComponent link=new ChatComponentText("["+(data.name.trim().isEmpty()?"Pizza Menu":data.name)+"]");link.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/pizzashare "+owner+" "+p.token));link.getChatStyle().setUnderlined(true);link.getChatStyle().setColor(EnumChatFormatting.GOLD);
                IChatComponent chat=new ChatComponentTranslation("pizzamenu.share.chat",player.getCommandSenderName(),link);net.minecraft.server.MinecraftServer.getServer().getConfigurationManager().sendChatMsg(chat);
            }else if(p.mode==1){
                last.put(owner,now);String[] ids=p.token.split(":");if(ids.length!=2)throw new IllegalArgumentException("Share token");String text=ShareData.parse(ProfileFiles.read(file(ids[0],ids[1]))).json();byte[][] parts=split(text);for(int i=0;i<parts.length;i++)ServerBridge.NET.sendTo(new Packet(2,p.token,i,parts.length,parts[i]),player);
            }
        }catch(Exception e){uploads.remove(owner+":"+p.token);player.addChatMessage(new ChatComponentTranslation("pizzamenu.share.error"));}
    });return null;}}
    public static class Out implements IMessageHandler<Packet,IMessage>{public IMessage onMessage(Packet p,MessageContext c){PizzaMenuMod.proxy.share(p);return null;}}
}
