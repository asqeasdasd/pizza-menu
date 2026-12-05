package ru.pizzamenu.profile;

import ru.pizzamenu.menu.MenuState;
import java.util.*;
/** Data only: safe to deserialize on a dedicated server, never executes actions. */
public final class ProfileData {
    public int schema=1;public long revision;public boolean pending;
    public Properties menus=new Properties(),preferences=new Properties();
    public Set<Integer> visited=new HashSet<Integer>();
    public boolean valid(){
        if(schema!=1||revision<0||menus==null||preferences==null||visited==null||menus.size()>512||preferences.size()>100||visited.size()>4096)return false;
        for(String key:menus.stringPropertyNames())if(key.length()>128||menus.getProperty(key).length()>65536||!key.matches("activeMenu|order\\.[0-7]|menu\\.[0-7]\\.selected|slot\\.[0-9]{1,3}|deleted\\.[0-7]\\.[0-9]{1,2}"))return false;
        for(String key:preferences.stringPropertyNames())if(!key.matches("[a-zA-Z0-9_.-]{1,80}")||preferences.getProperty(key).length()>8192)return false;
        if(visited.contains(null))return false;
        return true;
    }
    public String json(){return new com.google.gson.Gson().toJson(this);}
    public static ProfileData parse(String json){if(json==null||json.length()>8*1024*1024)throw new IllegalArgumentException("Profile size");
        int depth=0;boolean quoted=false,escape=false;
        for(int i=0;i<json.length();i++){char c=json.charAt(i);if(quoted){if(escape)escape=false;else if(c=='\\')escape=true;else if(c=='"')quoted=false;}else if(c=='"')quoted=true;else if(c=='{'||c=='['){if(++depth>16)throw new IllegalArgumentException("Profile nesting");}else if(c=='}'||c==']')depth--;}
        final ProfileData data;
        try {
            data = new com.google.gson.Gson().fromJson(json,ProfileData.class);
        } catch (com.google.gson.JsonParseException | NullPointerException e) {
            // Gson 2.2 inserts JSON null into Properties via Hashtable.put.
            throw new IllegalArgumentException("Invalid profile",e);
        }
        if (data == null || !data.valid()) throw new IllegalArgumentException("Invalid profile");
        data.menus = new MenuState(null,data.menus).properties();
        return data;
    }
}
