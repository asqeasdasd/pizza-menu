package ru.pizzamenu.toolbox;

import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
/** Read-only inventory chooser. The server alone transfers a clicked stack. */
public final class ToolboxInventoryScreen extends GuiScreen {
    private final ToolboxScreen parent;private final int sector;
    private int left,top,cell,panelWidth,panelHeight,grid,hotbar;
    public ToolboxInventoryScreen(ToolboxScreen parent,int sector){this.parent=parent;this.sector=sector;}
    public void initGui(){cell=Math.max(12,Math.min(22,Math.min((width-36)/9,(height-99)/4)));panelWidth=cell*9+24;panelHeight=cell*4+87;left=(width-panelWidth)/2;top=(height-panelHeight)/2;grid=top+47;hotbar=grid+cell*3+13;}
    private int hit(int x,int y){int col=(x-left-12)/cell;if(x<left+12||x>=left+12+cell*9)return -1;if(y>=grid&&y<grid+cell*3)return 9+(y-grid)/cell*9+col;if(y>=hotbar&&y<hotbar+cell)return col;return -1;}
    private ItemStack item(int slot){return mc.thePlayer.inventory.mainInventory[slot];}
    public void drawScreen(int mx,int my,float partial){
        MenuStyle.overlay(width,height,0xb00c0a07);MenuStyle.panel(left,top,panelWidth,panelHeight);MenuStyle.rect(left+1,top+1,panelWidth-2,22,0xff382b18);
        MenuStyle.centered(Text.tr("pizzamenu.toolbox.choose.title"),left+panelWidth/2,top+8,MenuStyle.TEXT);MenuStyle.centered(MenuStyle.trim(Text.tr("pizzamenu.toolbox.pick"),panelWidth-16),left+panelWidth/2,top+29,0xffcbb383);
        int hovered=hit(mx,my);
        for(int row=0;row<4;row++)for(int col=0;col<9;col++){
            int slot=row==3?col:9+row*9+col,x=left+12+col*cell,y=row==3?hotbar:grid+row*cell;ItemStack stack=item(slot);boolean allowed=stack!=null&&!ToolboxData.isBox(stack),over=hovered==slot;
            MenuStyle.rect(x,y,cell-1,cell-1,over&&allowed?0xffe0bc6a:0xff70552e);MenuStyle.rect(x+1,y+1,cell-3,cell-3,over&&allowed?0xff574327:0xff17140f);MenuStyle.rect(x+2,y+2,cell-5,1,0xff3b3020);
            if(stack!=null){MenuStyle.item(stack,x+(cell-1)/2,y+(cell-1)/2,(cell-5)/16f);if(stack.stackSize>1)MenuStyle.text(Integer.toString(stack.stackSize),x+cell-4-fontRendererObj.getStringWidth(Integer.toString(stack.stackSize)),y+cell-10,MenuStyle.TEXT);if(!allowed)MenuStyle.rect(x+1,y+1,cell-3,cell-3,0x880d0b08);}
        }
        MenuStyle.text(Text.tr("pizzamenu.toolbox.hotbar"),left+13,hotbar-10,0xffb69c69);MenuStyle.centered(Text.tr("pizzamenu.toolbox.choose.back"),left+panelWidth/2,top+panelHeight-12,0xffcbb383);
        if(hovered>=0&&item(hovered)!=null)renderToolTip(item(hovered),mx,my);
    }
    protected void mouseClicked(int x,int y,int button){if(button==1){MenuControls.back(parent);return;}if(button!=0)return;int slot=hit(x,y);if(slot<0||item(slot)==null||ToolboxData.isBox(item(slot)))return;ToolboxClient.send(3,sector,slot,false);MenuControls.back(parent);}
    protected void keyTyped(char c,int key){if(key==Keyboard.KEY_ESCAPE)MenuControls.closeAll();}
    public boolean doesGuiPauseGame(){return false;}
}
