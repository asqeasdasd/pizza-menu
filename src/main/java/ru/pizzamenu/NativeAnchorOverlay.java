package ru.pizzamenu;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

/** Optional client bridge: use Ender IO's world renderer and target selection verbatim. */
final class NativeAnchorOverlay {
    private Object controller,renderer;
    private Class<?> tileClass;
    private Constructor<?> coordinate;
    private Method camera,select,render,visible,canSee,source;
    private Field show,enabled,onBlock,selected,candidates;
    private int blockRange;

    NativeAnchorOverlay() throws ReflectiveOperationException {
        Class<?> type=Class.forName("crazypants.enderio.teleport.TravelController");
        Class<?> coord=Class.forName("com.enderio.core.common.util.BlockCoord");
        Class<?> access=Class.forName("crazypants.enderio.api.teleport.ITravelAccessable");
        tileClass=Class.forName("crazypants.enderio.teleport.anchor.TileTravelAnchor");
        controller=type.getField("instance").get(null);
        renderer=Class.forName("crazypants.enderio.teleport.anchor.TravelEntitySpecialRenderer").getConstructor().newInstance();
        coordinate=coord.getConstructor(int.class,int.class,int.class);
        camera=type.getMethod("onRender",RenderWorldLastEvent.class);
        select=type.getDeclaredMethod("updateSelectedTarget",EntityPlayer.class);select.setAccessible(true);
        render=renderer.getClass().getMethod("func_147500_a",TileEntity.class,double.class,double.class,double.class,float.class);
        visible=access.getMethod("isVisible");canSee=access.getMethod("canSeeBlock",EntityPlayer.class);
        source=type.getMethod("getTravelItemTravelSource",EntityPlayer.class,boolean.class);
        Class<?> travelSource=Class.forName("crazypants.enderio.api.teleport.TravelSource");
        blockRange=((Number)travelSource.getMethod("getMaxDistanceTravelledSq").invoke(travelSource.getField("BLOCK").get(null))).intValue();
        show=field(type,"showTargets");enabled=field(type,"selectionEnabled");onBlock=field(type,"onBlockCoord");
        selected=field(type,"selectedCoord");candidates=field(type,"candidates");
    }
    private static Field field(Class<?> type,String name)throws ReflectiveOperationException{
        Field field=type.getDeclaredField(name);field.setAccessible(true);return field;
    }

    @SuppressWarnings("unchecked")
    AnchorInfo render(RenderWorldLastEvent event,List<AnchorInfo> allowed)throws ReflectiveOperationException{
        Minecraft mc=Minecraft.func_71410_x();
        Map<Object,Float> map=(Map<Object,Float>)candidates.get(controller);
        Map<Object,Float> saved=new HashMap<Object,Float>(map);
        Object oldShow=show.get(controller),oldEnabled=enabled.get(controller),oldBlock=onBlock.get(controller),oldSelected=selected.get(controller);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{
            camera.invoke(controller,event);
            map.clear();show.set(controller,true);enabled.set(controller,true);onBlock.set(controller,null);
            Map<Object,AnchorInfo> targets=new LinkedHashMap<Object,AnchorInfo>();
            Object heldSource=source.invoke(controller,mc.field_71439_g,false);
            int range=heldSource==null?blockRange:((Number)heldSource.getClass().getMethod("getMaxDistanceTravelledSq").invoke(heldSource)).intValue();
            for(AnchorInfo info:allowed){
                TileEntity tile=mc.field_71441_e.func_147438_o(info.x,info.y,info.z);
                if(!tileClass.isInstance(tile)||!Boolean.TRUE.equals(visible.invoke(tile))||!Boolean.TRUE.equals(canSee.invoke(tile,mc.field_71439_g)))continue;
                if(mc.field_71439_g.func_70092_e(info.x+.5,info.y+.5,info.z+.5)>range)continue;
                Object coord=coordinate.newInstance(info.x,info.y,info.z);targets.put(coord,info);map.put(coord,-1f);
            }
            select.invoke(controller,mc.field_71439_g);
            Object chosen=selected.get(controller);
            net.minecraft.entity.Entity view=mc.field_71451_h;
            double x=view.field_70142_S+(view.field_70165_t-view.field_70142_S)*event.partialTicks;
            double y=view.field_70137_T+(view.field_70163_u-view.field_70137_T)*event.partialTicks;
            double z=view.field_70136_U+(view.field_70161_v-view.field_70136_U)*event.partialTicks;
            for(AnchorInfo info:targets.values()){
                TileEntity tile=mc.field_71441_e.func_147438_o(info.x,info.y,info.z);
                render.invoke(renderer,tile,info.x-x,info.y-y,info.z-z,event.partialTicks);
            }
            return targets.get(chosen);
        }finally{
            map.clear();map.putAll(saved);show.set(controller,oldShow);enabled.set(controller,oldEnabled);
            onBlock.set(controller,oldBlock);selected.set(controller,oldSelected);
            GL11.glPopMatrix();GL11.glPopAttrib();
        }
    }
}
