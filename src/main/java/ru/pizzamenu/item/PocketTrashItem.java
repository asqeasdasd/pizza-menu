package ru.pizzamenu.item;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.Text;
import ru.pizzamenu.trash.TrashContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** A reusable opener for the same personal trash as the programming instruction. */
public final class PocketTrashItem extends Item {
    public PocketTrashItem() {
        setUnlocalizedName("pizzamenu.pocket_trash");
        setTextureName("pizzamenu:pocket_trash");
        setCreativeTab(ModItems.tab);
        setMaxStackSize(1);
    }

    @Override public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && player.isEntityAlive() && !(player.openContainer instanceof TrashContainer))
            player.openGui(PizzaMenuMod.instance, 0, world, 0, 0, 0);
        return stack;
    }

    @Override @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List tooltip, boolean advanced) {
        tooltip.add(Text.tr("pizzamenu.trash.item_hint"));
    }
}
