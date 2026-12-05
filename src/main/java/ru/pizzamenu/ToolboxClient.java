package ru.pizzamenu;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.MouseEvent;
import cpw.mods.fml.common.eventhandler.*;
import org.lwjgl.input.Keyboard;
public final class ToolboxClient {
    public static String identity(ItemStack stack){return stack!=null&&stack.func_77978_p()!=null?stack.func_77978_p().func_74775_l(ToolboxData.TAG).func_74779_i("id"):"";}
    public static void send(int operation,int slot,int target,boolean insert){Minecraft mc=Minecraft.func_71410_x();ItemStack held=mc.field_71439_g.func_70694_bm();if(ToolboxWire.supported&&ToolboxData.isBox(held))ServerBridge.NET.sendToServer(new ToolboxWire.Request(operation,mc.field_71439_g.field_71071_by.field_70461_c,identity(held),slot,target,insert));}
    @SubscribeEvent public void tooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent e){if(ToolboxData.isBox(e.itemStack))e.toolTip.add(Text.tr("pizzamenu.toolbox.tooltip"));}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public void mouse(MouseEvent e){
        Minecraft mc=Minecraft.func_71410_x();if(mc.field_71439_g==null||mc.field_71462_r!=null||!ToolboxData.isBox(mc.field_71439_g.func_70694_bm()))return;
        if(e.button==2){e.setCanceled(true);if(!e.buttonstate)return;if(!ToolboxWire.supported){mc.field_71439_g.func_145747_a(new net.minecraft.util.ChatComponentText(Text.tr("pizzamenu.toolbox.server")));return;}if(Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))send(2,0,0,false);else{send(0,0,0,false);mc.func_147108_a(new ToolboxScreen());}}
    }
}
