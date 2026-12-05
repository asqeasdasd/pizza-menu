package ru.pizzamenu.player;

import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.profile.ClientProfiles;

import ru.pizzamenu.profile.ProfileFiles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPlayerInfo;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class ClientPlayerDirectory {
    private static final Map<String,PlayerRecord> PLAYERS=new HashMap<String,PlayerRecord>();
    private static final ConcurrentLinkedQueue<Response> RESPONSES=new ConcurrentLinkedQueue<Response>();
    private static String context;
    private static File file;
    private static long token,counter;
    private static int ticks;
    private static List<PlayerRecord> sortedPlayers;
    private static ru.pizzamenu.profile.ProfileTransfer.Parts skinParts;
    public static boolean complete;
    private static final class Response{final long token;final List<PlayerRecord> list;Response(long token,List<PlayerRecord> list){this.token=token;this.list=list;}}
    public static synchronized void reset(){context=null;file=null;PLAYERS.clear();sortedPlayers=null;RESPONSES.clear();complete=false;token=++counter;skinParts=null;}
    public static void accept(long id,List<PlayerRecord> records){RESPONSES.add(new Response(id,new ArrayList<PlayerRecord>(records)));}
    public static void acceptSkins(PlayerSkinsWire.Reply reply) {
        if (reply.token != token) return;
        try {
            if (skinParts == null) skinParts = new ru.pizzamenu.profile.ProfileTransfer.Parts(reply.count);
            String json = skinParts.add(reply.index, reply.count, reply.bytes);
            if (json == null) return;
            skinParts = null;
            PlayerRecord[] players = new com.google.gson.Gson().fromJson(json, PlayerRecord[].class);
            if (players == null || players.length > 20000) return;
            List<PlayerRecord> valid = new ArrayList<>();
            for (PlayerRecord player : players) if (player != null && player.valid()) valid.add(player);
            accept(reply.token, valid);
        } catch (IllegalArgumentException | com.google.gson.JsonParseException e) {
            skinParts = null;
            org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot read player skin directory",e);
        }
    }

    private static void add(PlayerRecord record){if(record.valid()){PlayerRecord old=PLAYERS.get(record.name.toLowerCase(Locale.ROOT));if(old!=null&&old.uuid.equals(record.uuid)&&!old.texture.isEmpty()&&record.texture.isEmpty()){record.texture=old.texture;record.signature=old.signature;}PLAYERS.put(record.name.toLowerCase(Locale.ROOT),record);}}
    public static synchronized void tick(){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.thePlayer==null||mc.theWorld==null||ClientProfiles.directory()==null){if(context!=null)reset();return;}
        String world=mc.getIntegratedServer()!=null?"save:"+mc.getIntegratedServer().getFolderName():mc.func_147104_D()!=null?"server:"+mc.func_147104_D().serverIP:"local";
        String legacyIdentity=world+":"+mc.thePlayer.getUniqueID();
        String identity=ClientProfiles.world()+":"+mc.thePlayer.getUniqueID();
        if(!identity.equals(context)){
            reset();context=identity;
            file=new File(ClientProfiles.directory(),"observed-players.json");
            try{ProfileFiles.migrate(new File(mc.mcDataDir,"config/pizzamenu-players/"+UUID.nameUUIDFromBytes(legacyIdentity.getBytes(StandardCharsets.UTF_8))+".json"),file);}catch(IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot migrate players",e);}
            if(file.isFile())try(Reader in=new InputStreamReader(new FileInputStream(file),StandardCharsets.UTF_8)){
                PlayerRecord[] saved=new com.google.gson.Gson().fromJson(in,PlayerRecord[].class);if(saved!=null)for(PlayerRecord p:saved)if(p!=null)add(p);
            }catch(IOException|RuntimeException ignored){}
            ticks=39;
        }
        boolean changed=false;Response response;
        while((response=RESPONSES.poll())!=null)if(response.token==token){for(PlayerRecord p:response.list)add(p);complete=true;changed=true;}
        if(++ticks%40==0){
            if(!PLAYERS.containsKey(mc.thePlayer.getCommandSenderName().toLowerCase(Locale.ROOT)))changed=true;
            add(new PlayerRecord(mc.thePlayer.getUniqueID().toString(),mc.thePlayer.getCommandSenderName()));
            if(mc.getNetHandler()!=null)for(Object value:mc.getNetHandler().playerInfoList){
                String name=((GuiPlayerInfo)value).name;
                if(!PLAYERS.containsKey(name.toLowerCase(Locale.ROOT))){add(new PlayerRecord(UUID.nameUUIDFromBytes(("OfflinePlayer:"+name).getBytes(StandardCharsets.UTF_8)).toString(),name));changed=true;}
            }
        }
        if(changed){sortedPlayers=null;save();}
    }
    private static void save(){
        if(file==null)return;
        try{ProfileFiles.write(file,new com.google.gson.Gson().toJson(PLAYERS.values()));}catch(IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot save observed players",e);}
    }
    public static synchronized void request(){tick();if(ServerBridge.serverAvailable){token=++counter;skinParts=null;ServerBridge.NET.sendToServer(new ServerBridge.Request(token));if(PlayerSkinsWire.supported)ServerBridge.NET.sendToServer(new PlayerSkinsWire.Query(token));}}
    public static synchronized List<PlayerRecord> players() {
        if (sortedPlayers == null) {
            List<PlayerRecord> list = new ArrayList<>(PLAYERS.values());
            list.sort(Comparator.comparing(p -> p.name,String.CASE_INSENSITIVE_ORDER));
            sortedPlayers = Collections.unmodifiableList(list);
        }
        return sortedPlayers;
    }
}
