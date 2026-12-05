package ru.pizzamenu.menu;

import ru.pizzamenu.anchor.AnchorEditorScreen;
import ru.pizzamenu.anchor.ClientAnchors;
import ru.pizzamenu.command.CommandEditorScreen;
import ru.pizzamenu.dimension.DimensionPickerScreen;
import ru.pizzamenu.dimension.TeleportEditorScreen;
import ru.pizzamenu.calculator.WindowDesk;
import ru.pizzamenu.input.KeyboardPickerScreen;
import ru.pizzamenu.nei.IconPickerScreen;
import ru.pizzamenu.program.MacroRunner;
import ru.pizzamenu.program.ProgramVisuals;
import ru.pizzamenu.program.ProgrammingBookScreen;
import ru.pizzamenu.program.ProgrammingEditorScreen;
import ru.pizzamenu.share.ClientShares;
import ru.pizzamenu.toolbox.ToolboxInventoryScreen;
import ru.pizzamenu.toolbox.ToolboxScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
public final class MenuControls {
    public static boolean isMenu(GuiScreen screen){return screen instanceof ToolboxScreen||screen instanceof ToolboxInventoryScreen||screen instanceof ProgramVisuals.Transition||screen instanceof PizzaMenuScreen||screen instanceof ActionTypeScreen||screen instanceof TeleportEditorScreen||screen instanceof CommandEditorScreen||screen instanceof ProgrammingEditorScreen||screen instanceof AnchorEditorScreen||screen instanceof MenuEditorScreen||screen instanceof KeyboardPickerScreen||screen instanceof DimensionPickerScreen||screen instanceof ProgrammingBookScreen||screen instanceof IconPickerScreen;}
    public static boolean paused(){return isMenu(Minecraft.getMinecraft().currentScreen)||ClientAnchors.active()||WindowDesk.overMenu();}
    public static void back(GuiScreen parent){MacroRunner.dismissCalculator();Minecraft.getMinecraft().displayGuiScreen(parent);}
    public static boolean right(GuiScreen parent,int button){if(button!=1)return false;back(parent);return true;}
    public static void closeAll(){ClientAnchors.reset();ClientShares.cancel();back(null);}
}
