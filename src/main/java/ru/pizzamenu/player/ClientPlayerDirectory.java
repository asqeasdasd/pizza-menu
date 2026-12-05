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
    public static boolean complete;
    private static final class Response{final long token;final List<PlayerRecord> list;Response(long token,List<PlayerRecord> list){this.token=token;this.list=list;}}
    public static synchronized void reset(){context=null;file=null;PLAYERS.clear();RESPONSES.clear();complete=false;token=++counter;}
    public static void accept(long id,List<PlayerRecord> records){RESPONSES.add(new Response(id,new ArrayList<PlayerRecord>(records)));}
    private static void add(PlayerRecord record){if(record.valid()){PlayerRecord old=PLAYERS.get(record.name.toLowerCase(Locale.ROOT));if(old!=null&&old.uuid.equals(record.uuid)&&!old.texture.isEmpty()&&record.texture.isEmpty()){record.texture=old.texture;record.signature=old.signature;}PLAYERS.put(record.name.toLowerCase(Locale.ROOT),record);}}
    public static synchronized void tick(){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.thePlayer==null||mc.theWorld==null){if(context!=null)reset();return;}
        String world=mc.getIntegratedServer()!=null?"save:"+mc.getIntegratedServer().getFolderName():mc.func_147104_D()!=null?"server:"+mc.func_147104_D().serverIP:"local";
        String identity=world+":"+mc.thePlayer.getUniqueID();
        if(!identity.equals(context)){
            reset();context=identity;
            file=new File(ClientProfiles.directory(),"observed-players.json");
            try{ProfileFiles.migrate(new File(mc.mcDataDir,"config/pizzamenu-players/"+UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8))+".json"),file);}catch(IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot migrate players",e);}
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
        if(changed)save();
    }
    private static void save(){
        if(file==null)return;
        try{java.nio.file.Files.createDirectories(file.toPath().getParent());
            java.nio.file.Path temp=java.nio.file.Files.createTempFile(file.toPath().getParent(),"players-",".tmp");
            try(Writer out=new OutputStreamWriter(java.nio.file.Files.newOutputStream(temp),StandardCharsets.UTF_8)){new com.google.gson.Gson().toJson(PLAYERS.values(),out);}
            java.nio.file.Files.move(temp,file.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }catch(IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot save observed players",e);}
    }
    public static synchronized void request(){tick();if(ServerBridge.serverAvailable){token=++counter;ServerBridge.NET.sendToServer(new ServerBridge.Request(token));if(PlayerSkinsWire.supported)ServerBridge.NET.sendToServer(new PlayerSkinsWire.Query(token));}}
    public static synchronized List<PlayerRecord> players(){List<PlayerRecord> list=new ArrayList<PlayerRecord>(PLAYERS.values());Collections.sort(list,(a,b)->a.name.compareToIgnoreCase(b.name));return list;}
}
