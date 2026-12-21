package ru.pizzamenu;

import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.Test;
import ru.pizzamenu.item.PizzaSliceItem;
import ru.pizzamenu.item.RawPizzaRecipe;

public class RawPizzaRecipeTest {
    @Test public void acceptsTheRequestedIngredientsAndRejectsAnEmptyMilkBucket() {
        Item raw = new Item(), steak = new Item(), egg = new Item(), wheat = new Item(), bucket = new Item();
        Item milk = new Item().setContainerItem(bucket);
        RawPizzaRecipe recipe = new RawPizzaRecipe(raw, new ItemStack(steak), new ItemStack(milk), new ItemStack(egg), new ItemStack(wheat));
        InventoryCrafting grid = new InventoryCrafting(new Container() {
            public boolean canInteractWith(EntityPlayer player) { return true; }
        }, 3, 3);
        Item[] items = {null, null, steak, steak, milk, egg, wheat, wheat, wheat};
        for (int i = 0; i < items.length; i++) if (items[i] != null) grid.setInventorySlotContents(i, new ItemStack(items[i]));
        assertTrue(recipe.matches(grid, null));
        assertSame(raw, recipe.getCraftingResult(grid).getItem());
        assertEquals(1, recipe.getCraftingResult(grid).stackSize);
        assertSame(bucket, grid.getStackInSlot(4).getItem().getContainerItem());
        grid.setInventorySlotContents(4, new ItemStack(bucket));
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(4, new ItemStack(milk));
        grid.setInventorySlotContents(1, new ItemStack(wheat));
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(1, null);
        grid.setInventorySlotContents(7, null);
        assertFalse(recipe.matches(grid, null));
    }

    @Test public void cookedSliceIsAvailableInTheItemListAndRetainsItsExistingName() {
        PizzaSliceItem slice = new PizzaSliceItem();
        List<ItemStack> visible = new ArrayList<>();
        slice.getSubItems(slice, null, visible);
        assertEquals(1, visible.size());
        assertSame(slice, visible.get(0).getItem());
        assertEquals("item.pizzamenu.tab_icon", slice.getUnlocalizedName());
        assertEquals(64, slice.getItemStackLimit());
        assertEquals(0, slice.getMaxItemUseDuration(new ItemStack(slice)));
    }
}
