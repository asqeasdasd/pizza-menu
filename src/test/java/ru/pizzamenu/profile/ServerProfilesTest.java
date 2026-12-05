package ru.pizzamenu.profile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ServerProfilesTest {
    private static final String PLAYER = "12345678-1234-1234-1234-123456789012";

    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @After public void clearStore() {
        ServerProfiles.clear();
    }

    @Test
    public void failedWriteLeavesRevisionUnchangedAndCanBeRetried() throws IOException {
        File root = folder.newFolder();
        File obstruction = new File(root,"players");
        assertTrue(obstruction.createNewFile());
        ServerProfiles.start(root);
        ProfileData next = new ProfileData();

        try {
            ServerProfiles.save(PLAYER,next);
            fail("Expected the profile path to be unwritable");
        } catch (IOException expected) {
            assertEquals(0,next.revision);
            assertNull(ServerProfiles.get(PLAYER));
        }

        assertTrue(obstruction.delete());
        assertTrue(ServerProfiles.save(PLAYER,next).revision > 0);
    }

    @Test
    public void callersCannotMutateCommittedProfiles() throws IOException {
        ServerProfiles.start(folder.newFolder());
        ProfileData next = new ProfileData();
        next.preferences.setProperty("calculator.scale","0.65");
        ProfileData saved = ServerProfiles.save(PLAYER,next);
        next.preferences.setProperty("calculator.scale","2");
        saved.preferences.clear();

        assertEquals("0.65",ServerProfiles.get(PLAYER).preferences.getProperty("calculator.scale"));
    }
}
