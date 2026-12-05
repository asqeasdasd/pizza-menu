package ru.pizzamenu;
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
    private static void give(EntityPlayerMP p,ItemStack item){if(item==null||item.field_77994_a<=0)return;p.field_71071_by.func_70441_a(item);if(item.field_77994_a>0)p.func_71019_a(item,false);}
    public static class Handler implements IMessageHandler<Request,IMessage>{public IMessage onMessage(Request r,MessageContext context){EntityPlayerMP p=context.getServerHandler().field_147369_b;ServerBridge.enqueue(()->apply(p,r));return null;}}
    private static void apply(EntityPlayerMP p,Request r){
        if(p.field_71071_by.field_70461_c!=r.hand||!p.func_70089_S())return;ItemStack held=p.field_71071_by.field_70462_a[r.hand];if(!ToolboxData.isBox(held))return;
        ToolboxData data=ToolboxData.read(held);boolean initialized=held.func_77978_p()!=null&&held.func_77978_p().func_74775_l(ToolboxData.TAG).func_74764_b("id");if(initialized?!data.id.equals(r.id):!r.id.isEmpty())return;
        if(r.operation==0){update(p,r.hand,data.wrap(held));return;}
        if(r.operation==1&&(r.slot<0||r.slot>7)||r.operation==3&&(r.slot<0||r.slot>7||r.target<0||r.target>35||r.target==r.hand)||r.operation==4&&(r.slot<0||r.slot>7)||r.operation==5&&(r.slot<0||r.slot>7||r.target<0||r.target>(r.insert?8:7)))return;
        if(r.operation==3){ItemStack add=p.field_71071_by.field_70462_a[r.target];if(data.shown(held,r.slot)!=null||add==null||add.field_77994_a<=0||ToolboxData.isBox(add))return;data.items[r.slot]=add.func_77946_l();try{if(net.minecraft.nbt.CompressedStreamTools.func_74798_a(data.wrap(held).func_77955_b(new net.minecraft.nbt.NBTTagCompound())).length>24000){p.func_145747_a(new net.minecraft.util.ChatComponentTranslation("pizzamenu.toolbox.large"));return;}}catch(Exception e){return;}p.field_71071_by.field_70462_a[r.target]=null;update(p,r.hand,data.wrap(held));return;}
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
    private static void update(EntityPlayerMP p,int slot,ItemStack value){p.field_71071_by.field_70462_a[slot]=value;sync(p);}
    private static void sync(EntityPlayerMP p){p.field_71071_by.func_70296_d();p.field_71069_bz.func_75142_b();}
    @SubscribeEvent public void finished(net.minecraftforge.event.entity.player.PlayerUseItemEvent.Finish e){if(e.entityPlayer.field_70170_p.field_72995_K||!ToolboxData.isBox(e.item))return;ToolboxData data=ToolboxData.read(e.item);e.result=e.result==null||e.result.field_77994_a<=0?data.select(data.active):data.wrap(e.result);}
    private static boolean exists(EntityPlayerMP p,String id){
        if(!p.func_70089_S()||!net.minecraft.server.MinecraftServer.func_71276_C().func_71203_ab().field_72404_b.contains(p))return true;
        for(ItemStack item:p.field_71071_by.field_70462_a)if(same(item,id))return true;
        for(Object object:p.field_71070_bA.field_75151_b)if(same(((net.minecraft.inventory.Slot)object).func_75211_c(),id))return true;
        for(Object object:p.field_70170_p.field_72996_f)if(object instanceof net.minecraft.entity.item.EntityItem&&same(((net.minecraft.entity.item.EntityItem)object).func_92059_d(),id))return true;
        return false;
    }
    private static boolean same(ItemStack item,String id){return item!=null&&item.field_77994_a>0&&ToolboxData.isBox(item)&&ToolboxData.read(item).id.equals(id);}
    @SubscribeEvent public void used(net.minecraftforge.event.entity.player.PlayerInteractEvent e){capture(e.entityPlayer);}
    @SubscribeEvent public void mined(net.minecraftforge.event.world.BlockEvent.BreakEvent e){capture(e.getPlayer());}
    @SubscribeEvent public void attacked(net.minecraftforge.event.entity.player.AttackEntityEvent e){capture(e.entityPlayer);}
    private static void capture(net.minecraft.entity.player.EntityPlayer player){
        if(!(player instanceof EntityPlayerMP))return;EntityPlayerMP p=(EntityPlayerMP)player;ItemStack original=p.func_70694_bm();if(!ToolboxData.isBox(original)||original.func_77973_b()==ModItems.toolbox)return;ToolboxData data=ToolboxData.read(original);int hand=p.field_71071_by.field_70461_c;
        ServerBridge.enqueue(()->{
            if(p.field_71071_by.field_70461_c!=hand||exists(p,data.id))return;
            ItemStack current=p.field_71071_by.field_70462_a[hand];
            ItemStack extra=null;if(current!=null&&current.field_77994_a>1){extra=current.func_77946_l();extra.field_77994_a--;}
            update(p,hand,current==null||current.field_77994_a<=0?data.select(data.active):data.wrap(current));give(p,extra);sync(p);
        });
    }
    @SubscribeEvent public void broken(net.minecraftforge.event.entity.player.PlayerDestroyItemEvent e){
        if(!(e.entityPlayer instanceof EntityPlayerMP)||e.entityPlayer.field_70170_p.field_72995_K||!ToolboxData.isBox(e.original))return;EntityPlayerMP p=(EntityPlayerMP)e.entityPlayer;ToolboxData data=ToolboxData.read(e.original);int hand=p.field_71071_by.field_70461_c;
        ServerBridge.enqueue(()->{if(exists(p,data.id))return;ItemStack box=data.select(data.active);ItemStack current=p.field_71071_by.field_70462_a[hand];if(current==null||current.field_77994_a<=0)update(p,hand,box);else give(p,box);sync(p);});
    }
}
