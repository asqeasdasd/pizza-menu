package ru.pizzamenu.trash;

import static org.junit.Assert.*;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import java.util.List;
import org.junit.Test;

public class TrashTransferTest {
    @Test public void countUpdatesAlsoRestoreMissingClientIcons() {
        InventoryPlayer server = new InventoryPlayer(null), client = new InventoryPlayer(null);
        TrashContainer authoritative = new TrashContainer(server), mirror = new TrashContainer(client);
        authoritative.addCraftingToCrafters(new ICrafting() {
            public void sendContainerAndContentsToPlayer(Container container, List<ItemStack> stacks) {
                for (int i = 0; i < stacks.size(); i++) sendSlotContents(container, i, stacks.get(i));
            }
            public void sendSlotContents(Container container, int slot, ItemStack stack) {
                mirror.getSlot(slot).putStack(stack == null ? null : stack.copy());
            }
            public void sendProgressBarUpdate(Container container, int id, int value) { mirror.updateProgressBar(id, value); }
        });
        Item item = new Item();
        server.setInventorySlotContents(9, new ItemStack(item, 64));
        authoritative.transferStack(server, 36);
        authoritative.detectAndSendChanges();
        assertNotNull(mirror.getSlot(0).getStack());
        assertEquals(64, mirror.counts[0]);
        mirror.getSlot(0).putStack(null);
        server.setInventorySlotContents(9, new ItemStack(item, 64));
        authoritative.transferStack(server, 36);
        authoritative.detectAndSendChanges();
        assertSame(item, mirror.getSlot(0).getStack().getItem());
        assertEquals(128, mirror.counts[0]);
        assertNull(client.getStackInSlot(9));
    }

    @Test public void predictsShiftTransfersWithVisibleItemsOnBothSides() {
        Item item = new Item();
        InventoryPlayer client = new InventoryPlayer(null), server = new InventoryPlayer(null);
        TrashContainer predicted = new TrashContainer(client), authoritative = new TrashContainer(server);
        client.setInventorySlotContents(9, new ItemStack(item, 64));
        server.setInventorySlotContents(9, new ItemStack(item, 64));
        predicted.transferStack(client, 36);
        authoritative.transferStack(server, 36);
        assertNull(client.getStackInSlot(9));
        assertNull(server.getStackInSlot(9));
        assertSame(item, predicted.getSlot(0).getStack().getItem());
        assertTrue(ItemStack.areItemStacksEqual(predicted.getSlot(0).getStack(), authoritative.getSlot(0).getStack()));
        assertEquals(64, predicted.counts[0]);
        assertEquals(authoritative.counts[0], predicted.counts[0]);
        predicted.transferStack(client, 0);
        authoritative.transferStack(server, 0);
        assertNull(predicted.getSlot(0).getStack());
        assertEquals(0, predicted.counts[0]);
        assertEquals(64, client.getStackInSlot(0).stackSize);
        assertTrue(ItemStack.areItemStacksEqual(client.getStackInSlot(0), server.getStackInSlot(0)));
    }

    @Test public void cursorPhysicallyPicksUpAndDepositsItems() {
        InventoryPlayer inventory = new InventoryPlayer(null);
        TrashContainer container = new TrashContainer(inventory);
        Item item = new Item();
        inventory.setItemStack(new ItemStack(item, 64));
        container.clickTrash(0, 0, inventory);
        assertNull(inventory.getItemStack());
        assertSame(item, container.getSlot(0).getStack().getItem());
        container.clickTrash(0, 1, inventory);
        assertEquals(1, inventory.getItemStack().stackSize);
        assertEquals(63, container.counts[0]);
        container.clickTrash(0, 0, inventory);
        assertNull(inventory.getItemStack());
        container.clickTrash(0, 0, inventory);
        assertEquals(64, inventory.getItemStack().stackSize);
        assertNull(container.getSlot(0).getStack());
    }

    @Test public void sweepVisitsOnceAndNeverTransfersBackAcrossInventories() {
        ShiftSweep sweep = new ShiftSweep();
        sweep.begin(36);
        assertTrue(sweep.visit(36));
        assertTrue(sweep.visit(37));
        assertFalse(sweep.visit(36));
        assertFalse(sweep.visit(0));
        assertFalse(sweep.visit(-1));
        assertFalse(sweep.visit(72));
        sweep.end();
        assertFalse(sweep.visit(38));
        sweep.begin(0);
        assertTrue(sweep.visit(0));
        assertTrue(sweep.visit(1));
        assertFalse(sweep.visit(0));
        assertFalse(sweep.visit(36));
    }

    @Test public void sweepTransfersSeveralStacksWithoutRevisitingDestinations() {
        InventoryPlayer inventory = new InventoryPlayer(null);
        TrashContainer container = new TrashContainer(inventory);
        Item item = new Item();
        ShiftSweep sweep = new ShiftSweep();
        for (int i = 9; i < 13; i++) inventory.setInventorySlotContents(i, new ItemStack(item, 64));
        sweep.begin(36);
        for (int slot : new int[]{36,37,38,39,38,37,0})
            if (sweep.visit(slot)) container.transferStack(inventory, slot);
        assertEquals(256, container.counts[0]);
        for (int i = 9; i < 13; i++) assertNull(inventory.getStackInSlot(i));
        assertNotNull(container.getSlot(0).getStack());
    }
}
