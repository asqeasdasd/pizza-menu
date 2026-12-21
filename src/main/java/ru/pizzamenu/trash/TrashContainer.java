package ru.pizzamenu.trash;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Templates stay at size one; counts never enter vanilla's byte-sized stack wire format. */
public final class TrashContainer extends Container {
    public static final int SIZE = TrashInventory.SIZE;
    private final TrashInventory items = new TrashInventory();
    public final int[] counts = items.counts;
    private final int[] sent = new int[SIZE];
    private EntityPlayer owner;

    public TrashContainer(EntityPlayer player) {
        this(player.inventory);
        owner = player;
        if (player instanceof EntityPlayerMP)
            items.load(player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getCompoundTag("PizzaMenuTrash"));
    }

    TrashContainer(InventoryPlayer inventory) {
        for (int i = 0; i < SIZE; i++) {
            addSlotToContainer(new Slot(items, i, 16 + i % 9 * 20, 46 + i / 9 * 18) {
                @Override public boolean isItemValid(ItemStack stack) { return false; }
                @Override public boolean canTakeStack(EntityPlayer player) { return false; }
            });
        }
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlotToContainer(new Slot(inventory, 9 + row * 9 + col, 16 + col * 20, 140 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlotToContainer(new Slot(inventory, col, 16 + col * 20, 200));
    }

    @Override public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
        if (slot < 0 || slot >= SIZE) return super.slotClick(slot, button, mode, player);
        if (mode == 1) { transferStackInSlot(player, slot); return null; }
        if (mode != 0 || (button != 0 && button != 1)) return null;
        clickTrash(slot, button, player.inventory);
        detectAndSendChanges();
        return null;
    }

    void clickTrash(int slot, int button, InventoryPlayer inventory) {
        ItemStack cursor = inventory.getItemStack();
        if (cursor != null) {
            items.insert(slot, cursor, button == 1 ? 1 : cursor.stackSize);
            if (cursor.stackSize == 0) inventory.setItemStack(null);
        } else if (counts[slot] > 0) {
            inventory.setItemStack(items.take(slot, button == 1 ? 1 : Integer.MAX_VALUE));
        }
    }

    @Override public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        transferStack(player.inventory, index);
        return null;
    }

    // Predict the same move on the client: vanilla suppresses slot packets for accepted clicks.
    void transferStack(InventoryPlayer inventory, int index) {
        if (index < 0 || index >= inventorySlots.size()) return;
        Slot slot = (Slot) inventorySlots.get(index);
        ItemStack stack = slot.getStack();
        if (stack == null) return;
        if (index < SIZE) {
            ItemStack result = stack.copy();
            result.stackSize = Math.min(counts[index], stack.getMaxStackSize());
            int before = result.stackSize;
            inventory.addItemStackToInventory(result);
            counts[index] -= before - result.stackSize;
            if (counts[index] == 0) slot.putStack(null);
        } else {
            // Fill matching slots before allocating an empty slot.
            for (int pass = 0; pass < 2 && stack.stackSize > 0; pass++)
                for (int i = 0; i < SIZE && stack.stackSize > 0; i++)
                    if ((items.getStackInSlot(i) == null) == (pass == 1)) items.insert(i, stack, stack.stackSize);
            if (stack.stackSize == 0) slot.putStack(null);
            else slot.onSlotChanged();
        }
        inventory.markDirty();
    }

    @Override public boolean canDragIntoSlot(Slot slot) { return slot.inventory != items && super.canDragIntoSlot(slot); }
    @Override public boolean canInteractWith(EntityPlayer player) { return player.isEntityAlive(); }
    public void clearContents() {
        items.clear();
        persist();
        detectAndSendChanges();
    }

    @Override public boolean enchantItem(EntityPlayer player, int action) {
        if (action != 0 || !(player instanceof EntityPlayerMP) || player.openContainer != this) return false;
        clearContents();
        return true;
    }

    private void persist() {
        if (!(owner instanceof EntityPlayerMP)) return;
        net.minecraft.nbt.NBTTagCompound persisted = owner.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        persisted.setTag("PizzaMenuTrash", items.save());
        owner.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
    }
    @Override public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        for (int i = 0; i < SIZE; i++) crafter.sendProgressBarUpdate(this, i, counts[i]);
    }
    @Override public void detectAndSendChanges() {
        boolean changed = false;
        for (int i = 0; i < inventorySlots.size(); i++) {
            ItemStack stack = getSlot(i).getStack();
            boolean itemChanged = !ItemStack.areItemStacksEqual(inventoryItemStacks.get(i), stack);
            boolean countChanged = i < SIZE && sent[i] != counts[i];
            if (!itemChanged && !countChanged) continue;
            changed = true;
            ItemStack snapshot = stack == null ? null : stack.copy();
            inventoryItemStacks.set(i, snapshot);
            for (ICrafting listener : crafters) {
                // Custom counts can diverge from prediction. Always send authoritative item icons,
                // even while vanilla suppresses normal slot updates during an accepted click.
                if (listener instanceof EntityPlayerMP)
                    ((EntityPlayerMP) listener).playerNetServerHandler.sendPacket(
                        new net.minecraft.network.play.server.S2FPacketSetSlot(windowId, i, snapshot));
                else listener.sendSlotContents(this, i, snapshot);
                if (countChanged) listener.sendProgressBarUpdate(this, i, counts[i]);
            }
            if (i < SIZE) sent[i] = counts[i];
        }
        if (changed) for (ICrafting listener : crafters) if (listener instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) listener;
            player.playerNetServerHandler.sendPacket(
                new net.minecraft.network.play.server.S2FPacketSetSlot(-1, -1, player.inventory.getItemStack()));
        }
        if (changed) persist();
    }
    @Override public void updateProgressBar(int id, int value) { if (id >= 0 && id < SIZE) counts[id] = value; }
    @Override public void onContainerClosed(EntityPlayer player) {
        persist();
        super.onContainerClosed(player);
    }
}
