package ru.pizzamenu.trash;

import static org.junit.Assert.*;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.Test;

public class TrashPersistenceTest {
    @Test public void savesLargeCountsAndNbtAndExplicitlyClears() throws Exception {
        Item item = new Item();
        // Seed the registry without starting Minecraft's FML LaunchClassLoader.
        java.lang.reflect.Method register = Item.itemRegistry.getClass().getDeclaredMethod("addObjectRaw", int.class, String.class, Object.class);
        register.setAccessible(true);
        register.invoke(Item.itemRegistry, 31990, "pizzamenu:test_trash_storage", item);
        TrashInventory original = new TrashInventory();
        ItemStack source = new ItemStack(item, 64);
        source.setTagCompound(new NBTTagCompound());
        source.getTagCompound().setString("Label", "preserved");
        for (int i = 0; i < 128; i++) original.insert(0, source.copy(), 64);
        TrashInventory reopened = new TrashInventory();
        reopened.load(original.save());
        assertEquals(8192, reopened.counts[0]);
        assertEquals(1, reopened.getStackInSlot(0).stackSize);
        assertEquals("preserved", reopened.take(0, 64).getTagCompound().getString("Label"));
        reopened.clear();
        TrashInventory afterClear = new TrashInventory();
        afterClear.load(reopened.save());
        assertEquals(0, afterClear.counts[0]);
        assertNull(afterClear.getStackInSlot(0));
    }

    @Test public void clearButtonLeavesInventoryAndCursorAlone() {
        InventoryPlayer inventory = new InventoryPlayer(null);
        TrashContainer container = new TrashContainer(inventory);
        Item item = new Item();
        inventory.setItemStack(new ItemStack(item, 64));
        container.clickTrash(0, 0, inventory);
        inventory.setItemStack(new ItemStack(item, 7));
        inventory.setInventorySlotContents(9, new ItemStack(item, 32));
        container.clearContents();
        assertEquals(0, container.counts[0]);
        assertNull(container.getSlot(0).getStack());
        assertEquals(7, inventory.getItemStack().stackSize);
        assertEquals(32, inventory.getStackInSlot(9).stackSize);
        assertFalse(container.enchantItem(null, 99));
    }

    @Test public void emptySavedStateDoesNotRetainOldItems() {
        TrashInventory inventory = new TrashInventory();
        inventory.insert(0, new ItemStack(new Item(), 64), 64);
        inventory.load(new NBTTagCompound());
        assertEquals(0, inventory.counts[0]);
        assertNull(inventory.getStackInSlot(0));
    }
}
