package ru.pizzamenu.program;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** LWJGL 2 scan codes as data: safe to validate programs on a dedicated server. */
public final class SystemKeys {
    private static final Map<String,Integer> CODES=new LinkedHashMap<>();
    private static final Map<Integer,String> TOKENS=new LinkedHashMap<>();
    private static final List<String> SORTED_NAMES;
    static {
        row(1,"ESCAPE 1 2 3 4 5 6 7 8 9 0 MINUS EQUALS BACK TAB Q W E R T Y U I O P LBRACKET RBRACKET RETURN LCTRL A S D F G H J K L SEMICOLON APOSTROPHE GRAVE LSHIFT BACKSLASH Z X C V B N M COMMA PERIOD SLASH RSHIFT MULTIPLY LALT SPACE CAPITAL F1 F2 F3 F4 F5 F6 F7 F8 F9 F10 NUMLOCK SCROLL NUMPAD7 NUMPAD8 NUMPAD9 SUBTRACT NUMPAD4 NUMPAD5 NUMPAD6 ADD NUMPAD1 NUMPAD2 NUMPAD3 NUMPAD0 DECIMAL");
        row(87,"F11 F12");row(100,"F13 F14 F15 F16 F17 F18");put("F19",113);
        put("KANA",112);put("CONVERT",121);put("NOCONVERT",123);put("YEN",125);
        put("NUMPADEQUALS",141);put("CIRCUMFLEX",144);put("AT",145);put("COLON",146);put("UNDERLINE",147);
        put("KANJI",148);put("STOP",149);put("AX",150);put("UNLABELED",151);
        put("NUMPADENTER",156);put("RCTRL",157);put("NUMPADCOMMA",179);put("DIVIDE",181);put("SYSRQ",183);
        put("SECTION",167);put("RALT",184);put("FUNCTION",196);put("PAUSE",197);put("HOME",199);put("UP",200);put("PRIOR",201);put("LEFT",203);
        put("RIGHT",205);put("END",207);put("DOWN",208);put("NEXT",209);put("INSERT",210);put("DELETE",211);
        put("CLEAR",218);put("LMETA",219);put("RMETA",220);put("APPS",221);put("POWER",222);put("SLEEP",223);
        put("LCLICK",-100);put("RCLICK",-99);put("MCLICK",-98);put("MOUSE4",-97);put("MOUSE5",-96);
        List<String> names=new ArrayList<>(CODES.keySet());Collections.sort(names);
        SORTED_NAMES=Collections.unmodifiableList(names);
    }
    private static void row(int code,String names){for(String name:names.split(" "))put(name,code++);}
    private static void put(String name,int code){CODES.put(name,code);TOKENS.put(code,"#"+name);}
    public static String normalize(String value){
        String key=value.startsWith("#")?value.substring(1):value;
        key=key.toUpperCase(Locale.ROOT);
        if(key.equals("LCONTROL"))key="LCTRL";else if(key.equals("RCONTROL"))key="RCTRL";
        else if(key.equals("LMENU"))key="LALT";else if(key.equals("RMENU"))key="RALT";
        else if(key.equals("ENTER"))key="RETURN";else if(key.equals("ESC"))key="ESCAPE";
        else if(key.equals("PAGEUP"))key="PRIOR";else if(key.equals("PAGEDOWN"))key="NEXT";
        if(!CODES.containsKey(key))throw new IllegalArgumentException("Key: "+value);
        return key;
    }
    public static int code(String value){return CODES.get(normalize(value));}
    public static String token(int code){return TOKENS.get(code);}
    public static List<String> suggestions(String prefix){
        String key=prefix.startsWith("#")?prefix.substring(1):prefix;
        key=key.toUpperCase(Locale.ROOT);
        List<String> result=new ArrayList<>();
        for(String name:SORTED_NAMES)if(name.startsWith(key))result.add("#"+name);
        return result;
    }
}
