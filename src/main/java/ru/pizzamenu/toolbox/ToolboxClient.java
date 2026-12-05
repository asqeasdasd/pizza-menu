package ru.pizzamenu.toolbox;

import ru.pizzamenu.Text;
import ru.pizzamenu.network.ServerBridge;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.MouseEvent;
import cpw.mods.fml.common.eventhandler.*;
import org.lwjgl.input.Keyboard;
public final class ToolboxClient {
    public static String identity(ItemStack stack){return stack!=null&&stack.getTagCompound()!=null?stack.getTagCompound().getCompoundTag(ToolboxData.TAG).getString("id"):"";}
    public static void send(int operation,int slot,int target,boolean insert){Minecraft mc=Minecraft.getMinecraft();ItemStack held=mc.thePlayer.getHeldItem();if(ToolboxWire.supported&&ToolboxData.isBox(held))ServerBridge.NET.sendToServer(new ToolboxWire.Request(operation,mc.thePlayer.inventory.currentItem,identity(held),slot,target,insert));}
    @SubscribeEvent public void tooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent e){if(ToolboxData.isBox(e.itemStack))e.toolTip.add(Text.tr("pizzamenu.toolbox.tooltip"));}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public void mouse(MouseEvent e){
        Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null||mc.currentScreen!=null||!ToolboxData.isBox(mc.thePlayer.getHeldItem()))return;
        if(e.button==2){e.setCanceled(true);if(!e.buttonstate)return;if(!ToolboxWire.supported){mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText(Text.tr("pizzamenu.toolbox.server")));return;}if(Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))send(2,0,0,false);else{send(0,0,0,false);mc.displayGuiScreen(new ToolboxScreen());}}
    }
}
