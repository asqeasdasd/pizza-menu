package ru.pizzamenu.item;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.Text;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Keeps the existing tab_icon registry ID and texture while making the slice usable. */
public final class PizzaSliceItem extends Item {
    public PizzaSliceItem() {
        setUnlocalizedName("pizzamenu.tab_icon");
        setTextureName("pizzamenu:pizza_tab");
        setCreativeTab(ModItems.tab);
    }
    @Override public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) PizzaMenuMod.proxy.pizzaMenu();
        return stack;
    }
    @Override @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List tooltip, boolean advanced) {
        tooltip.add(Text.tr("pizzamenu.pizza.open_hint"));
    }
}
