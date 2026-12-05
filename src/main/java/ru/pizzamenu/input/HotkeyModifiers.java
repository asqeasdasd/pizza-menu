package ru.pizzamenu.input;

import ru.pizzamenu.Text;
import ru.pizzamenu.profile.ClientPreferences;

import org.lwjgl.input.Keyboard;

public final class HotkeyModifiers {
    public static int bit(int code) {
        if(code==Keyboard.KEY_LCONTROL||code==Keyboard.KEY_RCONTROL)return 1;
        if(code==Keyboard.KEY_LSHIFT||code==Keyboard.KEY_RSHIFT)return 2;
        if(code==Keyboard.KEY_LMENU||code==Keyboard.KEY_RMENU)return 4;
        return 0;
    }
    public static int current(int key) {
        if(!Keyboard.isCreated())return 0;
        int result=0;
        if(Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)||Keyboard.isKeyDown(Keyboard.KEY_RCONTROL))result|=1;
        if(Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))result|=2;
        if(Keyboard.isKeyDown(Keyboard.KEY_LMENU)||Keyboard.isKeyDown(Keyboard.KEY_RMENU))result|=4;
        return result&~bit(key);
    }
    public static int binding(net.minecraft.client.settings.KeyBinding key){
        try{String value=((Enum<?>)key.getClass().getMethod("controlling$getKeyModifier").invoke(key)).name();return value.equals("CONTROL")?1:value.equals("SHIFT")?2:value.equals("ALT")?4:0;}catch(ReflectiveOperationException e){return (int)ClientPreferences.number("open.modifiers",0);}
    }
    @SuppressWarnings({"unchecked","rawtypes"}) public static void applyBinding(net.minecraft.client.settings.KeyBinding key,int modifier){
        try{Class<? extends Enum> type=(Class<? extends Enum>)Class.forName("com.blamejared.controlling.keybinding.KeyModifier");String value=modifier==1?"CONTROL":modifier==2?"SHIFT":modifier==4?"ALT":"NONE";key.getClass().getMethod("controlling$setKeyModifier",type).invoke(key,Enum.valueOf(type,value));}catch(ReflectiveOperationException ignored){}
    }
    public static String name(int key,int modifiers) {
        if(key==0)return Text.tr("pizzamenu.key.none");
        return ((modifiers&1)!=0?"Ctrl + ":"")+((modifiers&2)!=0?"Shift + ":"")+((modifiers&4)!=0?"Alt + ":"")+Keyboard.getKeyName(key);
    }
}
