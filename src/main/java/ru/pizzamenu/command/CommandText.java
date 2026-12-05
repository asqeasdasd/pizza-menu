package ru.pizzamenu.command;

import ru.pizzamenu.menu.SlotConfig;
public final class CommandText {
    public static final int MAX=2048;
    public static String normalize(String value){String text=value==null?"":value.trim();return text.isEmpty()||text.startsWith("/")||text.startsWith("!")||text.startsWith("->")?text:"/"+text;}
    public static boolean valid(String value){
        if(value==null||value.indexOf('\n')>=0||value.indexOf('\r')>=0)return false;
        String text=normalize(value);if(text.length()<2||text.length()>MAX||!text.startsWith("/")||text.equals("//"))return false;
        for(int i=0;i<text.length();i++)if(Character.isISOControl(text.charAt(i)))return false;
        return true;
    }
    public static java.util.List<String> commands(String value){return valid(value)?java.util.Collections.singletonList(normalize(value)):java.util.Collections.<String>emptyList();}
    /** Preserve older multi-command sectors by upgrading them to programs on load. */
    public static void migrate(SlotConfig slot){
        if(!slot.isCommand()||slot.command==null||valid(slot.command))return;
        StringBuilder result=new StringBuilder();
        for(String line:slot.command.replace("\r","").split("\n")){
            String text=line.trim();boolean disabled=text.startsWith("!");if(disabled)text=text.substring(1).trim();
            if(text.startsWith("->"))text=text.substring(2).trim();if(text.startsWith("!")){disabled=true;text=text.substring(1).trim();}
            if(text.isEmpty())continue;
            if(result.length()>0)result.append('\n');if(disabled)result.append('!');result.append(text.startsWith("/")?text:"/"+text);
        }
        if(result.length()>0){slot.type="program";slot.program=result.toString();}
    }
}
