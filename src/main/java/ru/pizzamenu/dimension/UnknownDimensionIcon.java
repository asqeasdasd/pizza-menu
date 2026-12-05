package ru.pizzamenu.dimension;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
/** Original LootGames puzzle-master strip, with its 12-tick interpolated ping-pong animation. */
public final class UnknownDimensionIcon {
    private static final ResourceLocation TEXTURE=new ResourceLocation("pizzamenu","textures/gui/puzzle_master.png");
    public static int frame(int step){int index=Math.floorMod(step,32);return index<16?index:31-index;}
    public static void draw(int x,int y,float scale,boolean locked){
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{
            GL11.glTranslatef(x,y,0);GL11.glScalef(scale,scale,1);GL11.glDisable(GL11.GL_LIGHTING);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_CULL_FACE);GL11.glDisable(GL11.GL_ALPHA_TEST);GL11.glEnable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
            Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
            long time=System.currentTimeMillis();int step=(int)(time/600%32);float interpolation=(time%600)/600f,brightness=locked?.30f:1;
            cube(frame(step),brightness,1);cube(frame(step+1),brightness,interpolation);
        }finally{GL11.glPopMatrix();GL11.glPopAttrib();}
        if(locked)AccessIcons.draw(99999,x+7,y+7,.75f);
    }
    private static void cube(int frame,float brightness,float alpha){
        face(new int[]{0,-16,-14,-8,0,0,14,-8},frame,brightness,alpha);
        face(new int[]{-14,-8,0,0,0,16,-14,8},frame,brightness*.83f,alpha);
        face(new int[]{0,0,14,-8,14,8,0,16},frame,brightness*.68f,alpha);
    }
    private static void face(int[] p,int frame,float brightness,float alpha){
        GL11.glColor4f(brightness,brightness,brightness,alpha);GL11.glBegin(GL11.GL_QUADS);
        for(int i=0;i<4;i++){GL11.glTexCoord2f(i==1||i==2?1:0,(frame+(i>=2?1:0))/16f);GL11.glVertex2f(p[i*2],p[i*2+1]);}GL11.glEnd();
    }
}
