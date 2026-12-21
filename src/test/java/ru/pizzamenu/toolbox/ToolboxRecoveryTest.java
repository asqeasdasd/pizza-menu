package ru.pizzamenu.toolbox;

import static org.junit.Assert.*;
import java.lang.reflect.Method;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import ru.pizzamenu.item.ModItems;

public class ToolboxRecoveryTest {
    private static final Item BOX = new Item().setMaxStackSize(1), CARD = new Item(), TOME = new Item(), BOOK = new Item(), SPARE = new Item();
    private Item previousBox;

    @BeforeClass public static void registerTestItems() throws Exception {
        Method register = Item.itemRegistry.getClass().getDeclaredMethod("addObjectRaw", int.class, String.class, Object.class);
        register.setAccessible(true);
        Item[] items = {BOX, CARD, TOME, BOOK, SPARE};
        for (int i = 0; i < items.length; i++) register.invoke(Item.itemRegistry, 31800 + i, "pizzamenu_recovery_" + i, items[i]);
    }
    @Before public void useTestBox() { previousBox = ModItems.toolbox; ModItems.toolbox = BOX; }
    @After public void restoreBox() { ModItems.toolbox = previousBox; }

    private static ItemStack selected(Item item) {
        ToolboxData data = new ToolboxData();
        data.name = "Workshop";
        data.color = 0x346ab8;
        data.items[0] = new ItemStack(item);
        data.items[1] = new ItemStack(SPARE, 17);
        return data.select(0);
    }

    private static void assertCase(ToolboxRecovery.Snapshot before, ItemStack result, Item item) {
        assertSame(item, result.getItem());
        assertTrue(ToolboxRecovery.same(result, before.id));
        ToolboxData data = ToolboxData.read(result);
        assertEquals("Workshop", data.name);
        assertEquals(0x346ab8, data.color);
        assertEquals(0, data.active);
        assertEquals(17, data.items[1].stackSize);
        assertSame(SPARE, data.items[1].getItem());
    }

    @Test public void ae2StyleClearingOfTheEntireNbtKeepsTheCaseButNotOldCardSettings() {
        ItemStack card = selected(CARD);
        card.getTagCompound().setString("Config", "old configuration");
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(card);
        card.setTagCompound(null);
        ToolboxRecovery.Result result = snapshot.recover(card, false, false);
        assertCase(snapshot, result.held, CARD);
        assertFalse(result.held.getTagCompound().hasKey("Config"));
        assertFalse(ToolboxData.clean(result.held).hasTagCompound());
        assertNull(result.extra);
    }

    @Test public void aFreshReplacementStackStaysSelectedInsideTheSamePhysicalCase() {
        ItemStack card = selected(CARD);
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(card);
        ItemStack replacement = new ItemStack(CARD);
        replacement.setTagCompound(new NBTTagCompound());
        replacement.getTagCompound().setString("Config", "new configuration");
        ToolboxRecovery.Result result = snapshot.recover(replacement, false, false);
        assertCase(snapshot, result.held, CARD);
        assertEquals("new configuration", result.held.getTagCompound().getString("Config"));
        assertFalse(replacement.getTagCompound().hasKey(ToolboxData.TAG));
        assertNull(result.extra);
    }

    @Test public void tomeMorphAndUnmorphPreserveBooksAndLatestCaseContents() {
        ItemStack tome = selected(TOME);
        ToolboxRecovery.Snapshot original = ToolboxRecovery.Snapshot.take(tome);
        ItemStack morphed = new ItemStack(BOOK);
        morphed.setTagCompound(new NBTTagCompound());
        morphed.getTagCompound().setBoolean("akashictome:is_morphing", true);
        morphed.getTagCompound().setTag("akashictome:data", new NBTTagCompound());
        morphed.getTagCompound().getCompoundTag("akashictome:data").setString("manual", "book contents");
        ToolboxRecovery.Result first = original.recover(morphed, false, false);
        assertCase(original, first.held, BOOK);
        assertEquals("book contents", first.held.getTagCompound().getCompoundTag("akashictome:data").getString("manual"));
        ToolboxData updated = ToolboxData.read(first.held);
        updated.items[2] = new ItemStack(SPARE, 23);
        ItemStack newer = updated.wrap(first.held);
        ToolboxRecovery.Snapshot latest = ToolboxRecovery.Snapshot.take(newer);
        ItemStack stale = tome.copy(); // Some morphers restore old root NBT along with the book.
        ToolboxRecovery.Result second = latest.recover(stale, false, false);
        assertCase(latest, second.held, TOME);
        assertEquals(23, ToolboxData.read(second.held).items[2].stackSize);
        ToolboxData closed = ToolboxData.read(second.held);
        assertNull(closed.storeHeld(second.held));
        assertSame(TOME, closed.items[0].getItem());
    }

    @Test public void embeddedCopiesOfThisCaseAreRemovedWithoutErasingOtherNbt() {
        ItemStack tome = selected(TOME);
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(tome);
        ItemStack book = new ItemStack(BOOK);
        NBTTagCompound tag = new NBTTagCompound(), nested = new NBTTagCompound();
        nested.setTag(ToolboxData.TAG, tome.getTagCompound().getCompoundTag(ToolboxData.TAG).copy());
        nested.setString("text", "keep this");
        NBTTagList list = new NBTTagList();
        list.appendTag(nested);
        NBTTagList outerList = new NBTTagList();
        outerList.appendTag(list);
        tag.setTag("akashictome:data", outerList);
        book.setTagCompound(tag);
        ToolboxRecovery.Result result = snapshot.recover(book, false, false);
        NBTTagList cleanedOuter = (NBTTagList) result.held.getTagCompound().getTag("akashictome:data");
        NBTTagList cleanedInner = (NBTTagList) cleanedOuter.removeTag(0);
        assertFalse(cleanedInner.getCompoundTagAt(0).hasKey(ToolboxData.TAG));
        assertEquals("keep this", cleanedInner.getCompoundTagAt(0).getString("text"));
        assertTrue(nested.hasKey(ToolboxData.TAG)); // The mod-owned source object wasn't edited.
        assertCase(snapshot, result.held, BOOK);
    }

    @Test public void consumedItemsDoNotReappearAndTheEmptyCaseSurvives() {
        ItemStack item = selected(CARD);
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(item);
        item.stackSize = 0;
        ToolboxRecovery.Result result = snapshot.recover(null, false, true);
        assertTrue(ToolboxRecovery.same(result.held, snapshot.id));
        assertSame(BOX, result.held.getItem());
        assertNull(ToolboxData.read(result.held).items[0]);
        assertEquals(17, ToolboxData.read(result.held).items[1].stackSize);
    }

    @Test public void consumptionSelectsOnlyTheRemainingItems() {
        ToolboxData data = new ToolboxData();
        data.items[0] = new ItemStack(CARD, 3);
        ItemStack held = data.select(0);
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(held);
        ToolboxRecovery.Result result = snapshot.recover(null, false, true);
        assertSame(CARD, result.held.getItem());
        assertEquals(1, ToolboxData.read(result.held).items[0].stackSize);
        assertEquals(1, result.held.stackSize);
    }

    @Test public void excessReplacementItemsNeverCloneTheCaseIdentity() {
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(selected(CARD));
        ToolboxRecovery.Result result = snapshot.recover(new ItemStack(BOOK, 5), false, false);
        assertCase(snapshot, result.held, BOOK);
        assertEquals(1, result.held.stackSize);
        assertEquals(4, result.extra.stackSize);
        assertFalse(ToolboxData.isBox(result.extra));
    }

    @Test public void movedDroppedOrUnchangedCasesAreNotRecreated() {
        ItemStack held = selected(CARD);
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(held);
        assertNull(snapshot.recover(held, false, true));
        assertNull(snapshot.recover(new ItemStack(BOOK), true, true));
        assertNull(snapshot.recover(null, true, true));
        assertNull(snapshot.recover(null, false, false));
    }

    @Test public void anIndependentReturnedCaseIsNotNestedOrDestroyed() {
        ToolboxRecovery.Snapshot original = ToolboxRecovery.Snapshot.take(selected(CARD));
        ItemStack independent = selected(BOOK);
        String otherId = ToolboxData.read(independent).id;
        ToolboxRecovery.Result result = original.recover(independent, false, true);
        assertSame(independent, result.held);
        assertTrue(ToolboxRecovery.same(result.held, otherId));
        assertTrue(ToolboxRecovery.same(result.extra, original.id));
        assertSame(BOX, result.extra.getItem());
        assertFalse(ToolboxData.read(result.extra).items[1].hasTagCompound());
    }

    @Test public void snapshotIsIndependentOfLaterEditsToTheOriginalCaseNbt() {
        ItemStack held = selected(CARD);
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(held);
        held.getTagCompound().getCompoundTag(ToolboxData.TAG).setTag("items", new NBTTagList());
        held.setTagCompound(null);
        ToolboxRecovery.Result result = snapshot.recover(held, false, false);
        assertCase(snapshot, result.held, CARD);
    }
}
