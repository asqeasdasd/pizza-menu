package ru.pizzamenu.menu;

import static org.junit.Assert.*;
import net.minecraft.client.gui.GuiScreen;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.anchor.AnchorEditorScreen;
import ru.pizzamenu.command.CommandEditorScreen;
import ru.pizzamenu.dimension.TeleportEditorScreen;
import ru.pizzamenu.program.ProgrammingEditorScreen;

public class ConfiguredSectorTest {
    private MenuState previous;
    @Before public void prepareState() { previous=ClientProxy.state; ClientProxy.state=new MenuState(null); }
    @After public void restoreState() { ClientProxy.state=previous; }

    @Test public void configuredWheelHasOneLargeEditSectorAndSmallResetSector() {
        Wheel wheel=Wheel.configuredSettings(150,150,100);
        assertEquals(2,wheel.count);
        assertEquals(0,wheel.hit(150,65));
        assertEquals(0,wheel.hit(65,150));
        assertEquals(0,wheel.hit(235,150));
        assertEquals(1,wheel.hit(150,235));
        assertEquals(1,wheel.hit(220,205));
        assertEquals(1,wheel.hit(80,205));
        assertEquals(-1,wheel.hit(150,150));
        assertEquals(-1,wheel.hit(150,260));
    }

    @Test public void unconfiguredWheelKeepsItsOriginalTypeChoices() {
        Wheel wheel=Wheel.settings(150,150,100);
        assertEquals(4,wheel.count);
        assertEquals(0,wheel.hit(150,65));
        assertEquals(1,wheel.hit(235,150));
        assertEquals(2,wheel.hit(65,150));
        assertEquals(3,wheel.hit(150,235));
    }

    @Test public void editRoutesToTheExistingTypeAndUsesAnIndependentDraft() throws Exception {
        String[] types={"teleport","command","program","anchor"};
        Class<?>[] editors={TeleportEditorScreen.class,CommandEditorScreen.class,ProgrammingEditorScreen.class,AnchorEditorScreen.class};
        for(int i=0;i<types.length;i++) {
            SlotConfig config=new SlotConfig();
            config.type=types[i];config.name="Existing sector";config.icon="encoded-icon";
            config.command="/home";config.program="message ready";config.anchorResonant=true;
            ClientProxy.state.configure(0,0,false,config);
            SlotConfig stored=ClientProxy.state.slot(0,0,false);
            GuiScreen editor=new ActionTypeScreen(null,0,0,false).editorForCurrent();
            assertTrue(types[i],editors[i].isInstance(editor));
            java.lang.reflect.Field field=editor.getClass().getDeclaredField("draft");
            field.setAccessible(true);
            SlotConfig draft=(SlotConfig)field.get(editor);
            assertNotSame(stored,draft);
            assertEquals(types[i],draft.type);
            assertEquals("Existing sector",draft.name);
            assertEquals("encoded-icon",draft.icon);
            draft.name="Unsaved change";
            assertEquals("Existing sector",stored.name);
            assertEquals(types[i],stored.type);
        }
    }

    @Test public void anEmptySectorDoesNotPretendToHaveAnExistingEditor() {
        assertNull(new ActionTypeScreen(null,0,0,false).editorForCurrent());
    }
}
