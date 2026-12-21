package ru.pizzamenu;

import static org.junit.Assert.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.Test;
import ru.pizzamenu.item.PocketTrashItem;
import ru.pizzamenu.item.PocketTrashRecipe;

public class PocketTrashRecipeTest {
    @Test public void matchesRequestedGridAndRejectsWrongIngredients() {
        Item bars = new Item(), plate = new Item(), ingot = new Item(), pearl = new Item(), block = new Item();
        Item emptyBucket = new Item(), lava = new Item().setContainerItem(emptyBucket);
        PocketTrashItem output = new PocketTrashItem();
        PocketTrashRecipe recipe = new PocketTrashRecipe(output, new ItemStack(bars), new ItemStack(plate),
            new ItemStack(ingot), new ItemStack(pearl), new ItemStack(block), new ItemStack(lava));
        InventoryCrafting grid = new InventoryCrafting(new Container() {
            public boolean canInteractWith(EntityPlayer player) { return true; }
        }, 3, 3);
        Item[] ingredients = {bars, plate, ingot, ingot, pearl, ingot, block, lava, block};
        for (int i = 0; i < ingredients.length; i++) grid.setInventorySlotContents(i, new ItemStack(ingredients[i]));
        assertTrue(recipe.matches(grid, null));
        ItemStack result = recipe.getCraftingResult(grid);
        assertSame(output, result.getItem());
        assertEquals(1, result.stackSize);
        assertEquals(1, output.getItemStackLimit());
        assertSame(emptyBucket, grid.getStackInSlot(7).getItem().getContainerItem());
        grid.setInventorySlotContents(4, new ItemStack(ingot));
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(4, new ItemStack(pearl));
        grid.setInventorySlotContents(7, new ItemStack(emptyBucket));
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(7, null);
        assertFalse(recipe.matches(grid, null));
    }
}
