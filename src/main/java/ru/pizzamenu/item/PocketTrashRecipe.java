package ru.pizzamenu.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;

/** Vanilla shaped crafting preserves the lava bucket's empty container item. */
public final class PocketTrashRecipe extends ShapedRecipes {
    public PocketTrashRecipe(Item output, ItemStack bars, ItemStack plate, ItemStack ingot,
                             ItemStack pearl, ItemStack ironBlock, ItemStack lavaBucket) {
        super(3, 3, new ItemStack[]{
            bars.copy(), plate.copy(), ingot.copy(),
            ingot.copy(), pearl.copy(), ingot.copy(),
            ironBlock.copy(), lavaBucket.copy(), ironBlock.copy()
        }, new ItemStack(output));
    }
}
