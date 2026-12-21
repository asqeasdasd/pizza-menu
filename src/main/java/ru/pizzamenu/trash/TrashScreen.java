package ru.pizzamenu.trash;

import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuStyle;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import org.lwjgl.opengl.GL11;

public final class TrashScreen extends GuiContainer {
    private final ShiftSweep sweep = new ShiftSweep();
    private final TrashAnimation animation = new TrashAnimation();

    public TrashScreen(EntityPlayer player) { super(new TrashContainer(player)); xSize = 212; ySize = 234; }
    @Override public void initGui() { super.initGui(); sweep.end(); }

    private Slot slotAt(int mouseX, int mouseY) {
        int x = mouseX - guiLeft, y = mouseY - guiTop;
        for (Slot slot : inventorySlots.inventorySlots)
            if (x >= slot.xDisplayPosition - 1 && x < slot.xDisplayPosition + 17
                    && y >= slot.yDisplayPosition - 1 && y < slot.yDisplayPosition + 17) return slot;
        return null;
    }

    private void sweepSlot(int x, int y) {
        Slot slot = slotAt(x, y);
        if (slot != null && slot.getHasStack() && sweep.visit(slot.slotNumber))
            handleMouseClick(slot, slot.slotNumber, 0, 1);
    }

    private boolean overBin(int x, int y) {
        return x >= guiLeft + 7 && x < guiLeft + 30 && y >= guiTop + 4 && y < guiTop + 29;
    }

    private void emptyTrash(boolean sound) {
        // Use the vanilla ordered container action channel, before any subsequent close packet.
        mc.playerController.sendEnchantPacket(inventorySlots.windowId, 0);
        ((TrashContainer) inventorySlots).clearContents();
        sweep.end();
        animation.click(System.nanoTime() / 1e9);
        if (sound) mc.thePlayer.playSound("random.chestclosed", .55f, .85f);
    }

    @Override protected void keyTyped(char character, int key) {
        if (key == org.lwjgl.input.Keyboard.KEY_ESCAPE || key == org.lwjgl.input.Keyboard.KEY_E) {
            emptyTrash(false);
            mc.thePlayer.closeScreen();
            return;
        }
        super.keyTyped(character, key);
    }

    @Override protected void mouseClicked(int x, int y, int button) {
        if (button == 0 && overBin(x, y)) { emptyTrash(true); return; }
        Slot slot = slotAt(x, y);
        if (button == 0 && isShiftKeyDown() && mc.thePlayer.inventory.getItemStack() == null && slot != null) {
            sweep.begin(slot.slotNumber);
            sweepSlot(x, y);
            return;
        }
        super.mouseClicked(x, y, button);
    }

    @Override protected void mouseClickMove(int x, int y, int button, long elapsed) {
        if (sweep.active()) {
            if (button == 0 && isShiftKeyDown()) sweepSlot(x, y);
            return;
        }
        super.mouseClickMove(x, y, button, elapsed);
    }

    @Override protected void mouseMovedOrUp(int x, int y, int button) {
        if (sweep.active()) { if (button == 0) sweep.end(); return; }
        super.mouseMovedOrUp(x, y, button);
    }

    @Override public void onGuiClosed() {
        sweep.end();
        ru.pizzamenu.program.MacroRunner.dismissCalculator();
        super.onGuiClosed();
        // NEI temporarily replaces this screen and later restores the same window ID.
        // Only the player's explicit close action should send a close-window packet.
    }

    private void panel(int x, int y, int w, int h, int color) { drawRect(x, y, x + w, y + h, color); }

    @Override protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        int x = guiLeft, y = guiTop;
        panel(x + 3, y + 4, xSize, ySize, 0x66000000);
        MenuStyle.panel(x, y, xSize, ySize);
        panel(x + 1, y + 1, xSize - 2, 30, 0xff352b1e);
        panel(x + 9, y + 31, xSize - 18, 1, 0xff65502e);
        panel(x + 12, y + 122, xSize - 24, 1, 0xff65502e);
        drawBin(x, y, mouseX, mouseY);
        for (Slot slot : inventorySlots.inventorySlots) {
            int sx = x + slot.xDisplayPosition, sy = y + slot.yDisplayPosition;
            panel(sx - 1, sy - 1, 18, 18, MenuStyle.GOLD);
            panel(sx, sy, 16, 16, 0xff352b1e);
            panel(sx + 1, sy, 14, 1, 0xff8e744b);
            panel(sx, sy + 15, 16, 1, 0xff211a12);
        }
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private void drawBin(int x, int y, int mouseX, int mouseY) {
        double now = System.nanoTime() / 1e9;
        boolean hover = overBin(mouseX, mouseY);
        animation.update(now, hover);
        double active = animation.activity(now), shake = animation.shake(now);
        if (hover) {
            panel(x + 7, y + 4, 23, 25, 0xff6d5131);
            panel(x + 8, y + 5, 21, 23, 0xff453622);
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(x + 18 + (float) shake * 1.8f, y + 19, 0);
        GL11.glRotatef((float) shake * 12, 0, 0, 1);
        GL11.glScalef(1 + (float) active * .08f, 1 - (float) active * .08f, 1);
        panel(-5, -5, 10, 10, hover ? 0xffd0a45f : 0xffb18c52);
        panel(-4, 4, 8, 1, 0xff775b34);
        panel(-3, -3, 1, 6, 0xff574831);
        panel(1, -3, 1, 6, 0xff574831);
        if (active > 0) {
            for (int i = 0; i < 3; i++) {
                double phase = now * 24 + i * Math.PI * 2 / 3;
                int px = (int) (Math.sin(phase) * 3), py = (int) (Math.cos(phase) * 2);
                panel(px, py, 1, 1, 0xfff6d69a);
            }
        }
        // Hinged lid rises smoothly on hover and snaps shut before the shake.
        GL11.glTranslatef(-7, -6, 0);
        GL11.glRotatef((float) animation.lid() * -55, 0, 0, 1);
        panel(0, -2, 14, 2, 0xffe6c58d);
        panel(3, -5, 8, 2, 0xffd0ae70);
        GL11.glPopMatrix();
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partial) {
        super.drawScreen(mouseX, mouseY, partial);
        if (overBin(mouseX, mouseY)) drawCreativeTabHoveringText(Text.tr("pizzamenu.trash.empty"), mouseX, mouseY);
    }

    private void small(String text, int x, int y, int color) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0);
        GL11.glScalef(.75f, .75f, 1);
        fontRendererObj.drawString(text, 0, 0, color);
        GL11.glPopMatrix();
    }

    @Override protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        fontRendererObj.drawString(Text.tr("pizzamenu.trash.heading"), 33, 8, MenuStyle.TEXT);
        small(Text.tr("pizzamenu.trash.warning"), 33, 21, 0xffe7a477);
        small(Text.tr("pizzamenu.trash.capacity"), 15, 35, 0xffc7b38c);
        TrashContainer container = (TrashContainer) inventorySlots;
        int used = 0;
        for (int i = 0; i < TrashContainer.SIZE; i++) if (container.counts[i] > 0) {
            used++;
            Slot slot = container.inventorySlots.get(i);
            String count = Integer.toString(container.counts[i]);
            GL11.glPushMatrix();
            GL11.glTranslatef(slot.xDisplayPosition + 16, slot.yDisplayPosition + 11, 0);
            GL11.glScalef(.65f, .65f, 1);
            fontRendererObj.drawStringWithShadow(count, -fontRendererObj.getStringWidth(count), 0, 0xfff1dcaa);
            GL11.glPopMatrix();
        }
        String occupied = used + "/36";
        fontRendererObj.drawString(occupied, xSize - 16 - fontRendererObj.getStringWidth(occupied), 34, 0xffcfb67f);
        fontRendererObj.drawString(Text.tr("container.inventory"), 15, 128, MenuStyle.TEXT);
        small(Text.tr("pizzamenu.trash.sweep"), 15, 222, 0xffcbb383);
        GL11.glPopAttrib();
    }
}
