package ru.pizzamenu.program;
import java.util.*;
/** Expressions are parsed as data; they never evaluate Java or external code. */
public final class MacroCondition {
    public interface Context { double number(String name); boolean key(String name); }
    private final List<String> words=new ArrayList<String>();private int at;private final Context context;
    private MacroCondition(String source,Context context){
        this.context=context;java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\s*(>=|<=|==|!=|&&|\\|\\||[()!<>]|-?\\d+(?:\\.\\d+)?|[\\p{L}_][\\p{L}0-9_]*)").matcher(source);
        int end=0,depth=0;while(m.find()){if(!source.substring(end,m.start()).trim().isEmpty())throw new IllegalArgumentException("Condition");String token=m.group(1).toLowerCase(Locale.ROOT);if(token.equals("(")&&++depth>16)throw new IllegalArgumentException("Condition nesting");if(token.equals(")"))depth--;words.add(token);if(words.size()>256)throw new IllegalArgumentException("Condition length");end=m.end();}if(!source.substring(end).trim().isEmpty())throw new IllegalArgumentException("Condition");
    }
    private boolean take(String... choices){if(at==words.size())return false;for(String s:choices)if(s.equals(words.get(at))){at++;return true;}return false;}
    private String next(){if(at==words.size())throw new IllegalArgumentException("Condition");return words.get(at++);}
    private boolean or(){boolean a=and();while(take("or","||","или")){boolean b=and();a=a||b;}return a;}
    private boolean and(){boolean a=unary();while(take("and","&&","и")){boolean b=unary();a=a&&b;}return a;}
    private boolean unary(){if(take("not","!","не"))return !unary();if(take("(")){boolean a=or();if(!take(")"))throw new IllegalArgumentException("Condition");return a;}if(take("true"))return true;if(take("false"))return false;if(take("key")){if(!take("("))throw new IllegalArgumentException("key(E)");String k=next();if(!take(")"))throw new IllegalArgumentException("key(E)");return context.key(k.toUpperCase(Locale.ROOT));}
        double a=number();if(at==words.size())return a!=0;String op=words.get(at);if(!Arrays.asList("==","!=",">","<",">=","<=").contains(op))return a!=0;at++;double b=number();return op.equals("==")?a==b:op.equals("!=")?a!=b:op.equals(">")?a>b:op.equals("<")?a<b:op.equals(">=")?a>=b:a<=b;
    }
    private double number(){String s=next();try{return Double.parseDouble(s);}catch(NumberFormatException e){if(!Arrays.asList("result","x","y","z","dim","health","food","slot").contains(s))throw new IllegalArgumentException("Variable: "+s);return context.number(s);}}
    public static boolean evaluate(String source,Context c){MacroCondition p=new MacroCondition(source,c);boolean v=p.or();if(p.at!=p.words.size())throw new IllegalArgumentException("Condition");return v;}
    public static void validate(String source){evaluate(source,new Context(){public double number(String n){return 0;}public boolean key(String n){if(!n.matches("[A-Z0-9_]+"))throw new IllegalArgumentException("Key");return false;}});}
}
