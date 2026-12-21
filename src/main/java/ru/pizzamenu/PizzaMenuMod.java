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
    @Mod.Instance("pizzamenu") public static PizzaMenuMod instance;
    @SidedProxy(clientSide = "ru.pizzamenu.ClientProxy", serverSide = "ru.pizzamenu.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler public void preInit(FMLPreInitializationEvent event){ServerSettings.config=new java.io.File(event.getModConfigurationDirectory(),"pizzamenu");ModItems.register();}

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ProfileWire.init();ShareWire.init();ToolboxWire.init();
        ru.pizzamenu.trash.TrashWire.init();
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
        ServerBridge.start();
        event.registerServerCommand(new DimensionalCommand());
    }
    @Mod.EventHandler public void serverStopped(FMLServerStoppedEvent event){ServerBridge.clear();ServerProfiles.clear();ProfileWire.clear();ShareWire.clear();ru.pizzamenu.toolbox.ToolboxGuard.clear();}
    @NetworkCheckHandler public boolean networkCheck(java.util.Map<String,String> mods,Side side){
        // Forge probes remote compatibility during discovery, before injecting the sided proxy.
        if(side==Side.SERVER && proxy!=null){
            proxy.negotiated(ru.pizzamenu.network.ConnectionCapabilities.remote(mods));
        }return true;
    }
}
