package ru.pizzamenu;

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
    @Override public int compareTo(Object other) { return func_71517_b().compareTo(((ICommand)other).func_71517_b()); }
    @Override public String func_71517_b() { return "tpd"; }
    @Override public String func_71518_a(ICommandSender sender) { return "pizzamenu.command.usage"; }
    @Override public int func_82362_a() { return 2; }
    @Override public boolean func_82358_a(String[] args,int index) { return index==0; }
    @Override public List func_71516_a(ICommandSender sender,String[] args) {
        return args.length==1?func_71530_a(args,MinecraftServer.func_71276_C().func_71203_ab().func_72369_d()):null;
    }
    @Override public void func_71515_b(ICommandSender sender,String[] args) {
        if(args.length!=5 && args.length!=7) throw new WrongUsageException(func_71518_a(sender));
        EntityPlayerMP player=func_82359_c(sender,args[0]);
        final TeleportRequest request;
        try { request=TeleportRequest.parse(args,player.field_70177_z,player.field_70125_A); }
        catch(IllegalArgumentException e) { throw new CommandException(e.getMessage()); }
        if(!player.func_70089_S()) throw new CommandException("pizzamenu.error.dead");
        if(!DimensionManager.isDimensionRegistered(request.dimension)) throw new CommandException("pizzamenu.error.dimension",request.dimension);
        WorldServer destination=DimensionManager.getWorld(request.dimension);
        if(destination==null) {
            try { DimensionManager.initDimension(request.dimension); destination=DimensionManager.getWorld(request.dimension); }
            catch(RuntimeException e) { throw new CommandException("pizzamenu.error.dimension.load",request.dimension); }
        }
        if(destination==null) throw new CommandException("pizzamenu.error.dimension.load",request.dimension);
        destination.func_72964_e(((int)Math.floor(request.x))>>4,((int)Math.floor(request.z))>>4);
        if(player.field_71093_bK!=request.dimension) {
            // This overload is supplied by Forge's runtime patches, absent from the vanilla compile jar.
            Object manager=MinecraftServer.func_71276_C().func_71203_ab();
            final Method transfer;
            try { transfer=manager.getClass().getMethod("transferPlayerToDimension",EntityPlayerMP.class,int.class,Teleporter.class); }
            catch(NoSuchMethodException e) { throw new CommandException("pizzamenu.error.forge"); }
            player.func_70078_a(null);
            int oldDimension=player.field_71093_bK;
            try { transfer.invoke(manager,player,request.dimension,new DirectTeleporter(destination,request)); }
            catch(ReflectiveOperationException e) {
                org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").error("Dimension transfer failed",e);
                throw new CommandException("pizzamenu.error.transfer");
            }
            // Vanilla's transfer path skips the destination spawn when leaving the End.
            if(oldDimension==1) {
                player.func_70012_b(request.x,request.y,request.z,request.yaw,request.pitch);
                destination.func_72838_d(player); destination.func_72866_a(player,false);
            }
        } else player.func_70078_a(null);
        player.field_70159_w=0; player.field_70181_x=0; player.field_70179_y=0; player.field_70143_R=0;
        player.field_71135_a.func_147364_a(request.x,request.y,request.z,request.yaw,request.pitch);
        effects(destination,player.field_70165_t,player.field_70163_u,player.field_70161_v);
    }
    private static void effects(WorldServer world,double x,double y,double z) {
        world.func_72908_a(x,y,z,"mob.endermen.portal",.65f,1f);
        MinecraftServer.func_71276_C().func_71203_ab().func_148541_a(x,y,z,48,world.field_73011_w.field_76574_g,
                new net.minecraft.network.play.server.S2APacketParticles("portal",(float)x,(float)(y+.8),(float)z,.6f,.9f,.6f,.35f,80));
    }
    private static final class DirectTeleporter extends Teleporter {
        private final TeleportRequest request;
        DirectTeleporter(WorldServer world,TeleportRequest request) { super(world); this.request=request; }
        @Override public void func_77185_a(Entity entity,double x,double y,double z,float yaw) {
            entity.func_70012_b(request.x,request.y,request.z,request.yaw,request.pitch);
        }
        @Override public boolean func_77184_b(Entity entity,double x,double y,double z,float yaw) { func_77185_a(entity,x,y,z,yaw); return true; }
        @Override public boolean func_85188_a(Entity entity) { return false; }
    }
}
