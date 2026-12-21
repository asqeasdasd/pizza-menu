package ru.pizzamenu.toolbox;

import ru.pizzamenu.item.ModItems;

import java.util.*;
import net.minecraft.item.*;
import net.minecraftforge.client.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
/** Decorates existing Forge renderers. Equipped tools keep their native renderer. */
public final class ToolboxItemRenderer implements IItemRenderer {
    private final IItemRenderer delegate;
    private ToolboxItemRenderer(IItemRenderer delegate){this.delegate=delegate;}
    private static Map<Item,IItemRenderer> registry;
    private static boolean failed;
    private static final net.minecraft.client.renderer.entity.RenderItem ITEMS=new net.minecraft.client.renderer.entity.RenderItem();
    public static void prepare(ItemStack stack){install(stack);}
    @SuppressWarnings("unchecked") private static void install(ItemStack stack){
        if(failed||!ToolboxData.isBox(stack)||stack.getItem()==ModItems.toolbox)return;
        try{if(registry==null){java.lang.reflect.Field field=MinecraftForgeClient.class.getDeclaredField("customItemRenderers");field.setAccessible(true);registry=(Map<Item,IItemRenderer>)field.get(null);}Item item=stack.getItem();IItemRenderer old=registry.get(item);if(!(old instanceof ToolboxItemRenderer))MinecraftForgeClient.registerItemRenderer(item,new ToolboxItemRenderer(old));}
        catch(ReflectiveOperationException e){failed=true;org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").error("Cannot register toolbox inventory renderer",e);}
    }
    public static void tick(){Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null)return;for(ItemStack stack:mc.thePlayer.inventory.mainInventory)install(stack);if(mc.thePlayer.openContainer!=null)for(Object object:mc.thePlayer.openContainer.inventorySlots)install(((net.minecraft.inventory.Slot)object).getStack());}
    public static boolean boxed(ItemStack stack,ItemRenderType type){return type==ItemRenderType.INVENTORY&&ToolboxData.isBox(stack)&&stack.getItem()!=ModItems.toolbox;}
    public boolean handleRenderType(ItemStack stack,ItemRenderType type){return boxed(stack,type)||delegate!=null&&delegate.handleRenderType(stack,type);}
    public boolean shouldUseRenderHelper(ItemRenderType type,ItemStack stack,ItemRendererHelper helper){return !boxed(stack,type)&&delegate!=null&&delegate.shouldUseRenderHelper(type,stack,helper);}
    public void renderItem(ItemRenderType type,ItemStack stack,Object... data){
        if(!boxed(stack,type)){if(delegate!=null)delegate.renderItem(type,stack,data);return;}
        Minecraft mc=Minecraft.getMinecraft();GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{
            GL11.glColor4f(1,1,1,1);
            // Removing only the toolbox tag lets the tool's normal Forge renderer draw it.
            GL11.glPushMatrix();
            try{ITEMS.renderItemAndEffectIntoGUI(mc.fontRenderer,mc.getTextureManager(),ToolboxData.clean(stack),0,0);}
            finally{GL11.glPopMatrix();}
            GL11.glColor4f(1,1,1,1);
            GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDepthMask(false);
            // An 8x8 badge occupies one quarter of a normal 16x16 icon, bottom left.
            GL11.glTranslatef(0,8,200);GL11.glScalef(.5f,.5f,1);
            ITEMS.renderItemAndEffectIntoGUI(mc.fontRenderer,mc.getTextureManager(),ToolboxColors.icon(stack),0,0);
        }finally{GL11.glPopMatrix();GL11.glPopAttrib();}
    }
}
