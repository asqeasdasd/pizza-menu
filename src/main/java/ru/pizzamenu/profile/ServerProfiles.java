package ru.pizzamenu.profile;

import ru.pizzamenu.network.ServerSettings;

import ru.pizzamenu.profile.ProfileData;
import ru.pizzamenu.profile.ProfileFiles;
import java.io.*;
import java.util.*;
public final class ServerProfiles {
    private static final Map<String,ProfileData> cache=new HashMap<String,ProfileData>();
    private static File root;
    public static void start(File directory){cache.clear();root=directory;}
    public static void clear(){cache.clear();root=null;}
    private static File file(String uuid){return new File(root==null?ServerSettings.root():root,"players/"+UUID.fromString(uuid)+".json");}
    public static ProfileData get(String uuid)throws IOException{
        if(cache.containsKey(uuid))return copy(cache.get(uuid));File file=file(uuid);if(!file.isFile())return null;
        try{ProfileData data=ProfileData.parse(ProfileFiles.read(file));cache.put(uuid,data);return copy(data);}catch(RuntimeException e){throw new IOException("Invalid server profile",e);}
    }
    public static ProfileData save(String uuid,ProfileData next)throws IOException{
        ProfileData current=get(uuid);long revision=current==null?0:current.revision;
        if(next.revision!=revision)throw new java.util.ConcurrentModificationException("Profile conflict");
        if(!next.valid())throw new IOException("Invalid profile");
        ProfileData committed = copy(next);
        committed.menus = new ru.pizzamenu.menu.MenuState(null,committed.menus).properties();
        committed.revision = Math.max(System.currentTimeMillis(),revision+1);
        committed.pending = false;
        ProfileFiles.write(file(uuid),committed.json());
        cache.put(uuid,committed);
        return copy(committed);
    }
    private static ProfileData copy(ProfileData data) {
        ProfileData result = new ProfileData();
        result.schema = data.schema;
        result.revision = data.revision;
        result.pending = data.pending;
        result.menus.putAll(data.menus);
        result.preferences.putAll(data.preferences);
        result.visited.addAll(data.visited);
        return result;
    }
}
