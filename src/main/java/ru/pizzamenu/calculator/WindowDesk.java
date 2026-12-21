package ru.pizzamenu.calculator;

import ru.pizzamenu.display.HudDisplay;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.profile.ClientProfiles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.client.event.*;
/** Alt temporarily opens a transparent input surface, leaving game input alone otherwise. */
public final class WindowDesk {
    private static CalculatorScreen background,calculator;private static Object world;
    public static boolean isInteraction(){return Minecraft.getMinecraft().currentScreen instanceof Desktop&&((Desktop)Minecraft.getMinecraft().currentScreen).parent==null;}
    public static boolean overMenu(){return Minecraft.getMinecraft().currentScreen instanceof Desktop&&MenuControls.isMenu(((Desktop)Minecraft.getMinecraft().currentScreen).parent);}
    public static boolean alt(){return Keyboard.isCreated()&&(Keyboard.isKeyDown(Keyboard.KEY_LMENU)||Keyboard.isKeyDown(Keyboard.KEY_RMENU));}
    static void push(GuiScreen overlay,GuiScreen parent){
        Minecraft mc=Minecraft.getMinecraft();
        if(parent==null){mc.displayGuiScreen(overlay);return;}
        // Keep the underlying container open; vanilla displayGuiScreen would close it.
        overlay.setWorldAndResolution(mc,parent.width,parent.height);mc.currentScreen=overlay;mc.inGameHasFocus=false;Mouse.setGrabbed(false);
    }
    static void restore(GuiScreen parent){
        Minecraft mc=Minecraft.getMinecraft();
        if(parent==null){mc.displayGuiScreen(null);return;}
        GuiScreen overlay = mc.currentScreen;
        if (overlay != null) {
            overlay.onGuiClosed();
            if (parent.width != overlay.width || parent.height != overlay.height)
                parent.setWorldAndResolution(mc,overlay.width,overlay.height);
        }
        mc.currentScreen=parent;mc.inGameHasFocus=false;Mouse.setGrabbed(false);
    }
    private static int mouseX(GuiScreen gui){return Mouse.getX()*gui.width/Minecraft.getMinecraft().displayWidth;}
    private static int mouseY(GuiScreen gui){return gui.height-Mouse.getY()*gui.height/Minecraft.getMinecraft().displayHeight-1;}
    public static void openCalculator(String expression){
        Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null||!ClientProfiles.ready())return;
        if(mc.currentScreen instanceof CalculatorScreen)return;
        if(calculator!=null){GuiScreen parent=mc.currentScreen instanceof Desktop?((Desktop)mc.currentScreen).parent:mc.currentScreen;calculator.activate(parent);return;}
        calculator=new CalculatorScreen(expression);world=mc.theWorld;mc.displayGuiScreen(calculator);
    }
    public static void keep(CalculatorScreen calculator){background=calculator;WindowDesk.calculator=calculator;world=Minecraft.getMinecraft().theWorld;}
    public static void remove(CalculatorScreen calculator){if(background==calculator)background=null;if(WindowDesk.calculator==calculator)WindowDesk.calculator=null;}
    public static void clear(){
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen instanceof Desktop || mc.currentScreen == calculator && calculator != null)
            mc.displayGuiScreen(null);
        background=null;calculator=null;world=null;
    }
    public static void tick(){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.theWorld==null||world!=null&&world!=mc.theWorld){clear();return;}
        if(mc.currentScreen instanceof Desktop){
            Desktop desktop=(Desktop)mc.currentScreen;
            boolean hover=desktop.hoverCapture&&background!=null&&(background.inside(mouseX(desktop),mouseY(desktop)));
            if(!alt()&&!hover||background==null&&!HudDisplay.visible())desktop.leave();return;
        }
        if(alt()&&(background!=null||HudDisplay.visible())&&!(mc.currentScreen instanceof CalculatorScreen)){GuiScreen parent=mc.currentScreen;push(new Desktop(parent,false),parent);}
        else if(!alt()&&background!=null&&mc.currentScreen!=null&&!(mc.currentScreen instanceof CalculatorScreen)&&(background.inside(mouseX(mc.currentScreen),mouseY(mc.currentScreen)))){GuiScreen parent=mc.currentScreen;push(new Desktop(parent,true),parent);}
    }
    private static void draw(int width,int height,int mx,int my){
        HudDisplay.draw(width,height,mx,my);
        if(background!=null&&Minecraft.getMinecraft().currentScreen!=background){background.resizeFor(width,height);background.renderWindow(mx,my);}
    }
    @SubscribeEvent public void overlay(RenderGameOverlayEvent.Post event){
        if(event.type!=RenderGameOverlayEvent.ElementType.ALL||Minecraft.getMinecraft().currentScreen!=null)return;
        if(background!=null){background.resizeFor(event.resolution.getScaledWidth(),event.resolution.getScaledHeight());background.renderWindow(-100,-100);}
    }
    @SubscribeEvent public void gui(GuiScreenEvent.DrawScreenEvent.Post event){
        // Forge posts this event with the current screen after drawing; it may have closed.
        if(event.gui==null||event.gui instanceof Desktop)return;
        draw(event.gui.width,event.gui.height,event.mouseX,event.mouseY);
    }
    private static final class Desktop extends GuiScreen {
        private final GuiScreen parent;private final boolean hoverCapture;
        Desktop(GuiScreen parent,boolean hoverCapture){this.parent=parent;this.hoverCapture=hoverCapture;}
        void leave(){HudDisplay.mouseUp();restore(parent);}
        public void drawScreen(int mx,int my,float partial){if(parent!=null)parent.drawScreen(mx,my,partial);draw(width,height,mx,my);}
        protected void mouseClicked(int x,int y,int button){
            if(button==0&&background!=null&&(background.inside(x,y))){background.backgroundClick(x,y,parent);return;}
            HudDisplay.mouseDown(x,y,button);
        }
        protected void mouseClickMove(int x,int y,int button,long elapsed){if(button==0)HudDisplay.mouseDrag(x,y);}
        protected void mouseMovedOrUp(int x,int y,int button){if(button==0)HudDisplay.mouseUp();}
        protected void keyTyped(char c,int key){if(key==Keyboard.KEY_ESCAPE)leave();}
        public boolean doesGuiPauseGame(){return false;}
    }
}
