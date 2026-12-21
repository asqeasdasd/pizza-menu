package ru.pizzamenu.trash;

import static org.junit.Assert.*;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.Test;
import ru.pizzamenu.program.MacroProgram;

public class TrashInventoryTest {
    @Test public void acceptsExactly128StacksAndLeavesOverflowInSource() {
        TrashInventory trash = new TrashInventory();
        Item item = new Item().setMaxStackSize(64);
        for (int i = 0; i < 128; i++) {
            ItemStack source = new ItemStack(item, 64);
            assertEquals(64, trash.insert(0, source, 64));
            assertEquals(0, source.stackSize);
        }
        assertEquals(8192, trash.counts[0]);
        assertEquals(1, trash.getStackInSlot(0).stackSize);
        ItemStack overflow = new ItemStack(item, 64);
        assertEquals(0, trash.insert(0, overflow, 64));
        assertEquals(64, overflow.stackSize);
        assertEquals(1, trash.take(0, 1).stackSize);
        assertEquals(1, trash.insert(0, overflow, 64));
        assertEquals(63, overflow.stackSize);
        assertEquals(64, trash.take(0, Integer.MAX_VALUE).stackSize);
        assertEquals(8128, trash.counts[0]);
    }

    @Test public void respectsSmallAndUnstackableItems() {
        TrashInventory trash = new TrashInventory();
        Item small = new Item().setMaxStackSize(16);
        Item tool = new Item().setMaxStackSize(1);
        for (int i = 0; i < 128; i++) {
            assertEquals(16, trash.insert(0, new ItemStack(small, 16), 16));
            assertEquals(1, trash.insert(1, new ItemStack(tool), 1));
        }
        assertEquals(2048, trash.counts[0]);
        assertEquals(128, trash.counts[1]);
        assertEquals(0, trash.insert(1, new ItemStack(tool), 1));
        assertEquals(1, trash.take(1, 64).stackSize);
    }

    @Test public void separatesItemsMetadataAndNbtAndClearsAllSlots() {
        TrashInventory trash = new TrashInventory();
        Item item = new Item().setHasSubtypes(true);
        ItemStack original = new ItemStack(item, 64, 1);
        original.setTagCompound(new NBTTagCompound());
        original.getTagCompound().setString("name", "keep NBT");
        for (int i = 0; i < 36; i++) trash.insert(i, original.copy(), 64);
        assertEquals(0, trash.insert(0, new ItemStack(new Item()), 1));
        assertEquals(0, trash.insert(0, new ItemStack(item, 1, 2), 1));
        assertEquals(0, trash.insert(0, new ItemStack(item, 1, 1), 1));
        ItemStack different = original.copy();
        different.getTagCompound().setString("name", "different");
        assertEquals(0, trash.insert(0, different, 1));
        ItemStack taken = trash.take(0, 64);
        assertEquals("keep NBT", taken.getTagCompound().getString("name"));
        assertNull(trash.getStackInSlot(0));
        trash.clear();
        for (int i = 0; i < 36; i++) {
            assertEquals(0, trash.counts[i]);
            assertNull(trash.getStackInSlot(i));
            assertNull(trash.take(i, 1));
        }
    }

    @Test public void compilesTrashInstruction() { assertEquals("trash", MacroProgram.compile("trash").get(0).operation); }
    @Test(expected = MacroProgram.Invalid.class) public void rejectsTrashArguments() { MacroProgram.compile("trash 36"); }
}
