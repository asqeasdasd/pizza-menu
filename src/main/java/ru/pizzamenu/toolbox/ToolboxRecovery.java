package ru.pizzamenu.toolbox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** A frozen physical-case snapshot; the replacement item's own data is never rolled back. */
final class ToolboxRecovery {
    static boolean same(ItemStack stack, String id) {
        return stack != null && stack.stackSize > 0 && stack.getTagCompound() != null
            && id.equals(stack.getTagCompound().getCompoundTag(ToolboxData.TAG).getString("id"));
    }

    static final class Result {
        final ItemStack held, extra;
        Result(ItemStack held, ItemStack extra) { this.held = held; this.extra = extra; }
    }

    static final class Snapshot {
        final ItemStack source;
        final String id;
        private final ItemStack frozen;

        private Snapshot(ItemStack source) {
            this.source = source;
            frozen = source.copy();
            id = ToolboxData.read(frozen).id;
        }

        static Snapshot take(ItemStack source) {
            if (!ToolboxData.isBox(source) || source.getTagCompound() == null) return null;
            String id = source.getTagCompound().getCompoundTag(ToolboxData.TAG).getString("id");
            if (id.isEmpty()) return null;
            Snapshot snapshot = new Snapshot(source);
            return id.equals(snapshot.id) ? snapshot : null;
        }

        Result recover(ItemStack current, boolean caseMovedElsewhere, boolean consumedByUse) {
            if (caseMovedElsewhere || current == source && same(current, id)) return null;
            if (current == null || current.stackSize <= 0) return consumedByUse ? replace(null) : null;
            // Never nest or overwrite an independent case returned by another item.
            if (ToolboxData.isBox(current) && !same(current, id)) {
                ToolboxData data = ToolboxData.read(frozen);
                return new Result(current, data.select(data.active));
            }
            return replace(current);
        }

        Result replace(ItemStack current) {
            ToolboxData data = ToolboxData.read(frozen);
            if (current == null || current.stackSize <= 0) return new Result(data.select(data.active), null);
            ItemStack clean = current.copy();
            stripCopies(clean.getTagCompound(), id);
            if (clean.getTagCompound() != null && clean.getTagCompound().hasNoTags()) clean.setTagCompound(null);
            ItemStack extra = clean.stackSize > 1 ? clean.copy() : null;
            if (extra != null) extra.stackSize--;
            return new Result(data.wrap(clean), extra);
        }
    }

    /** Morphing containers may embed an old copy of the selected item's complete NBT. */
    private static void stripCopies(NBTBase root, String id) {
        if (root == null) return;
        Deque<NBTBase> pending = new ArrayDeque<>();
        pending.add(root);
        while (!pending.isEmpty()) {
            NBTBase tag = pending.removeFirst();
            if (tag instanceof NBTTagCompound) {
                NBTTagCompound compound = (NBTTagCompound) tag;
                if (id.equals(compound.getCompoundTag(ToolboxData.TAG).getString("id"))) compound.removeTag(ToolboxData.TAG);
                for (String key : new ArrayList<String>(compound.func_150296_c())) pending.addLast(compound.getTag(key));
            } else if (tag instanceof NBTTagList) {
                NBTTagList list = (NBTTagList) tag;
                if (list.func_150303_d() == 10) {
                    for (int i = 0; i < list.tagCount(); i++) pending.addLast(list.getCompoundTagAt(i));
                } else if (list.func_150303_d() == 9) {
                    int count = list.tagCount();
                    for (int i = 0; i < count; i++) {
                        NBTBase nested = list.removeTag(0);
                        pending.addLast(nested);
                        list.appendTag(nested);
                    }
                }
            }
        }
    }
}
