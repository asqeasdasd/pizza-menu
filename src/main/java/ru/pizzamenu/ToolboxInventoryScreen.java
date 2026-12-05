package ru.pizzamenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
/** Read-only inventory chooser. The server alone transfers a clicked stack. */
public final class ToolboxInventoryScreen extends GuiScreen {
    private final ToolboxScreen parent;private final int sector;
    private int left,top,cell,width,height,grid,hotbar;
    public ToolboxInventoryScreen(ToolboxScreen parent,int sector){this.parent=parent;this.sector=sector;}
    public void func_73866_w_(){cell=Math.max(12,Math.min(22,Math.min((field_146294_l-36)/9,(field_146295_m-99)/4)));width=cell*9+24;height=cell*4+87;left=(field_146294_l-width)/2;top=(field_146295_m-height)/2;grid=top+47;hotbar=grid+cell*3+13;}
    private int hit(int x,int y){int col=(x-left-12)/cell;if(x<left+12||x>=left+12+cell*9)return -1;if(y>=grid&&y<grid+cell*3)return 9+(y-grid)/cell*9+col;if(y>=hotbar&&y<hotbar+cell)return col;return -1;}
    private ItemStack item(int slot){return field_146297_k.field_71439_g.field_71071_by.field_70462_a[slot];}
    public void func_73863_a(int mx,int my,float partial){
        MenuStyle.overlay(field_146294_l,field_146295_m,0xb00c0a07);MenuStyle.panel(left,top,width,height);MenuStyle.rect(left+1,top+1,width-2,22,0xff382b18);
        MenuStyle.centered(Text.tr("pizzamenu.toolbox.choose.title"),left+width/2,top+8,MenuStyle.TEXT);MenuStyle.centered(MenuStyle.trim(Text.tr("pizzamenu.toolbox.pick"),width-16),left+width/2,top+29,0xffcbb383);
        int hovered=hit(mx,my);
        for(int row=0;row<4;row++)for(int col=0;col<9;col++){
            int slot=row==3?col:9+row*9+col,x=left+12+col*cell,y=row==3?hotbar:grid+row*cell;ItemStack stack=item(slot);boolean allowed=stack!=null&&!ToolboxData.isBox(stack),over=hovered==slot;
            MenuStyle.rect(x,y,cell-1,cell-1,over&&allowed?0xffe0bc6a:0xff70552e);MenuStyle.rect(x+1,y+1,cell-3,cell-3,over&&allowed?0xff574327:0xff17140f);MenuStyle.rect(x+2,y+2,cell-5,1,0xff3b3020);
            if(stack!=null){MenuStyle.item(stack,x+(cell-1)/2,y+(cell-1)/2,(cell-5)/16f);if(stack.field_77994_a>1)MenuStyle.text(Integer.toString(stack.field_77994_a),x+cell-4-field_146289_q.func_78256_a(Integer.toString(stack.field_77994_a)),y+cell-10,MenuStyle.TEXT);if(!allowed)MenuStyle.rect(x+1,y+1,cell-3,cell-3,0x880d0b08);}
        }
        MenuStyle.text(Text.tr("pizzamenu.toolbox.hotbar"),left+13,hotbar-10,0xffb69c69);MenuStyle.centered(Text.tr("pizzamenu.toolbox.choose.back"),left+width/2,top+height-12,0xffcbb383);
        if(hovered>=0&&item(hovered)!=null)func_146285_a(item(hovered),mx,my);
    }
    protected void func_73864_a(int x,int y,int button){if(button==1){MenuControls.back(parent);return;}if(button!=0)return;int slot=hit(x,y);if(slot<0||item(slot)==null||ToolboxData.isBox(item(slot)))return;ToolboxClient.send(3,sector,slot,false);MenuControls.back(parent);}
    protected void func_73869_a(char c,int key){if(key==Keyboard.KEY_ESCAPE)MenuControls.closeAll();}
    public boolean func_73868_f(){return false;}
}
