package ru.pizzamenu;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import ru.pizzamenu.network.ConnectionCapabilities;

public class ConnectionCapabilitiesTest {
    @Test
    public void negotiatesLegacyAndSuffixedReleases() {
        Map<String, String> mods = new HashMap<>();
        mods.put("pizzamenu", "0.3.0-snapshot");
        mods.put("EnderIO", "installed");
        ConnectionCapabilities legacy = ConnectionCapabilities.remote(mods);
        assertTrue(legacy.commands && legacy.anchors);
        assertFalse(legacy.dimensions || legacy.profiles || legacy.toolbox);

        mods.put("pizzamenu", "0.8.3+dev");
        ConnectionCapabilities current = ConnectionCapabilities.remote(mods);
        assertTrue(current.commands && current.anchors && current.dimensions);
        assertTrue(current.profiles && current.skins && current.shares && current.toolbox);
    }

    @Test
    public void recognizesTheCurrentRelease() {
        ConnectionCapabilities release = ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.0"));
        assertTrue(release.commands && release.dimensions && release.profiles);
        assertTrue(release.skins && release.shares && release.toolbox);
        assertFalse(release.trash);
        ConnectionCapabilities updated = ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.1-snapshot"));
        assertTrue(updated.toolbox && updated.commands);
        assertFalse(updated.trash);
        assertFalse(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.2-snapshot")).trash);
        assertTrue(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.3-snapshot")).trash);
        assertTrue(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.4-snapshot")).trash);
        assertTrue(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.5-snapshot")).trash);
        assertTrue(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.6-snapshot")).trash);
        assertTrue(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.7-snapshot")).trash);
        assertTrue(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.9-snapshot")).trash);
        assertTrue(ConnectionCapabilities.remote(Collections.singletonMap("pizzamenu","0.9.10-snapshot")).trash);
        assertTrue(ConnectionCapabilities.integrated(false).trash);
        assertFalse(ConnectionCapabilities.NONE.trash);
    }

    @Test
    public void vanillaAndIntegratedDefaultsDoNotInheritRemoteFeatures() {
        ConnectionCapabilities vanilla = ConnectionCapabilities.remote(Collections.emptyMap());
        assertFalse(vanilla.commands || vanilla.anchors || vanilla.dimensions);
        assertFalse(vanilla.profiles || vanilla.skins || vanilla.shares || vanilla.toolbox);

        ConnectionCapabilities local = ConnectionCapabilities.integrated(false);
        assertTrue(local.commands && local.dimensions && local.profiles);
        assertTrue(local.skins && local.shares && local.toolbox);
        assertFalse(local.anchors);
        assertTrue(ConnectionCapabilities.integrated(true).anchors);
    }
}
