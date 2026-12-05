package ru.pizzamenu;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Method;

import org.junit.Test;

import ru.pizzamenu.toolbox.ToolboxInventoryScreen;

public class ScreenLayoutTest {
    @Test
    public void toolboxHitTargetsStayCenteredAfterViewportChanges() throws Exception {
        ToolboxInventoryScreen screen = new ToolboxInventoryScreen(null, 0);
        Method hit = ToolboxInventoryScreen.class.getDeclaredMethod("hit", int.class, int.class);
        hit.setAccessible(true);

        screen.width = 480;
        screen.height = 300;
        screen.initGui();
        assertEquals(9, slotAt(screen, hit, 141, 109));
        assertEquals(-1, slotAt(screen, hit, 140, 109));
        assertEquals(8, slotAt(screen, hit, 338, 188));
        assertEquals(-1, slotAt(screen, hit, 339, 188));

        screen.width = 216;
        screen.height = 175;
        screen.initGui();
        assertEquals(9, slotAt(screen, hit, 22, 53));
        assertEquals(8, slotAt(screen, hit, 192, 123));
        assertEquals(-1, slotAt(screen, hit, 193, 123));

        screen.initGui();
        assertEquals(9, slotAt(screen, hit, 22, 53));
    }

    private static int slotAt(ToolboxInventoryScreen screen, Method hit, int x, int y) throws Exception {
        return (Integer) hit.invoke(screen, x, y);
    }
}
