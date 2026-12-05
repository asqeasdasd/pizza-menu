package ru.pizzamenu.dimension;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.network.ServerBridge;

import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
public final class DimensionAccessWire {
    public static volatile boolean supported;
    public static void init(){
        ServerBridge.NET.registerMessage(QueryHandler.class,Query.class,6,Side.SERVER);
        ServerBridge.NET.registerMessage(ReplyHandler.class,Reply.class,7,Side.CLIENT);
    }
    public static void send(EntityPlayerMP player){ServerBridge.NET.sendTo(new Reply(player.getUniqueID().toString(),DimensionAccess.rules(player.getUniqueID().toString())),player);}
    public static final class Query implements IMessage {
        public void fromBytes(ByteBuf b){}public void toBytes(ByteBuf b){}
    }
    public static final class Reply implements IMessage {
        public String uuid="";public Map<String,Boolean> rules=new HashMap<String,Boolean>();
        public Reply(){}public Reply(String uuid,Map<String,Boolean> rules){this.uuid=uuid;this.rules=rules;}
        public void fromBytes(ByteBuf b){uuid=ByteBufUtils.readUTF8String(b);int count=b.readInt();if(count<0||count>10000)throw new IllegalArgumentException("Dimension rules");for(int i=0;i<count;i++)rules.put(ByteBufUtils.readUTF8String(b),b.readBoolean());}
        public void toBytes(ByteBuf b){ByteBufUtils.writeUTF8String(b,uuid);b.writeInt(rules.size());for(Map.Entry<String,Boolean> rule:rules.entrySet()){ByteBufUtils.writeUTF8String(b,rule.getKey());b.writeBoolean(rule.getValue());}}
    }
    public static final class QueryHandler implements IMessageHandler<Query,IMessage>{
        public IMessage onMessage(Query q,MessageContext context){final EntityPlayerMP player=context.getServerHandler().playerEntity;ServerBridge.enqueue(player,()->send(player));return null;}
    }
    public static final class ReplyHandler implements IMessageHandler<Reply,IMessage>{
        public IMessage onMessage(Reply reply,MessageContext context){PizzaMenuMod.proxy.dimensionAccess(context.netHandler,reply);return null;}
    }
}
