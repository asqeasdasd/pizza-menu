package ru.pizzamenu;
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
    @SuppressWarnings("unchecked") private static void install(ItemStack stack){
        if(failed||!ToolboxData.isBox(stack)||stack.func_77973_b()==ModItems.toolbox)return;
        try{if(registry==null){java.lang.reflect.Field field=MinecraftForgeClient.class.getDeclaredField("customItemRenderers");field.setAccessible(true);registry=(Map<Item,IItemRenderer>)field.get(null);}Item item=stack.func_77973_b();IItemRenderer old=registry.get(item);if(!(old instanceof ToolboxItemRenderer))MinecraftForgeClient.registerItemRenderer(item,new ToolboxItemRenderer(old));}
        catch(ReflectiveOperationException e){failed=true;org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").error("Cannot register toolbox inventory renderer",e);}
    }
    public static void tick(){Minecraft mc=Minecraft.func_71410_x();if(mc.field_71439_g==null)return;for(ItemStack stack:mc.field_71439_g.field_71071_by.field_70462_a)install(stack);if(mc.field_71439_g.field_71070_bA!=null)for(Object object:mc.field_71439_g.field_71070_bA.field_75151_b)install(((net.minecraft.inventory.Slot)object).func_75211_c());}
    public static boolean boxed(ItemStack stack,ItemRenderType type){return type==ItemRenderType.INVENTORY&&ToolboxData.isBox(stack)&&stack.func_77973_b()!=ModItems.toolbox;}
    public boolean handleRenderType(ItemStack stack,ItemRenderType type){return boxed(stack,type)||delegate!=null&&delegate.handleRenderType(stack,type);}
    public boolean shouldUseRenderHelper(ItemRenderType type,ItemStack stack,ItemRendererHelper helper){return !boxed(stack,type)&&delegate!=null&&delegate.shouldUseRenderHelper(type,stack,helper);}
    public void renderItem(ItemRenderType type,ItemStack stack,Object... data){
        if(!boxed(stack,type)){if(delegate!=null)delegate.renderItem(type,stack,data);return;}
        Minecraft mc=Minecraft.func_71410_x();GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{GL11.glColor4f(1,1,1,1);ITEMS.func_82406_b(mc.field_71466_p,mc.func_110434_K(),ToolboxColors.icon(stack),0,0);}finally{GL11.glPopMatrix();GL11.glPopAttrib();}
    }
}
