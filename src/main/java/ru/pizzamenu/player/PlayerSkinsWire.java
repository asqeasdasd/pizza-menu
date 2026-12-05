package ru.pizzamenu.player;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.network.ServerBridge;

import ru.pizzamenu.profile.ProfileTransfer;
import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
public final class PlayerSkinsWire {
    public static volatile boolean supported;
    private static long current;private static ProfileTransfer.Parts incoming;
    public static void init(){ServerBridge.NET.registerMessage(QueryHandler.class,Query.class,11,Side.SERVER);ServerBridge.NET.registerMessage(ReplyHandler.class,Reply.class,12,Side.CLIENT);}
    public static final class Query implements IMessage {
        public long token;public Query(){}public Query(long token){this.token=token;}public void fromBytes(ByteBuf b){token=b.readLong();}public void toBytes(ByteBuf b){b.writeLong(token);}
    }
    public static final class Reply implements IMessage {
        public long token;public int index,count;public byte[] bytes;
        public Reply(){}public Reply(long token,int index,int count,byte[] bytes){this.token=token;this.index=index;this.count=count;this.bytes=bytes;}
        public void fromBytes(ByteBuf b){token=b.readLong();index=b.readInt();count=b.readInt();int n=b.readInt();if(count<1||count>ProfileTransfer.MAX_PARTS||index<0||index>=count||n<1||n>ProfileTransfer.CHUNK||n>b.readableBytes())throw new IllegalArgumentException("Skins packet");bytes=new byte[n];b.readBytes(bytes);}
        public void toBytes(ByteBuf b){b.writeLong(token);b.writeInt(index);b.writeInt(count);b.writeInt(bytes.length);b.writeBytes(bytes);}
    }
    public static final class QueryHandler implements IMessageHandler<Query,IMessage>{
        public IMessage onMessage(Query q,MessageContext context){final net.minecraft.entity.player.EntityPlayerMP player=context.getServerHandler().playerEntity;ServerBridge.enqueue(()->{
            if(!net.minecraft.server.MinecraftServer.getServer().getConfigurationManager().playerEntityList.contains(player))return;
            try{ServerPlayerDirectory.refreshOnline();byte[][] parts=ProfileTransfer.split(new com.google.gson.Gson().toJson(ServerPlayerDirectory.snapshot()));for(int i=0;i<parts.length;i++)ServerBridge.NET.sendTo(new Reply(q.token,i,parts.length,parts[i]),player);}catch(IllegalArgumentException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Skin directory too large",e);}
        });return null;}
    }
    public static final class ReplyHandler implements IMessageHandler<Reply,IMessage>{
        public synchronized IMessage onMessage(Reply reply,MessageContext context){try{
            if(incoming==null||current!=reply.token){incoming=new ProfileTransfer.Parts(reply.count);current=reply.token;}
            String json=incoming.add(reply.index,reply.count,reply.bytes);if(json==null)return null;incoming=null;
            PlayerRecord[] players=new com.google.gson.Gson().fromJson(json,PlayerRecord[].class);if(players==null||players.length>20000)return null;
            java.util.List<PlayerRecord> valid=new java.util.ArrayList<PlayerRecord>();for(PlayerRecord player:players)if(player!=null&&player.valid())valid.add(player);PizzaMenuMod.proxy.roster(reply.token,valid);
        }catch(RuntimeException e){incoming=null;org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot read player skin directory",e);}return null;}
    }
}
