package ru.pizzamenu.toolbox;

import ru.pizzamenu.network.ServerBridge;

import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
public final class ToolboxWire {
    public static volatile boolean supported;
    public static void init(){
        ServerBridge.NET.registerMessage(Handler.class,Request.class,15,Side.SERVER);
        ToolboxGuard guard=new ToolboxGuard();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(guard);
        cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(guard);
    }
    public static class Request implements IMessage {
        public int operation,hand,slot,target;public boolean insert;public String id="";
        public Request(){}public Request(int op,int hand,String id,int slot,int target,boolean insert){operation=op;this.hand=hand;this.id=id;this.slot=slot;this.target=target;this.insert=insert;}
        public void fromBytes(ByteBuf b){operation=b.readInt();hand=b.readInt();slot=b.readInt();target=b.readInt();insert=b.readBoolean();id=ByteBufUtils.readUTF8String(b);if(operation<0||operation>6||hand<0||hand>8||id.length()>36)throw new IllegalArgumentException("Toolbox request");}
        public void toBytes(ByteBuf b){b.writeInt(operation);b.writeInt(hand);b.writeInt(slot);b.writeInt(target);b.writeBoolean(insert);ByteBufUtils.writeUTF8String(b,id);}
    }
    public static class Handler implements IMessageHandler<Request,IMessage>{public IMessage onMessage(Request r,MessageContext context){EntityPlayerMP p=context.getServerHandler().playerEntity;ServerBridge.enqueue(p,()->ToolboxInventory.apply(p,r));return null;}}
}
