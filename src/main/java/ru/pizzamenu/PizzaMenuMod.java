package ru.pizzamenu;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.network.NetworkCheckHandler;
import cpw.mods.fml.relauncher.Side;

@Mod(modid = "pizzamenu", name = "Pizza Menu", version = "0.8.3", acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*")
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
        if(side==Side.SERVER){
            String version=mods.get("pizzamenu");
            boolean modern=version!=null&&(version.startsWith("0.3.")||version.startsWith("0.4.")||version.startsWith("0.5.")||version.startsWith("0.6.")||version.startsWith("0.7.")||version.startsWith("0.8."));
            proxy.toolboxFeatures(("0.8.0".equals(version)||"0.8.1".equals(version)||"0.8.2".equals(version)||"0.8.3".equals(version)));proxy.shareFeatures("0.7.0".equals(version)||("0.8.0".equals(version)||"0.8.1".equals(version)||"0.8.2".equals(version)||"0.8.3".equals(version)));proxy.skinFeatures("0.6.0".equals(version)||"0.7.0".equals(version)||("0.8.0".equals(version)||"0.8.1".equals(version)||"0.8.2".equals(version)||"0.8.3".equals(version)));proxy.profileFeatures("0.5.0".equals(version)||"0.6.0".equals(version)||"0.7.0".equals(version)||("0.8.0".equals(version)||"0.8.1".equals(version)||"0.8.2".equals(version)||"0.8.3".equals(version)));
            proxy.dimensionFeatures(modern&&!"0.3.0".equals(version));
            proxy.remoteFeatures(modern||"0.2.0".equals(version));proxy.anchorFeatures(modern&&mods.containsKey("EnderIO"));
        }return true;
    }
}
