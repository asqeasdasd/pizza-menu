package ru.pizzamenu;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.creativetab.CreativeTabs;
/** Calculator item opens the same singleton window as a program instruction. */
public final class ModItems {
    public static Item calculator,icons,heads,toolbox,tabIcon;
    public static CreativeTabs tab;
    private static final class TabIconItem extends Item {
        TabIconItem(){func_77655_b("pizzamenu.tab_icon");func_111206_d("pizzamenu:pizza_tab");}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public void func_150895_a(Item item,CreativeTabs group,java.util.List list){}
    }
    private static final class CalculatorItem extends Item {
        CalculatorItem(){func_77655_b("pizzamenu.calculator");func_111206_d("pizzamenu:calculator");func_77637_a(tab);}
        @Override public net.minecraft.item.ItemStack func_77659_a(net.minecraft.item.ItemStack stack,net.minecraft.world.World world,net.minecraft.entity.player.EntityPlayer player){
            if(world.field_72995_K)PizzaMenuMod.proxy.calculator("");return stack;
        }
    }
    private static final class ToolboxItem extends Item {
        @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) private net.minecraft.util.IIcon overlay;
        ToolboxItem(){func_77655_b("pizzamenu.toolbox");func_111206_d("pizzamenu:toolbox");func_77637_a(tab);func_77625_d(1);}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public boolean func_77623_v(){return true;}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public net.minecraft.util.IIcon func_77618_c(int damage,int pass){return pass==0?field_77791_bV:overlay;}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public int func_82790_a(net.minecraft.item.ItemStack stack,int pass){return pass==0?ToolboxColors.color(stack):0xffffff;}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public void func_94581_a(net.minecraft.client.renderer.texture.IIconRegister register){field_77791_bV=register.func_94245_a("pizzamenu:toolbox_body");overlay=register.func_94245_a("pizzamenu:toolbox_overlay");}
    }
    public static void recipes(){
        net.minecraft.block.Block lid=GameRegistry.findBlock("etfuturum","iron_trapdoor");if(lid==null)lid=GameRegistry.findBlock("minecraft","heavy_weighted_pressure_plate");
        GameRegistry.addRecipe(new net.minecraftforge.oredict.ShapedOreRecipe(new net.minecraft.item.ItemStack(toolbox),"GLG","RSR","GEG",
            'G',"nuggetGold",'L',lid,
            'R',new net.minecraft.item.ItemStack(GameRegistry.findBlock("minecraft","carpet"),1,14),
            'S',GameRegistry.findItem("minecraft","nether_star"),'E',GameRegistry.findBlock("minecraft","ender_chest"))); 
        GameRegistry.addRecipe(new ToolboxDyeRecipe());
        GameRegistry.addRecipe(new net.minecraft.item.ItemStack(calculator),
            "GAG","WRB","BPW",
            'G',GameRegistry.findItem("minecraft","gold_ingot"),
            'A',GameRegistry.findBlock("minecraft","glass"),
            'W',GameRegistry.findBlock("minecraft","wooden_button"),
            'R',GameRegistry.findBlock("minecraft","redstone_block"),
            'B',GameRegistry.findBlock("minecraft","stone_button"),
            'P',GameRegistry.findBlock("minecraft","light_weighted_pressure_plate"));
    }
    public static void register(){
        tab=new CreativeTabs(CreativeTabs.field_78032_a.length,"pizzamenu"){@Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public Item func_78016_d(){return tabIcon;}};
        tabIcon=new TabIconItem();GameRegistry.registerItem(tabIcon,"tab_icon");
        toolbox=new ToolboxItem();GameRegistry.registerItem(toolbox,"toolbox");
        calculator=new CalculatorItem();
        GameRegistry.registerItem(calculator,"calculator");
        icons=new DecorativeItems.Icons();heads=new DecorativeItems.Heads();heads.func_77637_a(tab);GameRegistry.registerItem(icons,"icon");GameRegistry.registerItem(heads,"player_head");
    }
}
