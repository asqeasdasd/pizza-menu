package ru.pizzamenu.trash;

import ru.pizzamenu.PizzaMenuMod;
import ru.pizzamenu.network.ServerBridge;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.*;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

public final class TrashWire implements IGuiHandler {
    public static volatile boolean supported;
    public static void init() {
        ServerBridge.NET.registerMessage(Handler.class, Open.class, 16, Side.SERVER);
        NetworkRegistry.INSTANCE.registerGuiHandler(PizzaMenuMod.instance, new TrashWire());
    }
    public static class Open implements IMessage {
        public void fromBytes(ByteBuf buffer) {}
        public void toBytes(ByteBuf buffer) {}
    }
    public static class Handler implements IMessageHandler<Open, IMessage> {
        public IMessage onMessage(Open message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerBridge.enqueue(player, () -> {
                if (player.isEntityAlive() && !(player.openContainer instanceof TrashContainer))
                    player.openGui(PizzaMenuMod.instance, 0, player.worldObj, 0, 0, 0);
            });
            return null;
        }
    }
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == 0 ? new TrashContainer(player) : null;
    }
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == 0 ? PizzaMenuMod.proxy.trash(player) : null;
    }
}
