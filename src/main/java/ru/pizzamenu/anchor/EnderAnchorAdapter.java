package ru.pizzamenu.anchor;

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
    private static java.lang.reflect.Method accessMode, placedBy, canAccess, labelFor, itemLabel, sourceBlock, sourceMeta, maxDistance;
    public static boolean available(){
        if(!Loader.isModLoaded("EnderIO"))return false;
        try{
            if(tileClass==null){
                Class<?> tiles=Class.forName("crazypants.enderio.teleport.anchor.TileTravelAnchor");
                sourceClass=Class.forName("crazypants.enderio.api.teleport.TravelSource");
                coordClass=Class.forName("com.enderio.core.common.util.BlockCoord");
                controller=Class.forName("crazypants.enderio.teleport.TravelController").getField("instance").get(null);
                staff=sourceClass.getField("STAFF").get(null);
                accessMode=tiles.getMethod("getAccessMode");
                placedBy=tiles.getMethod("getPlacedBy");
                canAccess=tiles.getMethod("canBlockBeAccessed",EntityPlayer.class);
                labelFor=tiles.getMethod("getLabel");
                itemLabel=tiles.getMethod("getItemLabel");
                sourceBlock=tiles.getMethod("getSourceBlock");
                sourceMeta=tiles.getMethod("getSourceBlockMetadata");
                maxDistance=sourceClass.getMethod("getMaxDistanceTravelled");
                tileClass=tiles;
            }return true;
        }catch(ReflectiveOperationException|LinkageError e){return false;}
    }
    public static boolean permitted(String mode,UUID owner,UUID player){return "PUBLIC".equals(mode)||"PRIVATE".equals(mode)&&owner!=null&&owner.equals(player);}
    public static int range()throws ReflectiveOperationException{return ((Number)maxDistance.invoke(staff)).intValue();}
    private static boolean allowed(TileEntity tile,EntityPlayerMP player)throws ReflectiveOperationException{
        if(tile==null||!tileClass.isInstance(tile)||tile.isInvalid())return false;
        Object access=accessMode.invoke(tile);
        UUID owner=(UUID)placedBy.invoke(tile);
        return permitted(access instanceof Enum?((Enum)access).name():"",owner,player.getUniqueID())
            &&Boolean.TRUE.equals(canAccess.invoke(tile,player));
    }
    private static double distanceSq(EntityPlayerMP player,int x,int y,int z){
        double dx=x+.5-player.posX,dy=y+1.5-player.posY,dz=z+.5-player.posZ;return dx*dx+dy*dy+dz*dz;
    }
    public static java.util.List<AnchorInfo> list(EntityPlayerMP player)throws ReflectiveOperationException{
        List<AnchorInfo> result=new ArrayList<AnchorInfo>();int range=range();
        for(TileEntity tile:LoadedTileScan.find(player.getServerForPlayer().theChunkProviderServer.func_152380_a(),player.posX,player.posZ,range,tileClass)){
            if(distanceSq(player,tile.xCoord,tile.yCoord,tile.zCoord)>(double)range*range||!allowed(tile,player))continue;
            result.add(info(tile,player.dimension));if(result.size()>=2048)break;
        }
        Collections.sort(result,(a,b)->Double.compare(distanceSq(player,a.x,a.y,a.z),distanceSq(player,b.x,b.y,b.z)));return result;
    }
    private static AnchorInfo info(TileEntity tile,int dimension)throws ReflectiveOperationException{
        String label=(String)labelFor.invoke(tile);if(label==null)label="";if(label.length()>48)label=label.substring(0,48);
        ItemStack icon=(ItemStack)itemLabel.invoke(tile);
        if(icon==null){net.minecraft.block.Block source=(net.minecraft.block.Block)sourceBlock.invoke(tile);
            if(source!=null)icon=new ItemStack(source,1,((Number)sourceMeta.invoke(tile)).intValue());}
        if(icon==null)icon=new ItemStack(tile.getBlockType());
        String encoded="";
        try{encoded=Base64.getEncoder().encodeToString(CompressedStreamTools.compress(icon.writeToNBT(new NBTTagCompound())));if(encoded.length()>32768)encoded="";}catch(java.io.IOException | RuntimeException e){encoded="";}
        return new AnchorInfo(dimension,tile.xCoord,tile.yCoord,tile.zCoord,label,encoded);
    }
    public static AnchorInfo choose(EntityPlayerMP player,AnchorInfo target,boolean teleport)throws ReflectiveOperationException{
        if(!target.valid()||target.dimension!=player.dimension)throw new IllegalArgumentException("pizzamenu.anchor.wrong.dimension");
        int range=range();if(distanceSq(player,target.x,target.y,target.z)>(double)range*range)throw new IllegalArgumentException("pizzamenu.anchor.out.of.range");
        if(!player.worldObj.blockExists(target.x,target.y,target.z))throw new IllegalArgumentException("pizzamenu.anchor.missing");
        TileEntity tile=player.worldObj.getTileEntity(target.x,target.y,target.z);
        if(!allowed(tile,player))throw new IllegalArgumentException("pizzamenu.anchor.denied");
        Object coord=coordClass.getConstructor(int.class,int.class,int.class).newInstance(target.x,target.y,target.z);
        Object destination=controller.getClass().getMethod("findValidDestination",EntityPlayer.class,sourceClass,coordClass).invoke(controller,player,staff,coord);
        Optional<?> valid=(Optional<?>)destination;if(!valid.isPresent())throw new IllegalArgumentException("pizzamenu.anchor.blocked");
        AnchorInfo selected=info(tile,target.dimension);
        if(teleport){
            if(!player.isEntityAlive())throw new IllegalArgumentException("pizzamenu.error.dead");
            Object location=valid.get();int x=coordClass.getField("x").getInt(location),y=coordClass.getField("y").getInt(location),z=coordClass.getField("z").getInt(location);
            boolean moved=Boolean.TRUE.equals(Class.forName("crazypants.enderio.teleport.packet.PacketTravelEvent")
                .getMethod("doServerTeleport",Entity.class,int.class,int.class,int.class,int.class,boolean.class,sourceClass)
                .invoke(null,player,x,y,z,0,false,staff));
            if(!moved)throw new IllegalArgumentException("pizzamenu.anchor.cancelled");
        }
        return selected;
    }
}
