package ru.pizzamenu;

import ru.pizzamenu.anchor.AnchorWire;
import ru.pizzamenu.anchor.ClientAnchors;
import ru.pizzamenu.dimension.ClientVisits;
import ru.pizzamenu.dimension.DimensionAccessWire;
import ru.pizzamenu.display.HudDisplay;
import ru.pizzamenu.calculator.WindowDesk;
import ru.pizzamenu.input.HotkeyModifiers;
import ru.pizzamenu.item.HeadItemRenderer;
import ru.pizzamenu.item.ModItems;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuState;
import ru.pizzamenu.menu.PizzaMenuScreen;
import ru.pizzamenu.menu.SectorActions;
import ru.pizzamenu.menu.SlotConfig;
import ru.pizzamenu.nei.NeiBridge;
import ru.pizzamenu.network.ConnectionCapabilities;
import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.player.ClientPlayerDirectory;
import ru.pizzamenu.player.PlayerRecord;
import ru.pizzamenu.player.PlayerSkinsWire;
import ru.pizzamenu.profile.ClientProfiles;
import ru.pizzamenu.profile.ProfileWire;
import ru.pizzamenu.program.MacroRunner;
import ru.pizzamenu.resonance.ResonanceCamera;
import ru.pizzamenu.share.ClientShares;
import ru.pizzamenu.share.ShareWire;
import ru.pizzamenu.toolbox.ToolboxClient;
import ru.pizzamenu.toolbox.ToolboxItemRenderer;
import ru.pizzamenu.toolbox.ToolboxWire;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ClientProxy extends CommonProxy {
    @Override public void pizzaMenu() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.theWorld != null && ClientProfiles.ready())
            mc.displayGuiScreen(new PizzaMenuScreen());
    }
    @Override public Object trash(net.minecraft.entity.player.EntityPlayer player) { return new ru.pizzamenu.trash.TrashScreen(player); }
    @Override public void share(ShareWire.Packet packet){ClientShares.accept(packet);}
    public static final KeyBinding OPEN = new KeyBinding("key.pizzamenu.open", Keyboard.KEY_TAB, "key.categories.pizzamenu");
    public static MenuState state;
    private boolean wasDown;
    private final boolean[] hotkeysDown = new boolean[104];
    private final java.util.Queue<Runnable> connectionEvents = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private net.minecraft.network.NetworkManager connection;
    private ConnectionCapabilities pendingCapabilities = ConnectionCapabilities.NONE;

    @Override public void negotiated(ConnectionCapabilities features) {
        connectionEvents.add(() -> pendingCapabilities = features);
    }

    private void publishCapabilities(ConnectionCapabilities features) {
        ServerBridge.serverAvailable = features.commands;
        AnchorWire.supported = features.anchors;
        DimensionAccessWire.supported = features.dimensions;
        ProfileWire.supported = features.profiles;
        PlayerSkinsWire.supported = features.skins;
        ShareWire.supported = features.shares;
        ToolboxWire.supported = features.toolbox;
        ru.pizzamenu.trash.TrashWire.supported = features.trash;
    }
    @Override public void profile(ProfileWire.Reply reply){ClientProfiles.accept(reply);}
    @Override public void calculator(String expression){WindowDesk.openCalculator(expression);}
    @Override public void dimensionAccess(net.minecraft.network.INetHandler sender, DimensionAccessWire.Reply reply) {
        connectionEvents.add(() -> {
            if (isCurrentConnection(sender)) ClientVisits.accept(reply);
        });
    }
    @Override public void playerSkins(net.minecraft.network.INetHandler sender, PlayerSkinsWire.Reply reply) {
        connectionEvents.add(() -> {
            if (isCurrentConnection(sender)) ClientPlayerDirectory.acceptSkins(reply);
        });
    }

    private boolean isCurrentConnection(net.minecraft.network.INetHandler sender) {
        net.minecraft.client.network.NetHandlerPlayClient handler = Minecraft.getMinecraft().getNetHandler();
        return handler != null && sender == handler && handler.getNetworkManager() == connection;
    }

    @Override public void roster(long token,java.util.List<PlayerRecord> players){ClientPlayerDirectory.accept(token,players);}
    @Override public void anchors(AnchorWire.Reply reply){ClientAnchors.accept(reply);}
    @SubscribeEvent public void connected(cpw.mods.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent event) {
        connectionEvents.add(() -> {
            connection = event.manager;
            resetClientSession();
            if (event.isLocal) {
                publishCapabilities(ConnectionCapabilities.integrated(cpw.mods.fml.common.Loader.isModLoaded("EnderIO")));
            } else {
                publishCapabilities("MODDED".equals(event.connectionType) ? pendingCapabilities : ConnectionCapabilities.NONE);
            }
            pendingCapabilities = ConnectionCapabilities.NONE;
        });
    }

    @SubscribeEvent public void disconnected(cpw.mods.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        connectionEvents.add(() -> {
            if (connection != event.manager) {
                if (connection == null) pendingCapabilities = ConnectionCapabilities.NONE;
                return;
            }
            connection = null;
            publishCapabilities(ConnectionCapabilities.NONE);
            resetClientSession();
        });
    }

    private void resetClientSession() {
        ClientShares.cancel();
        ClientAnchors.reset();
        ClientPlayerDirectory.reset();
        ru.pizzamenu.player.PlayerHeads.reset();
        ClientVisits.resetAccess();
        MacroRunner.stop();
        HudDisplay.clear();
        WindowDesk.clear();
        ClientProfiles.disconnect();
    }

    @Override
    public void init() {
        state = new MenuState(new java.io.File(Minecraft.getMinecraft().mcDataDir, "config/pizzamenu.properties"));
        net.minecraftforge.client.MinecraftForgeClient.registerItemRenderer(ModItems.heads,new HeadItemRenderer());
        NeiBridge.hidePlayerHeads();
        ClientRegistry.registerKeyBinding(OPEN);ClientShares.init();
        FMLCommonHandler.instance().bus().register(this);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ClientAnchors());
        ResonanceCamera resonance=new ResonanceCamera();
        FMLCommonHandler.instance().bus().register(resonance);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(resonance);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new HudDisplay());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new WindowDesk());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ToolboxClient());
    }

    // Poll the registered binding so the vanilla player-list binding on Tab
    // cannot consume our press. Also supports mouse buttons assigned in Controls.
    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        Runnable transition;
        while ((transition = connectionEvents.poll()) != null) transition.run();
        if (!isCurrentConnection(mc.getNetHandler())) return;
        ClientProfiles.tick();
        int key = OPEN.getKeyCode();
        boolean down = key<0?Mouse.isCreated()&&Mouse.isButtonDown(key+100):key>0&&key<Keyboard.KEYBOARD_SIZE&&Keyboard.isCreated()&&Keyboard.isKeyDown(key);
        down=down&&HotkeyModifiers.current(key)==HotkeyModifiers.binding(OPEN);
        boolean completionTab = key==Keyboard.KEY_TAB && mc.currentScreen instanceof ru.pizzamenu.command.CompletionScreen
            && ((ru.pizzamenu.command.CompletionScreen)mc.currentScreen).ownsMenuTab(down);
        boolean closing = down && !wasDown && !completionTab && (MenuControls.isMenu(mc.currentScreen) || WindowDesk.overMenu() || ClientAnchors.active());
        if (closing) MenuControls.closeAll();
        ClientVisits.tick();
        ClientPlayerDirectory.tick();
        ru.pizzamenu.player.PlayerHeads.tick();
        NeiBridge.tick();ToolboxItemRenderer.tick();
        ClientAnchors.tick();
        MacroRunner.tick();
        HudDisplay.tick();
        WindowDesk.tick();
        ClientShares.tick();
        boolean acceptsHotkeys = !closing && ClientProfiles.ready() && !ClientAnchors.active();
        for (int i = 0; i < hotkeysDown.length; i++) {
            SlotConfig slot = i < 96 ? (state.deleted(i/12,i%12)?null:state.slot(i / 12, i % 12, false)) : state.slot(0, i - 96, true);
            int bind = slot == null ? 0 : slot.hotkey;
            boolean pressed = bind > 0 && bind < Keyboard.KEYBOARD_SIZE && Keyboard.isCreated() && Keyboard.isKeyDown(bind)
                && HotkeyModifiers.current(bind)==slot.hotkeyModifiers;
            if (acceptsHotkeys && pressed && !hotkeysDown[i] && mc.currentScreen == null && mc.inGameHasFocus && mc.thePlayer != null) {
                if (i < 96) SectorActions.activate(slot);
                else state.switchMenu(i - 96);
            }
            hotkeysDown[i] = pressed;
        }
        if (acceptsHotkeys && down && !wasDown && mc.theWorld != null && mc.thePlayer != null
                && mc.currentScreen == null && mc.inGameHasFocus) {
            pizzaMenu();
        }
        wasDown = down;
    }
}
