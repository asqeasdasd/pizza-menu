package ru.pizzamenu.profile;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.network.ServerBridge;

import ru.pizzamenu.profile.ProfileData;
import ru.pizzamenu.profile.ProfileTransfer;
import java.io.*;
import java.util.*;
import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
public final class ProfileWire {
    public static volatile boolean supported;
    private static final Map<String,Long> lastSave=new HashMap<String,Long>();
    private static final Map<String,Upload> uploads=new HashMap<String,Upload>();
    private static final class Upload {final long token;final ProfileTransfer.Parts parts;Upload(long token,int count){this.token=token;parts=new ProfileTransfer.Parts(count);}}
    public static void clear(){lastSave.clear();uploads.clear();}
    public static void maintain(){for(Iterator<Upload> it=uploads.values().iterator();it.hasNext();)if(System.currentTimeMillis()-it.next().parts.started>10000)it.remove();}
    public static void init(){ServerBridge.NET.registerMessage(QueryHandler.class,Query.class,8,Side.SERVER);ServerBridge.NET.registerMessage(ReplyHandler.class,Reply.class,9,Side.CLIENT);ServerBridge.NET.registerMessage(SaveHandler.class,Save.class,10,Side.SERVER);}
    private static byte[] readPart(ByteBuf in){int length=in.readInt();if(length<1||length>ProfileTransfer.CHUNK||length>in.readableBytes())throw new IllegalArgumentException("Profile part length");byte[] data=new byte[length];in.readBytes(data);return data;}
    private static void writePart(ByteBuf out,byte[] bytes){if(bytes.length<1||bytes.length>ProfileTransfer.CHUNK)throw new IllegalArgumentException("Profile part length");out.writeInt(bytes.length);out.writeBytes(bytes);}
    public static void sendSave(long token,String json){byte[][] parts=ProfileTransfer.split(json);for(int i=0;i<parts.length;i++)ServerBridge.NET.sendToServer(new Save(token,i,parts.length,parts[i]));}
    private static void reply(EntityPlayerMP player,long token,int kind,ProfileData data){
        String json=data!=null&&(kind==0||kind==3)?data.json():"";byte[][] parts=ProfileTransfer.split(json);
        for(int i=0;i<parts.length;i++)ServerBridge.NET.sendTo(new Reply(token,kind,data==null?0:data.revision,i,parts.length,parts[i]),player);
    }
    public static final class Query implements IMessage {
        public long token;public Query(){}public Query(long token){this.token=token;}public void fromBytes(ByteBuf b){token=b.readLong();}public void toBytes(ByteBuf b){b.writeLong(token);}
    }
    public static final class Save implements IMessage {
        public long token;public int index,count;public byte[] bytes=new byte[0];
        public Save(){}public Save(long token,int index,int count,byte[] bytes){this.token=token;this.index=index;this.count=count;this.bytes=bytes;}
        public void fromBytes(ByteBuf b){token=b.readLong();index=b.readInt();count=b.readInt();if(count<1||count>ProfileTransfer.MAX_PARTS||index<0||index>=count)throw new IllegalArgumentException("Profile parts");bytes=readPart(b);}
        public void toBytes(ByteBuf b){b.writeLong(token);b.writeInt(index);b.writeInt(count);writePart(b,bytes);}
    }
    public static final class Reply implements IMessage {
        public long token,revision;public int kind,index,count;public byte[] bytes=new byte[0];public String json="";
        public Reply(){}public Reply(long token,int kind,long revision,int index,int count,byte[] bytes){this.token=token;this.kind=kind;this.revision=revision;this.index=index;this.count=count;this.bytes=bytes;}
        public void fromBytes(ByteBuf b){token=b.readLong();kind=b.readInt();revision=b.readLong();index=b.readInt();count=b.readInt();if(kind<0||kind>3||count<1||count>ProfileTransfer.MAX_PARTS||index<0||index>=count)throw new IllegalArgumentException("Profile reply");bytes=readPart(b);}
        public void toBytes(ByteBuf b){b.writeLong(token);b.writeInt(kind);b.writeLong(revision);b.writeInt(index);b.writeInt(count);writePart(b,bytes);}
    }
    public static final class QueryHandler implements IMessageHandler<Query,IMessage>{
        public IMessage onMessage(Query message,MessageContext context){final EntityPlayerMP player=context.getServerHandler().playerEntity;ServerBridge.enqueue(()->{
            try{reply(player,message.token,0,ServerProfiles.get(player.getUniqueID().toString()));}catch(IOException|IllegalArgumentException e){reply(player,message.token,2,null);}
        });return null;}
    }
    public static final class SaveHandler implements IMessageHandler<Save,IMessage>{
        public IMessage onMessage(Save message,MessageContext context){final EntityPlayerMP player=context.getServerHandler().playerEntity;ServerBridge.enqueue(()->{
            if(!net.minecraft.server.MinecraftServer.getServer().getConfigurationManager().playerEntityList.contains(player))return;
            String uuid=player.getUniqueID().toString();
            try{
                Upload upload=uploads.get(uuid);if(upload==null||upload.token!=message.token){upload=new Upload(message.token,message.count);uploads.put(uuid,upload);}
                String json=upload.parts.add(message.index,message.count,message.bytes);if(json==null)return;uploads.remove(uuid);
                long now=System.currentTimeMillis();Long previous=lastSave.get(uuid);if(previous!=null&&now-previous<300){reply(player,message.token,2,null);return;}lastSave.put(uuid,now);
                reply(player,message.token,1,ServerProfiles.save(uuid,ProfileData.parse(json)));
            }catch(ConcurrentModificationException e){uploads.remove(uuid);try{reply(player,message.token,3,ServerProfiles.get(uuid));}catch(IOException ignored){reply(player,message.token,2,null);}}
            catch(IOException|IllegalArgumentException e){uploads.remove(uuid);org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot save player profile {}",uuid,e);reply(player,message.token,2,null);}
        });return null;}
    }
    public static final class ReplyHandler implements IMessageHandler<Reply,IMessage>{public IMessage onMessage(Reply message,MessageContext context){PizzaMenuMod.proxy.profile(message);return null;}}
}
