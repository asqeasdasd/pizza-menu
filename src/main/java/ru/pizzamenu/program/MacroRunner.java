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
    private static MacroPlayback playback;
    private static SlotConfig running;
    private static Object world;
    private static double result;
    private static boolean ignoreEscape;
    public static void dismissCalculator(){ignoreEscape=true;}
    public static double result(){return result;}
    public static void result(double value){result=value;}
    public static void start(SlotConfig slot){
        if(running==slot){stop();return;}stop();Minecraft mc=Minecraft.getMinecraft();
        try{List<MacroProgram.Step> steps=MacroProgram.compile(slot.program);for(MacroProgram.Step step:steps)if((step.operation.equals("press")||step.operation.equals("hold")||step.operation.equals("waitkey"))&&Keyboard.getKeyIndex(step.value)==0)throw new IllegalArgumentException("Key: "+step.value);playback=new MacroPlayback(steps);}
        catch(IllegalArgumentException e){mc.thePlayer.addChatMessage(new ChatComponentText(Text.tr("pizzamenu.program.error",e.getMessage())));return;}
        running=slot;world=mc.theWorld;
    }
    public static void stop(){
        if(playback!=null)playback.release(MacroRunner::physicalKeyDown,KeyBinding::setKeyBindState);
        playback=null;running=null;world=null;
    }

    private static boolean physicalKeyDown(int key) {
        return Keyboard.isCreated() && Keyboard.isKeyDown(key);
    }
    public static void tick(){
        if(playback==null)return;Minecraft mc=Minecraft.getMinecraft();
        if(!Keyboard.isKeyDown(Keyboard.KEY_ESCAPE))ignoreEscape=false;
        if(mc.thePlayer==null||mc.theWorld!=world||!mc.thePlayer.isEntityAlive()){stop();return;}
        boolean pizzaPaused=MenuControls.paused(),paused=pizzaPaused||!WindowDesk.isInteraction()&&(mc.currentScreen!=null||!mc.inGameHasFocus);
        if(!paused&&Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)&&!ignoreEscape){stop();return;}
        MacroProgram.Step step = playback.advance(pizzaPaused,paused,MacroRunner::physicalKeyDown,KeyBinding::setKeyBindState);
        if(step==null){if(playback.finished())stop();return;}
        String value=expand(step.value);
        try{
            if(step.operation.equals("waitkey")){int key=Keyboard.getKeyIndex(value);playback.waitForKey(key,physicalKeyDown(key));}
            else if(step.operation.equals("if")){if(!MacroCondition.evaluate(value,new MacroCondition.Context(){public boolean key(String n){int k=Keyboard.getKeyIndex(n);return k>0&&Keyboard.isKeyDown(k);}public double number(String n){if(n.equals("result"))return result;if(n.equals("x"))return mc.thePlayer.posX;if(n.equals("y"))return mc.thePlayer.posY;if(n.equals("z"))return mc.thePlayer.posZ;if(n.equals("dim"))return mc.thePlayer.dimension;if(n.equals("health"))return mc.thePlayer.getHealth();if(n.equals("food"))return mc.thePlayer.getFoodStats().getFoodLevel();return mc.thePlayer.inventory.currentItem+1;}}))playback.jump(step.jump);}
            else if(step.operation.equals("jump"))playback.jump(step.jump);
            else if(step.operation.equals("again"))playback.jump(-Integer.parseInt(value));
            else if(step.operation.equals("calc"))result=CalculatorMath.evaluate(value);
            else if(step.operation.equals("calculator"))WindowDesk.openCalculator(value);
            else if(step.operation.equals("display"))HudDisplay.configure(value);
            else if(step.operation.equals("timer"))HudDisplay.timer(value);
            else if(step.operation.equals("command")){SlotConfig command=new SlotConfig();command.type="command";command.command=value;SectorActions.activate(command);}
            else if(step.operation.equals("say")){if(value.length()>100)throw new IllegalArgumentException("Chat: max 100");mc.thePlayer.sendChatMessage(value);}
            else if(step.operation.equals("message"))mc.thePlayer.addChatMessage(new ChatComponentText(value));
            else if(step.operation.equals("slot"))mc.thePlayer.inventory.currentItem=Integer.parseInt(value)-1;
            else if(step.operation.equals("press")||step.operation.equals("hold")){
                int key=Keyboard.getKeyIndex(value);playback.hold(key);KeyBinding.setKeyBindState(key,true);KeyBinding.onTick(key);
            }else if(step.operation.equals("click")){
                java.lang.reflect.Method click=cpw.mods.fml.relauncher.ReflectionHelper.findMethod(Minecraft.class,mc,new String[]{step.value.equals("left")?"clickMouse":"rightClickMouse",step.value.equals("left")?"func_147116_af":"func_147121_ag"});click.invoke(mc);
            }
        }catch(Exception e){mc.thePlayer.addChatMessage(new ChatComponentText(Text.tr("pizzamenu.program.error",e.getMessage())));stop();}
    }
    private static String expand(String value){Minecraft mc=Minecraft.getMinecraft();return value.replace("{result}",CalculatorMath.format(result)).replace("{player}",mc.thePlayer.getCommandSenderName()).replace("{x}",Integer.toString((int)Math.floor(mc.thePlayer.posX))).replace("{y}",Integer.toString((int)Math.floor(mc.thePlayer.posY))).replace("{z}",Integer.toString((int)Math.floor(mc.thePlayer.posZ))).replace("{dim}",Integer.toString(mc.thePlayer.dimension));}
}
