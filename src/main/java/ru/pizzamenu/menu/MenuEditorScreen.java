package ru.pizzamenu.menu;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.Text;
import ru.pizzamenu.nei.IconPickerScreen;
import ru.pizzamenu.nei.IconReceiver;

import cpw.mods.fml.common.Loader;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;

/** Menu selectors have their own editor; they never acquire teleport actions. */
public final class MenuEditorScreen extends GuiScreen implements IconReceiver {
    private final PizzaMenuScreen parent;
    private final int menu;
    private final SlotConfig draft;
    private GuiTextField name;
    private int left,top,panelWidth;
    private String value,message="";
    public MenuEditorScreen(PizzaMenuScreen parent,int menu) {
        this.parent=parent; this.menu=menu;
        SlotConfig old=ClientProxy.state.slot(0,menu,true);
        draft=old==null?new SlotConfig():old.copy(); value=draft.name;
    }
    @Override public void initGui() {
        Keyboard.enableRepeatEvents(true);
        panelWidth=Math.min(300,width-16); left=(width-panelWidth)/2; top=(height-158)/2;
        name=new GuiTextField(fontRendererObj,left+70,top+42,panelWidth-84,20);
        name.setMaxStringLength(48); name.setText(value);
    }
    @Override public void onGuiClosed() { if(name!=null) value=name.getText(); Keyboard.enableRepeatEvents(false); }
    @Override public void updateScreen() { name.updateCursorCounter(); }
    @Override public void drawScreen(int mx,int my,float partial) {
        parent.drawScreen(-100,-100,partial); MenuStyle.overlay(width,height,0xc0080705);
        MenuStyle.panel(left,top,panelWidth,158);
        MenuStyle.centered(Text.tr("pizzamenu.menu.edit.prefix")+(menu+1),left+panelWidth/2,top+12,MenuStyle.TEXT);
        MenuStyle.text(Text.tr("pizzamenu.name"),left+70,top+29,MenuStyle.TEXT);
        name.drawTextBox();
        MenuStyle.button("",left+12,top+32,44,40,mx,my,true);
        if(!draft.icon.isEmpty()) MenuStyle.item(MenuStyle.decode(draft.icon),left+34,top+52,1.6f);
        MenuStyle.button(Text.tr("pizzamenu.restore"),left+12,top+83,panelWidth-24,23,mx,my,true);
        MenuStyle.button(Text.tr("pizzamenu.save"),left+12,top+115,panelWidth-24,23,mx,my,true);
        String hint=MenuStyle.inside(mx,my,left+12,top+32,44,40)?Text.tr("pizzamenu.icon.hint"):message;
        MenuStyle.centered(MenuStyle.trim(hint,panelWidth-16),left+panelWidth/2,top+144,0xffddbd74);
    }
    @Override protected void mouseClicked(int x,int y,int button) {
        if(MenuControls.right(parent,button))return;
        name.mouseClicked(x,y,button);
        if(MenuStyle.inside(x,y,left+12,top+32,44,40)) {
            if(button==1) draft.icon="";
            else if(button==0) {
                if(Loader.isModLoaded("NotEnoughItems")) mc.displayGuiScreen(new IconPickerScreen(this));
                else message=Text.tr("pizzamenu.icon.nei.required");
            }
        } else if(button==0 && MenuStyle.inside(x,y,left+12,top+83,panelWidth-24,23)) {
            ClientProxy.state.restoreDeleted(menu); message=Text.tr("pizzamenu.restored");
        } else if(button==0 && MenuStyle.inside(x,y,left+12,top+115,panelWidth-24,23)) {
            draft.name=name.getText().trim();
            if(draft.icon.isEmpty()) { message=Text.tr("pizzamenu.icon.menu.required"); return; }
            ClientProxy.state.configure(0,menu,true,draft); MenuControls.back(parent);
        }
    }
    @Override protected void keyTyped(char c,int key) {
        if(key==Keyboard.KEY_ESCAPE) MenuControls.back(parent);
        else name.textboxKeyTyped(c,key);
    }
    @Override public void icon(ItemStack stack) { draft.icon=MenuStyle.encode(stack); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
