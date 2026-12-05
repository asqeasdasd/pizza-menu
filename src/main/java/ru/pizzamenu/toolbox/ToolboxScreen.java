package ru.pizzamenu.toolbox;

import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;

import ru.pizzamenu.menu.Reorder;
import ru.pizzamenu.menu.Wheel;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.*;
public final class ToolboxScreen extends GuiScreen {
    private Wheel wheel;private final float[] hover=new float[8];private int dragged=-1,hand=-1;private String id="";private long frame;
    public void initGui(){if(hand<0){hand=mc.thePlayer.inventory.currentItem;id=ToolboxClient.identity(held());}}
    private ItemStack held(){return mc.thePlayer==null?null:mc.thePlayer.getHeldItem();}
    public void updateScreen(){ItemStack item=held();String current=ToolboxClient.identity(item);if(!ToolboxData.isBox(item)||hand!=mc.thePlayer.inventory.currentItem||!id.isEmpty()&&!id.equals(current)){MenuControls.back(null);return;}if(!current.isEmpty())id=current;}
    private void layout(){int r=Math.max(30,Math.min(124,Math.min(width/2-12,height/2-35)));wheel=new Wheel(width/2,height/2,r,8);}
    public void drawScreen(int mx,int my,float partial){
        layout();MenuStyle.overlay(width,height,0x990c0b08);ToolboxData data=ToolboxData.read(held());int hit=wheel.hit(mx,my),boundary=wheel.insertion(mx,my);long now=System.nanoTime();float dt=frame==0?1:Math.min(1,(now-frame)/100000000f);frame=now;
        int[] order=dragged<0?new int[]{0,1,2,3,4,5,6,7}:boundary>=0?Reorder.move(new int[]{0,1,2,3,4,5,6,7},dragged,boundary,true):hit>=0?Reorder.move(new int[]{0,1,2,3,4,5,6,7},dragged,hit,false):new int[]{0,1,2,3,4,5,6,7};
        for(int i=0;i<8;i++){hover[i]+=((hit==i?1:0)-hover[i])*dt;ItemStack item=data.shown(held(),order[i]);wheel.sector(i,hover[i],item!=null,data.active==order[i]);MenuStyle.centered(Integer.toString(i+1),wheel.px(i,.43,hover[i]),wheel.py(i,.43,hover[i])-4,MenuStyle.TEXT);if(order[i]==dragged)continue;int x=wheel.px(i,.68,hover[i]),y=wheel.py(i,.68,hover[i]);if(item==null)MenuStyle.lock(x,y,1);else{MenuStyle.item(item,x,y,1.15f);if(item.stackSize>1)MenuStyle.text(Integer.toString(item.stackSize),x+5,y+6,MenuStyle.TEXT);wheel.label(i,item.getDisplayName(),hover[i]);}}
        MenuStyle.centered(MenuStyle.trim(data.name.isEmpty()?Text.tr("item.pizzamenu.toolbox.name"):data.name,wheel.radius*2+20),wheel.x,wheel.y-wheel.radius-22,MenuStyle.TEXT);MenuStyle.centered(Text.tr("pizzamenu.toolbox.hint"),wheel.x,wheel.y+wheel.radius+10,MenuStyle.TEXT);MenuStyle.centered(Text.tr("pizzamenu.toolbox.drag"),wheel.x,wheel.y+wheel.radius+22,MenuStyle.TEXT);
        if(dragged>=0){ItemStack item=data.shown(held(),dragged);MenuStyle.rect(mx-13,my-13,26,26,0xcc352b1e);if(item!=null)MenuStyle.item(item,mx,my,1.2f);else MenuStyle.lock(mx,my,1);}
    }
    protected void mouseClicked(int x,int y,int button){layout();if(button==2&&(Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))){ToolboxClient.send(2,0,0,false);MenuControls.back(null);return;}if(button==1){MenuControls.back(null);return;}int slot=wheel.hit(x,y);if(slot<0)return;if(button==0&&(Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))){dragged=slot;return;}if(button==0)select(slot);else if(button==2){if(ToolboxData.read(held()).shown(held(),slot)==null)mc.displayGuiScreen(new ToolboxInventoryScreen(this,slot));else ToolboxClient.send(4,slot,0,false);}}
    private void select(int slot){if(ToolboxData.read(held()).shown(held(),slot)==null){mc.thePlayer.playSound("random.door_close",.4f,1.6f);return;}ToolboxClient.send(1,slot,0,false);MenuControls.back(null);}
    protected void mouseMovedOrUp(int x,int y,int button){if(button!=0||dragged<0)return;layout();int boundary=wheel.insertion(x,y),target=wheel.hit(x,y);if(boundary>=0||target>=0)ToolboxClient.send(5,dragged,boundary>=0?boundary:target,boundary>=0);dragged=-1;}
    protected void keyTyped(char c,int key){if(key==Keyboard.KEY_ESCAPE){MenuControls.back(null);return;}if(key>=Keyboard.KEY_1&&key<=Keyboard.KEY_8)select(key-Keyboard.KEY_1);}
    public void handleMouseInput(){super.handleMouseInput();int scroll=Mouse.getEventDWheel();if(scroll!=0&&dragged<0)ToolboxClient.send(6,scroll<0?1:-1,0,false);}
    public boolean doesGuiPauseGame(){return false;}
}
