package ru.pizzamenu.calculator;

import net.minecraftforge.client.event.GuiScreenEvent;
import org.junit.Test;

public class WindowDeskTest {
    @Test public void acceptsPostDrawWhenTheScreenClosedDuringRendering() {
        // Forge reads Minecraft.currentScreen again after drawScreen returns.
        // A screen that closed while drawing therefore produces a null GUI here.
        new WindowDesk().gui(new GuiScreenEvent.DrawScreenEvent.Post(null, 192, 155, 0));
    }
}
