package ru.pizzamenu.menu;

import ru.pizzamenu.share.ShareData;

import ru.pizzamenu.command.CommandText;
import ru.pizzamenu.menu.Reorder;

import java.io.*;
import java.nio.file.*;
import java.util.Arrays;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;

/** Persistent client preferences, independent of the current world. */
public final class MenuState {
    public int activeMenu;
    private final int[] selected = new int[8];
    private final File file;
    private final SlotConfig[] slots = new SlotConfig[104];
    private final boolean[][] deleted = new boolean[8][12];
    private final int[][] order = new int[8][12];
    private final com.google.gson.Gson gson = new com.google.gson.Gson();

    public MenuState(File file) {
        this.file = file;
        Arrays.fill(selected, -1);
        for(int m=0;m<8;m++) for(int i=0;i<12;i++) order[m][i]=i;
        if(file==null||!file.isFile())return;
        try(InputStream in=new FileInputStream(file)){Properties data=new Properties();data.load(in);load(data);}
        catch(IOException e){LogManager.getLogger("PizzaMenu").warn("Cannot read menu preferences",e);}
    }
    public MenuState(File file,Properties data){this((File)null);this.fileOverride=file;load(data);}
    private File fileOverride;
    private Runnable listener;
    public void onChange(Runnable listener){this.listener=listener;}
    public void flush(){save();}
    private void load(Properties data){
            activeMenu = read(data, "activeMenu", 0, 7, 0);
            for (int i = 0; i < 8; i++) selected[i] = read(data, "menu." + i + ".selected", -1, 11, -1);
            for (int m=0;m<8;m++) for(int s=0;s<12;s++) deleted[m][s]=Boolean.parseBoolean(data.getProperty("deleted."+m+"."+s,"false"));
            for(int m=0;m<8;m++) {
                String[] values=data.getProperty("order."+m,"").split(",");
                if(values.length==12) {
                    boolean[] seen=new boolean[12]; int[] parsed=new int[12]; boolean valid=true;
                    for(int i=0;i<12;i++) { parsed[i]=readOrder(values[i]); if(parsed[i]<0||seen[parsed[i]]) { valid=false; break; } seen[parsed[i]]=true; }
                    if(valid) order[m]=parsed;
                }
            }
            for (int i = 0; i < slots.length; i++) {
                try {
                    SlotConfig slot = gson.fromJson(data.getProperty("slot." + i, "null"), SlotConfig.class);
                    if(slot!=null)CommandText.migrate(slot);
                    if (slot != null && slot.valid()) slots[i] = slot;
                } catch (RuntimeException ignored) { }
            }
    }

    private static int read(Properties data, String key, int min, int max, int fallback) {
        try {
            int value = Integer.parseInt(data.getProperty(key, ""));
            return value >= min && value <= max ? value : fallback;
        } catch (NumberFormatException e) { return fallback; }
    }

    public int selected() { return selected[activeMenu]; }

    public boolean deleted(int menu,int sector) { return deleted[menu][sector]; }
    private static int readOrder(String value) { try { int i=Integer.parseInt(value); return i>=0&&i<12?i:-1; } catch(NumberFormatException e) { return -1; } }
    public int[] visible(int menu) {
        int count=0; for(boolean value:deleted[menu]) if(!value) count++;
        int[] result=new int[count]; int next=0;
        for(int id:order[menu]) if(!deleted[menu][id]) result[next++]=id;
        return result;
    }
    public void move(int menu,int source,int destination,boolean insert) {
        int[] shown=visible(menu);
        java.util.List<Integer> ids=new java.util.ArrayList<Integer>();
        for(int id:shown) ids.add(id);
        if(!ids.contains(source)) return;
        if(insert) {
            if(destination<0||destination>ids.size()) return;
            int original=ids.indexOf(source); ids.remove(original);
            if(destination>original) destination--;
            ids.add(destination,source);
        } else {
            if(destination<0||destination>=ids.size()) return;
            int target=ids.get(destination); if(target==source) return;
            int original=ids.indexOf(source);
            ids.set(original,target); ids.set(destination,source);
        }
        int at=0; for(int id:ids) order[menu][at++]=id;
        for(int id=0;id<12;id++) if(deleted[menu][id]) order[menu][at++]=id;
        save();
    }
    public void moveMenu(int source,int destination,boolean insert){
        if(source<0||source>=8||destination<0||destination>(insert?8:7))return;
        int[] permutation=Reorder.move(new int[]{0,1,2,3,4,5,6,7},source,destination,insert);
        SlotConfig[] old=slots.clone();int[] oldSelected=selected.clone();
        boolean[][] oldDeleted=new boolean[8][];int[][] oldOrder=new int[8][];
        for(int i=0;i<8;i++){oldDeleted[i]=deleted[i].clone();oldOrder[i]=order[i].clone();}
        int active=activeMenu;
        for(int i=0;i<8;i++){
            int from=permutation[i];for(int j=0;j<12;j++)slots[i*12+j]=old[from*12+j];
            slots[96+i]=old[96+from];selected[i]=oldSelected[from];deleted[i]=oldDeleted[from];order[i]=oldOrder[from];
            if(from==active)activeMenu=i;
        }
        save();
    }
    public void resetOrDelete(int menu,int sector) {
        int index=menu*12+sector;
        if(slots[index]!=null) slots[index]=null;
        else deleted[menu][sector]=true;
        if(selected[menu]==sector) selected[menu]=-1;
        save();
    }
    public void restoreDeleted(int menu) {
        Arrays.fill(deleted[menu],false); save();
    }

    public SlotConfig slot(int menu, int sector, boolean small) {
        return slots[small ? 96 + sector : menu * 12 + sector];
    }

    public void configure(int menu, int sector, boolean small, SlotConfig config) {
        if (!config.valid()) throw new IllegalArgumentException("Invalid sector configuration");
        slots[small ? 96 + sector : menu * 12 + sector] = config.copy();
        if(!small) deleted[menu][sector]=false;
        save();
    }

    public ShareData exportShare(int menu,int sector,boolean whole){
        ShareData d=new ShareData();d.menu=whole;
        if(!whole){SlotConfig c=slot(menu,sector,false);if(c==null)return null;d.sector=c.copy();d.name=c.name;}
        else{SlotConfig c=slot(0,menu,true);d.icon=c==null?null:c.copy();d.name=c==null?"Pizza Menu "+(menu+1):c.name;d.slots=new SlotConfig[12];for(int i=0;i<12;i++){SlotConfig v=slot(menu,i,false);d.slots[i]=v==null?null:v.copy();}d.order=order[menu].clone();d.deleted=deleted[menu].clone();}return d;
    }
    private static SlotConfig unbound(SlotConfig s){if(s==null)return null;SlotConfig c=s.copy();c.hotkey=c.hotkeyModifiers=0;return c;}
    public void importShare(int menu,int sector,int mini,ShareData data){
        if(!data.valid())throw new IllegalArgumentException("Share");
        if(data.menu){if(mini<0||mini>=8)throw new IllegalArgumentException("Menu");slots[96+mini]=unbound(data.icon);for(int i=0;i<12;i++)slots[mini*12+i]=unbound(data.slots[i]);order[mini]=data.order.clone();deleted[mini]=data.deleted.clone();selected[mini]=-1;activeMenu=mini;}
        else{if(menu<0||menu>=8||sector<0||sector>=12)throw new IllegalArgumentException("Sector");slots[menu*12+sector]=unbound(data.sector);deleted[menu][sector]=false;}save();
    }

    public boolean hotkeyUsed(int key, int menu, int sector, boolean small) {
        return hotkeyUsed(key,0,menu,sector,small);
    }
    public boolean hotkeyUsed(int key,int modifiers,int menu,int sector,boolean small) {
        if (key == 0) return false;
        int self = small ? 96 + sector : menu * 12 + sector;
        for (int i = 0; i < slots.length; i++)
            if (i != self && slots[i] != null && slots[i].hotkey == key && slots[i].hotkeyModifiers==modifiers) return true;
        return false;
    }

    public void switchMenu(int index) {
        if (index < 0 || index >= 8) return;
        activeMenu = index;
        save();
    }

    public void select(int index) {
        if (index < 0 || index >= 12) return;
        selected[activeMenu] = index;
        save();
    }

    public Properties properties() {
        Properties data = new Properties();
        data.setProperty("activeMenu", Integer.toString(activeMenu));
        for(int m=0;m<8;m++) {
            StringBuilder value=new StringBuilder(); for(int id:order[m]) { if(value.length()>0) value.append(','); value.append(id); }
            data.setProperty("order."+m,value.toString());
        }
        for (int i = 0; i < 8; i++) data.setProperty("menu." + i + ".selected", Integer.toString(selected[i]));
        for (int i = 0; i < slots.length; i++)
            if (slots[i] != null) data.setProperty("slot." + i, gson.toJson(slots[i]));
        for(int m=0;m<8;m++) for(int s=0;s<12;s++) if(deleted[m][s]) data.setProperty("deleted."+m+"."+s,"true");
        return data;
    }
    private void save(){
        Properties data=properties();
        File target=fileOverride!=null?fileOverride:file;if(target==null)return;
        Path temporary = null;
        try {
            Path destination = target.toPath().toAbsolutePath();
            Files.createDirectories(destination.getParent());
            temporary = Files.createTempFile(destination.getParent(), "pizzamenu-", ".tmp");
            try (OutputStream out = Files.newOutputStream(temporary)) {
                data.store(out, "Pizza Menu preferences: zero-based menu and sector indices");
            }
            try {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            if(listener!=null)listener.run();
        } catch (IOException e) {
            LogManager.getLogger("PizzaMenu").warn("Cannot save menu preferences", e);
        } finally {
            if (temporary != null) try { Files.deleteIfExists(temporary); } catch (IOException ignored) { }
        }
    }
}
