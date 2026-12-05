package ru.pizzamenu.toolbox;

import ru.pizzamenu.item.ModItems;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
/** The same brightness-preserving RGB mixture used by leather armour. */
public final class ToolboxColors {
    public static final int DEFAULT=0xa84b39;
    public static int stored(ItemStack stack){if(stack==null||stack.getTagCompound()==null)return -1;NBTTagCompound tag=stack.getTagCompound();if(stack.getItem()==ModItems.toolbox&&tag.getCompoundTag("display").hasKey("color"))return tag.getCompoundTag("display").getInteger("color")&0xffffff;NBTTagCompound box=tag.getCompoundTag(ToolboxData.TAG);return box.hasKey("color")?box.getInteger("color")&0xffffff:-1;}
    public static int color(ItemStack stack){int c=stored(stack);return c<0?DEFAULT:c;}
    public static void display(ItemStack stack,int color){if(color<0)return;if(stack.getTagCompound()==null)stack.setTagCompound(new NBTTagCompound());NBTTagCompound display=stack.getTagCompound().getCompoundTag("display");display.setInteger("color",color&0xffffff);stack.getTagCompound().setTag("display",display);}
    public static ItemStack icon(ItemStack stack){ItemStack icon=new ItemStack(ModItems.toolbox);display(icon,stored(stack));return icon;}
    public static int mix(int... colors){if(colors.length==0)throw new IllegalArgumentException("No colours");int r=0,g=0,b=0,brightness=0;for(int c:colors){int red=c>>16&255,green=c>>8&255,blue=c&255;r+=red;g+=green;b+=blue;brightness+=Math.max(red,Math.max(green,blue));}r/=colors.length;g/=colors.length;b/=colors.length;float bright=brightness/(float)colors.length;int max=Math.max(r,Math.max(g,b));if(max==0)return 0;r=(int)(r*bright/max);g=(int)(g*bright/max);b=(int)(b*bright/max);return r<<16|g<<8|b;}
}
