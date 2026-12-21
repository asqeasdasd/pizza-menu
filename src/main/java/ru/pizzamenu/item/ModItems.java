package ru.pizzamenu.item;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.toolbox.ToolboxColors;
import ru.pizzamenu.toolbox.ToolboxDyeRecipe;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.creativetab.CreativeTabs;
/** Calculator item opens the same singleton window as a program instruction. */
public final class ModItems {
    public static Item calculator,icons,heads,toolbox,tabIcon,pocketTrash,rawPizza;
    public static CreativeTabs tab;
    private static final class CalculatorItem extends Item {
        CalculatorItem(){setUnlocalizedName("pizzamenu.calculator");setTextureName("pizzamenu:calculator");setCreativeTab(tab);}
        @Override public net.minecraft.item.ItemStack onItemRightClick(net.minecraft.item.ItemStack stack,net.minecraft.world.World world,net.minecraft.entity.player.EntityPlayer player){
            if(world.isRemote)PizzaMenuMod.proxy.calculator("");return stack;
        }
    }
    private static final class ToolboxItem extends Item {
        @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) private net.minecraft.util.IIcon overlay;
        ToolboxItem(){setUnlocalizedName("pizzamenu.toolbox");setTextureName("pizzamenu:toolbox");setCreativeTab(tab);setMaxStackSize(1);}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public boolean requiresMultipleRenderPasses(){return true;}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public net.minecraft.util.IIcon getIconFromDamageForRenderPass(int damage,int pass){return pass==0?itemIcon:overlay;}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public int getColorFromItemStack(net.minecraft.item.ItemStack stack,int pass){return pass==0?ToolboxColors.color(stack):0xffffff;}
        @Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister register){itemIcon=register.registerIcon("pizzamenu:toolbox_body");overlay=register.registerIcon("pizzamenu:toolbox_overlay");}
    }
    public static void recipes(){
        GameRegistry.addRecipe(new RawPizzaRecipe(rawPizza,
            new net.minecraft.item.ItemStack(GameRegistry.findItem("minecraft", "cooked_beef")),
            new net.minecraft.item.ItemStack(GameRegistry.findItem("minecraft", "milk_bucket")),
            new net.minecraft.item.ItemStack(GameRegistry.findItem("minecraft", "egg")),
            new net.minecraft.item.ItemStack(GameRegistry.findItem("minecraft", "wheat"))));
        GameRegistry.addSmelting(rawPizza, new net.minecraft.item.ItemStack(tabIcon), .2f);
        GameRegistry.addRecipe(new PocketTrashRecipe(pocketTrash,
            new net.minecraft.item.ItemStack(GameRegistry.findBlock("minecraft", "iron_bars")),
            new net.minecraft.item.ItemStack(GameRegistry.findBlock("minecraft", "heavy_weighted_pressure_plate")),
            new net.minecraft.item.ItemStack(GameRegistry.findItem("minecraft", "iron_ingot")),
            new net.minecraft.item.ItemStack(GameRegistry.findItem("minecraft", "ender_pearl")),
            new net.minecraft.item.ItemStack(GameRegistry.findBlock("minecraft", "iron_block")),
            new net.minecraft.item.ItemStack(GameRegistry.findItem("minecraft", "lava_bucket"))));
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
        tab=new CreativeTabs(CreativeTabs.creativeTabArray.length,"pizzamenu"){@Override @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT) public Item getTabIconItem(){return tabIcon;}};
        tabIcon=new PizzaSliceItem();GameRegistry.registerItem(tabIcon,"tab_icon");
        rawPizza=new Item().setUnlocalizedName("pizzamenu.raw_pizza").setTextureName("pizzamenu:raw_pizza").setCreativeTab(tab);
        GameRegistry.registerItem(rawPizza,"raw_pizza");
        toolbox=new ToolboxItem();GameRegistry.registerItem(toolbox,"toolbox");
        pocketTrash=new PocketTrashItem();GameRegistry.registerItem(pocketTrash,"pocket_trash");
        calculator=new CalculatorItem();
        GameRegistry.registerItem(calculator,"calculator");
        icons=new DecorativeItems.Icons();heads=new DecorativeItems.Heads();heads.setCreativeTab(tab);GameRegistry.registerItem(icons,"icon");GameRegistry.registerItem(heads,"player_head");
    }
}
