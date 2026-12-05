package ru.pizzamenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
public final class MenuControls {
    public static boolean isMenu(GuiScreen screen){return screen instanceof ToolboxScreen||screen instanceof ToolboxInventoryScreen||screen instanceof ProgramVisuals.Transition||screen instanceof PizzaMenuScreen||screen instanceof ActionTypeScreen||screen instanceof TeleportEditorScreen||screen instanceof CommandEditorScreen||screen instanceof ProgrammingEditorScreen||screen instanceof AnchorEditorScreen||screen instanceof MenuEditorScreen||screen instanceof KeyboardPickerScreen||screen instanceof DimensionPickerScreen||screen instanceof ProgrammingBookScreen||screen instanceof IconPickerScreen;}
    public static boolean paused(){return isMenu(Minecraft.func_71410_x().field_71462_r)||ClientAnchors.active()||WindowDesk.overMenu();}
    public static void back(GuiScreen parent){MacroRunner.dismissCalculator();Minecraft.func_71410_x().func_147108_a(parent);}
    public static boolean right(GuiScreen parent,int button){if(button!=1)return false;back(parent);return true;}
    public static void closeAll(){ClientAnchors.reset();ClientShares.cancel();back(null);}
}
