package ru.pizzamenu.display;

import ru.pizzamenu.calculator.WindowDesk;

import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;
import ru.pizzamenu.profile.ClientPreferences;
import ru.pizzamenu.profile.ClientProfiles;

import ru.pizzamenu.program.MacroProgram;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
/** Passive display: never opens a screen, grabs input or replaces the crosshair. */
public final class HudDisplay {
    private static int left=-1,top=8,drawWidth,drawHeight,screenWidth,screenHeight,dragX,dragY;private static boolean dragging;
    private static int width=180,height=44,cells=6,countdown=-1;private static boolean visible;private static String text="";private static Object world;
    public static void loadPreferences(){
        width=(int)Math.max(40,Math.min(400,ClientPreferences.number("display.width",180)));height=(int)Math.max(20,Math.min(120,ClientPreferences.number("display.height",44)));
        cells=(int)Math.max(1,Math.min(16,ClientPreferences.number("display.cells",6)));if(width<cells*8+12)width=cells*8+12;
        left=(int)ClientPreferences.number("display.left",-1);top=(int)ClientPreferences.number("display.top",8);text=ClientPreferences.get("display.text","");visible=false;countdown=-1;world=null;
    }
    private static void persist(){
        if(ClientProfiles.directory()==null)return;
        ClientPreferences.put("display.width",width);ClientPreferences.put("display.height",height);ClientPreferences.put("display.cells",cells);
        ClientPreferences.put("display.left",left);ClientPreferences.put("display.top",top);ClientPreferences.put("display.text",text);
    }
    public static void clear(){visible=false;countdown=-1;text="";world=null;left=-1;top=8;dragging=false;}
    public static void configure(String value){
        if(value.equals("hide")||value.equals("off")){persist();clear();return;}
        int[] layout=DisplayLayout.parse(value);
        if(layout!=null){width=layout[0];height=layout[1];cells=layout[2];}
        else{text=value.startsWith("text ")?value.substring(5):value;countdown=-1;}
        visible=true;world=Minecraft.getMinecraft().theWorld;persist();
    }
    public static void timer(String value){
        countdown=MacroProgram.duration(value,1);visible=true;world=Minecraft.getMinecraft().theWorld;refresh();persist();ClientPreferences.put("display.timer",value);
    }
    private static void refresh(){int seconds=(countdown+19)/20;text=String.format(java.util.Locale.ROOT,"%02d:%02d",seconds/60,seconds%60);}
    public static void tick(){
        Minecraft mc=Minecraft.getMinecraft();if(mc.theWorld==null||world!=null&&world!=mc.theWorld){clear();return;}
        if(countdown>0&&!mc.isGamePaused()&&!MenuControls.paused()){countdown--;refresh();}
    }
    public static boolean visible(){return visible;}
    @SubscribeEvent public void render(RenderGameOverlayEvent.Post event){
        if(event.type!=RenderGameOverlayEvent.ElementType.ALL||Minecraft.getMinecraft().currentScreen!=null)return;
        draw(event.resolution.getScaledWidth(),event.resolution.getScaledHeight(),-100,-100);
    }
    public static void draw(int sw,int sh,int mx,int my){
        if(!visible)return;screenWidth=sw;screenHeight=sh;
        float scale=Math.min(1,Math.min((sw-16)/(float)width,(sh-28)/(float)height));
        drawWidth=(int)(width*scale);drawHeight=(int)(height*scale)+12;
        if(left<0)left=sw-8-drawWidth;clamp();
        MenuStyle.overlayDepth();MenuStyle.panel(left,top,drawWidth,12);
        if(MenuStyle.inside(mx,my,left+drawWidth-12,top,12,12))MenuStyle.rect(left+drawWidth-12,top,12,12,0xff853d2e);
        WindowGlyphs.cross(left+drawWidth-6,top+6,MenuStyle.TEXT);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{
            GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glTranslatef(left,top+12,0);GL11.glScalef(scale,scale,1);
            MenuStyle.rect(1,2,width,height,0x99000000);MenuStyle.panel(0,0,width,height);MenuStyle.rect(3,3,width-6,height-6,0xff14100c);
            int cell=(width-12)/cells;String shown=text.length()>cells?text.substring(text.length()-cells):text;shown=String.format("%"+cells+"s",shown);
            for(int i=0;i<cells;i++){
                int x=6+i*cell;MenuStyle.rect(x,5,cell-2,height-10,0xff241a11);MenuStyle.rect(x+1,6,cell-4,1,0xff61503b);
                float font=Math.min((cell-4)/6f,(height-15)/9f);GL11.glPushMatrix();GL11.glTranslatef(x+(cell-2)/2f,height/2f-4*font,0);GL11.glScalef(font,font,1);
                MenuStyle.centered("8",0,0,0xff50301b);MenuStyle.centered(shown.substring(i,i+1),0,0,0xffffad55);GL11.glPopMatrix();
                MenuStyle.rect(x+2,8,1,Math.max(1,height-18),0x256ec5d6);
            }
            for(int x:new int[]{2,width-4})for(int y:new int[]{2,height-4})MenuStyle.rect(x,y,2,2,0xff8c7954);
        }finally{GL11.glPopMatrix();GL11.glPopAttrib();}
    }
    private static void clamp(){left=Math.max(0,Math.min(left,Math.max(0,screenWidth-drawWidth)));top=Math.max(0,Math.min(top,Math.max(0,screenHeight-drawHeight)));}
    public static boolean mouseDown(int x,int y,int button){
        if(!visible||button!=0||!MenuStyle.inside(x,y,left,top,drawWidth,12))return false;
        if(x>=left+drawWidth-12){persist();clear();return true;}
        dragging=true;dragX=x-left;dragY=y-top;return true;
    }
    public static void mouseDrag(int x,int y){if(!dragging)return;if(!WindowDesk.alt()){dragging=false;return;}left=x-dragX;top=y-dragY;clamp();}
    public static void mouseUp(){if(dragging)persist();dragging=false;}
}
