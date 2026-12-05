package ru.pizzamenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
/** The same brightness-preserving RGB mixture used by leather armour. */
public final class ToolboxColors {
    public static final int DEFAULT=0xa84b39;
    public static int stored(ItemStack stack){if(stack==null||stack.func_77978_p()==null)return -1;NBTTagCompound tag=stack.func_77978_p();if(stack.func_77973_b()==ModItems.toolbox&&tag.func_74775_l("display").func_74764_b("color"))return tag.func_74775_l("display").func_74762_e("color")&0xffffff;NBTTagCompound box=tag.func_74775_l(ToolboxData.TAG);return box.func_74764_b("color")?box.func_74762_e("color")&0xffffff:-1;}
    public static int color(ItemStack stack){int c=stored(stack);return c<0?DEFAULT:c;}
    public static void display(ItemStack stack,int color){if(color<0)return;if(stack.func_77978_p()==null)stack.func_77982_d(new NBTTagCompound());NBTTagCompound display=stack.func_77978_p().func_74775_l("display");display.func_74768_a("color",color&0xffffff);stack.func_77978_p().func_74782_a("display",display);}
    public static ItemStack icon(ItemStack stack){ItemStack icon=new ItemStack(ModItems.toolbox);display(icon,stored(stack));return icon;}
    public static int mix(int... colors){if(colors.length==0)throw new IllegalArgumentException("No colours");int r=0,g=0,b=0,brightness=0;for(int c:colors){int red=c>>16&255,green=c>>8&255,blue=c&255;r+=red;g+=green;b+=blue;brightness+=Math.max(red,Math.max(green,blue));}r/=colors.length;g/=colors.length;b/=colors.length;float bright=brightness/(float)colors.length;int max=Math.max(r,Math.max(g,b));if(max==0)return 0;r=(int)(r*bright/max);g=(int)(g*bright/max);b=(int)(b*bright/max);return r<<16|g<<8|b;}
}
