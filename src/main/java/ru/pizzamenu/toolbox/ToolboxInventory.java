package ru.pizzamenu.toolbox;

import ru.pizzamenu.item.ModItems;



import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public final class ToolboxInventory {
    static void give(EntityPlayerMP p,ItemStack item){if(item==null||item.stackSize<=0)return;p.inventory.addItemStackToInventory(item);if(item.stackSize>0)p.dropPlayerItemWithRandomChoice(item,false);}
    static void apply(EntityPlayerMP p,ToolboxWire.Request r){
        ToolboxGuard.reconcile(p);
        if(p.inventory.currentItem!=r.hand||!p.isEntityAlive())return;ItemStack held=p.inventory.mainInventory[r.hand];if(!ToolboxData.isBox(held))return;
        ToolboxData data=ToolboxData.read(held);boolean initialized=held.getTagCompound()!=null&&held.getTagCompound().getCompoundTag(ToolboxData.TAG).hasKey("id");if(initialized?!data.id.equals(r.id):!r.id.isEmpty())return;
        if(r.operation==0){update(p,r.hand,data.wrap(held));return;}
        if(r.operation==1&&(r.slot<0||r.slot>7)||r.operation==3&&(r.slot<0||r.slot>7||r.target<0||r.target>35||r.target==r.hand)||r.operation==4&&(r.slot<0||r.slot>7)||r.operation==5&&(r.slot<0||r.slot>7||r.target<0||r.target>(r.insert?8:7)))return;
        if(r.operation==3){ItemStack add=p.inventory.mainInventory[r.target];if(data.shown(held,r.slot)!=null||add==null||add.stackSize<=0||ToolboxData.isBox(add))return;data.items[r.slot]=add.copy();try{if(net.minecraft.nbt.CompressedStreamTools.compress(data.wrap(held).writeToNBT(new net.minecraft.nbt.NBTTagCompound())).length>24000){p.addChatMessage(new net.minecraft.util.ChatComponentTranslation("pizzamenu.toolbox.large"));return;}}catch(java.io.IOException e){return;}p.inventory.mainInventory[r.target]=null;update(p,r.hand,data.wrap(held));return;}
        if(r.operation==5){data.move(r.slot,r.target,r.insert);update(p,r.hand,data.wrap(held));return;}
        int old=data.active;if(r.operation==1&&(data.shown(held,r.slot)==null||data.active==r.slot))return;
        ItemStack overflow=data.storeHeld(held),next;
        if(r.operation==1)next=data.select(r.slot);
        else if(r.operation==2)next=data.wrap(null);
        else if(r.operation==4){ItemStack removed=data.items[r.slot];data.items[r.slot]=null;next=data.select(old==r.slot?-1:old);update(p,r.hand,next);give(p,removed);give(p,overflow);sync(p);return;}
        else if(r.operation==6){int selected=-1;for(int i=0;i<8;i++){int candidate=old<0?i:(old+(r.slot<0?-1:1)*(i+1)+64)%8;if(data.items[candidate]!=null){selected=candidate;break;}}next=data.select(selected);}
        else next=data.wrap(null);
        update(p,r.hand,next);give(p,overflow);sync(p);
    }
    static void update(EntityPlayerMP p,int slot,ItemStack value){p.inventory.mainInventory[slot]=value;ToolboxGuard.remember(p);sync(p);}
    static void sync(EntityPlayerMP p){p.inventory.markDirty();p.inventoryContainer.detectAndSendChanges();}
}
