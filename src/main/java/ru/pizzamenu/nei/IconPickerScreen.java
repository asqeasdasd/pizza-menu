package ru.pizzamenu.nei;

import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;
import ru.pizzamenu.player.ClientPlayerDirectory;
import ru.pizzamenu.player.PlayerHeads;
import ru.pizzamenu.player.PlayerRecord;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.inventory.Container;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** A client-only container lets NEI supply its real item list and search bar. */
public class IconPickerScreen extends GuiContainer {
    private final GuiScreen parent;
    private String error="";private int scroll;
    private net.minecraft.client.gui.GuiTextField playerSearch;
    public IconPickerScreen(GuiScreen parent) {
        super(new Container() { @Override public boolean canInteractWith(EntityPlayer p) { return true; } });
        this.parent=parent; xSize=210; ySize=174;
    }
    @Override protected void drawGuiContainerBackgroundLayer(float partial,int mx,int my) {
        MenuStyle.panel(guiLeft,guiTop,xSize,ySize);
        MenuStyle.centered(Text.tr("pizzamenu.icon.title"),guiLeft+105,guiTop+10,MenuStyle.TEXT);
        MenuStyle.centered(Text.tr("pizzamenu.icon.nei.click"),guiLeft+105,guiTop+27,MenuStyle.TEXT);
        MenuStyle.text(Text.tr("pizzamenu.head.choose"),guiLeft+10,guiTop+46,MenuStyle.TEXT);playerSearch.drawTextBox();
        java.util.List<PlayerRecord> list=filtered();scroll=Math.max(0,Math.min(scroll,Math.max(0,list.size()-4)));
        for(int i=0;i<Math.min(4,list.size()-scroll);i++){
            int yy=guiTop+84+i*17;if(MenuStyle.inside(mx,my,guiLeft+8,yy-1,194,17))MenuStyle.rect(guiLeft+8,yy-1,194,17,0xff5b4729);
            PlayerHeads.draw(list.get(i+scroll),guiLeft+11,yy);MenuStyle.text(list.get(i+scroll).name,guiLeft+29,yy+2,MenuStyle.TEXT);
        }
        MenuStyle.centered(error.isEmpty()?Text.tr("pizzamenu.back"):MenuStyle.trim(error,190),guiLeft+105,guiTop+160,0xffc6ac74);
    }
    @Override public void initGui(){super.initGui();NeiBridge.install();playerSearch=new net.minecraft.client.gui.GuiTextField(fontRendererObj,guiLeft+10,guiTop+60,190,18);playerSearch.setMaxStringLength(16);ClientPlayerDirectory.request();}
    private java.util.List<PlayerRecord> lastRoster;
    private java.util.List<PlayerRecord> matchingPlayers;
    private String lastFilter;

    private java.util.List<PlayerRecord> filtered() {
        java.util.List<PlayerRecord> roster = ClientPlayerDirectory.players();
        String filter = playerSearch == null ? "" : playerSearch.getText().toLowerCase(java.util.Locale.ROOT);
        if (lastRoster != roster || !filter.equals(lastFilter)) {
            matchingPlayers = new java.util.ArrayList<>();
            for (PlayerRecord player : roster) {
                if (player.name.toLowerCase(java.util.Locale.ROOT).contains(filter)) matchingPlayers.add(player);
            }
            lastRoster = roster;
            lastFilter = filter;
        }
        return matchingPlayers;
    }
    private void head(PlayerRecord player){if(NeiBridge.alt())return;((IconReceiver)parent).icon(PlayerHeads.stack(player));finish();}
    public boolean headClick(int x,int y){
        if(NeiBridge.alt())return false;playerSearch.mouseClicked(x,y,0);
        if(MenuStyle.inside(x,y,guiLeft+10,guiTop+60,190,18)){NeiBridge.clearFocus();playerSearch.setFocused(true);return true;}
        java.util.List<PlayerRecord> list=filtered();scroll=Math.max(0,Math.min(scroll,Math.max(0,list.size()-4)));if(MenuStyle.inside(x,y,guiLeft+8,guiTop+83,194,68)){int row=(y-guiTop-83)/17;if(row<Math.min(4,list.size()-scroll))head(list.get(row+scroll));return true;}return false;
    }
    public boolean headKey(char c,int key){if(playerSearch==null||!playerSearch.isFocused())return false;if(key==Keyboard.KEY_RETURN){java.util.List<PlayerRecord> list=filtered();scroll=Math.max(0,Math.min(scroll,Math.max(0,list.size()-4)));if(!list.isEmpty())head(list.get(0));return true;}playerSearch.textboxKeyTyped(c,key);return true;}
    @Override public void updateScreen(){super.updateScreen();if(playerSearch!=null)playerSearch.updateCursorCounter();}
    public boolean choose(int x,int y){
        if(NeiBridge.alt())return false;
        try{ItemStack item=NeiBridge.underMouse(this,x,y);if(item==null)return false;
            ((IconReceiver)parent).icon(item.copy());finish();return true;
        }catch(ReflectiveOperationException e){error=Text.tr("pizzamenu.icon.api.error");return false;}
    }
    public void finish(){NeiBridge.clearFocus();MenuControls.back(parent);Keyboard.enableRepeatEvents(true);}
    public boolean rightClick(int x,int y){
        if(NeiBridge.clearSearch(x,y)){
            if(playerSearch!=null)playerSearch.setFocused(false);
            return true;
        }
        if(playerSearch!=null&&MenuStyle.inside(x,y,guiLeft+10,guiTop+60,190,18)){
            playerSearch.setText("");playerSearch.setFocused(true);scroll=0;NeiBridge.clearFocus();return true;
        }
        finish();return true;
    }
    @Override public void handleMouseInput(){
        if(Mouse.getEventButtonState()&&Mouse.getEventButton()==1){
            int x=Mouse.getEventX()*width/mc.displayWidth,y=height-Mouse.getEventY()*height/mc.displayHeight-1;
            rightClick(x,y);return;
        }
        if(Mouse.getEventButtonState()&&Mouse.getEventButton()==0&&!NeiBridge.alt()){
            int x=Mouse.getEventX()*width/mc.displayWidth,y=height-Mouse.getEventY()*height/mc.displayHeight-1;
            if(headClick(x,y)||choose(x,y))return;
        }
        if(Mouse.getEventDWheel()!=0){int x=Mouse.getEventX()*width/mc.displayWidth,y=height-Mouse.getEventY()*height/mc.displayHeight-1;if(MenuStyle.inside(x,y,guiLeft,guiTop,210,174)){scroll=Math.max(0,Math.min(Math.max(0,filtered().size()-4),scroll+(Mouse.getEventDWheel()<0?1:-1)));return;}}
        super.handleMouseInput();
    }
    @Override protected void keyTyped(char c,int key) {
        if(key==Keyboard.KEY_ESCAPE)finish();
        else if(!headKey(c,key))super.keyTyped(c,key);
    }
    @Override public void onGuiClosed() { NeiBridge.clearFocus(); /* no server container was opened */ }
    @Override protected void handleMouseClick(net.minecraft.inventory.Slot slot,int id,int button,int mode) { }
    @Override public boolean doesGuiPauseGame() { return false; }
}
