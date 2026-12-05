package ru.pizzamenu;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ClientProxy extends CommonProxy {
    @Override public void shareFeatures(boolean supported){ShareWire.supported=supported;}
    @Override public void share(ShareWire.Packet packet){ClientShares.accept(packet);}
    @Override public void toolboxFeatures(boolean supported){ToolboxWire.supported=supported;}
    public static final KeyBinding OPEN = new KeyBinding("key.pizzamenu.open", Keyboard.KEY_TAB, "key.categories.pizzamenu");
    public static MenuState state;
    private boolean wasDown;
    private final boolean[] hotkeysDown = new boolean[104];
    private final ConnectionCapabilities capabilities=new ConnectionCapabilities();
    private void publishCapabilities(){ServerBridge.serverAvailable=capabilities.commands();AnchorWire.supported=capabilities.anchors();}
    @Override public void skinFeatures(boolean supported){PlayerSkinsWire.supported=supported;}
    @Override public void profileFeatures(boolean supported){ProfileWire.supported=supported;}
    @Override public void profile(ProfileWire.Reply reply){ClientProfiles.accept(reply);}
    @Override public void calculator(String expression){WindowDesk.openCalculator(expression);}
    @Override public void dimensionFeatures(boolean supported){DimensionAccessWire.supported=supported;}
    @Override public void dimensionAccess(DimensionAccessWire.Reply reply){ClientVisits.accept(reply);}
    @Override public void remoteFeatures(boolean available){capabilities.commandSupport(available);publishCapabilities();}
    @Override public void roster(long token,java.util.List<PlayerRecord> players){ClientPlayerDirectory.accept(token,players);}
    @Override public void anchorFeatures(boolean supported){capabilities.anchorSupport(supported);publishCapabilities();}
    @Override public void anchors(AnchorWire.Reply reply){ClientAnchors.accept(reply);}
    @SubscribeEvent public void connected(cpw.mods.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent event){
        capabilities.connected(event.isLocal,event.isLocal&&cpw.mods.fml.common.Loader.isModLoaded("EnderIO"));publishCapabilities();
        ClientProfiles.requestReset();
        if(event.isLocal){ProfileWire.supported=true;PlayerSkinsWire.supported=true;ShareWire.supported=true;ToolboxWire.supported=true;}
        ClientAnchors.reset();ClientPlayerDirectory.reset();ClientVisits.resetAccess();MacroRunner.stop();HudDisplay.clear();WindowDesk.clear();
        org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").info("Connection features: local={}, commands={}, anchors={}",event.isLocal,ServerBridge.serverAvailable,AnchorWire.supported);
    }
    @SubscribeEvent public void disconnected(cpw.mods.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent event){ClientShares.cancel();ShareWire.supported=false;ToolboxWire.supported=false;ClientProfiles.requestReset();ProfileWire.supported=false;DimensionAccessWire.supported=false;capabilities.disconnected();publishCapabilities();ClientAnchors.reset();ClientPlayerDirectory.reset();ClientVisits.resetAccess();MacroRunner.stop();HudDisplay.clear();WindowDesk.clear();}

    @Override
    public void init() {
        state = new MenuState(new java.io.File(Minecraft.func_71410_x().field_71412_D, "config/pizzamenu.properties"));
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
        int key = OPEN.func_151463_i();
        boolean down = key < 0 ? Mouse.isCreated() && Mouse.isButtonDown(key + 100)
                : key > 0 && key < Keyboard.KEYBOARD_SIZE && Keyboard.isCreated() && Keyboard.isKeyDown(key);
        Minecraft mc = Minecraft.func_71410_x();
        if(mc.field_71439_g!=null&&mc.field_71441_e!=null&&mc.func_71401_C()!=null&&mc.func_71401_C().func_71278_l()){
            DimensionAccessWire.supported=true;capabilities.connected(true,cpw.mods.fml.common.Loader.isModLoaded("EnderIO"));publishCapabilities();
        }
        ClientProfiles.tick();
        key=OPEN.func_151463_i();down=key<0?Mouse.isCreated()&&Mouse.isButtonDown(key+100):key>0&&key<Keyboard.KEYBOARD_SIZE&&Keyboard.isCreated()&&Keyboard.isKeyDown(key);
        down=down&&HotkeyModifiers.current(key)==HotkeyModifiers.binding(OPEN);
        if(down&&!wasDown&&(MenuControls.isMenu(mc.field_71462_r)||WindowDesk.overMenu()||ClientAnchors.active())){MenuControls.closeAll();wasDown=true;return;}
        ClientVisits.tick();
        ClientPlayerDirectory.tick();
        NeiBridge.tick();ToolboxItemRenderer.tick();
        ClientAnchors.tick();
        MacroRunner.tick();
        HudDisplay.tick();
        WindowDesk.tick();
        ClientShares.tick();
        if(!ClientProfiles.ready()||ClientAnchors.active()){
            wasDown=down;
            for(int i=0;i<hotkeysDown.length;i++){
                SlotConfig slot=i<96?(state.deleted(i/12,i%12)?null:state.slot(i/12,i%12,false)):state.slot(0,i-96,true);
                int bind=slot==null?0:slot.hotkey;
                hotkeysDown[i]=bind>0&&bind<Keyboard.KEYBOARD_SIZE&&Keyboard.isCreated()&&Keyboard.isKeyDown(bind)&&HotkeyModifiers.current(bind)==slot.hotkeyModifiers;
            }
            return;
        }
        for (int i = 0; i < hotkeysDown.length; i++) {
            SlotConfig slot = i < 96 ? (state.deleted(i/12,i%12)?null:state.slot(i / 12, i % 12, false)) : state.slot(0, i - 96, true);
            int bind = slot == null ? 0 : slot.hotkey;
            boolean pressed = bind > 0 && bind < Keyboard.KEYBOARD_SIZE && Keyboard.isCreated() && Keyboard.isKeyDown(bind)
                && HotkeyModifiers.current(bind)==slot.hotkeyModifiers;
            if (pressed && !hotkeysDown[i] && mc.field_71462_r == null && mc.field_71415_G && mc.field_71439_g != null) {
                if (i < 96) SectorActions.activate(slot);
                else state.switchMenu(i - 96);
            }
            hotkeysDown[i] = pressed;
        }
        if (!ClientAnchors.active() && down && !wasDown && mc.field_71441_e != null && mc.field_71439_g != null
                && mc.field_71462_r == null && mc.field_71415_G) {
            mc.func_147108_a(new PizzaMenuScreen());
        }
        wasDown = down;
    }
}
