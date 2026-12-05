package ru.pizzamenu.network;

import java.util.Map;

public final class ConnectionCapabilities {
    public static final ConnectionCapabilities NONE = new ConnectionCapabilities(false, false, false, false, false, false, false);

    public final boolean commands, anchors, dimensions, profiles, skins, shares, toolbox;

    private ConnectionCapabilities(boolean commands, boolean anchors, boolean dimensions, boolean profiles,
                                   boolean skins, boolean shares, boolean toolbox) {
        this.commands = commands;
        this.anchors = anchors;
        this.dimensions = dimensions;
        this.profiles = profiles;
        this.skins = skins;
        this.shares = shares;
        this.toolbox = toolbox;
    }

    public static ConnectionCapabilities integrated(boolean enderPresent) {
        return new ConnectionCapabilities(true, enderPresent, true, true, true, true, true);
    }

    public static ConnectionCapabilities remote(Map<String, String> mods) {
        String advertised = mods.get("pizzamenu");
        if (advertised == null) return NONE;
        String version = advertised.split("[-+]", 2)[0];
        boolean toolbox = "0.9.0".equals(version) || version.matches("0\\.8\\.[0-3]");
        boolean modern = toolbox || version.matches("0\\.[3-8]\\..*");
        boolean shares = toolbox || "0.7.0".equals(version);
        boolean skins = shares || "0.6.0".equals(version);
        return new ConnectionCapabilities(modern || "0.2.0".equals(version),
                modern && mods.containsKey("EnderIO"), modern && !"0.3.0".equals(version),
                skins || "0.5.0".equals(version), skins, shares, toolbox);
    }
}
