package ru.pizzamenu.dimension;

import ru.pizzamenu.dimension.TeleportRequest;

import net.minecraft.command.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.*;
import net.minecraftforge.common.DimensionManager;
import net.minecraft.util.ChatComponentText;
import java.lang.reflect.*;
import java.util.List;

/** Registered on both dedicated and integrated servers. Requires normal operator privileges. */
public final class TeleportDimensionCommand extends CommandBase {
    @Override public int compareTo(Object other) { return getCommandName().compareTo(((ICommand)other).getCommandName()); }
    @Override public String getCommandName() { return "tpd"; }
    @Override public String getCommandUsage(ICommandSender sender) { return "pizzamenu.command.usage"; }
    @Override public int getRequiredPermissionLevel() { return 2; }
    @Override public boolean isUsernameIndex(String[] args,int index) { return index==0; }
    @Override public List addTabCompletionOptions(ICommandSender sender,String[] args) {
        return args.length==1?getListOfStringsMatchingLastWord(args,MinecraftServer.getServer().getConfigurationManager().getAllUsernames()):null;
    }
    @Override public void processCommand(ICommandSender sender,String[] args) {
        if(args.length!=5 && args.length!=7) throw new WrongUsageException(getCommandUsage(sender));
        EntityPlayerMP player=getPlayer(sender,args[0]);
        final TeleportRequest request;
        try { request=TeleportRequest.parse(args,player.rotationYaw,player.rotationPitch); }
        catch(IllegalArgumentException e) { throw new CommandException(e.getMessage()); }
        if(!player.isEntityAlive()) throw new CommandException("pizzamenu.error.dead");
        if(!DimensionManager.isDimensionRegistered(request.dimension)) throw new CommandException("pizzamenu.error.dimension",request.dimension);
        WorldServer destination=DimensionManager.getWorld(request.dimension);
        if(destination==null) {
            try { DimensionManager.initDimension(request.dimension); destination=DimensionManager.getWorld(request.dimension); }
            catch(RuntimeException e) { throw new CommandException("pizzamenu.error.dimension.load",request.dimension); }
        }
        if(destination==null) throw new CommandException("pizzamenu.error.dimension.load",request.dimension);
        destination.getChunkFromChunkCoords(((int)Math.floor(request.x))>>4,((int)Math.floor(request.z))>>4);
        if(player.dimension!=request.dimension) {
            player.mountEntity(null);
            int oldDimension=player.dimension;
            try {
                MinecraftServer.getServer().getConfigurationManager().transferPlayerToDimension(
                        player, request.dimension, new DirectTeleporter(destination,request));
            } catch (RuntimeException e) {
                org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").error("Dimension transfer failed",e);
                throw new CommandException("pizzamenu.error.transfer");
            }
            // Vanilla's transfer path skips the destination spawn when leaving the End.
            if(oldDimension==1) {
                player.setLocationAndAngles(request.x,request.y,request.z,request.yaw,request.pitch);
                destination.spawnEntityInWorld(player); destination.updateEntityWithOptionalForce(player,false);
            }
        } else player.mountEntity(null);
        player.motionX=0; player.motionY=0; player.motionZ=0; player.fallDistance=0;
        player.playerNetServerHandler.setPlayerLocation(request.x,request.y,request.z,request.yaw,request.pitch);
        effects(destination,player.posX,player.posY,player.posZ);
    }
    private static void effects(WorldServer world,double x,double y,double z) {
        world.playSoundEffect(x,y,z,"mob.endermen.portal",.65f,1f);
        MinecraftServer.getServer().getConfigurationManager().sendToAllNear(x,y,z,48,world.provider.dimensionId,
                new net.minecraft.network.play.server.S2APacketParticles("portal",(float)x,(float)(y+.8),(float)z,.6f,.9f,.6f,.35f,80));
    }
    private static final class DirectTeleporter extends Teleporter {
        private final TeleportRequest request;
        DirectTeleporter(WorldServer world,TeleportRequest request) { super(world); this.request=request; }
        @Override public void placeInPortal(Entity entity,double x,double y,double z,float yaw) {
            entity.setLocationAndAngles(request.x,request.y,request.z,request.yaw,request.pitch);
        }
        @Override public boolean placeInExistingPortal(Entity entity,double x,double y,double z,float yaw) { placeInPortal(entity,x,y,z,yaw); return true; }
        @Override public boolean makePortal(Entity entity) { return false; }
    }
}
