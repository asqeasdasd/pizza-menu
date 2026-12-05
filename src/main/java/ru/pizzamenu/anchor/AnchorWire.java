package ru.pizzamenu.anchor;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.network.ServerBridge;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import java.util.*;

public final class AnchorWire {
    public static volatile boolean supported;
    public static void init(){
        ServerBridge.NET.registerMessage(QueryHandler.class,Query.class,3,Side.SERVER);
        ServerBridge.NET.registerMessage(ReplyHandler.class,Reply.class,4,Side.CLIENT);
        ServerBridge.NET.registerMessage(ChooseHandler.class,Choose.class,5,Side.SERVER);
    }
    public static final class Query implements IMessage{
        public long token;public Query(){}public Query(long token){this.token=token;}
        public void fromBytes(ByteBuf b){token=b.readLong();}public void toBytes(ByteBuf b){b.writeLong(token);}
    }
    public static final class Choose implements IMessage{
        public long token;public AnchorInfo target=new AnchorInfo();public boolean teleport;
        public Choose(){}public Choose(long token,AnchorInfo target,boolean teleport){this.token=token;this.target=target;this.teleport=teleport;}
        public void fromBytes(ByteBuf b){token=b.readLong();target.dimension=b.readInt();target.x=b.readInt();target.y=b.readInt();target.z=b.readInt();teleport=b.readBoolean();}
        public void toBytes(ByteBuf b){b.writeLong(token);b.writeInt(target.dimension);b.writeInt(target.x);b.writeInt(target.y);b.writeInt(target.z);b.writeBoolean(teleport);}
    }
    public static final class Reply implements IMessage{
        public long token;public int kind,range;public boolean available;public String error="";public List<AnchorInfo> anchors=new ArrayList<AnchorInfo>();
        public Reply(){}public Reply(long token,int kind){this.token=token;this.kind=kind;}
        public void fromBytes(ByteBuf b){
            token=b.readLong();kind=b.readInt();range=b.readInt();available=b.readBoolean();error=ByteBufUtils.readUTF8String(b);int count=b.readInt();
            if(count<0||count>2048)throw new IllegalArgumentException("Invalid anchor count");
            for(int i=0;i<count;i++){
                AnchorInfo a=new AnchorInfo();a.dimension=b.readInt();a.x=b.readInt();a.y=b.readInt();a.z=b.readInt();a.label=ByteBufUtils.readUTF8String(b);a.icon=ByteBufUtils.readUTF8String(b);if(a.valid())anchors.add(a);
            }
        }
        public void toBytes(ByteBuf b){
            b.writeLong(token);b.writeInt(kind);b.writeInt(range);b.writeBoolean(available);ByteBufUtils.writeUTF8String(b,error);b.writeInt(anchors.size());
            for(AnchorInfo a:anchors){b.writeInt(a.dimension);b.writeInt(a.x);b.writeInt(a.y);b.writeInt(a.z);ByteBufUtils.writeUTF8String(b,a.label);ByteBufUtils.writeUTF8String(b,a.icon);}
        }
    }
    private static boolean connected(EntityPlayerMP player){return net.minecraft.server.MinecraftServer.getServer()!=null&&net.minecraft.server.MinecraftServer.getServer().getConfigurationManager().playerEntityList.contains(player);}
    private static Reply response(long token,int kind){Reply reply=new Reply(token,kind);reply.available=EnderAnchorAdapter.available();if(!reply.available)reply.error="pizzamenu.anchor.unavailable";return reply;}
    public static final class QueryHandler implements IMessageHandler<Query,IMessage>{
        public IMessage onMessage(Query query,MessageContext context){
            EntityPlayerMP player=context.getServerHandler().playerEntity;
            ServerBridge.enqueue(()->{
                if(!connected(player))return;Reply reply=response(query.token,0);
                if(reply.available)try{reply.range=EnderAnchorAdapter.range();reply.anchors=EnderAnchorAdapter.list(player);}catch(ReflectiveOperationException|RuntimeException e){reply.error="pizzamenu.anchor.integration.error";}
                ServerBridge.NET.sendTo(reply,player);
            });return null;
        }
    }
    public static final class ChooseHandler implements IMessageHandler<Choose,IMessage>{
        public IMessage onMessage(Choose message,MessageContext context){
            EntityPlayerMP player=context.getServerHandler().playerEntity;
            ServerBridge.enqueue(()->{
                if(!connected(player))return;Reply reply=response(message.token,message.teleport?2:1);
                if(reply.available)try{reply.anchors.add(EnderAnchorAdapter.choose(player,message.target,message.teleport));}
                catch(IllegalArgumentException e){reply.error=e.getMessage();}
                catch(ReflectiveOperationException|RuntimeException e){reply.error="pizzamenu.anchor.integration.error";org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Anchor integration failed",e);}
                ServerBridge.NET.sendTo(reply,player);
            });return null;
        }
    }
    public static final class ReplyHandler implements IMessageHandler<Reply,IMessage>{
        public IMessage onMessage(Reply reply,MessageContext context){PizzaMenuMod.proxy.anchors(reply);return null;}
    }
}
