package ru.pizzamenu.program;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class MacroPlaybackTest {
    @Test
    public void pausingFreezesHoldAndRestoresPhysicalKeyState() {
        MacroPlayback playback = new MacroPlayback(MacroProgram.compile("hold W 3t\nmessage done"));
        List<Boolean> states = new ArrayList<>();
        MacroPlayback.KeyState output = (key,down) -> states.add(down);
        assertEquals("hold",playback.advance(false,false,key -> false,output).operation);
        playback.hold(17);

        assertNull(playback.advance(true,true,key -> false,output));
        assertNull(playback.advance(true,true,key -> false,output));
        assertNull(playback.advance(false,false,key -> false,output));
        assertNull(playback.advance(false,false,key -> false,output));
        assertEquals("message",playback.advance(false,false,key -> true,output).operation);
        assertEquals(Arrays.asList(false,true,true),states);
    }

    @Test
    public void waitRequiresNewPressAfterMenuCloses() {
        MacroPlayback playback = new MacroPlayback(MacroProgram.compile("wait (W)\nmessage done"));
        MacroPlayback.KeyState output = (key,down) -> { throw new AssertionError("Unexpected key change"); };
        assertEquals("waitkey",playback.advance(false,false,key -> true,output).operation);
        playback.waitForKey(17,true);
        assertNull(playback.advance(false,false,key -> true,output));
        assertNull(playback.advance(true,true,key -> false,output));
        assertNull(playback.advance(true,true,key -> true,output));
        assertNull(playback.advance(false,false,key -> true,output));
        assertNull(playback.advance(false,false,key -> false,output));
        assertEquals("message",playback.advance(false,false,key -> true,output).operation);
        assertNull(playback.advance(false,false,key -> true,output));
        assertTrue(playback.finished());
    }
}
