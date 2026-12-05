package ru.pizzamenu.toolbox;

import ru.pizzamenu.item.ModItems;
import ru.pizzamenu.network.ServerBridge;

import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayerMP;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
public final class ToolboxWire {
    public static volatile boolean supported;
    public static void init(){ServerBridge.NET.registerMessage(Handler.class,Request.class,15,Side.SERVER);net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ToolboxWire());}
    public static class Request implements IMessage {
        public int operation,hand,slot,target;public boolean insert;public String id="";
        public Request(){}public Request(int op,int hand,String id,int slot,int target,boolean insert){operation=op;this.hand=hand;this.id=id;this.slot=slot;this.target=target;this.insert=insert;}
        public void fromBytes(ByteBuf b){operation=b.readInt();hand=b.readInt();slot=b.readInt();target=b.readInt();insert=b.readBoolean();id=ByteBufUtils.readUTF8String(b);if(operation<0||operation>6||hand<0||hand>8||id.length()>36)throw new IllegalArgumentException("Toolbox request");}
        public void toBytes(ByteBuf b){b.writeInt(operation);b.writeInt(hand);b.writeInt(slot);b.writeInt(target);b.writeBoolean(insert);ByteBufUtils.writeUTF8String(b,id);}
    }
    private static void give(EntityPlayerMP p,ItemStack item){if(item==null||item.stackSize<=0)return;p.inventory.addItemStackToInventory(item);if(item.stackSize>0)p.dropPlayerItemWithRandomChoice(item,false);}
    public static class Handler implements IMessageHandler<Request,IMessage>{public IMessage onMessage(Request r,MessageContext context){EntityPlayerMP p=context.getServerHandler().playerEntity;ServerBridge.enqueue(()->apply(p,r));return null;}}
    private static void apply(EntityPlayerMP p,Request r){
        if(p.inventory.currentItem!=r.hand||!p.isEntityAlive())return;ItemStack held=p.inventory.mainInventory[r.hand];if(!ToolboxData.isBox(held))return;
        ToolboxData data=ToolboxData.read(held);boolean initialized=held.getTagCompound()!=null&&held.getTagCompound().getCompoundTag(ToolboxData.TAG).hasKey("id");if(initialized?!data.id.equals(r.id):!r.id.isEmpty())return;
        if(r.operation==0){update(p,r.hand,data.wrap(held));return;}
        if(r.operation==1&&(r.slot<0||r.slot>7)||r.operation==3&&(r.slot<0||r.slot>7||r.target<0||r.target>35||r.target==r.hand)||r.operation==4&&(r.slot<0||r.slot>7)||r.operation==5&&(r.slot<0||r.slot>7||r.target<0||r.target>(r.insert?8:7)))return;
        if(r.operation==3){ItemStack add=p.inventory.mainInventory[r.target];if(data.shown(held,r.slot)!=null||add==null||add.stackSize<=0||ToolboxData.isBox(add))return;data.items[r.slot]=add.copy();try{if(net.minecraft.nbt.CompressedStreamTools.compress(data.wrap(held).writeToNBT(new net.minecraft.nbt.NBTTagCompound())).length>24000){p.addChatMessage(new net.minecraft.util.ChatComponentTranslation("pizzamenu.toolbox.large"));return;}}catch(Exception e){return;}p.inventory.mainInventory[r.target]=null;update(p,r.hand,data.wrap(held));return;}
        if(r.operation==5){data.move(r.slot,r.target,r.insert);update(p,r.hand,data.wrap(held));return;}
        int old=data.active;if(r.operation==1&&(data.shown(held,r.slot)==null||data.active==r.slot))return;
        ItemStack overflow=data.storeHeld(held),next;
        if(r.operation==1)next=data.select(r.slot);
        else if(r.operation==2)next=data.wrap(null);
        else if(r.operation==4){ItemStack removed=data.items[r.slot];data.items[r.slot]=null;next=data.select(old==r.slot?-1:old);update(p,r.hand,next);give(p,removed);give(p,overflow);sync(p);return;}
        else if(r.operation==5){data.active=old;data.move(r.slot,r.target,r.insert);next=data.select(data.active);}
        else if(r.operation==6){int selected=-1;for(int i=0;i<8;i++){int candidate=old<0?i:(old+(r.slot<0?-1:1)*(i+1)+64)%8;if(data.items[candidate]!=null){selected=candidate;break;}}next=data.select(selected);}
        else next=data.wrap(null);
        update(p,r.hand,next);give(p,overflow);sync(p);
    }
    private static void update(EntityPlayerMP p,int slot,ItemStack value){p.inventory.mainInventory[slot]=value;sync(p);}
    private static void sync(EntityPlayerMP p){p.inventory.markDirty();p.inventoryContainer.detectAndSendChanges();}
    @SubscribeEvent public void finished(net.minecraftforge.event.entity.player.PlayerUseItemEvent.Finish e){if(e.entityPlayer.worldObj.isRemote||!ToolboxData.isBox(e.item))return;ToolboxData data=ToolboxData.read(e.item);e.result=e.result==null||e.result.stackSize<=0?data.select(data.active):data.wrap(e.result);}
    private static boolean exists(EntityPlayerMP p,String id){
        if(!p.isEntityAlive()||!net.minecraft.server.MinecraftServer.getServer().getConfigurationManager().playerEntityList.contains(p))return true;
        for(ItemStack item:p.inventory.mainInventory)if(same(item,id))return true;
        for(Object object:p.openContainer.inventorySlots)if(same(((net.minecraft.inventory.Slot)object).getStack(),id))return true;
        for(Object object:p.worldObj.loadedEntityList)if(object instanceof net.minecraft.entity.item.EntityItem&&same(((net.minecraft.entity.item.EntityItem)object).getEntityItem(),id))return true;
        return false;
    }
    private static boolean same(ItemStack item,String id){return item!=null&&item.stackSize>0&&ToolboxData.isBox(item)&&ToolboxData.read(item).id.equals(id);}
    @SubscribeEvent public void used(net.minecraftforge.event.entity.player.PlayerInteractEvent e){capture(e.entityPlayer);}
    @SubscribeEvent public void mined(net.minecraftforge.event.world.BlockEvent.BreakEvent e){capture(e.getPlayer());}
    @SubscribeEvent public void attacked(net.minecraftforge.event.entity.player.AttackEntityEvent e){capture(e.entityPlayer);}
    private static void capture(net.minecraft.entity.player.EntityPlayer player){
        if(!(player instanceof EntityPlayerMP))return;EntityPlayerMP p=(EntityPlayerMP)player;ItemStack original=p.getHeldItem();if(!ToolboxData.isBox(original)||original.getItem()==ModItems.toolbox)return;ToolboxData data=ToolboxData.read(original);int hand=p.inventory.currentItem;
        ServerBridge.enqueue(()->{
            if(p.inventory.currentItem!=hand||exists(p,data.id))return;
            ItemStack current=p.inventory.mainInventory[hand];
            ItemStack extra=null;if(current!=null&&current.stackSize>1){extra=current.copy();extra.stackSize--;}
            update(p,hand,current==null||current.stackSize<=0?data.select(data.active):data.wrap(current));give(p,extra);sync(p);
        });
    }
    @SubscribeEvent public void broken(net.minecraftforge.event.entity.player.PlayerDestroyItemEvent e){
        if(!(e.entityPlayer instanceof EntityPlayerMP)||e.entityPlayer.worldObj.isRemote||!ToolboxData.isBox(e.original))return;EntityPlayerMP p=(EntityPlayerMP)e.entityPlayer;ToolboxData data=ToolboxData.read(e.original);int hand=p.inventory.currentItem;
        ServerBridge.enqueue(()->{if(exists(p,data.id))return;ItemStack box=data.select(data.active);ItemStack current=p.inventory.mainInventory[hand];if(current==null||current.stackSize<=0)update(p,hand,box);else give(p,box);sync(p);});
    }
}
