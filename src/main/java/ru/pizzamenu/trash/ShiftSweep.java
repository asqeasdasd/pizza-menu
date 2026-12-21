package ru.pizzamenu.trash;

import java.util.BitSet;

/** A gesture stays in its starting inventory and visits each slot only once. */
final class ShiftSweep {
    private final BitSet visited = new BitSet(72);
    private boolean active, trash;

    void begin(int slot) {
        visited.clear();
        active = true;
        trash = slot >= 0 && slot < TrashContainer.SIZE;
    }

    boolean visit(int slot) {
        if (!active || slot < 0 || slot >= 72 || (slot < TrashContainer.SIZE) != trash || visited.get(slot)) return false;
        visited.set(slot);
        return true;
    }

    boolean active() { return active; }
    void end() { active = false; visited.clear(); }
}
