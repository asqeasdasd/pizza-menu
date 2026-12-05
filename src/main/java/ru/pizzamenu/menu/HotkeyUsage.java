package ru.pizzamenu.menu;

import java.util.*;

/** A modifier of -1 denotes a vanilla binding active with any held modifier. */
public final class HotkeyUsage {
    private static final class Entry {
        final int key,modifier; final String label;
        Entry(int key,int modifier,String label){this.key=key;this.modifier=modifier;this.label=label;}
    }
    private final List<Entry> entries=new ArrayList<Entry>();
    public void add(int key,int modifier,String label){if(key>0)entries.add(new Entry(key,modifier,label));}
    public List<String> labels(int key,int modifier){
        List<String> result=new ArrayList<String>();
        for(Entry e:entries)if(e.key==key&&(e.modifier==-1||e.modifier==modifier))result.add(e.label);
        return result;
    }
    public int count(int key,int modifier){return labels(key,modifier).size();}
}
