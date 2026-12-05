package ru.pizzamenu.player;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.network.ServerBridge;

import ru.pizzamenu.profile.ProfileTransfer;
import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
public final class PlayerSkinsWire {
    public static volatile boolean supported;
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
        public IMessage onMessage(Query q,MessageContext context){final net.minecraft.entity.player.EntityPlayerMP player=context.getServerHandler().playerEntity;ServerBridge.enqueue(player,()->{
            try{ServerPlayerDirectory.refreshOnline();byte[][] parts=ProfileTransfer.split(new com.google.gson.Gson().toJson(ServerPlayerDirectory.snapshot()));for(int i=0;i<parts.length;i++)ServerBridge.NET.sendTo(new Reply(q.token,i,parts.length,parts[i]),player);}catch(IllegalArgumentException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Skin directory too large",e);}
        });return null;}
    }
    public static final class ReplyHandler implements IMessageHandler<Reply,IMessage>{
        public IMessage onMessage(Reply reply,MessageContext context){
            PizzaMenuMod.proxy.playerSkins(context.netHandler,reply);
            return null;
        }
    }
}
