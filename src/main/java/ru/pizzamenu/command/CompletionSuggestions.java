package ru.pizzamenu.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import ru.pizzamenu.program.SystemKeys;

/** Context and replacement ranges are pure data, shared by both editors. */
public final class CompletionSuggestions {
    public enum Kind {NONE,COMMAND,INSTRUCTION,KEY,WORD}
    public static final String[] INSTRUCTIONS={"wait","click","press","hold","release","repeat","end","if","else","command","say","message","slot","calc","calculator","display","timer","trash"};
    public static final class Choice {
        public final String text;
        public final boolean capture;
        public Choice(String text){this(text,false);}
        public Choice(String text,boolean capture){this.text=text;this.capture=capture;}
    }
    public static final class Context {
        public final Kind kind;
        public final int from,to,caret;
        public final String prefix,query,operation;
        private Context(Kind kind,int from,int to,int caret,String prefix,String query,String operation){
            this.kind=kind;this.from=from;this.to=to;this.caret=caret;this.prefix=prefix;this.query=query;this.operation=operation;
        }
        public String signature(){return kind+":"+from+":"+to+":"+caret+":"+prefix+":"+query;}
        public String insertion(String source,Choice choice){
            return choice.text.endsWith(" ")&&to<source.length()&&(source.charAt(to)==' '||source.charAt(to)=='\t')
                ?choice.text.substring(0,choice.text.length()-1):choice.text;
        }
        public String apply(String source,Choice choice){return source.substring(0,from)+insertion(source,choice)+source.substring(to);}
    }
    public static Context context(String source,int cursor,boolean programming){
        int caret=Math.max(0,Math.min(cursor,source.length())),line=source.lastIndexOf('\n',Math.max(0,caret-1))+1;
        if(caret==0)line=0;
        int start=line;while(start<caret&&Character.isWhitespace(source.charAt(start)))start++;
        boolean parallel=start<caret&&source.charAt(start)=='|';
        if(parallel){start++;while(start<caret&&Character.isWhitespace(source.charAt(start)))start++;}
        int hash=source.lastIndexOf('#',Math.max(0,caret-1));
        if(hash>=start&&hash<caret&&source.substring(hash,caret).matches("#[A-Za-z0-9_]*")){
            int end=caret;while(end<source.length()&&(Character.isLetterOrDigit(source.charAt(end))||source.charAt(end)=='_'))end++;
            return new Context(Kind.KEY,hash,end,caret,source.substring(hash,caret),null,"");
        }
        int word=caret;while(word>start&&!Character.isWhitespace(source.charAt(word-1)))word--;
        int end=caret;while(end<source.length()&&!Character.isWhitespace(source.charAt(end)))end++;
        String before=source.substring(start,caret),prefix=source.substring(word,caret);
        int firstSpace=before.indexOf(' ');
        String op=(firstSpace<0?before:before.substring(0,firstSpace)).toLowerCase(Locale.ROOT);
        int commandStart=start;
        if(programming&&op.equals("command")&&firstSpace>=0){
            commandStart=start+firstSpace+1;while(commandStart<caret&&source.charAt(commandStart)==' ')commandStart++;
        }
        if(!programming||before.startsWith("/")||programming&&op.equals("command")&&firstSpace>=0){
            String query=source.substring(commandStart,caret);
            if(!query.startsWith("/"))query="/"+query;
            return new Context(Kind.COMMAND,Math.max(word,commandStart),end,caret,prefix,query,op);
        }
        if(firstSpace<0&&(!prefix.isEmpty()||parallel))return new Context(Kind.INSTRUCTION,start,end,caret,before,null,op);
        if(firstSpace>=0){
            String arguments=before.substring(firstSpace+1);
            if(!arguments.trim().contains(" ")&&(!arguments.endsWith(" ")||arguments.trim().isEmpty())){
                if(op.equals("hold")||op.equals("press")||op.equals("release"))return new Context(Kind.KEY,word,end,caret,prefix,null,op);
                if(op.equals("click")||op.equals("wait")||op.equals("display"))return new Context(Kind.WORD,word,end,caret,prefix,null,op);
            }
        }
        return new Context(Kind.NONE,word,end,caret,prefix,null,op);
    }

    public static List<Choice> local(Context context){
        List<Choice> choices=new ArrayList<>();
        String prefix=context.prefix.toLowerCase(Locale.ROOT);
        if(context.kind==Kind.INSTRUCTION){
            for(String op:INSTRUCTIONS)if(op.startsWith(prefix))choices.add(new Choice(op+" "));
        }else if(context.kind==Kind.KEY){
            if(prefix.equals("#")||prefix.isEmpty())choices.add(new Choice("#",true));
            else for(String key:SystemKeys.suggestions(context.prefix))choices.add(new Choice(key));
            if(context.operation.equals("release")&&"all".startsWith(prefix))choices.add(new Choice("all"));
        }else if(context.kind==Kind.WORD){
            String[] words=context.operation.equals("click")?new String[]{"left","right"}
                :context.operation.equals("wait")?new String[]{"1s","2s","5s","10s","1t"}:new String[]{"text","off","hide"};
            for(String word:words)if(word.startsWith(prefix))choices.add(new Choice(word));
        }
        return choices;
    }

    public static List<Choice> commands(Context context,List<String> candidates){
        if(context.kind!=Kind.COMMAND)return Collections.emptyList();
        boolean root=context.query.indexOf(' ')<0;
        String prefix=context.prefix.toLowerCase(Locale.ROOT);
        if(root&&!prefix.startsWith("/"))prefix="/"+prefix;
        TreeMap<String,Choice> sorted=new TreeMap<>();
        for(String candidate:candidates){
            if(candidate==null)continue;
            String value=candidate.replaceAll("\u00a7[0-9a-fk-orA-FK-OR]","");
            if(root&&!value.startsWith("/"))value="/"+value;
            if(value.length()>CommandText.MAX||value.isEmpty()||!value.toLowerCase(Locale.ROOT).startsWith(prefix))continue;
            sorted.put(value.toLowerCase(Locale.ROOT),new Choice(value));
            if(sorted.size()>=128)break;
        }
        return new ArrayList<>(sorted.values());
    }
}
