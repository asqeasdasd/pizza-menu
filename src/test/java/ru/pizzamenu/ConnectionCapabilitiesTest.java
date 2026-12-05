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
