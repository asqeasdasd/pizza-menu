package ru.pizzamenu.anchor;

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
        Class<?>[] renderParameters={TileEntity.class,double.class,double.class,double.class,float.class};
        Method renderMethod;
        try {
            renderMethod=renderer.getClass().getMethod("renderTileEntityAt",renderParameters);
        } catch(NoSuchMethodException ignored) {
            renderMethod=renderer.getClass().getMethod("func_147500_a",renderParameters);
        }
        render=renderMethod;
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
        Minecraft mc=Minecraft.getMinecraft();
        Map<Object,Float> map=(Map<Object,Float>)candidates.get(controller);
        Map<Object,Float> saved=new HashMap<Object,Float>(map);
        Object oldShow=show.get(controller),oldEnabled=enabled.get(controller),oldBlock=onBlock.get(controller),oldSelected=selected.get(controller);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{
            camera.invoke(controller,event);
            map.clear();show.set(controller,true);enabled.set(controller,true);onBlock.set(controller,null);
            Map<Object,AnchorInfo> targets=new LinkedHashMap<Object,AnchorInfo>();
            List<TileEntity> visibleTiles = new ArrayList<>();
            Object heldSource=source.invoke(controller,mc.thePlayer,false);
            int range=heldSource==null?blockRange:((Number)heldSource.getClass().getMethod("getMaxDistanceTravelledSq").invoke(heldSource)).intValue();
            for(AnchorInfo info:allowed){
                TileEntity tile=mc.theWorld.getTileEntity(info.x,info.y,info.z);
                if(!tileClass.isInstance(tile)||!Boolean.TRUE.equals(visible.invoke(tile))||!Boolean.TRUE.equals(canSee.invoke(tile,mc.thePlayer)))continue;
                if(mc.thePlayer.getDistanceSq(info.x+.5,info.y+.5,info.z+.5)>range)continue;
                Object coord=coordinate.newInstance(info.x,info.y,info.z);targets.put(coord,info);map.put(coord,-1f);visibleTiles.add(tile);
            }
            select.invoke(controller,mc.thePlayer);
            Object chosen=selected.get(controller);
            net.minecraft.entity.Entity view=mc.renderViewEntity;
            double x=view.lastTickPosX+(view.posX-view.lastTickPosX)*event.partialTicks;
            double y=view.lastTickPosY+(view.posY-view.lastTickPosY)*event.partialTicks;
            double z=view.lastTickPosZ+(view.posZ-view.lastTickPosZ)*event.partialTicks;
            for(TileEntity tile:visibleTiles){
                render.invoke(renderer,tile,tile.xCoord-x,tile.yCoord-y,tile.zCoord-z,event.partialTicks);
            }
            return targets.get(chosen);
        }finally{
            try {
                map.clear();map.putAll(saved);show.set(controller,oldShow);enabled.set(controller,oldEnabled);
                onBlock.set(controller,oldBlock);selected.set(controller,oldSelected);
            } finally {
                GL11.glPopMatrix();GL11.glPopAttrib();
            }
        }
    }
}
