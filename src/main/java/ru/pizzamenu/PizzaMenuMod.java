package ru.pizzamenu;

import ru.pizzamenu.anchor.AnchorWire;
import ru.pizzamenu.dimension.DimensionAccess;
import ru.pizzamenu.dimension.DimensionAccessWire;
import ru.pizzamenu.dimension.DimensionalCommand;
import ru.pizzamenu.dimension.TeleportDimensionCommand;
import ru.pizzamenu.item.ModItems;
import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.network.ServerSettings;
import ru.pizzamenu.player.PlayerSkinsWire;
import ru.pizzamenu.player.ServerPlayerDirectory;
import ru.pizzamenu.profile.ProfileWire;
import ru.pizzamenu.profile.ServerProfiles;
import ru.pizzamenu.share.ShareWire;
import ru.pizzamenu.toolbox.ToolboxWire;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.network.NetworkCheckHandler;
import cpw.mods.fml.relauncher.Side;

@Mod(modid = "pizzamenu", name = "Pizza Menu", version = Tags.VERSION, acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*")
public class PizzaMenuMod {
    @SidedProxy(clientSide = "ru.pizzamenu.ClientProxy", serverSide = "ru.pizzamenu.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler public void preInit(FMLPreInitializationEvent event){ServerSettings.config=new java.io.File(event.getModConfigurationDirectory(),"pizzamenu");ModItems.register();}

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ProfileWire.init();ShareWire.init();ToolboxWire.init();
        PlayerSkinsWire.init();
        ModItems.recipes();
        ServerBridge.init();
        AnchorWire.init();
        DimensionAccessWire.init();
        cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new ServerBridge());
        cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new ServerPlayerDirectory());
        proxy.init();
    }
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new TeleportDimensionCommand());
        ServerProfiles.start(ServerSettings.root());
        ServerPlayerDirectory.start();
        DimensionAccess.start();
        event.registerServerCommand(new DimensionalCommand());
    }
    @Mod.EventHandler public void serverStopped(FMLServerStoppedEvent event){ServerBridge.clear();ServerProfiles.clear();ProfileWire.clear();ShareWire.clear();}
    @NetworkCheckHandler public boolean networkCheck(java.util.Map<String,String> mods,Side side){
        // Forge probes remote compatibility during discovery, before injecting the sided proxy.
        if(side==Side.SERVER && proxy!=null){
            String version = mods.get("pizzamenu");
            // GTNHGradle appends a build suffix to development versions. Match the protocol release.
            if (version != null) version = version.split("[-+]", 2)[0];
            boolean modern = version != null && (version.startsWith("0.3.") || version.startsWith("0.4.")
                    || version.startsWith("0.5.") || version.startsWith("0.6.")
                    || version.startsWith("0.7.") || version.startsWith("0.8."));
            boolean toolbox = "0.8.0".equals(version) || "0.8.1".equals(version)
                    || "0.8.2".equals(version) || "0.8.3".equals(version);
            boolean share = toolbox || "0.7.0".equals(version);
            boolean skins = share || "0.6.0".equals(version);
            proxy.toolboxFeatures(toolbox);
            proxy.shareFeatures(share);
            proxy.skinFeatures(skins);
            proxy.profileFeatures(skins || "0.5.0".equals(version));
            proxy.dimensionFeatures(modern&&!"0.3.0".equals(version));
            proxy.remoteFeatures(modern||"0.2.0".equals(version));proxy.anchorFeatures(modern&&mods.containsKey("EnderIO"));
        }return true;
    }
}
