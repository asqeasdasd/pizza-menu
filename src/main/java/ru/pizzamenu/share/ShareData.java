package ru.pizzamenu.share;

import ru.pizzamenu.menu.SlotConfig;

import java.util.*;
/** Portable, validated preferences. Importing never activates a sector. */
public final class ShareData {
    public String name="";public boolean menu;public SlotConfig icon,sector;
    public SlotConfig[] slots;public int[] order;public boolean[] deleted;
    public boolean valid(){
        if(name==null||name.length()>48)return false;
        if(!menu)return sector!=null&&sector.valid()&&sector.icon.length()<=65536;
        if(icon!=null&&(!icon.valid()||icon.icon.length()>65536)||slots==null||slots.length!=12||order==null||order.length!=12||deleted==null||deleted.length!=12)return false;
        boolean[] seen=new boolean[12];for(int n:order){if(n<0||n>=12||seen[n])return false;seen[n]=true;}
        for(SlotConfig s:slots)if(s!=null&&(!s.valid()||s.icon.length()>65536))return false;return true;
    }
    public String json(){return new com.google.gson.Gson().toJson(this);}
    public static ShareData parse(String text){if(text==null||text.length()>512000)throw new IllegalArgumentException("Share length");int depth=0;boolean quoted=false,escape=false;for(int i=0;i<text.length();i++){char c=text.charAt(i);if(quoted){if(escape)escape=false;else if(c==92)escape=true;else if(c==34)quoted=false;}else if(c==34)quoted=true;else if(c==123||c==91){if(++depth>16)throw new IllegalArgumentException("Share nesting");}else if(c==125||c==93)depth--;}ShareData d;try{d=new com.google.gson.Gson().fromJson(text,ShareData.class);}catch(com.google.gson.JsonParseException e){throw new IllegalArgumentException("Invalid share",e);}if(d==null||!d.valid())throw new IllegalArgumentException("Invalid share");return d;}
    public SlotConfig preview(){if(!menu)return sector;if(icon!=null)return icon;for(SlotConfig s:slots)if(s!=null)return s;return null;}
}
