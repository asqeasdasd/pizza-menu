package ru.pizzamenu.program;

import ru.pizzamenu.display.DisplayLayout;
import ru.pizzamenu.calculator.CalculatorMath;
import ru.pizzamenu.command.CommandText;
import java.util.*;

/** A bounded language with explicit, contiguous parallel action groups. */
public final class MacroProgram {
    public static final int MAX_SOURCE=8192,MAX_STEPS=4096,MAX_TICKS=72000;
    public static final class Step {
        public final String operation,value;
        public final int ticks,jump;
        public final List<Step> parallel;
        Step(String operation,String value,int ticks){this(operation,value,ticks,0);}
        Step(String operation,String value,int ticks,int jump){
            this.operation=operation;this.value=value;this.ticks=ticks;this.jump=jump;parallel=Collections.emptyList();
        }
        private Step(List<Step> actions){
            operation="parallel";value="";jump=0;
            int duration=1;for(Step action:actions)duration=Math.max(duration,action.ticks);
            ticks=duration;parallel=Collections.unmodifiableList(new ArrayList<Step>(actions));
        }
    }
    public static final class Invalid extends IllegalArgumentException {
        public final int line;public Invalid(int line){super("Line "+line);this.line=line;}
    }
    private static final class Frame {
        final List<Step> steps=new ArrayList<Step>(),parallel=new ArrayList<Step>();
        final int count,line;int weight;String condition;List<Step> thenSteps;
        Frame(int count,int line){this.count=count;this.line=line;}
        void add(Step step){steps.add(step);weight+=step.parallel.isEmpty()?1:step.parallel.size();}
        void append(List<Step> actions){steps.addAll(actions);weight+=cost(actions);}
        void clear(){steps.clear();weight=0;}
        void flush(int line){if(!parallel.isEmpty()){add(new Step(parallel));parallel.clear();}check(this,line);}
    }
    private static int cost(List<Step> steps){int result=0;for(Step step:steps)result+=step.parallel.isEmpty()?1:step.parallel.size();return result;}
    private static void check(Frame frame,int line){if(frame.weight>MAX_STEPS)throw new Invalid(line);}

    public static List<Step> compile(String source){
        if(source==null||source.length()>MAX_SOURCE)throw new Invalid(1);
        Deque<Frame> frames=new ArrayDeque<Frame>();frames.push(new Frame(1,1));
        String[] lines=source.replace("\r","").split("\n",-1);
        for(int i=0;i<lines.length;i++){
            int line=i+1;String text=lines[i].trim();Frame current=frames.peek();
            boolean parallel=text.startsWith("|");
            if(!parallel)current.flush(line);
            if(text.isEmpty()||text.startsWith("#")||text.startsWith("!"))continue;
            if(parallel){
                String action=text.substring(1).trim();
                if(action.isEmpty())throw new Invalid(line);
                current.parallel.add(action(action,line));
                if(current.parallel.size()+current.weight>MAX_STEPS)throw new Invalid(line);
                continue;
            }
            int space=text.indexOf(' ');String op=(space<0?text:text.substring(0,space)).toLowerCase(Locale.ROOT),value=space<0?"":text.substring(space+1).trim();
            if(op.equals("if")){
                if(frames.size()>=9)throw new Invalid(line);
                try{MacroCondition.validate(value);}catch(IllegalArgumentException e){throw new Invalid(line);}
                Frame frame=new Frame(1,line);frame.condition=value;frames.push(frame);continue;
            }
            if(op.equals("else")){
                Frame frame=frames.peek();if(!value.isEmpty()||frame.condition==null||frame.thenSteps!=null)throw new Invalid(line);
                frame.thenSteps=new ArrayList<Step>(frame.steps);frame.clear();continue;
            }
            if(op.equals("repeat")){
                int count;try{count=value.isEmpty()?0:Integer.parseInt(value);}catch(NumberFormatException e){throw new Invalid(line);}
                if((!value.isEmpty()&&count<1)||count>1000||frames.size()>=9)throw new Invalid(line);
                frames.push(new Frame(count,line));continue;
            }
            if(op.equals("end")){
                if(!value.isEmpty()||frames.size()==1)throw new Invalid(line);
                Frame done=frames.pop();Frame parent=frames.peek();
                if(done.condition!=null){
                    List<Step> yes=done.thenSteps==null?done.steps:done.thenSteps;
                    parent.add(new Step("if",done.condition,1,yes.size()+(done.thenSteps==null?0:1)));
                    parent.append(yes);
                    if(done.thenSteps!=null){parent.add(new Step("jump","",1,done.steps.size()));parent.append(done.steps);}
                    check(parent,line);continue;
                }
                if((long)done.weight*done.count+parent.weight>MAX_STEPS)throw new Invalid(line);
                if(done.count==0){
                    if(done.steps.isEmpty())throw new Invalid(line);
                    parent.append(done.steps);parent.add(new Step("again",Integer.toString(done.steps.size()+1),1));
                }else for(int j=0;j<done.count;j++)parent.append(done.steps);
                check(parent,line);continue;
            }
            current.add(action(text,line));check(current,line);
        }
        if(frames.size()!=1)throw new Invalid(frames.peek().line);
        frames.peek().flush(lines.length);
        List<Step> result=frames.pop().steps;long duration=0;for(Step step:result)duration+=Math.max(1,step.ticks);
        if(result.isEmpty()||cost(result)>MAX_STEPS||duration>MAX_TICKS)throw new Invalid(lines.length);
        return Collections.unmodifiableList(result);
    }

    private static Step action(String text,int line){
        int space=text.indexOf(' ');String op=(space<0?text:text.substring(0,space)).toLowerCase(Locale.ROOT),value=space<0?"":text.substring(space+1).trim();
        if(text.startsWith("/")){op="command";value=text;}
        int ticks=1;
        try{
            if(op.equals("wait")&&(value.startsWith("#")||value.matches("\\(#?[A-Za-z0-9_]+\\)"))){
                op="waitkey";value=SystemKeys.normalize(value.startsWith("(")?value.substring(1,value.length()-1):value);
            }
            else if(op.equals("wait"))ticks=duration(value,line);
            else if(op.equals("click")){if(!value.equals("left")&&!value.equals("right"))throw new Invalid(line);}
            else if(op.equals("press"))value=SystemKeys.normalize(value);
            else if(op.equals("hold")){
                String[] args=value.split(" +");if(args.length<1||args.length>2)throw new Invalid(line);
                value=SystemKeys.normalize(args[0]);ticks=args.length==1?0:duration(args[1],line);
            }
            else if(op.equals("release"))value=value.isEmpty()||value.equalsIgnoreCase("all")?"ALL":SystemKeys.normalize(value);
            else if(op.equals("trash")){if(!value.isEmpty())throw new Invalid(line);}
            else if(op.equals("calculator")){if(!value.isEmpty())CalculatorMath.evaluate(value);}
            else if(op.equals("calc"))CalculatorMath.validate(value.replace("{result}","1"));
            else if(op.equals("display")){if(value.isEmpty())throw new Invalid(line);DisplayLayout.parse(value);}
            else if(op.equals("timer"))duration(value,line);
            else if(op.equals("command")||op.equals("say")||op.equals("message")){if(value.isEmpty())throw new Invalid(line);}
            else if(op.equals("slot")){int slot=Integer.parseInt(value);if(slot<1||slot>9)throw new Invalid(line);}
            else throw new Invalid(line);
        }catch(IllegalArgumentException e){throw new Invalid(line);}
        if(value.length()>CommandText.MAX)throw new Invalid(line);
        return new Step(op,value,ticks);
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