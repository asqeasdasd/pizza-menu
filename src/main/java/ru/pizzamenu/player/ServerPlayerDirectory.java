package ru.pizzamenu.player;

import ru.pizzamenu.network.ServerSettings;

import ru.pizzamenu.profile.ProfileFiles;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import com.google.gson.*;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.DimensionManager;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** One persistent roster per server save. No external profile lookup is performed. */
public final class ServerPlayerDirectory {
    private static final Map<String,PlayerRecord> players=new HashMap<String,PlayerRecord>();
    private static volatile List<PlayerRecord> snapshot=Collections.emptyList();
    private static File root,history;
    public static List<PlayerRecord> snapshot(){return snapshot;}
    public static void start(){
        players.clear();root=DimensionManager.getCurrentSaveRootDirectory();
        if(root==null){snapshot=Collections.emptyList();return;}
        history=ServerSettings.migrate("pizzamenu-player-history.json");
        load(history,false);
        load(MinecraftServer.getServer().getFile("usercache.json"),true);
        publish();
    }
    private static void load(File file,boolean requirePlayerData){
        if(!file.isFile())return;
        try(Reader reader=new InputStreamReader(new FileInputStream(file),StandardCharsets.UTF_8)){
            JsonArray array=new JsonParser().parse(reader).getAsJsonArray();
            for(JsonElement element:array){
                try{
                    JsonObject json=element.getAsJsonObject();PlayerRecord p=new Gson().fromJson(json,PlayerRecord.class);
                    if(p.valid()&&(!requirePlayerData||new File(root,"playerdata/"+p.uuid+".dat").isFile()))players.put(p.uuid,p);
                }catch(RuntimeException ignored){}
            }
        }catch(IOException|RuntimeException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot read player directory",e);}
    }
    private static void publish(){
        List<PlayerRecord> list=new ArrayList<PlayerRecord>(players.values());
        Collections.sort(list,(a,b)->a.name.compareToIgnoreCase(b.name));snapshot=Collections.unmodifiableList(list);
    }
    public static void refreshOnline(){
        if(net.minecraft.server.MinecraftServer.getServer()==null)return;boolean changed=false;
        for(Object object:net.minecraft.server.MinecraftServer.getServer().getConfigurationManager().playerEntityList){
            net.minecraft.entity.player.EntityPlayerMP player=(net.minecraft.entity.player.EntityPlayerMP)object;PlayerRecord next=PlayerRecord.from(player.getGameProfile()),old=players.get(next.uuid);
            if(next.valid()&&(old==null||!next.texture.isEmpty()&&!next.texture.equals(old.texture))){players.put(next.uuid,next);changed=true;}
        }
        if(changed){publish();saveHistory();}
    }
    private static void saveHistory(){if(history==null)return;try{ProfileFiles.write(history,new Gson().toJson(snapshot));}catch(IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot save player directory",e);}}
    @SubscribeEvent public void login(PlayerEvent.PlayerLoggedInEvent event){
        if(root==null)start();
        PlayerRecord record=PlayerRecord.from(event.player.getGameProfile());
        if(!record.valid())return;PlayerRecord old=players.get(record.uuid);if(old!=null&&record.texture.isEmpty()){record.texture=old.texture;record.signature=old.signature;}players.put(record.uuid,record);publish();
        if(root==null)return;
        try{
            Path temp=Files.createTempFile(history.getParentFile().toPath(),"pizzamenu-players-",".tmp");
            try(Writer out=new OutputStreamWriter(Files.newOutputStream(temp),StandardCharsets.UTF_8)){new Gson().toJson(snapshot,out);}
            Files.move(temp,history.toPath(),StandardCopyOption.REPLACE_EXISTING);
        }catch(IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot save player directory",e);}
    }
}
