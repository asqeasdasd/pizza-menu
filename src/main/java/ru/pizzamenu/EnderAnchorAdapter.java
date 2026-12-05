package ru.pizzamenu;

import cpw.mods.fml.common.Loader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import java.util.*;

/** All Ender IO types are discovered lazily; no Ender IO classes appear in signatures. */
public final class EnderAnchorAdapter {
    private static Class<?> tileClass,sourceClass,coordClass;
    private static Object controller,staff;
    public static boolean available(){
        if(!Loader.isModLoaded("EnderIO"))return false;
        try{
            if(tileClass==null){
                Class<?> tiles=Class.forName("crazypants.enderio.teleport.anchor.TileTravelAnchor");
                sourceClass=Class.forName("crazypants.enderio.api.teleport.TravelSource");
                coordClass=Class.forName("com.enderio.core.common.util.BlockCoord");
                controller=Class.forName("crazypants.enderio.teleport.TravelController").getField("instance").get(null);
                staff=sourceClass.getField("STAFF").get(null);tileClass=tiles;
            }return true;
        }catch(ReflectiveOperationException|LinkageError e){return false;}
    }
    public static boolean permitted(String mode,UUID owner,UUID player){return "PUBLIC".equals(mode)||"PRIVATE".equals(mode)&&owner!=null&&owner.equals(player);}
    public static int range()throws ReflectiveOperationException{return ((Number)sourceClass.getMethod("getMaxDistanceTravelled").invoke(staff)).intValue();}
    private static boolean allowed(TileEntity tile,EntityPlayerMP player)throws ReflectiveOperationException{
        if(tile==null||!tileClass.isInstance(tile)||tile.func_145837_r())return false;
        Object access=tileClass.getMethod("getAccessMode").invoke(tile);
        UUID owner=(UUID)tileClass.getMethod("getPlacedBy").invoke(tile);
        return permitted(access instanceof Enum?((Enum)access).name():"",owner,player.func_110124_au())
            &&Boolean.TRUE.equals(tileClass.getMethod("canBlockBeAccessed",EntityPlayer.class).invoke(tile,player));
    }
    private static double distanceSq(EntityPlayerMP player,int x,int y,int z){
        double dx=x+.5-player.field_70165_t,dy=y+1.5-player.field_70163_u,dz=z+.5-player.field_70161_v;return dx*dx+dy*dy+dz*dz;
    }
    public static java.util.List<AnchorInfo> list(EntityPlayerMP player)throws ReflectiveOperationException{
        List<AnchorInfo> result=new ArrayList<AnchorInfo>();int range=range();
        for(TileEntity tile:LoadedTileScan.find(player.func_71121_q().field_73059_b.func_152380_a(),player.field_70165_t,player.field_70161_v,range,tileClass)){
            if(distanceSq(player,tile.field_145851_c,tile.field_145848_d,tile.field_145849_e)>(double)range*range||!allowed(tile,player))continue;
            result.add(info(tile,player.field_71093_bK));if(result.size()>=2048)break;
        }
        Collections.sort(result,(a,b)->Double.compare(distanceSq(player,a.x,a.y,a.z),distanceSq(player,b.x,b.y,b.z)));return result;
    }
    private static AnchorInfo info(TileEntity tile,int dimension)throws ReflectiveOperationException{
        String label=(String)tileClass.getMethod("getLabel").invoke(tile);if(label==null)label="";if(label.length()>48)label=label.substring(0,48);
        ItemStack icon=(ItemStack)tileClass.getMethod("getItemLabel").invoke(tile);
        if(icon==null){net.minecraft.block.Block source=(net.minecraft.block.Block)tileClass.getMethod("getSourceBlock").invoke(tile);
            if(source!=null)icon=new ItemStack(source,1,((Number)tileClass.getMethod("getSourceBlockMetadata").invoke(tile)).intValue());}
        if(icon==null)icon=new ItemStack(tile.func_145838_q());
        String encoded="";
        try{encoded=Base64.getEncoder().encodeToString(CompressedStreamTools.func_74798_a(icon.func_77955_b(new NBTTagCompound())));if(encoded.length()>32768)encoded="";}catch(RuntimeException e){encoded="";}
        return new AnchorInfo(dimension,tile.field_145851_c,tile.field_145848_d,tile.field_145849_e,label,encoded);
    }
    public static AnchorInfo choose(EntityPlayerMP player,AnchorInfo target,boolean teleport)throws ReflectiveOperationException{
        if(!target.valid()||target.dimension!=player.field_71093_bK)throw new IllegalArgumentException("pizzamenu.anchor.wrong.dimension");
        int range=range();if(distanceSq(player,target.x,target.y,target.z)>(double)range*range)throw new IllegalArgumentException("pizzamenu.anchor.out.of.range");
        if(!player.field_70170_p.func_72899_e(target.x,target.y,target.z))throw new IllegalArgumentException("pizzamenu.anchor.missing");
        TileEntity tile=player.field_70170_p.func_147438_o(target.x,target.y,target.z);
        if(!allowed(tile,player))throw new IllegalArgumentException("pizzamenu.anchor.denied");
        Object coord=coordClass.getConstructor(int.class,int.class,int.class).newInstance(target.x,target.y,target.z);
        Object destination=controller.getClass().getMethod("findValidDestination",EntityPlayer.class,sourceClass,coordClass).invoke(controller,player,staff,coord);
        Optional<?> valid=(Optional<?>)destination;if(!valid.isPresent())throw new IllegalArgumentException("pizzamenu.anchor.blocked");
        AnchorInfo selected=info(tile,target.dimension);
        if(teleport){
            if(!player.func_70089_S())throw new IllegalArgumentException("pizzamenu.error.dead");
            Object location=valid.get();int x=coordClass.getField("x").getInt(location),y=coordClass.getField("y").getInt(location),z=coordClass.getField("z").getInt(location);
            boolean moved=Boolean.TRUE.equals(Class.forName("crazypants.enderio.teleport.packet.PacketTravelEvent")
                .getMethod("doServerTeleport",Entity.class,int.class,int.class,int.class,int.class,boolean.class,sourceClass)
                .invoke(null,player,x,y,z,0,false,staff));
            if(!moved)throw new IllegalArgumentException("pizzamenu.anchor.cancelled");
        }
        return selected;
    }
}
