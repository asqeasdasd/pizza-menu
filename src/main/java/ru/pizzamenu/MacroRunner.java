package ru.pizzamenu;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Keyboard;
/** Tick-driven execution on the game thread. Never blocks rendering or sends OS input. */
public final class MacroRunner {
    private static List<MacroProgram.Step> steps;
    private static SlotConfig running;
    private static int position,delay,held,pausedKey,waitingKey;
    private static Object world;
    private static double result;
    private static boolean ignoreEscape,waitWasDown,inputPaused;
    public static void dismissCalculator(){ignoreEscape=true;}
    public static double result(){return result;}
    public static void result(double value){result=value;}
    public static void start(SlotConfig slot){
        if(running==slot){stop();return;}stop();Minecraft mc=Minecraft.func_71410_x();
        try{steps=MacroProgram.compile(slot.program);for(MacroProgram.Step step:steps)if((step.operation.equals("press")||step.operation.equals("hold")||step.operation.equals("waitkey"))&&Keyboard.getKeyIndex(step.value)==0)throw new IllegalArgumentException("Key: "+step.value);}
        catch(IllegalArgumentException e){mc.field_71439_g.func_145747_a(new ChatComponentText(Text.tr("pizzamenu.program.error",e.getMessage())));steps=null;return;}
        running=slot;world=mc.field_71441_e;
    }
    private static void release(){if(held!=0){KeyBinding.func_74510_a(held,Keyboard.isCreated()&&Keyboard.isKeyDown(held));held=0;}}
    public static void stop(){release();steps=null;running=null;position=delay=pausedKey=waitingKey=0;world=null;inputPaused=false;}
    public static void tick(){
        if(steps==null)return;Minecraft mc=Minecraft.func_71410_x();
        if(!Keyboard.isKeyDown(Keyboard.KEY_ESCAPE))ignoreEscape=false;
        if(mc.field_71439_g==null||mc.field_71441_e!=world||!mc.field_71439_g.func_70089_S()){stop();return;}
        boolean pizzaPaused=MenuControls.paused(),paused=pizzaPaused||!WindowDesk.isInteraction()&&(mc.field_71462_r!=null||!mc.field_71415_G);
        if(waitingKey!=0){boolean down=Keyboard.isKeyDown(waitingKey);if(!pizzaPaused&&!inputPaused&&down&&!waitWasDown)waitingKey=0;waitWasDown=down;}
        if(paused){inputPaused=true;if(held!=0)pausedKey=held;release();return;}
        inputPaused=false;
        if(Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)&&!ignoreEscape){stop();return;}
        if(waitingKey!=0)return;
        if(pausedKey!=0){if(delay>0){held=pausedKey;KeyBinding.func_74510_a(held,true);}pausedKey=0;}
        if(delay>0){delay--;if(delay>0)return;release();}
        if(position>=steps.size()){stop();return;}
        MacroProgram.Step step=steps.get(position++);String value=expand(step.value);delay=step.ticks;
        try{
            if(step.operation.equals("waitkey")){waitingKey=Keyboard.getKeyIndex(value);waitWasDown=Keyboard.isKeyDown(waitingKey);}
            else if(step.operation.equals("if")){if(!MacroCondition.evaluate(value,new MacroCondition.Context(){public boolean key(String n){int k=Keyboard.getKeyIndex(n);return k>0&&Keyboard.isKeyDown(k);}public double number(String n){if(n.equals("result"))return result;if(n.equals("x"))return mc.field_71439_g.field_70165_t;if(n.equals("y"))return mc.field_71439_g.field_70163_u;if(n.equals("z"))return mc.field_71439_g.field_70161_v;if(n.equals("dim"))return mc.field_71439_g.field_71093_bK;if(n.equals("health"))return mc.field_71439_g.func_110143_aJ();if(n.equals("food"))return mc.field_71439_g.func_71024_bL().func_75116_a();return mc.field_71439_g.field_71071_by.field_70461_c+1;}}))position+=step.jump;}
            else if(step.operation.equals("jump"))position+=step.jump;
            else if(step.operation.equals("again"))position-=Integer.parseInt(value);
            else if(step.operation.equals("calc"))result=CalculatorMath.evaluate(value);
            else if(step.operation.equals("calculator"))WindowDesk.openCalculator(value);
            else if(step.operation.equals("display"))HudDisplay.configure(value);
            else if(step.operation.equals("timer"))HudDisplay.timer(value);
            else if(step.operation.equals("command")){SlotConfig command=new SlotConfig();command.type="command";command.command=value;SectorActions.activate(command);}
            else if(step.operation.equals("say")){if(value.length()>100)throw new IllegalArgumentException("Chat: max 100");mc.field_71439_g.func_71165_d(value);}
            else if(step.operation.equals("message"))mc.field_71439_g.func_145747_a(new ChatComponentText(value));
            else if(step.operation.equals("slot"))mc.field_71439_g.field_71071_by.field_70461_c=Integer.parseInt(value)-1;
            else if(step.operation.equals("press")||step.operation.equals("hold")){
                held=Keyboard.getKeyIndex(value);KeyBinding.func_74510_a(held,true);KeyBinding.func_74507_a(held);
            }else if(step.operation.equals("click")){
                java.lang.reflect.Method click=cpw.mods.fml.relauncher.ReflectionHelper.findMethod(Minecraft.class,mc,new String[]{step.value.equals("left")?"clickMouse":"rightClickMouse",step.value.equals("left")?"func_147116_af":"func_147121_ag"});click.invoke(mc);
            }
        }catch(Exception e){mc.field_71439_g.func_145747_a(new ChatComponentText(Text.tr("pizzamenu.program.error",e.getMessage())));stop();}
    }
    private static String expand(String value){Minecraft mc=Minecraft.func_71410_x();return value.replace("{result}",CalculatorMath.format(result)).replace("{player}",mc.field_71439_g.func_70005_c_()).replace("{x}",Integer.toString((int)Math.floor(mc.field_71439_g.field_70165_t))).replace("{y}",Integer.toString((int)Math.floor(mc.field_71439_g.field_70163_u))).replace("{z}",Integer.toString((int)Math.floor(mc.field_71439_g.field_70161_v))).replace("{dim}",Integer.toString(mc.field_71439_g.field_71093_bK));}
}
