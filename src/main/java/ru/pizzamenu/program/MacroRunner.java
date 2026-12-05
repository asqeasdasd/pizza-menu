package ru.pizzamenu.program;

import ru.pizzamenu.Text;
import ru.pizzamenu.display.HudDisplay;
import ru.pizzamenu.calculator.WindowDesk;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.SectorActions;
import ru.pizzamenu.menu.SlotConfig;

import ru.pizzamenu.calculator.CalculatorMath;
import ru.pizzamenu.program.MacroCondition;
import ru.pizzamenu.program.MacroProgram;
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
        if(running==slot){stop();return;}stop();Minecraft mc=Minecraft.getMinecraft();
        try{steps=MacroProgram.compile(slot.program);for(MacroProgram.Step step:steps)if((step.operation.equals("press")||step.operation.equals("hold")||step.operation.equals("waitkey"))&&Keyboard.getKeyIndex(step.value)==0)throw new IllegalArgumentException("Key: "+step.value);}
        catch(IllegalArgumentException e){mc.thePlayer.addChatMessage(new ChatComponentText(Text.tr("pizzamenu.program.error",e.getMessage())));steps=null;return;}
        running=slot;world=mc.theWorld;
    }
    private static void release(){if(held!=0){KeyBinding.setKeyBindState(held,Keyboard.isCreated()&&Keyboard.isKeyDown(held));held=0;}}
    public static void stop(){release();steps=null;running=null;position=delay=pausedKey=waitingKey=0;world=null;inputPaused=false;}
    public static void tick(){
        if(steps==null)return;Minecraft mc=Minecraft.getMinecraft();
        if(!Keyboard.isKeyDown(Keyboard.KEY_ESCAPE))ignoreEscape=false;
        if(mc.thePlayer==null||mc.theWorld!=world||!mc.thePlayer.isEntityAlive()){stop();return;}
        boolean pizzaPaused=MenuControls.paused(),paused=pizzaPaused||!WindowDesk.isInteraction()&&(mc.currentScreen!=null||!mc.inGameHasFocus);
        if(waitingKey!=0){boolean down=Keyboard.isKeyDown(waitingKey);if(!pizzaPaused&&!inputPaused&&down&&!waitWasDown)waitingKey=0;waitWasDown=down;}
        if(paused){inputPaused=true;if(held!=0)pausedKey=held;release();return;}
        inputPaused=false;
        if(Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)&&!ignoreEscape){stop();return;}
        if(waitingKey!=0)return;
        if(pausedKey!=0){if(delay>0){held=pausedKey;KeyBinding.setKeyBindState(held,true);}pausedKey=0;}
        if(delay>0){delay--;if(delay>0)return;release();}
        if(position>=steps.size()){stop();return;}
        MacroProgram.Step step=steps.get(position++);String value=expand(step.value);delay=step.ticks;
        try{
            if(step.operation.equals("waitkey")){waitingKey=Keyboard.getKeyIndex(value);waitWasDown=Keyboard.isKeyDown(waitingKey);}
            else if(step.operation.equals("if")){if(!MacroCondition.evaluate(value,new MacroCondition.Context(){public boolean key(String n){int k=Keyboard.getKeyIndex(n);return k>0&&Keyboard.isKeyDown(k);}public double number(String n){if(n.equals("result"))return result;if(n.equals("x"))return mc.thePlayer.posX;if(n.equals("y"))return mc.thePlayer.posY;if(n.equals("z"))return mc.thePlayer.posZ;if(n.equals("dim"))return mc.thePlayer.dimension;if(n.equals("health"))return mc.thePlayer.getHealth();if(n.equals("food"))return mc.thePlayer.getFoodStats().getFoodLevel();return mc.thePlayer.inventory.currentItem+1;}}))position+=step.jump;}
            else if(step.operation.equals("jump"))position+=step.jump;
            else if(step.operation.equals("again"))position-=Integer.parseInt(value);
            else if(step.operation.equals("calc"))result=CalculatorMath.evaluate(value);
            else if(step.operation.equals("calculator"))WindowDesk.openCalculator(value);
            else if(step.operation.equals("display"))HudDisplay.configure(value);
            else if(step.operation.equals("timer"))HudDisplay.timer(value);
            else if(step.operation.equals("command")){SlotConfig command=new SlotConfig();command.type="command";command.command=value;SectorActions.activate(command);}
            else if(step.operation.equals("say")){if(value.length()>100)throw new IllegalArgumentException("Chat: max 100");mc.thePlayer.sendChatMessage(value);}
            else if(step.operation.equals("message"))mc.thePlayer.addChatMessage(new ChatComponentText(value));
            else if(step.operation.equals("slot"))mc.thePlayer.inventory.currentItem=Integer.parseInt(value)-1;
            else if(step.operation.equals("press")||step.operation.equals("hold")){
                held=Keyboard.getKeyIndex(value);KeyBinding.setKeyBindState(held,true);KeyBinding.onTick(held);
            }else if(step.operation.equals("click")){
                java.lang.reflect.Method click=cpw.mods.fml.relauncher.ReflectionHelper.findMethod(Minecraft.class,mc,new String[]{step.value.equals("left")?"clickMouse":"rightClickMouse",step.value.equals("left")?"func_147116_af":"func_147121_ag"});click.invoke(mc);
            }
        }catch(Exception e){mc.thePlayer.addChatMessage(new ChatComponentText(Text.tr("pizzamenu.program.error",e.getMessage())));stop();}
    }
    private static String expand(String value){Minecraft mc=Minecraft.getMinecraft();return value.replace("{result}",CalculatorMath.format(result)).replace("{player}",mc.thePlayer.getCommandSenderName()).replace("{x}",Integer.toString((int)Math.floor(mc.thePlayer.posX))).replace("{y}",Integer.toString((int)Math.floor(mc.thePlayer.posY))).replace("{z}",Integer.toString((int)Math.floor(mc.thePlayer.posZ))).replace("{dim}",Integer.toString(mc.thePlayer.dimension));}
}
