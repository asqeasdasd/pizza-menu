package ru.pizzamenu.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;

/** Two steaks, milk, egg and a wheat base, in the requested 3x3 arrangement. */
public final class RawPizzaRecipe extends ShapedRecipes {
    public RawPizzaRecipe(Item output, ItemStack steak, ItemStack milk, ItemStack egg, ItemStack wheat) {
        super(3, 3, new ItemStack[]{
            null, null, steak.copy(),
            steak.copy(), milk.copy(), egg.copy(),
            wheat.copy(), wheat.copy(), wheat.copy()
        }, new ItemStack(output));
    }
}
