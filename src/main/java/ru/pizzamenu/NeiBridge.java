package ru.pizzamenu;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
/** Optional GTNH NEI bridge. All NEI types stay behind reflection. */
public final class NeiBridge {
    private static Object handler;private static int ticks;private static long lastRoster;private static String headsKey="";
    public static boolean alt(){return Keyboard.isKeyDown(Keyboard.KEY_LMENU)||Keyboard.isKeyDown(Keyboard.KEY_RMENU);}
    public static void clearFocus(){
        try{Class<?> layout=Class.forName("codechicken.nei.LayoutManager");layout.getMethod("setInputFocused",Class.forName("codechicken.nei.Widget")).invoke(null,new Object[]{null});Object search=layout.getField("searchField").get(null);if(search!=null)search.getClass().getMethod("setFocus",boolean.class).invoke(search,false);}catch(ReflectiveOperationException ignored){}
    }
    @SuppressWarnings("unchecked") public static void install(){
        if(handler!=null)return;
        try{
            Class<?> type=Class.forName("codechicken.nei.guihook.IContainerInputHandler");
            handler=Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)->{
                if(method.getDeclaringClass()==Object.class){if(method.getName().equals("hashCode"))return System.identityHashCode(proxy);if(method.getName().equals("equals"))return proxy==args[0];return "PizzaMenu NEI input";}
                if(args!=null&&args.length>0&&args[0] instanceof IconPickerScreen){
                    IconPickerScreen picker=(IconPickerScreen)args[0];
                    if(method.getName().equals("mouseClicked")){
                        if((Integer)args[3]==1){picker.finish();return true;}
                        if((Integer)args[3]==0&&!alt())return picker.headClick((Integer)args[1],(Integer)args[2])||picker.choose((Integer)args[1],(Integer)args[2]);
                    }
                    if(method.getName().equals("keyTyped")){if((Integer)args[2]==Keyboard.KEY_ESCAPE){picker.finish();return true;}return picker.headKey((Character)args[1],(Integer)args[2]);}
                }
                return method.getReturnType()==boolean.class?Boolean.FALSE:null;
            });
            ((LinkedList<Object>)Class.forName("codechicken.nei.guihook.GuiContainerManager").getField("inputHandlers").get(null)).addFirst(handler);
        }catch(ReflectiveOperationException e){handler=null;org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("NEI icon handler unavailable",e);}
    }
    public static ItemStack underMouse(IconPickerScreen screen,int x,int y)throws ReflectiveOperationException{
        Class<?> panels=Class.forName("codechicken.nei.ItemPanels");Object item=panels.getField("itemPanel").get(null),bookmarks=panels.getField("bookmarkPanel").get(null);
        Object history=item.getClass().getField("historyPanel").get(item);
        for(Object panel:new Object[]{history,bookmarks,item})if(panel!=null){Object stack=panel.getClass().getMethod("getStackMouseOver",int.class,int.class).invoke(panel,x,y);if(stack instanceof ItemStack)return (ItemStack)stack;}
        return null;
    }
    @SuppressWarnings("unchecked") private static void group(String guid,String title,net.minecraft.item.Item item)throws ReflectiveOperationException{
        Class<?> collapsible=Class.forName("codechicken.nei.CollapsibleItems"),group=Class.forName("codechicken.nei.CollapsibleItems$GroupItem"),filter=Class.forName("codechicken.nei.api.ItemFilter");
        Field groups=collapsible.getDeclaredField("groups");groups.setAccessible(true);
        for(Object entry:(List<Object>)groups.get(null))if(guid.equals(group.getField("guid").get(entry)))return;
        Constructor<?> ctor=group.getDeclaredConstructor();ctor.setAccessible(true);Object entry=ctor.newInstance();
        Object matches=Proxy.newProxyInstance(filter.getClassLoader(),new Class<?>[]{filter},(proxy,method,args)->{
            if(method.getName().equals("matches"))return ((ItemStack)args[0]).func_77973_b()==item;
            if(method.getName().equals("hashCode"))return guid.hashCode();if(method.getName().equals("equals"))return proxy==args[0];return guid;
        });
        group.getMethod("setFilter",filter,String.class).invoke(entry,matches,guid);group.getField("guid").set(entry,guid);group.getField("displayName").set(entry,title);
        Method add=collapsible.getDeclaredMethod("addGroup",group);add.setAccessible(true);add.invoke(null,entry);collapsible.getMethod("clearCache").invoke(null);Class.forName("codechicken.nei.LayoutManager").getMethod("markItemsDirty").invoke(null);
    }
    public static void tick(){
        if(!cpw.mods.fml.common.Loader.isModLoaded("NotEnoughItems")||ClientProfiles.directory()==null)return;
        if(++ticks%40!=0)return;install();
        try{
            if(!Class.forName("codechicken.nei.ItemList").getField("loadFinished").getBoolean(null))return;
            group("pizzamenu-icons",Text.tr("pizzamenu.nei.icons"),ModItems.icons);
            if(System.currentTimeMillis()-lastRoster>30000){lastRoster=System.currentTimeMillis();ClientPlayerDirectory.request();}
            Class.forName("codechicken.nei.api.API").getMethod("hideItem",String.class).invoke(null,"pizzamenu:player_head");
        }catch(ReflectiveOperationException|LinkageError e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").debug("NEI groups pending",e);}
    }
    public static void reset(){headsKey="";ticks=0;lastRoster=0;PlayerHeads.reset();clearFocus();}
}
