package ru.pizzamenu.nei;

import static org.junit.Assert.*;
import org.junit.Test;

public class NeiSearchClickTest {
    /** The optional NEI widget contract, without initializing Minecraft or LWJGL. */
    public static final class SearchField {
        String text="@appliedenergistics2 memory";
        boolean visible=true,focused;
        int changes;
        public boolean isVisible(){return visible;}
        public boolean contains(int x,int y){return x>=10&&x<110&&y>=20&&y<38;}
        public void setText(String value){text=value;changes++;}
        public void setFocus(boolean value){focused=value;}
    }

    @Test public void rightClickInsideSearchClearsTextAndKeepsSearchFocused() throws Exception {
        SearchField field=new SearchField();
        assertTrue(NeiBridge.clearSearchField(field,50,25));
        assertEquals("",field.text);
        assertEquals(1,field.changes);
        assertTrue(field.focused);
        assertTrue(NeiBridge.clearSearchField(field,50,25));
        assertEquals("",field.text);
    }

    @Test public void outsideOrHiddenSearchDoesNotConsumeTheBackClick() throws Exception {
        SearchField field=new SearchField();
        assertFalse(NeiBridge.clearSearchField(field,110,25));
        assertFalse(NeiBridge.clearSearchField(field,50,38));
        field.visible=false;
        assertFalse(NeiBridge.clearSearchField(field,50,25));
        assertEquals("@appliedenergistics2 memory",field.text);
        assertEquals(0,field.changes);
        assertFalse(field.focused);
    }

    @Test public void absentNeiSearchDoesNotConsumeTheBackClick() throws Exception {
        assertFalse(NeiBridge.clearSearchField(null,50,25));
    }
}
