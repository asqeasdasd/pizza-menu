package ru.pizzamenu.toolbox;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import ru.pizzamenu.item.ModItems;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

/** Tracks held cases across vanilla use callbacks and mod-owned asynchronous GUI packets. */
public final class ToolboxGuard {
    private static final Map<EntityPlayerMP, Watch> WATCHES = Collections.synchronizedMap(new WeakHashMap<EntityPlayerMP, Watch>());
    private final Map<ItemTossEvent, ToolboxRecovery.Snapshot> tossing = Collections.synchronizedMap(new IdentityHashMap<ItemTossEvent, ToolboxRecovery.Snapshot>());

    private static final class Watch {
        final ToolboxRecovery.Snapshot snapshot;
        final int slot;
        final World world;
        final Container container;
        volatile boolean used;
        Watch(EntityPlayerMP player, ItemStack stack, boolean used) {
            snapshot = ToolboxRecovery.Snapshot.take(stack);
            slot = player.inventory.currentItem;
            world = player.worldObj;
            container = player.openContainer;
            this.used = used;
        }
    }

    public static void clear() { WATCHES.clear(); }

    static void remember(EntityPlayerMP player) { remember(player, player.getHeldItem(), false); }

    private static void remember(EntityPlayerMP player, ItemStack stack, boolean used) {
        Watch old = WATCHES.get(player);
        if (old != null && old.slot == player.inventory.currentItem && old.world == player.worldObj
                && old.container == player.openContainer && old.snapshot.source == stack
                && ToolboxRecovery.same(stack, old.snapshot.id)) {
            old.used |= used;
            return;
        }
        WATCHES.remove(player);
        if (!ToolboxData.isBox(stack) || stack.getItem() == ModItems.toolbox) return;
        Watch watch = new Watch(player, stack, used);
        if (watch.snapshot != null) WATCHES.put(player, watch);
    }

    static void reconcile(EntityPlayerMP player) {
        Watch watch = WATCHES.get(player);
        if (watch == null) return;
        if (!player.isEntityAlive()) { WATCHES.remove(player, watch); return; }
        ItemStack current = player.inventory.mainInventory[watch.slot];
        if (current == watch.snapshot.source && ToolboxRecovery.same(current, watch.snapshot.id)) return;
        // Claim this snapshot once even if a mod invokes a use callback off-thread.
        if (!WATCHES.remove(player, watch)) return;
        // A container transfer is not an item transformation. The item itself remains authoritative.
        if (current != watch.snapshot.source && player.openContainer != watch.container
                && (!watch.used || current == null || current.stackSize <= 0)) return;
        boolean elsewhere = elsewhere(player, watch);
        ToolboxRecovery.Result result = watch.snapshot.recover(current, elsewhere, watch.used);
        if (result == null) return;
        ToolboxInventory.update(player, watch.slot, result.held);
        ToolboxInventory.give(player, result.extra);
        ToolboxInventory.sync(player);
    }

    private static boolean elsewhere(EntityPlayerMP player, Watch watch) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || !server.getConfigurationManager().playerEntityList.contains(player)) return true;
        for (Object entry : server.getConfigurationManager().playerEntityList) {
            EntityPlayerMP owner = (EntityPlayerMP) entry;
            for (int i = 0; i < owner.inventory.mainInventory.length; i++)
                if ((owner != player || i != watch.slot) && ToolboxRecovery.same(owner.inventory.mainInventory[i], watch.snapshot.id)) return true;
            for (ItemStack armor : owner.inventory.armorInventory) if (ToolboxRecovery.same(armor, watch.snapshot.id)) return true;
            if (ToolboxRecovery.same(owner.inventory.getItemStack(), watch.snapshot.id)) return true;
            if (inContainer(owner.openContainer, player, watch)) return true;
        }
        if (inContainer(watch.container, player, watch)) return true;
        for (Object entity : player.worldObj.loadedEntityList)
            if (entity instanceof EntityItem && ToolboxRecovery.same(((EntityItem) entity).getEntityItem(), watch.snapshot.id)) return true;
        if (watch.world != player.worldObj) for (Object entity : watch.world.loadedEntityList)
            if (entity instanceof EntityItem && ToolboxRecovery.same(((EntityItem) entity).getEntityItem(), watch.snapshot.id)) return true;
        return false;
    }

    private static boolean inContainer(Container container, EntityPlayerMP player, Watch watch) {
        if (container == null) return false;
        for (Slot slot : container.inventorySlots) {
            if (slot.inventory == player.inventory && slot.getSlotIndex() == watch.slot) continue;
            if (ToolboxRecovery.same(slot.getStack(), watch.snapshot.id)) return true;
        }
        return false;
    }

    private static void capture(EntityPlayer player, ItemStack original) {
        if (!(player instanceof EntityPlayerMP)) return;
        EntityPlayerMP serverPlayer = (EntityPlayerMP) player;
        Watch old = WATCHES.get(serverPlayer);
        if (old != null && original != null && (original == old.snapshot.source
                || original.getTagCompound() != null
                && old.snapshot.id.equals(original.getTagCompound().getCompoundTag(ToolboxData.TAG).getString("id")))) {
            if (original.stackSize > 0 && (old.slot != serverPlayer.inventory.currentItem
                    || old.container != serverPlayer.openContainer || old.snapshot.source != original)
                    && ToolboxRecovery.same(original, old.snapshot.id))
                remember(serverPlayer, original, true);
            else old.used = true;
            return;
        }
        reconcile(serverPlayer);
        remember(serverPlayer, ToolboxData.isBox(original) ? original : serverPlayer.getHeldItem(), true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void interact(net.minecraftforge.event.entity.player.PlayerInteractEvent event) { capture(event.entityPlayer, event.entityPlayer.getHeldItem()); }
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void start(PlayerUseItemEvent.Start event) { capture(event.entityPlayer, event.item); }
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void mine(net.minecraftforge.event.world.BlockEvent.BreakEvent event) { capture(event.getPlayer(), event.getPlayer().getHeldItem()); }
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void attack(net.minecraftforge.event.entity.player.AttackEntityEvent event) { capture(event.entityPlayer, event.entityPlayer.getHeldItem()); }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void broken(net.minecraftforge.event.entity.player.PlayerDestroyItemEvent event) { capture(event.entityPlayer, event.original); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void finish(PlayerUseItemEvent.Finish event) {
        if (!(event.entityPlayer instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.entityPlayer;
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(event.item);
        Watch watch = WATCHES.get(player);
        if (watch != null && watch.slot == player.inventory.currentItem
                && (event.item == watch.snapshot.source || snapshot != null && snapshot.id.equals(watch.snapshot.id)))
            snapshot = watch.snapshot;
        if (snapshot == null) return;
        ToolboxRecovery.Result result = snapshot.recover(event.result, false, true);
        if (result == null) return;
        event.result = result.held;
        ToolboxInventory.give(player, result.extra);
        remember(player, result.held, false);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void beforeToss(ItemTossEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        ToolboxRecovery.Snapshot snapshot = ToolboxRecovery.Snapshot.take(event.entityItem.getEntityItem());
        if (snapshot != null) tossing.put(event, snapshot);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void afterToss(ItemTossEvent event) {
        ToolboxRecovery.Snapshot snapshot = tossing.remove(event);
        if (snapshot == null) return;
        ToolboxRecovery.Result result = snapshot.replace(event.entityItem.getEntityItem());
        event.entityItem.setEntityItemStack(result.held);
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        Watch watch = WATCHES.get(player);
        if (watch != null && watch.snapshot.id.equals(snapshot.id)) WATCHES.remove(player, watch);
        ToolboxInventory.give(player, result.extra);
    }

    @SubscribeEvent public void tick(TickEvent.PlayerTickEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        if (!player.isEntityAlive()) { WATCHES.remove(player); return; }
        reconcile(player);
        remember(player);
        Watch watch = WATCHES.get(player);
        if (event.phase == TickEvent.Phase.END && watch != null) watch.used = false;
    }

    @SubscribeEvent public void logout(cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent event) { WATCHES.remove(event.player); }
}
