package ru.pizzamenu.program;

import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.common.registry.GameRegistry;
public final class ProgramVisuals {
    private static final net.minecraft.util.ResourceLocation COMPUTER=new net.minecraft.util.ResourceLocation("pizzamenu","textures/gui/computer.png");
    public static void header(int x,int y,boolean computer){
        if(animating)return;
        MenuStyle.item(new ItemStack(GameRegistry.findBlock("minecraft","command_block")),x,y-13,1.65f);
        if(computer)computer(x,y-29,1f);
    }
    public static void computer(int x,int y,float scale){
        org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ALL_ATTRIB_BITS);
        org.lwjgl.opengl.GL11.glPushMatrix();
        try{
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_CULL_FACE);
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_LIGHTING);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND);
            org.lwjgl.opengl.GL11.glBlendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA,org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA);
            org.lwjgl.opengl.GL11.glColor4f(1,1,1,1);
            net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(COMPUTER);
            org.lwjgl.opengl.GL11.glTranslatef(x-13*scale,y-13*scale,0);
            org.lwjgl.opengl.GL11.glScalef(26*scale/150f,26*scale/150f,1);
            net.minecraft.client.gui.Gui.func_146110_a(0,0,0,0,150,150,150,150);
        }finally{org.lwjgl.opengl.GL11.glPopMatrix();org.lwjgl.opengl.GL11.glPopAttrib();}
    }
    public static boolean animating;
    public static final class Transition extends GuiScreen {
        private final GuiScreen from,to;private final boolean entering;private long start;
        public Transition(GuiScreen from,GuiScreen to,boolean entering){this.from=from;this.to=to;this.entering=entering;}
        public void initGui(){start=System.nanoTime();from.setWorldAndResolution(mc,width,height);to.setWorldAndResolution(mc,width,height);}
        public void drawScreen(int mx,int my,float partial){
            float t=Math.min(1,(System.nanoTime()-start)/1400000000f);
            animating=true;try{if(t<.55f)from.drawScreen(-100,-100,partial);else to.drawScreen(-100,-100,partial);}finally{animating=false;}
            float fade=(float)Math.min(1,Math.min(t/.16f,(1-t)/.22f));
            long frame=System.nanoTime()/60000000L;
            for(int column=0;column<width/7+1;column++){
                float trailLength=35+(column*53%137)+height*((column*17%31)/100f);
                int x=column*7;float delay=(column*37%73)/73f*.25f;
                float head=((t-delay)/.72f)*(height+170)-40;
                int covered=(int)Math.max(0,Math.min(height,head));
                if(covered>0)MenuStyle.rect(x,0,7,covered,((int)(fade*215)<<24)|0x020c06);
                for(int y=0;y<height;y+=9){
                    float distance=head-y;if(distance<0||distance>trailLength)continue;
                    float light=Math.max(.12f,1-distance/(trailLength));int alpha=(int)(fade*(95+155*light));if(alpha<5)continue;
                    long value=column*3167L+(y/9)*1783L+(frame-column/3)*7919L;
                    int color=distance<12?0xc7ffd6:((int)(35*light)<<16)|((int)(80+150*light)<<8)|38;
                    MenuStyle.text((value&1)==0?"0":"1",x,y,(alpha<<24)|color);
                }
            }
            String[] code={"if (mode == PROGRAM) {","  compile(script);","  repeat { tick(); }","  display.write(result);","  input.release();","}"};
            for(int row=0;row<code.length;row++){
                int y=(int)((row*29+t*height*.45f)%(height+50))-20;
                int alpha=(int)(fade*(row%2==0?115:65));
                if(alpha>5)MenuStyle.text(code[row],12+(row%3)*27,y,(alpha<<24)|0x6bd49b);
            }
            int panelTop=Math.max(48,(height-Math.max(166,Math.min(268,height-56)))/2+16);
            int blockY=panelTop-16;double seconds=t*1.4,impact=entering?.46:.32;
            double compression,offset;
            if(entering){
                offset=seconds<impact?-85*(1-seconds*seconds/(impact*impact)):-Math.abs(Math.sin((seconds-impact)*15))*Math.exp(-(seconds-impact)*7)*10;
                compression=seconds<impact?0:Math.sin((seconds-impact)*22)*Math.exp(-(seconds-impact)*8)*.12;
            }else{
                compression=seconds<impact?Math.sin(seconds/impact*Math.PI/2)*.2:0;
                double flight=Math.max(0,seconds-impact);offset=seconds<impact?compression*8:-230*flight+35*flight*flight;
            }
            // The command block stays planted; only the computer falls, squashes and jumps.
            MenuStyle.item(new ItemStack(GameRegistry.findBlock("minecraft","command_block")),width/2,blockY,1.65f);
            org.lwjgl.opengl.GL11.glPushMatrix();org.lwjgl.opengl.GL11.glTranslatef(width/2,blockY-4+(int)offset,0);
            org.lwjgl.opengl.GL11.glScalef((float)(1+compression*.4),(float)(1-compression),1);computer(0,-12,1f);org.lwjgl.opengl.GL11.glPopMatrix();
            if(t>=1)mc.displayGuiScreen(to);
        }
        protected void keyTyped(char c,int key){if(key==org.lwjgl.input.Keyboard.KEY_ESCAPE)MenuControls.back(from);}
        protected void mouseClicked(int x,int y,int button){MenuControls.right(from,button);}
        public boolean doesGuiPauseGame(){return false;}
    }
}
