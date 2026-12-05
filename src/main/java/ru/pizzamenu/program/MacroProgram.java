package ru.pizzamenu.program;

import ru.pizzamenu.display.DisplayLayout;

import ru.pizzamenu.calculator.CalculatorMath;
import ru.pizzamenu.command.CommandText;
import java.util.*;
/** Small bounded language compiled directly to Java instructions, with no external engine. */
public final class MacroProgram {
    public static final int MAX_SOURCE=8192,MAX_STEPS=4096,MAX_TICKS=72000;
    public static final class Step {
        public final String operation,value;public final int ticks,jump;
        Step(String operation,String value,int ticks){this.operation=operation;this.value=value;this.ticks=ticks;this.jump=0;}
        Step(String operation,String value,int ticks,int jump){this.operation=operation;this.value=value;this.ticks=ticks;this.jump=jump;}
    }
    public static final class Invalid extends IllegalArgumentException {
        public final int line;public Invalid(int line){super("Line "+line);this.line=line;}
    }
    private static final class Frame {final List<Step> steps=new ArrayList<Step>();final int count,line;String condition;List<Step> thenSteps;Frame(int count,int line){this.count=count;this.line=line;}}
    public static List<Step> compile(String source){
        if(source==null||source.length()>MAX_SOURCE)throw new Invalid(1);
        Deque<Frame> frames=new ArrayDeque<Frame>();frames.push(new Frame(1,1));
        String[] lines=source.replace("\r","").split("\n",-1);
        for(int i=0;i<lines.length;i++){
            int line=i+1;String text=lines[i].trim();if(text.isEmpty()||text.startsWith("#")||text.startsWith("!"))continue;
            int space=text.indexOf(' ');String op=(space<0?text:text.substring(0,space)).toLowerCase(Locale.ROOT),value=space<0?"":text.substring(space+1).trim();
            if(text.startsWith("/")){op="command";value=text;}
            if(op.equals("if")){if(frames.size()>=9)throw new Invalid(line);try{MacroCondition.validate(value);}catch(IllegalArgumentException e){throw new Invalid(line);}Frame f=new Frame(1,line);f.condition=value;frames.push(f);continue;}
            if(op.equals("else")){Frame f=frames.peek();if(!value.isEmpty()||f.condition==null||f.thenSteps!=null)throw new Invalid(line);f.thenSteps=new ArrayList<Step>(f.steps);f.steps.clear();continue;}
            if(op.equals("repeat")){
                int n;try{n=value.isEmpty()?0:Integer.parseInt(value);}catch(NumberFormatException e){throw new Invalid(line);}
                if((!value.isEmpty()&&n<1)||n>1000||frames.size()>=9)throw new Invalid(line);frames.push(new Frame(n,line));continue;
            }
            if(op.equals("end")){
                if(!value.isEmpty()||frames.size()==1)throw new Invalid(line);
                Frame done=frames.pop();if(done.condition!=null){List<Step> yes=done.thenSteps==null?done.steps:done.thenSteps;frames.peek().steps.add(new Step("if",done.condition,1,yes.size()+(done.thenSteps==null?0:1)));frames.peek().steps.addAll(yes);if(done.thenSteps!=null){frames.peek().steps.add(new Step("jump","",1,done.steps.size()));frames.peek().steps.addAll(done.steps);}if(frames.peek().steps.size()>MAX_STEPS)throw new Invalid(line);continue;}if((long)done.steps.size()*done.count+frames.peek().steps.size()>MAX_STEPS)throw new Invalid(line);
                if(done.count==0){
                    if(done.steps.isEmpty())throw new Invalid(line);
                    frames.peek().steps.addAll(done.steps);frames.peek().steps.add(new Step("again",Integer.toString(done.steps.size()+1),1));
                }else for(int j=0;j<done.count;j++)frames.peek().steps.addAll(done.steps);continue;
            }
            int ticks=1;
            if(op.equals("wait")&&value.matches("\\([A-Za-z0-9_]+\\)")){op="waitkey";value=value.substring(1,value.length()-1).toUpperCase(Locale.ROOT);}
            else if(op.equals("wait"))ticks=duration(value,line);
            else if(op.equals("click")){if(!value.equals("left")&&!value.equals("right"))throw new Invalid(line);}
            else if(op.equals("press")){if(!value.matches("[A-Za-z0-9_]+"))throw new Invalid(line);value=value.toUpperCase(Locale.ROOT);}
            else if(op.equals("hold")){
                String[] args=value.split(" +");if(args.length!=2||!args[0].matches("[A-Za-z0-9_]+"))throw new Invalid(line);
                ticks=duration(args[1],line);value=args[0].toUpperCase(Locale.ROOT);
            }
            else if(op.equals("calculator")){if(!value.isEmpty())try{CalculatorMath.evaluate(value);}catch(IllegalArgumentException e){throw new Invalid(line);}}
            else if(op.equals("calc")){try{CalculatorMath.validate(value.replace("{result}","1"));}catch(IllegalArgumentException e){throw new Invalid(line);}}
            else if(op.equals("display")){if(value.isEmpty())throw new Invalid(line);try{DisplayLayout.parse(value);}catch(IllegalArgumentException e){throw new Invalid(line);}}
            else if(op.equals("timer")){ticks=1;try{duration(value,line);}catch(IllegalArgumentException e){throw new Invalid(line);}}
            else if(op.equals("command")||op.equals("say")||op.equals("message")){if(value.isEmpty())throw new Invalid(line);}
            else if(op.equals("slot")){try{int slot=Integer.parseInt(value);if(slot<1||slot>9)throw new Invalid(line);}catch(NumberFormatException e){throw new Invalid(line);}}
            else throw new Invalid(line);
            if(value.length()>CommandText.MAX)throw new Invalid(line);
            frames.peek().steps.add(new Step(op,value,ticks));if(frames.peek().steps.size()>MAX_STEPS)throw new Invalid(line);
        }
        if(frames.size()!=1)throw new Invalid(frames.peek().line);
        List<Step> result=frames.pop().steps;long duration=0;for(Step step:result)duration+=step.ticks;
        if(result.isEmpty()||result.size()>MAX_STEPS||duration>MAX_TICKS)throw new Invalid(lines.length);
        return Collections.unmodifiableList(result);
    }
    public static int duration(String value,int line){
        try{
            double multiplier=20;String number=value;
            if(value.endsWith("ms")){multiplier=.02;number=value.substring(0,value.length()-2);}
            else if(value.endsWith("s"))number=value.substring(0,value.length()-1);
            else if(value.endsWith("t")){multiplier=1;number=value.substring(0,value.length()-1);}
            double ticks=Double.parseDouble(number)*multiplier;if(!Double.isFinite(ticks)||ticks<=0||ticks>MAX_TICKS)throw new Invalid(line);
            return Math.max(1,(int)Math.ceil(ticks));
        }catch(NumberFormatException e){throw new Invalid(line);}
    }
}
