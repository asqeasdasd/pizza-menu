package ru.pizzamenu.dimension;

import ru.pizzamenu.Text;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class Dimensions {
    private static final Map<Integer,String> NAMES=new HashMap<Integer,String>();
    static {
        try(InputStream stream=Dimensions.class.getResourceAsStream("/assets/pizzamenu/dimensions.txt")) {
            if(stream!=null) try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))) {
                String line; while((line=reader.readLine())!=null) {
                    String[] parts=line.split("\\t");
                    if(parts.length>1 && parts[0].matches("DIM-?\\d+")) NAMES.put(Integer.parseInt(parts[0].substring(3)),parts[1]);
                }
            }
        } catch(IOException ignored) { }
    }
    public static String name(int id) { return "DIM "+id+" • "+(NAMES.containsKey(id)?NAMES.get(id):"Dimension "+id); }
    public static String localized(int id) {
        String key="pizzamenu.dimension."+id, value=Text.tr(key);
        return value.equals(key)?(NAMES.containsKey(id)?NAMES.get(id):Text.tr("pizzamenu.dimension.unknown",id)):value;
    }
    public static boolean excluded(int id,String name,String providerClass) {
        if(id==228||id==173||id==50||id==95||id==5||id==69) return true;
        String key=(name+" "+providerClass).toLowerCase(java.util.Locale.ROOT);
        return key.contains("spacestation")||key.contains("uw_garden")||key.contains("uw_void")
            ||key.contains("worldproviderspacestation")||key.contains("worldproviderorbit")
            ||key.contains("galacticraft")&&key.contains("orbit")
            ||key.contains("utilityworlds")&&(key.contains("garden")||key.contains("void"));
    }
    public static java.util.List<Integer> ordered(java.util.Collection<Integer> extra) {
        java.util.Set<Integer> ids=new java.util.HashSet<Integer>(NAMES.keySet()); ids.addAll(extra);ids.remove(228);ids.remove(173);ids.remove(50);ids.remove(95);ids.remove(5);ids.remove(69);
        java.util.List<Integer> result=new java.util.ArrayList<Integer>(ids);
        java.util.Collections.sort(result,new java.util.Comparator<Integer>() {
            public int compare(Integer a,Integer b) { int aa=a==0?Integer.MIN_VALUE:a==-1?Integer.MIN_VALUE+1:a; int bb=b==0?Integer.MIN_VALUE:b==-1?Integer.MIN_VALUE+1:b; return Integer.compare(aa,bb); }
        });
        return result;
    }
}
