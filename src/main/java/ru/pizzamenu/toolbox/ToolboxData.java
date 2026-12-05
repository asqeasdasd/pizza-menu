package ru.pizzamenu.toolbox;

import ru.pizzamenu.item.ModItems;

import ru.pizzamenu.menu.Reorder;
import java.util.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
/** Each physical box carries its own inventory, including while represented by a tool. */
public final class ToolboxData {
    public static final String TAG="PizzaToolbox";
    public final ItemStack[] items=new ItemStack[8];public String id=UUID.randomUUID().toString();public int active=-1,color=-1;public String name="",toolName="";
    public static boolean isBox(ItemStack stack){return stack!=null&&(stack.getItem()==ModItems.toolbox||stack.getTagCompound()!=null&&stack.getTagCompound().hasKey(TAG));}
    public static ToolboxData read(ItemStack stack){
        ToolboxData data=new ToolboxData();if(!isBox(stack)||stack.getTagCompound()==null)return data;
        NBTTagCompound tag=stack.getTagCompound().getCompoundTag(TAG);String id=tag.getString("id");try{UUID.fromString(id);data.id=id;}catch(IllegalArgumentException ignored){}
        data.color=ToolboxColors.stored(stack);
        data.name=tag.getString("name");data.toolName=tag.getString("toolName");if(stack.getItem()!=ModItems.toolbox&&tag.hasKey("toolName")){String current=stack.hasDisplayName()?stack.getDisplayName():"";if(!current.equals(data.toolName))data.name=current;}if(stack.getItem()==ModItems.toolbox)data.name=stack.hasDisplayName()?stack.getDisplayName():"";
        data.active=tag.hasKey("active")?tag.getInteger("active"):-1;if(data.active<0||data.active>7)data.active=-1;
        NBTTagList list=tag.getTagList("items",10);for(int i=0;i<Math.min(8,list.tagCount());i++){NBTTagCompound entry=list.getCompoundTagAt(i);int slot=entry.getInteger("slot");ItemStack item=ItemStack.loadItemStackFromNBT(entry);if(slot>=0&&slot<8&&item!=null&&item.stackSize>0&&!isBox(item))data.items[slot]=item;}
        return data;
    }
    public NBTTagCompound nbt(){NBTTagCompound tag=new NBTTagCompound();tag.setString("id",id);if(color>=0)tag.setInteger("color",color&0xffffff);tag.setString("name",name);tag.setString("toolName",toolName);tag.setInteger("active",active);NBTTagList list=new NBTTagList();for(int i=0;i<8;i++)if(items[i]!=null&&items[i].stackSize>0){NBTTagCompound entry=items[i].writeToNBT(new NBTTagCompound());entry.setInteger("slot",i);list.appendTag(entry);}tag.setTag("items",list);return tag;}
    public ItemStack wrap(ItemStack stack){ItemStack out=stack==null?new ItemStack(ModItems.toolbox):stack.copy();out.stackSize=1;toolName=out.getItem()==ModItems.toolbox?"":out.hasDisplayName()?out.getDisplayName():"";if(out.getItem()==ModItems.toolbox){if(!name.isEmpty())out.setStackDisplayName(name);ToolboxColors.display(out,color);}if(out.getTagCompound()==null)out.setTagCompound(new NBTTagCompound());out.getTagCompound().setTag(TAG,nbt());return out;}
    public static ItemStack clean(ItemStack stack){ItemStack out=stack.copy();if(out.getTagCompound()!=null){out.getTagCompound().removeTag(TAG);if(out.getTagCompound().hasNoTags())out.setTagCompound(null);}return out;}
    /** Returns a changed/extra item if it cannot merge with the remaining stack. */
    public ItemStack storeHeld(ItemStack held){
        if(active<0||held==null||held.getItem()==ModItems.toolbox||held.stackSize<=0){active=-1;return null;}
        ItemStack tool=clean(held),remaining=items[active];int slot=active;active=-1;
        if(remaining==null){items[slot]=tool;return null;}
        if(tool.isItemEqual(remaining)&&ItemStack.areItemStackTagsEqual(tool,remaining)&&tool.stackSize+remaining.stackSize<=remaining.getMaxStackSize()){remaining.stackSize+=tool.stackSize;return null;}return tool;
    }
    public ItemStack select(int slot){active=-1;if(slot<0||slot>=8||items[slot]==null)return wrap(null);ItemStack tool=items[slot].copy();tool.stackSize=1;if(--items[slot].stackSize<=0)items[slot]=null;active=slot;return wrap(tool);}
    public ItemStack shown(ItemStack held,int slot){ItemStack rest=items[slot];if(slot!=active)return rest;if(held==null||held.getItem()==ModItems.toolbox)return rest;ItemStack tool=clean(held);if(rest!=null&&tool.isItemEqual(rest)&&ItemStack.areItemStackTagsEqual(tool,rest))tool.stackSize+=rest.stackSize;return tool;}
    public void move(int source,int target,boolean insert){int[] order=Reorder.move(new int[]{0,1,2,3,4,5,6,7},source,target,insert);ItemStack[] old=items.clone();int selected=active;for(int i=0;i<8;i++){items[i]=old[order[i]];if(order[i]==selected)active=i;}}
}
