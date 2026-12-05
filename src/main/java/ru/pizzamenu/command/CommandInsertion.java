package ru.pizzamenu.command;
public final class CommandInsertion {
    public static int[] pasteRange(String text,int from,int to,String value){
        if(value.startsWith("/")){
            if(from>0&&text.charAt(from-1)=='/')from--;
            else if(to<text.length()&&text.charAt(to)=='/')to++;
        }
        return new int[]{from,to};
    }
    public static String preset(String text,int position,String token){
        return position>0&&!Character.isWhitespace(text.charAt(position-1))?" "+token:token;
    }
}
