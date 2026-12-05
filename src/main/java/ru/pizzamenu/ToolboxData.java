package ru.pizzamenu;
import java.util.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
/** Each physical box carries its own inventory, including while represented by a tool. */
public final class ToolboxData {
    public static final String TAG="PizzaToolbox";
    public final ItemStack[] items=new ItemStack[8];public String id=UUID.randomUUID().toString();public int active=-1,color=-1;public String name="",toolName="";
    public static boolean isBox(ItemStack stack){return stack!=null&&(stack.func_77973_b()==ModItems.toolbox||stack.func_77978_p()!=null&&stack.func_77978_p().func_74764_b(TAG));}
    public static ToolboxData read(ItemStack stack){
        ToolboxData data=new ToolboxData();if(!isBox(stack)||stack.func_77978_p()==null)return data;
        NBTTagCompound tag=stack.func_77978_p().func_74775_l(TAG);String id=tag.func_74779_i("id");try{UUID.fromString(id);data.id=id;}catch(IllegalArgumentException ignored){}
        data.color=ToolboxColors.stored(stack);
        data.name=tag.func_74779_i("name");data.toolName=tag.func_74779_i("toolName");if(stack.func_77973_b()!=ModItems.toolbox&&tag.func_74764_b("toolName")){String current=stack.func_82837_s()?stack.func_82833_r():"";if(!current.equals(data.toolName))data.name=current;}if(stack.func_77973_b()==ModItems.toolbox)data.name=stack.func_82837_s()?stack.func_82833_r():"";
        data.active=tag.func_74764_b("active")?tag.func_74762_e("active"):-1;if(data.active<0||data.active>7)data.active=-1;
        NBTTagList list=tag.func_150295_c("items",10);for(int i=0;i<Math.min(8,list.func_74745_c());i++){NBTTagCompound entry=list.func_150305_b(i);int slot=entry.func_74762_e("slot");ItemStack item=ItemStack.func_77949_a(entry);if(slot>=0&&slot<8&&item!=null&&item.field_77994_a>0&&!isBox(item))data.items[slot]=item;}
        return data;
    }
    public NBTTagCompound nbt(){NBTTagCompound tag=new NBTTagCompound();tag.func_74778_a("id",id);if(color>=0)tag.func_74768_a("color",color&0xffffff);tag.func_74778_a("name",name);tag.func_74778_a("toolName",toolName);tag.func_74768_a("active",active);NBTTagList list=new NBTTagList();for(int i=0;i<8;i++)if(items[i]!=null&&items[i].field_77994_a>0){NBTTagCompound entry=items[i].func_77955_b(new NBTTagCompound());entry.func_74768_a("slot",i);list.func_74742_a(entry);}tag.func_74782_a("items",list);return tag;}
    public ItemStack wrap(ItemStack stack){ItemStack out=stack==null?new ItemStack(ModItems.toolbox):stack.func_77946_l();out.field_77994_a=1;toolName=out.func_77973_b()==ModItems.toolbox?"":out.func_82837_s()?out.func_82833_r():"";if(out.func_77973_b()==ModItems.toolbox){if(!name.isEmpty())out.func_151001_c(name);ToolboxColors.display(out,color);}if(out.func_77978_p()==null)out.func_77982_d(new NBTTagCompound());out.func_77978_p().func_74782_a(TAG,nbt());return out;}
    public static ItemStack clean(ItemStack stack){ItemStack out=stack.func_77946_l();if(out.func_77978_p()!=null){out.func_77978_p().func_82580_o(TAG);if(out.func_77978_p().func_82582_d())out.func_77982_d(null);}return out;}
    /** Returns a changed/extra item if it cannot merge with the remaining stack. */
    public ItemStack storeHeld(ItemStack held){
        if(active<0||held==null||held.func_77973_b()==ModItems.toolbox||held.field_77994_a<=0){active=-1;return null;}
        ItemStack tool=clean(held),remaining=items[active];int slot=active;active=-1;
        if(remaining==null){items[slot]=tool;return null;}
        if(tool.func_77969_a(remaining)&&ItemStack.func_77970_a(tool,remaining)&&tool.field_77994_a+remaining.field_77994_a<=remaining.func_77976_d()){remaining.field_77994_a+=tool.field_77994_a;return null;}return tool;
    }
    public ItemStack select(int slot){active=-1;if(slot<0||slot>=8||items[slot]==null)return wrap(null);ItemStack tool=items[slot].func_77946_l();tool.field_77994_a=1;if(--items[slot].field_77994_a<=0)items[slot]=null;active=slot;return wrap(tool);}
    public ItemStack shown(ItemStack held,int slot){ItemStack rest=items[slot];if(slot!=active)return rest;if(held==null||held.func_77973_b()==ModItems.toolbox)return rest;ItemStack tool=clean(held);if(rest!=null&&tool.func_77969_a(rest)&&ItemStack.func_77970_a(tool,rest))tool.field_77994_a+=rest.field_77994_a;return tool;}
    public void move(int source,int target,boolean insert){int[] order=Reorder.move(new int[]{0,1,2,3,4,5,6,7},source,target,insert);ItemStack[] old=items.clone();int selected=active;for(int i=0;i<8;i++){items[i]=old[order[i]];if(order[i]==selected)active=i;}}
}
