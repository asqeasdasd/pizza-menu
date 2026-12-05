package ru.pizzamenu.item;

import ru.pizzamenu.player.PlayerHeads;
import ru.pizzamenu.player.PlayerRecord;

import net.minecraftforge.client.IItemRenderer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
/** Skin-backed inventory icons; the item remains decorative and has no gameplay action. */
public final class HeadItemRenderer implements IItemRenderer {
    public boolean handleRenderType(ItemStack stack,ItemRenderType type){return PlayerHeads.record(stack)!=null;}
    public boolean shouldUseRenderHelper(ItemRenderType type,ItemStack stack,ItemRendererHelper helper){return type==ItemRenderType.ENTITY&&helper==ItemRendererHelper.ENTITY_BOBBING;}
    public void renderItem(ItemRenderType type,ItemStack stack,Object... data){
        PlayerRecord player=PlayerHeads.record(stack);if(player==null)return;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{
            if(type!=ItemRenderType.INVENTORY){GL11.glTranslatef(0,1,0);GL11.glScalef(1/16f,-1/16f,1/16f);}
            GL11.glDisable(GL11.GL_LIGHTING);GL11.glDisable(GL11.GL_CULL_FACE);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glEnable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
            float h=PlayerHeads.bind(player);
            face(new int[]{8,0,15,4,8,8,1,4},8,0,h,.85f);face(new int[]{1,4,8,8,8,16,1,12},8,8,h,1);face(new int[]{8,8,15,4,15,12,8,16},0,8,h,.72f);
            face(new int[]{8,0,15,4,8,8,1,4},40,0,h,.85f);face(new int[]{1,4,8,8,8,16,1,12},40,8,h,1);face(new int[]{8,8,15,4,15,12,8,16},32,8,h,.72f);
        }finally{GL11.glPopMatrix();GL11.glPopAttrib();}
    }
    private static void face(int[] p,int u,int v,float height,float brightness){
        GL11.glColor4f(brightness,brightness,brightness,1);GL11.glBegin(GL11.GL_QUADS);
        for(int i=0;i<4;i++){GL11.glTexCoord2f((u+(i==1||i==2?8:0))/64f,(v+(i>=2?8:0))/height);GL11.glVertex2f(p[i*2],p[i*2+1]);}GL11.glEnd();
    }
}
