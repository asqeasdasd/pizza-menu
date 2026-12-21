package ru.pizzamenu.trash;

import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** Templates and integer counts are serialized separately; no oversized ItemStacks. */
public final class TrashInventory extends InventoryBasic {
    public static final int SIZE = 36;
    public final int[] counts = new int[SIZE];

    public TrashInventory() { super("pizzamenu.trash.title", false, SIZE); }

    public int insert(int slot, ItemStack source, int requested) {
        ItemStack template = getStackInSlot(slot);
        if (template != null && (!template.isItemEqual(source) || !ItemStack.areItemStackTagsEqual(template, source))) return 0;
        int moved = Math.min(Math.min(requested, source.stackSize), Math.max(0, source.getMaxStackSize() * 128 - counts[slot]));
        if (moved <= 0) return 0;
        if (template == null) {
            template = source.copy();
            template.stackSize = 1;
            setInventorySlotContents(slot, template);
        }
        counts[slot] += moved;
        source.stackSize -= moved;
        return moved;
    }

    public ItemStack take(int slot, int requested) {
        if (counts[slot] <= 0 || requested <= 0) return null;
        ItemStack result = getStackInSlot(slot).copy();
        result.stackSize = Math.min(Math.min(counts[slot], requested), result.getMaxStackSize());
        counts[slot] -= result.stackSize;
        if (counts[slot] == 0) setInventorySlotContents(slot, null);
        return result;
    }

    public void clear() {
        for (int i = 0; i < SIZE; i++) { counts[i] = 0; setInventorySlotContents(i, null); }
    }

    public NBTTagCompound save() {
        NBTTagCompound data = new NBTTagCompound();
        NBTTagList slots = new NBTTagList();
        for (int i = 0; i < SIZE; i++) if (counts[i] > 0 && getStackInSlot(i) != null) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setInteger("Slot", i);
            entry.setInteger("Amount", counts[i]);
            getStackInSlot(i).writeToNBT(entry);
            slots.appendTag(entry);
        }
        data.setTag("Slots", slots);
        return data;
    }

    public void load(NBTTagCompound data) {
        clear();
        NBTTagList slots = data.getTagList("Slots", 10);
        for (int i = 0; i < slots.tagCount(); i++) {
            NBTTagCompound entry = slots.getCompoundTagAt(i);
            int slot = entry.getInteger("Slot"), count = entry.getInteger("Amount");
            ItemStack stack = ItemStack.loadItemStackFromNBT(entry);
            if (slot < 0 || slot >= SIZE || count <= 0 || stack == null || stack.getItem() == null) continue;
            stack.stackSize = 1;
            counts[slot] = Math.min(count, stack.getMaxStackSize() * 128);
            setInventorySlotContents(slot, stack);
        }
    }
}
