package ru.pizzamenu.profile;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.calculator.CalculatorScreen;
import ru.pizzamenu.dimension.ClientVisits;
import ru.pizzamenu.display.HudDisplay;
import ru.pizzamenu.input.HotkeyModifiers;
import ru.pizzamenu.menu.MenuState;
import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.program.MacroRunner;

import ru.pizzamenu.profile.ProfileData;
import ru.pizzamenu.profile.ProfileFiles;
import ru.pizzamenu.profile.ProfileTransfer;
import net.minecraft.client.Minecraft;
import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.nio.file.*;
public final class ClientProfiles {
    private static final ConcurrentLinkedQueue<ProfileWire.Reply> replies=new ConcurrentLinkedQueue<ProfileWire.Reply>();
    private static String context;private static File directory,file;
    private static long token,revision,generation,sentGeneration,lastChange,requested;
    private static ProfileTransfer.Parts replyParts;private static int replyKind;private static long replyRevision;
    private static boolean pending,waiting,loading,localDirty,visitsDirty;
    private static final Set<Integer> visits = new HashSet<>();private static int openKey;
    public static File directory(){return directory;}
    public static boolean ready(){return context!=null&&!loading;}
    public static void accept(ProfileWire.Reply reply){replies.add(reply);}
    public static void dirty(){if(context!=null){pending=true;generation++;lastChange=System.currentTimeMillis();localDirty=true;}}
    private static String legacyWorld(){Minecraft mc=Minecraft.getMinecraft();return mc.getIntegratedServer()!=null?"save:"+mc.getIntegratedServer().getFolderName():mc.func_147104_D()!=null?"server:"+mc.func_147104_D().serverIP:"local";}
    public static String world() {
        String world = legacyWorld();
        return world.startsWith("server:") ? world.toLowerCase(Locale.ROOT) : world;
    }

    public static void visit(int id) {
        if (context != null && visits.add(id)) {
            visitsDirty = true;
            dirty();
        }
    }

    public static boolean visited(int id) { return visits.contains(id); }
    public static Set<Integer> visits() { return new HashSet<>(visits); }

    public static void disconnect(){flush(false);context=null;directory=file=null;token++;replies.clear();replyParts=null;waiting=loading=false;visits.clear();}
    private static ProfileData snapshot(){
        ProfileData data=new ProfileData();data.revision=revision;data.pending=pending;data.menus=ClientProxy.state.properties();data.preferences=ClientPreferences.properties();
        data.visited.addAll(visits);
        return data;
    }
    private static void writeVisits(Set<Integer> visited)throws IOException{
        Properties data=new Properties();for(int id:visited)data.setProperty(Integer.toString(id),"true");StringWriter out=new StringWriter();data.store(out,"Visited dimensions");ProfileFiles.write(new File(directory,"visits.properties"),out.toString());
    }
    private static void apply(ProfileData data){
        ClientPreferences.load(data.preferences);ClientProxy.state=new MenuState(new File(directory,"menus.properties"),data.menus);ClientProxy.state.flush();ClientProxy.state.onChange(ClientProfiles::dirty);
        revision=data.revision;pending=data.pending;
        visits.clear();visits.addAll(data.visited);visitsDirty=localDirty=true;
        CalculatorScreen.loadPreferences();HudDisplay.loadPreferences();
        openKey=(int)ClientPreferences.number("open.key",ClientProxy.OPEN.getKeyCode());if(openKey< -100||openKey>=256)openKey=15;
        ClientProxy.OPEN.setKeyCode(openKey);HotkeyModifiers.applyBinding(ClientProxy.OPEN,(int)ClientPreferences.number("open.modifiers",0));net.minecraft.client.settings.KeyBinding.resetKeyBindingArrayAndHash();MacroRunner.result(ClientPreferences.number("calculator.result",0));
    }
    private static void begin(String identity,String uuid){
        Minecraft mc=Minecraft.getMinecraft();File config=new File(mc.mcDataDir,"config");
        context=identity;directory=ProfileFiles.directory(config,world(),uuid);file=new File(directory,"profile.json");token++;generation=sentGeneration=0;waiting=false;revision=0;pending=false;localDirty=visitsDirty=false;
        try{
            File menuFile=new File(directory,"menus.properties");File imported=new File(config,"pizzamenu/legacy-imports/"+uuid+".txt");
            if(!file.exists()&&!menuFile.exists()&&!imported.exists()){
                ProfileFiles.migrate(new File(config,"pizzamenu.properties"),menuFile);if(menuFile.isFile())ProfileFiles.write(imported,identity);
            }
            ProfileData data=new ProfileData();boolean loaded=false;
            if(file.isFile())try{data=ProfileData.parse(ProfileFiles.read(file));loaded=true;}catch(IOException|RuntimeException e){Files.move(file.toPath(),new File(directory,"corrupt-"+System.currentTimeMillis()+".json").toPath());log(e);}

            if(!loaded){
                data.menus=new MenuState(menuFile).properties();
                File visitsFile = new File(directory,"visits.properties");
                ProfileFiles.migrate(new File(config,"pizzamenu-visits/"+ProfileFiles.key(identity)+".properties"),visitsFile);
                ProfileFiles.migrate(new File(config,"pizzamenu-visits/"+ProfileFiles.key(legacyWorld()+":"+uuid)+".properties"),visitsFile);
                data.visited.addAll(new ru.pizzamenu.dimension.VisitHistory(visitsFile).ids());
            }
            if(!data.preferences.containsKey("open.key"))data.preferences.setProperty("open.key",Integer.toString(ClientProxy.OPEN.getKeyCode()));
            if(!data.preferences.containsKey("open.modifiers"))data.preferences.setProperty("open.modifiers",Integer.toString(HotkeyModifiers.binding(ClientProxy.OPEN)));
            apply(data);
            loading=ProfileWire.supported;requested=System.currentTimeMillis();
            if(loading)ServerBridge.NET.sendToServer(new ProfileWire.Query(token));else flush(false);
        }catch(IOException|RuntimeException e){log(e);apply(new ProfileData());loading=false;}
    }
    private static void notice(String key){Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer!=null)mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentTranslation(key));}
    private static void log(Exception e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Player profile persistence",e);}
    public static void flush(boolean send){
        if(context==null||file==null)return;
        boolean sendPending = send && pending && !loading && !waiting && ProfileWire.supported;
        if (!localDirty && !visitsDirty && !sendPending) return;
        try {
            if (localDirty || sendPending) {
                String json = snapshot().json();
                if (localDirty) {
                    ProfileFiles.write(file,json);
                    localDirty = false;
                }
                if (sendPending) {
                    ProfileWire.sendSave(token,json);
                    sentGeneration = generation;
                    waiting = true;
                    requested = System.currentTimeMillis();
                }
            }
            if (visitsDirty) {
                writeVisits(visits);
                visitsDirty = false;
            }
        } catch (IOException | IllegalArgumentException e) {
            log(e);
        }
    }
    public static void tick(){
        Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null||mc.theWorld==null){if(context!=null)disconnect();return;}
        String uuid=mc.thePlayer.getUniqueID().toString(),identity=world()+":"+uuid;
        if(!identity.equals(context)){if(context!=null)disconnect();begin(identity,uuid);}
        ProfileWire.Reply reply;
        while((reply=replies.poll())!=null){
            if(reply.token!=token||!ProfileWire.supported)continue;
            try{
                if(replyParts==null||replyKind!=reply.kind||replyRevision!=reply.revision){replyParts=new ProfileTransfer.Parts(reply.count);replyKind=reply.kind;replyRevision=reply.revision;}
                String json=replyParts.add(reply.index,reply.count,reply.bytes);if(json==null)continue;reply.json=json;replyParts=null;
            }catch(IllegalArgumentException e){replyParts=null;loading=waiting=false;log(e);continue;}
            if(reply.kind==2){loading=waiting=false;ProfileWire.supported=false;notice("pizzamenu.profile.local");log(new IOException("Server profile unavailable; local copy retained"));continue;}
            if(reply.kind==1){revision=reply.revision;waiting=false;pending=generation>sentGeneration;localDirty=true;flush(false);continue;}
            try{
                ProfileData server=reply.json.isEmpty()?null:ProfileData.parse(reply.json);ProfileData local=snapshot();loading=waiting=false;
                if(server==null||reply.kind==0&&pending&&revision==server.revision){dirty();flush(true);}
                else{
                    if(pending){ProfileFiles.write(new File(directory,"conflict-"+System.currentTimeMillis()+".json"),local.json());if(reply.kind==3||local.revision>0)notice("pizzamenu.profile.conflict");}
                    server.pending=false;apply(server);generation=sentGeneration=0;flush(false);
                }
            }catch(IOException|RuntimeException e){loading=waiting=false;log(e);}
        }
        if(loading&&System.currentTimeMillis()-requested>10000){loading=false;ProfileWire.supported=false;notice("pizzamenu.profile.local");log(new IOException("Profile request timed out; using local profile"));}
        if(waiting&&System.currentTimeMillis()-requested>10000){waiting=false;ProfileWire.supported=false;flush(false);}
        ClientPreferences.put("open.modifiers",HotkeyModifiers.binding(ClientProxy.OPEN));
        if(openKey!=ClientProxy.OPEN.getKeyCode()){openKey=ClientProxy.OPEN.getKeyCode();ClientPreferences.put("open.key",openKey);}
        long now = System.currentTimeMillis();
        if (now - lastChange > 700 && (localDirty || visitsDirty || pending && !waiting && !loading && ProfileWire.supported)) {
            flush(true);
            lastChange = now;
        }
    }
}
