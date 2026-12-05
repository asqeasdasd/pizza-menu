package ru.pizzamenu;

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
    private int left,top,width;
    private String value,message="";
    public MenuEditorScreen(PizzaMenuScreen parent,int menu) {
        this.parent=parent; this.menu=menu;
        SlotConfig old=ClientProxy.state.slot(0,menu,true);
        draft=old==null?new SlotConfig():old.copy(); value=draft.name;
    }
    @Override public void func_73866_w_() {
        Keyboard.enableRepeatEvents(true);
        width=Math.min(300,field_146294_l-16); left=(field_146294_l-width)/2; top=(field_146295_m-158)/2;
        name=new GuiTextField(field_146289_q,left+70,top+42,width-84,20);
        name.func_146203_f(48); name.func_146180_a(value);
    }
    @Override public void func_146281_b() { if(name!=null) value=name.func_146179_b(); Keyboard.enableRepeatEvents(false); }
    @Override public void func_73876_c() { name.func_146178_a(); }
    @Override public void func_73863_a(int mx,int my,float partial) {
        parent.func_73863_a(-100,-100,partial); MenuStyle.overlay(field_146294_l,field_146295_m,0xc0080705);
        MenuStyle.panel(left,top,width,158);
        MenuStyle.centered(Text.tr("pizzamenu.menu.edit.prefix")+(menu+1),left+width/2,top+12,MenuStyle.TEXT);
        MenuStyle.text(Text.tr("pizzamenu.name"),left+70,top+29,MenuStyle.TEXT);
        name.func_146194_f();
        MenuStyle.button("",left+12,top+32,44,40,mx,my,true);
        if(!draft.icon.isEmpty()) MenuStyle.item(MenuStyle.decode(draft.icon),left+34,top+52,1.6f);
        MenuStyle.button(Text.tr("pizzamenu.restore"),left+12,top+83,width-24,23,mx,my,true);
        MenuStyle.button(Text.tr("pizzamenu.save"),left+12,top+115,width-24,23,mx,my,true);
        String hint=MenuStyle.inside(mx,my,left+12,top+32,44,40)?Text.tr("pizzamenu.icon.hint"):message;
        MenuStyle.centered(MenuStyle.trim(hint,width-16),left+width/2,top+144,0xffddbd74);
    }
    @Override protected void func_73864_a(int x,int y,int button) {
        if(MenuControls.right(parent,button))return;
        name.func_146192_a(x,y,button);
        if(MenuStyle.inside(x,y,left+12,top+32,44,40)) {
            if(button==1) draft.icon="";
            else if(button==0) {
                if(Loader.isModLoaded("NotEnoughItems")) field_146297_k.func_147108_a(new IconPickerScreen(this));
                else message=Text.tr("pizzamenu.icon.nei.required");
            }
        } else if(button==0 && MenuStyle.inside(x,y,left+12,top+83,width-24,23)) {
            ClientProxy.state.restoreDeleted(menu); message=Text.tr("pizzamenu.restored");
        } else if(button==0 && MenuStyle.inside(x,y,left+12,top+115,width-24,23)) {
            draft.name=name.func_146179_b().trim();
            if(draft.icon.isEmpty()) { message=Text.tr("pizzamenu.icon.menu.required"); return; }
            ClientProxy.state.configure(0,menu,true,draft); MenuControls.back(parent);
        }
    }
    @Override protected void func_73869_a(char c,int key) {
        if(key==Keyboard.KEY_ESCAPE) MenuControls.back(parent);
        else name.func_146201_a(c,key);
    }
    @Override public void icon(ItemStack stack) { draft.icon=MenuStyle.encode(stack); }
    @Override public boolean func_73868_f() { return false; }
}
