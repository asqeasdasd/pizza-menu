package ru.pizzamenu.menu;

import ru.pizzamenu.item.HeadItemRenderer;
import ru.pizzamenu.item.ModItems;
import ru.pizzamenu.player.PlayerHeads;
import ru.pizzamenu.toolbox.ToolboxData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import java.util.Base64;

public final class MenuStyle extends Gui {
    public static final int GOLD = 0xffb58a39, TEXT = 0xfff1dcaa;
    private static final int MAX_ICON_TEXT = 256 * 1024;
    private static final int MAX_ICON_NBT = 2 * 1024 * 1024;
    private static final RenderItem ITEMS = new RenderItem();
    private static final ResourceLocation ANCHOR = new ResourceLocation("pizzamenu", "textures/gui/travel_anchor.png");
    private static final java.util.Map<String,ItemStack> ICON_CACHE = new java.util.LinkedHashMap<String,ItemStack>(128,.75f,true) {
        @Override protected boolean removeEldestEntry(java.util.Map.Entry<String,ItemStack> entry) { return size()>128; }
    };
    private static Minecraft mc() { return Minecraft.getMinecraft(); }
    public static void overlay(int width,int height,int color) {
        overlayDepth();
        rect(0,0,width,height,color);
    }
    public static void overlayDepth(){
        GL11.glDepthMask(true);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
    }
    public static void rect(int x, int y, int w, int h, int color) { drawRect(x, y, x + w, y + h, color); }
    public static void panel(int x, int y, int w, int h) {
        rect(x, y, w, h, GOLD); rect(x + 1, y + 1, w - 2, h - 2, 0xff221d16);
        for (int yy = y + 3; yy < y + h - 3; yy += 8)
            for (int xx = x + 3; xx < x + w - 3; xx += 8) {
                rect(xx, yy, Math.min(6, x + w - 2 - xx), 1, 0x253f392c);
                rect(xx, yy, 1, Math.min(6, y + h - 2 - yy), 0x253f392c);
            }
    }
    public static void text(String s, int x, int y, int color) {
        mc().fontRenderer.drawString(s, x, y, color);
    }
    public static void centered(String s, int x, int y, int color) {
        text(s, x - mc().fontRenderer.getStringWidth(s) / 2, y, color);
    }
    public static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }
    public static void button(String label, int x, int y, int w, int h, int mx, int my, boolean enabled) {
        rect(x, y, w, h, enabled ? GOLD : 0xff585044);
        rect(x + 1, y + 1, w - 2, h - 2, !enabled ? 0xff25221c : inside(mx, my, x, y, w, h) ? 0xff65502e : 0xff352b1e);
        rect(x + 2, y + 2, w - 4, 1, enabled ? 0xff8e744b : 0xff413c31);
        centered(label, x + w / 2, y + (h - 8) / 2, enabled ? TEXT : 0xff857e70);
    }
    public static void lock(int cx, int cy, float size) {
        GL11.glPushMatrix(); GL11.glTranslatef(cx - 6 * size, cy - 7 * size, 0); GL11.glScalef(size, size, 1);
        rect(3, 0, 6, 2, 0xff8c8b80); rect(2, 2, 2, 5, 0xff8c8b80); rect(8, 2, 2, 5, 0xff67675e);
        rect(0, 6, 12, 9, 0xff16150f); rect(1, 6, 10, 8, 0xffb39a5f);
        rect(2, 7, 8, 1, 0xffe1c985); rect(2, 13, 8, 1, 0xff756134);
        rect(5, 9, 2, 3, 0xff302a1b); rect(5, 12, 2, 1, 0xff302a1b); GL11.glPopMatrix();
    }
    public static void barrier(int cx,int cy,float size) {
        GL11.glPushMatrix(); GL11.glTranslatef(cx-8*size,cy-8*size,0); GL11.glScalef(size,size,1);
        for(int y=0;y<16;y++) for(int x=0;x<16;x++) {
            double dx=x-7.5,dy=y-7.5,r=dx*dx+dy*dy;
            if(r<56 && (r>31 || Math.abs(dx+dy)<1.8)) rect(x,y,1,1,0xffe44236);
        }
        GL11.glPopMatrix();
    }
    // Build identical horizontal pixel runs once; no trigonometry or per-pixel draws per frame.
    private static final int[][] GEAR_RUNS=gearRuns();
    private static int gearColor(int x,int y){
        double dx=x-11.5,dy=y-11.5,r=Math.sqrt(dx*dx+dy*dy),a=Math.atan2(dy,dx);
        double outer=Math.cos(a*8)>.2?11.8:9.1;
        if(r>outer||r<4)return 0;
        return r>outer-1.25||r<5?0xff3d2913
            :dx+dy<-2?0xffffe2a0:dx+dy>7?0xff8f5c22:0xffc99746;
    }
    private static int[][] gearRuns(){
        java.util.List<int[]> runs=new java.util.ArrayList<>();
        for(int y=0;y<24;y++)for(int x=0;x<24;){
            int start=x,color=gearColor(x,y);while(++x<24&&gearColor(x,y)==color){}
            if(color!=0)runs.add(new int[]{start,y,x-start,color});
        }
        return runs.toArray(new int[runs.size()][]);
    }
    /** A standalone beveled brass gear, without the decorative item's square tile. */
    public static void gear(int cx,int cy,float scale){
        GL11.glPushMatrix();GL11.glTranslatef(cx-12*scale,cy-12*scale,0);GL11.glScalef(scale,scale,1);
        for(int[] run:GEAR_RUNS)rect(run[0],run[1],run[2],1,run[3]);
        GL11.glPopMatrix();
    }    public static void item(ItemStack stack, int cx, int cy, float scale) {
        if (stack == null) { lock(cx, cy, scale); return; }
        if(ToolboxData.isBox(stack)&&stack.getItem()!=ModItems.toolbox)ru.pizzamenu.toolbox.ToolboxItemRenderer.prepare(stack);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS); GL11.glPushMatrix();
        try {
            RenderHelper.enableGUIStandardItemLighting();
            GL11.glEnable(GL11.GL_DEPTH_TEST); GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_NORMALIZE); GL11.glEnable(org.lwjgl.opengl.GL12.GL_RESCALE_NORMAL);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,240,240);
            GL11.glTranslatef(cx - 8 * scale, cy - 8 * scale, 100); GL11.glScalef(scale, scale, 1);
            GL11.glColor4f(1, 1, 1, 1);
            if(!ToolboxData.isBox(stack)&&stack.getTagCompound()!=null&&stack.getTagCompound().hasKey("PizzaUUID")&&PlayerHeads.record(stack)!=null)new HeadItemRenderer().renderItem(net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY,stack);
            else ITEMS.renderItemAndEffectIntoGUI(mc().fontRenderer, mc().getTextureManager(), stack, 0, 0);
        } finally {
            RenderHelper.disableStandardItemLighting();
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
        // Item renderers (including modded TESRs) can write depth at GUI z=100.
        // Never let that depth occlude a subsequently drawn modal panel.
        GL11.glDepthMask(true);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
    }
    public static ItemStack anchorItem(){
        net.minecraft.block.Block block=null;
        if(cpw.mods.fml.common.Loader.isModLoaded("EnderIO")) {
            try { block=(net.minecraft.block.Block)Class.forName("crazypants.enderio.EnderIO").getField("blockTravelPlatform").get(null); }
            catch(ReflectiveOperationException ignored) { }
        }
        if(block==null) block=cpw.mods.fml.common.registry.GameRegistry.findBlock("EnderIO","blockTravelAnchor");
        if(block==null) block=cpw.mods.fml.common.registry.GameRegistry.findBlock("EnderIO","blockTravelPlatform");
        return block==null?null:new ItemStack(block);
    }
    public static void sectorIcon(SlotConfig slot,int cx,int cy,float scale){
        item(decode(slot.icon),cx,cy,scale);
        if(slot.isAnchor())anchor(cx+Math.round(6*scale),cy+Math.round(6*scale),Math.max(.3f,scale*.42f));
    }
    public static void anchor(int cx, int cy, float scale) {
        ItemStack block=anchorItem();if(block!=null){item(block,cx,cy,scale);return;}
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS); GL11.glPushMatrix();
        GL11.glTranslatef(cx - 8 * scale, cy - 8 * scale, 0); GL11.glScalef(scale*.5f, scale*.5f, 1);
        GL11.glColor4f(1, 1, 1, 1); mc().getTextureManager().bindTexture(ANCHOR);
        int frame=(int)(System.currentTimeMillis()/100%20);
        func_146110_a(0, 0, 0, frame*32, 32, 32, 32, 640);
        GL11.glPopMatrix(); GL11.glPopAttrib();
    }
    public static String encode(ItemStack stack) {
        try { return Base64.getEncoder().encodeToString(CompressedStreamTools.compress(stack.writeToNBT(new NBTTagCompound()))); }
        catch (Exception e) { return ""; }
    }
    public static ItemStack decode(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_ICON_TEXT) return null;
        if (ICON_CACHE.containsKey(value)) return ICON_CACHE.get(value);
        try {
            ItemStack item=ItemStack.loadItemStackFromNBT(CompressedStreamTools.func_152457_a(Base64.getDecoder().decode(value), new NBTSizeTracker(MAX_ICON_NBT)));
            ICON_CACHE.put(value,item); return item;
        }
        catch (java.io.IOException | RuntimeException e) { ICON_CACHE.put(value,null); return null; }
    }
    public static String trim(String s, int width) {
        return mc().fontRenderer.trimStringToWidth(s, Math.max(6, width));
    }
}
