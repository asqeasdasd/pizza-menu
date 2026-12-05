package ru.pizzamenu.network;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.player.PlayerRecord;
import ru.pizzamenu.player.ServerPlayerDirectory;
import ru.pizzamenu.profile.ProfileWire;
import ru.pizzamenu.share.ShareWire;

import ru.pizzamenu.command.CommandText;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import java.util.*;

public final class ServerBridge {
    public static final SimpleNetworkWrapper NET=NetworkRegistry.INSTANCE.newSimpleChannel("pizzamenu");
    public static volatile boolean serverAvailable;
    private static final ServerTasks tasks = new ServerTasks();

    public static void start() { tasks.start(); }

    public static void enqueue(EntityPlayerMP player, Runnable task) {
        tasks.offerRequest(() -> {
            MinecraftServer server = MinecraftServer.getServer();
            if (server != null && server.getConfigurationManager().playerEntityList.contains(player)) task.run();
        });
    }

    public static void enqueue(Runnable task) { tasks.enqueueLocal(task); }

    public static void init(){
        NET.registerMessage(RequestHandler.class,Request.class,0,Side.SERVER);
        NET.registerMessage(RosterHandler.class,Roster.class,1,Side.CLIENT);
        NET.registerMessage(ExecuteHandler.class,Execute.class,2,Side.SERVER);
    }
    public static final class Request implements IMessage {
        public long token;public Request(){}public Request(long token){this.token=token;}
        public void fromBytes(ByteBuf b){token=b.readLong();}public void toBytes(ByteBuf b){b.writeLong(token);}
    }
    public static final class Roster implements IMessage {
        public long token;public List<PlayerRecord> players=new ArrayList<PlayerRecord>();
        public Roster(){}public Roster(long token,List<PlayerRecord> players){this.token=token;this.players=players;}
        public void fromBytes(ByteBuf b){
            token=b.readLong();int n=b.readInt();if(n<0||n>20000)throw new IllegalArgumentException("Invalid roster size");
            for(int i=0;i<n;i++){
                PlayerRecord p=new PlayerRecord(ByteBufUtils.readUTF8String(b),ByteBufUtils.readUTF8String(b));if(p.valid())players.add(p);
            }
        }
        public void toBytes(ByteBuf b){b.writeLong(token);b.writeInt(players.size());for(PlayerRecord p:players){ByteBufUtils.writeUTF8String(b,p.uuid);ByteBufUtils.writeUTF8String(b,p.name);}}
    }
    public static final class Execute implements IMessage {
        public String command="";public Execute(){}public Execute(String command){this.command=command;}
        public void fromBytes(ByteBuf b){command=ByteBufUtils.readUTF8String(b);if(command.length()>CommandText.MAX)throw new IllegalArgumentException("Command too long");}
        public void toBytes(ByteBuf b){ByteBufUtils.writeUTF8String(b,command);}
    }
    public static final class RequestHandler implements IMessageHandler<Request,Roster>{
        public Roster onMessage(Request message,MessageContext context){return new Roster(message.token,ServerPlayerDirectory.snapshot());}
    }
    public static final class RosterHandler implements IMessageHandler<Roster,IMessage>{
        public IMessage onMessage(Roster message,MessageContext context){PizzaMenuMod.proxy.roster(message.token,message.players);return null;}
    }
    public static final class ExecuteHandler implements IMessageHandler<Execute,IMessage>{
        public IMessage onMessage(Execute message,MessageContext context){
            if(!CommandText.valid(message.command))return null;
            final EntityPlayerMP player=context.getServerHandler().playerEntity;
            final java.util.List<String> commands=CommandText.commands(message.command);
            enqueue(player, () -> {
                if (player.worldObj != null)
                    for (String command : commands) MinecraftServer.getServer().getCommandManager().executeCommand(player, command);
            });
            return null;
        }
    }
    @SubscribeEvent public void tick(TickEvent.ServerTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        ProfileWire.maintain();ShareWire.maintain();
        tasks.drainTick();
    }
    public static void clear(){tasks.stop();}
}
