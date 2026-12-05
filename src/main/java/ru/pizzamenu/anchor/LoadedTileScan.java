package ru.pizzamenu.anchor;

import net.minecraft.world.chunk.Chunk;
import net.minecraft.tileentity.TileEntity;
import java.util.*;

/** Chunk maps contain non-ticking tile entities, unlike the world's update list. */
public final class LoadedTileScan {
    public static List<TileEntity> find(List<?> loaded,double x,double z,int range,Class<?> wanted){
        List<TileEntity> result=new ArrayList<TileEntity>();
        for(Object value:new ArrayList<Object>(loaded)){
            if(!(value instanceof Chunk))continue;Chunk chunk=(Chunk)value;
            double minX=chunk.xPosition*16.0,minZ=chunk.zPosition*16.0;
            double dx=x-Math.max(minX,Math.min(x,minX+16)),dz=z-Math.max(minZ,Math.min(z,minZ+16));
            if(dx*dx+dz*dz>(double)range*range)continue;
            for(Object tile:new ArrayList<Object>(chunk.chunkTileEntityMap.values()))if(wanted.isInstance(tile))result.add((TileEntity)tile);
        }
        return result;
    }
}
