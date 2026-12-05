package ru.pizzamenu.profile;
import java.util.Properties;
/** Per-profile window and key preferences, persisted with menus and synchronized to the server. */
public final class ClientPreferences {
    private static Properties data=new Properties();
    public static void load(Properties next){data=new Properties();data.putAll(next);}
    public static Properties properties(){Properties copy=new Properties();copy.putAll(data);return copy;}
    public static String get(String key,String fallback){return data.getProperty(key,fallback);}
    public static double number(String key,double fallback){try{double value=Double.parseDouble(get(key,""));return Double.isFinite(value)?value:fallback;}catch(NumberFormatException e){return fallback;}}
    public static void put(String key,Object value){String text=String.valueOf(value);if(!text.equals(data.getProperty(key))){data.setProperty(key,text);ClientProfiles.dirty();}}
}
