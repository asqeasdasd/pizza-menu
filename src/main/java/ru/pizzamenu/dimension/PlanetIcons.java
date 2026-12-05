package ru.pizzamenu.dimension;

import ru.pizzamenu.menu.MenuStyle;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Isometric voxel worlds using the original GTNH 2.9 GregTech surface textures. */
public final class PlanetIcons {
    private static final java.util.Map<Integer,String> SURFACES=new java.util.HashMap<Integer,String>();
    private static final java.util.Map<Integer,String> CUBES=new java.util.HashMap<Integer,String>();
    static {
        int[] ids={0,25,28,29,30,33,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,51,71,74,77,83,86};
        String[] names={"Overworld","MakeMake","Moon","Mars","Arrokoth","KuiperBelt","Europa","Io","Mercury","Phobos","Venus","Deimos","Enceladus","Ceres","Ganymede","Titan","Callisto","Oberon","Proteus","Triton","Pluto","Uranus","Jupiter","Neptune","Saturn","Arrokoth","Miranda"};
        for(int i=0;i<ids.length;i++) SURFACES.put(ids[i],names[i]);
        int[] cubeIds={0,-1,1,7,227,28,40,29,38,30,45,42,35,43,64,36,37,39,41,86,46,44,63,47,48,83,33,25,49,32,81,82,31,85,84,92,93,91,90,94,100};
        String[] cubes={"Ow","Ne","ED","TF","Eg","Mo","De","Ma","Ph","As","Ca","Ce","Eu","Ga","Rb","Io","Me","Ve","En","Mi","Ob","Ti","Ra","Pr","Tr","Ha","KB","MM","Pl","BC","BE","BF","CB","TE","VB","An","Ho","Mh","Np","Se","DD"};
        for(int i=0;i<cubeIds.length;i++) CUBES.put(cubeIds[i],cubes[i]);
    }
    public static void draw(int id,int x,int y,float scale,boolean locked) {
        if(SpecialWorldIcons.draw(id,x,y,scale,locked)) {
            if(locked) AccessIcons.draw(id,x+7,y+7,.75f);
            return;
        }
        if(!CUBES.containsKey(id)&&!SURFACES.containsKey(id)&&id!=2&&id!=55&&id!=5&&id!=60&&id!=112){UnknownDimensionIcon.draw(x,y,scale,locked);return;}
        ResourceLocation texture;
        if(SURFACES.containsKey(id)) texture=new ResourceLocation("pizzamenu","planets/"+SURFACES.get(id)+".png");
        else texture=new ResourceLocation("minecraft","textures/blocks/"+(id==-1?"netherrack":id==1?"end_stone":id==7?"grass_top":id==100?"cobblestone":"stone")+".png");
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS); GL11.glPushMatrix();
        GL11.glTranslatef(x,y,0); GL11.glScalef(scale,scale,1);
        GL11.glDisable(GL11.GL_LIGHTING); GL11.glDisable(GL11.GL_DEPTH_TEST); GL11.glDisable(GL11.GL_CULL_FACE); GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND); GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        float brightness=locked?.30f:1f;
        float red=1,green=1,blue=1;
        if(id==2) { red=.70f;green=.88f;blue=1f; }
        if(id==55) { red=.88f;green=.62f;blue=1f; }
        if(!CUBES.containsKey(id)&&!SURFACES.containsKey(id)&&id!=0&&id!=-1&&id!=1&&id!=2&&id!=55&&id!=5&&id!=60&&id!=100&&id!=112) {
            int c=java.awt.Color.HSBtoRGB((id*.137f)%1,.4f,1);
            red=(c>>16&255)/255f;green=(c>>8&255)/255f;blue=(c&255)/255f;
        }
        cubeFace(id,"top");
        face(new float[]{0,-16,-14,-8,0,0,14,-8},red*brightness,green*brightness,blue*brightness);
        cubeFace(id,"left");
        face(new float[]{-14,-8,0,0,0,16,-14,8},red*brightness*.83f,green*brightness*.83f,blue*brightness*.83f);
        cubeFace(id,"right");
        face(new float[]{0,0,14,-8,14,8,0,16},red*brightness*.68f,green*brightness*.68f,blue*brightness*.68f);
        GL11.glPopMatrix();GL11.glPopAttrib();
        if(locked) AccessIcons.draw(id,x+7,y+7,.75f);
    }
    public static String cube(int id) { return CUBES.get(id); }
    private static void cubeFace(int id,String side) {
        ResourceLocation texture=null;
        if(id==2||id==55) texture=new ResourceLocation("pizzamenu","dimension-cubes/Ow_"+side+".png");
        else if(id==5) texture=new ResourceLocation("pizzamenu","special-worlds/BlockSpatialPylon_end.png");
        else if(id==60) texture=new ResourceLocation("minecraft","textures/blocks/bedrock.png");
        else if(id==100||id==112) texture=new ResourceLocation("pizzamenu","special-worlds/"+(id==100?"dark_portal.png":"light_portal.png"));
        else if(CUBES.containsKey(id)) texture=new ResourceLocation("pizzamenu","dimension-cubes/"+CUBES.get(id)+"_"+side+".png");
        if(texture!=null) Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }
    private static void face(float[] p,float r,float g,float b) {
        GL11.glColor4f(r,g,b,1); GL11.glBegin(GL11.GL_QUADS);
        for(int i=0;i<4;i++) { GL11.glTexCoord2f(i==1||i==2?1:0,i>=2?1:0);GL11.glVertex2f(p[i*2],p[i*2+1]); } GL11.glEnd();
    }
    /** Small native pixel rocket, inspired by Galacticraft's grey hull and red fins. */
    public static void rocket(int x,int y,float scale) {
        GL11.glPushMatrix();GL11.glTranslatef(x-6*scale,y-9*scale,0);GL11.glScalef(scale,scale,1);
        MenuStyle.rect(4,0,4,2,0xffd65b39);MenuStyle.rect(3,2,6,3,0xffd5d2bd);
        MenuStyle.rect(2,5,8,9,0xff777c7b);MenuStyle.rect(3,4,5,9,0xffb5bcbb);
        MenuStyle.rect(4,6,4,4,0xff343e40);MenuStyle.rect(5,7,2,2,0xff65adb1);
        MenuStyle.rect(0,11,3,6,0xffa74232);MenuStyle.rect(9,11,3,6,0xffa74232);
        MenuStyle.rect(4,14,4,3,0xff3e4140);MenuStyle.rect(5,17,2,3,0xffedb954);
        GL11.glPopMatrix();
    }
}
