package ru.pizzamenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.client.event.*;
/** Alt temporarily opens a transparent input surface, leaving game input alone otherwise. */
public final class WindowDesk {
    private static CalculatorScreen background,calculator;private static Object world;
    public static boolean isInteraction(){return Minecraft.func_71410_x().field_71462_r instanceof Desktop&&((Desktop)Minecraft.func_71410_x().field_71462_r).parent==null;}
    public static boolean overMenu(){return Minecraft.func_71410_x().field_71462_r instanceof Desktop&&MenuControls.isMenu(((Desktop)Minecraft.func_71410_x().field_71462_r).parent);}
    public static boolean alt(){return Keyboard.isCreated()&&(Keyboard.isKeyDown(Keyboard.KEY_LMENU)||Keyboard.isKeyDown(Keyboard.KEY_RMENU));}
    static void push(GuiScreen overlay,GuiScreen parent){
        Minecraft mc=Minecraft.func_71410_x();
        if(parent==null){mc.func_147108_a(overlay);return;}
        // Keep the underlying container open; vanilla displayGuiScreen would close it.
        overlay.func_146280_a(mc,parent.field_146294_l,parent.field_146295_m);mc.field_71462_r=overlay;mc.field_71415_G=false;Mouse.setGrabbed(false);
    }
    static void restore(GuiScreen parent){
        Minecraft mc=Minecraft.func_71410_x();
        if(parent==null){mc.func_147108_a(null);return;}
        if(mc.field_71462_r!=null)mc.field_71462_r.func_146281_b();mc.field_71462_r=parent;mc.field_71415_G=false;Mouse.setGrabbed(false);
    }
    private static int mouseX(GuiScreen gui){return Mouse.getX()*gui.field_146294_l/Minecraft.func_71410_x().field_71443_c;}
    private static int mouseY(GuiScreen gui){return gui.field_146295_m-Mouse.getY()*gui.field_146295_m/Minecraft.func_71410_x().field_71440_d-1;}
    public static void openCalculator(String expression){
        Minecraft mc=Minecraft.func_71410_x();if(mc.field_71439_g==null||!ClientProfiles.ready())return;
        if(mc.field_71462_r instanceof CalculatorScreen)return;
        if(calculator!=null){GuiScreen parent=mc.field_71462_r instanceof Desktop?((Desktop)mc.field_71462_r).parent:mc.field_71462_r;calculator.activate(parent);return;}
        calculator=new CalculatorScreen(expression);world=mc.field_71441_e;mc.func_147108_a(calculator);
    }
    public static void keep(CalculatorScreen calculator){background=calculator;WindowDesk.calculator=calculator;world=Minecraft.func_71410_x().field_71441_e;}
    public static void remove(CalculatorScreen calculator){if(background==calculator)background=null;if(WindowDesk.calculator==calculator)WindowDesk.calculator=null;}
    public static void clear(){background=null;calculator=null;world=null;}
    public static void tick(){
        Minecraft mc=Minecraft.func_71410_x();
        if(mc.field_71441_e==null||world!=null&&world!=mc.field_71441_e){clear();return;}
        if(mc.field_71462_r instanceof Desktop){
            Desktop desktop=(Desktop)mc.field_71462_r;
            boolean hover=desktop.hoverCapture&&background!=null&&(background.inside(mouseX(desktop),mouseY(desktop)));
            if(!alt()&&!hover||background==null&&!HudDisplay.visible())desktop.leave();return;
        }
        if(alt()&&(background!=null||HudDisplay.visible())&&!(mc.field_71462_r instanceof CalculatorScreen)){GuiScreen parent=mc.field_71462_r;push(new Desktop(parent,false),parent);}
        else if(!alt()&&background!=null&&mc.field_71462_r!=null&&!(mc.field_71462_r instanceof CalculatorScreen)&&(background.inside(mouseX(mc.field_71462_r),mouseY(mc.field_71462_r)))){GuiScreen parent=mc.field_71462_r;push(new Desktop(parent,true),parent);}
    }
    private static void draw(int width,int height,int mx,int my){
        HudDisplay.draw(width,height,mx,my);
        if(background!=null&&Minecraft.func_71410_x().field_71462_r!=background){background.resizeFor(width,height);background.renderWindow(mx,my);}
    }
    @SubscribeEvent public void overlay(RenderGameOverlayEvent.Post event){
        if(event.type!=RenderGameOverlayEvent.ElementType.ALL||Minecraft.func_71410_x().field_71462_r!=null)return;
        if(background!=null){background.resizeFor(event.resolution.func_78326_a(),event.resolution.func_78328_b());background.renderWindow(-100,-100);}
    }
    @SubscribeEvent public void gui(GuiScreenEvent.DrawScreenEvent.Post event){
        if(event.gui instanceof Desktop)return;
        draw(event.gui.field_146294_l,event.gui.field_146295_m,event.mouseX,event.mouseY);
    }
    private static final class Desktop extends GuiScreen {
        private final GuiScreen parent;private final boolean hoverCapture;
        Desktop(GuiScreen parent,boolean hoverCapture){this.parent=parent;this.hoverCapture=hoverCapture;}
        void leave(){HudDisplay.mouseUp();restore(parent);}
        public void func_73863_a(int mx,int my,float partial){if(parent!=null)parent.func_73863_a(mx,my,partial);draw(field_146294_l,field_146295_m,mx,my);}
        protected void func_73864_a(int x,int y,int button){
            if(button==0&&background!=null&&(background.inside(x,y))){background.backgroundClick(x,y,parent);return;}
            HudDisplay.mouseDown(x,y,button);
        }
        protected void func_146273_a(int x,int y,int button,long elapsed){if(button==0)HudDisplay.mouseDrag(x,y);}
        protected void func_146286_b(int x,int y,int button){if(button==0)HudDisplay.mouseUp();}
        protected void func_73869_a(char c,int key){if(key==Keyboard.KEY_ESCAPE)leave();}
        public boolean func_73868_f(){return false;}
    }
}
