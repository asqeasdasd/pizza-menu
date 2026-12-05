package ru.pizzamenu.item;
import net.minecraft.item.*;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.StatCollector;
import cpw.mods.fml.relauncher.*;
public final class DecorativeItems {
    public static final String[] KEYS=("0 1 2 3 4 5 6 7 8 9 A B C D E F G H I J K L M N O P Q R S T U V W X Y Z plus minus multiply divide equals arrow_left arrow_right arrow_up arrow_down check cross heart star warning info home clock gear lock key shield sword skull coin book bolt flame water currency_red currency_gold currency_green underscore dot comma exclamation question colon semicolon slash backslash quote apostrophe ampersand caret hash percent less less_equal greater greater_equal tilde brackets_left brackets_right brace_left brace_right paren_left paren_right color_red color_green color_blue color_cyan color_purple color_yellow color_white color_gray color_black forbidden heart_outline corner_tl corner_tr corner_bl corner_br tee_left tee_right tee_up tee_down crosshair circle circle_filled diagonal_ne diagonal_nw diagonal_se diagonal_sw arrow_ne arrow_nw arrow_se arrow_sw double_horizontal double_vertical shuffle_horizontal shuffle_vertical swap_horizontal rotate_ccw rotate_cw enter_left enter_right battery_low battery_full battery_empty radiation thermometer_cold thermometer_hot thermometer_normal thermometer_freeze thermometer_max download upload crown firework potions anchor flask sun moon snow rain cloud waves flag flag_white unlock target ghost radar eye hourglass timer_stopwatch refresh loop power volume mute music infinity cube portal rocket planet leaf pickaxe wrench trash copy paste keyboard calculator stack64 not_equal at backtick").split(" ");
    public static final class Icons extends Item {
        private net.minecraft.util.IIcon[] textures;
        public Icons(){setUnlocalizedName("pizzamenu.icon");setHasSubtypes(true);setMaxDamage(0);setCreativeTab(ModItems.tab);}
        @Override public String getItemStackDisplayName(ItemStack stack){int id=Math.max(0,Math.min(KEYS.length-1,stack.getItemDamage()));return StatCollector.translateToLocal("pizzamenu.icon.prefix")+": "+StatCollector.translateToLocal("pizzamenu.icon.label."+KEYS[id]);}
        @Override @SideOnly(Side.CLIENT) public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister register){textures=new net.minecraft.util.IIcon[KEYS.length];for(int i=0;i<KEYS.length;i++)textures[i]=register.registerIcon("pizzamenu:icons/"+KEYS[i]);}
        @Override @SideOnly(Side.CLIENT) public net.minecraft.util.IIcon getIconFromDamage(int damage){return textures[Math.max(0,Math.min(textures.length-1,damage))];}
        @Override @SideOnly(Side.CLIENT) public void getSubItems(Item item,CreativeTabs tab,java.util.List list){for(int i=0;i<KEYS.length;i++)list.add(new ItemStack(this,1,i));}
    }
    public static final class Heads extends Item {
        public Heads(){setUnlocalizedName("pizzamenu.player_head");setTextureName("pizzamenu:icons/head");}
        @Override public String getItemStackDisplayName(ItemStack stack){String name=stack.getTagCompound()==null?"?":stack.getTagCompound().getString("PizzaName");return StatCollector.translateToLocal("pizzamenu.head.prefix")+": "+name;}
        @Override @SideOnly(Side.CLIENT) public void getSubItems(Item item,CreativeTabs tab,java.util.List list){}
    }
}
