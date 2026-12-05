package ru.pizzamenu;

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
        super(new Container() { @Override public boolean func_75145_c(EntityPlayer p) { return true; } });
        this.parent=parent; field_146999_f=210; field_147000_g=174;
    }
    @Override protected void func_146976_a(float partial,int mx,int my) {
        MenuStyle.panel(field_147003_i,field_147009_r,field_146999_f,field_147000_g);
        MenuStyle.centered(Text.tr("pizzamenu.icon.title"),field_147003_i+105,field_147009_r+10,MenuStyle.TEXT);
        MenuStyle.centered(Text.tr("pizzamenu.icon.nei.click"),field_147003_i+105,field_147009_r+27,MenuStyle.TEXT);
        MenuStyle.text(Text.tr("pizzamenu.head.choose"),field_147003_i+10,field_147009_r+46,MenuStyle.TEXT);playerSearch.func_146194_f();
        java.util.List<PlayerRecord> list=filtered();scroll=Math.max(0,Math.min(scroll,Math.max(0,list.size()-4)));
        for(int i=0;i<Math.min(4,list.size()-scroll);i++){
            int yy=field_147009_r+84+i*17;if(MenuStyle.inside(mx,my,field_147003_i+8,yy-1,194,17))MenuStyle.rect(field_147003_i+8,yy-1,194,17,0xff5b4729);
            PlayerHeads.draw(list.get(i+scroll),field_147003_i+11,yy);MenuStyle.text(list.get(i+scroll).name,field_147003_i+29,yy+2,MenuStyle.TEXT);
        }
        MenuStyle.centered(error.isEmpty()?Text.tr("pizzamenu.back"):MenuStyle.trim(error,190),field_147003_i+105,field_147009_r+160,0xffc6ac74);
    }
    @Override public void func_73866_w_(){super.func_73866_w_();NeiBridge.install();playerSearch=new net.minecraft.client.gui.GuiTextField(field_146289_q,field_147003_i+10,field_147009_r+60,190,18);playerSearch.func_146203_f(16);ClientPlayerDirectory.request();}
    private java.util.List<PlayerRecord> filtered(){java.util.List<PlayerRecord> result=new java.util.ArrayList<PlayerRecord>();String filter=playerSearch==null?"":playerSearch.func_146179_b().toLowerCase(java.util.Locale.ROOT);for(PlayerRecord player:ClientPlayerDirectory.players())if(player.name.toLowerCase(java.util.Locale.ROOT).contains(filter))result.add(player);return result;}
    private void head(PlayerRecord player){if(NeiBridge.alt())return;((IconReceiver)parent).icon(PlayerHeads.stack(player));finish();}
    public boolean headClick(int x,int y){
        if(NeiBridge.alt())return false;playerSearch.func_146192_a(x,y,0);
        if(MenuStyle.inside(x,y,field_147003_i+10,field_147009_r+60,190,18)){NeiBridge.clearFocus();playerSearch.func_146195_b(true);return true;}
        java.util.List<PlayerRecord> list=filtered();scroll=Math.max(0,Math.min(scroll,Math.max(0,list.size()-4)));if(MenuStyle.inside(x,y,field_147003_i+8,field_147009_r+83,194,68)){int row=(y-field_147009_r-83)/17;if(row<Math.min(4,list.size()-scroll))head(list.get(row+scroll));return true;}return false;
    }
    public boolean headKey(char c,int key){if(playerSearch==null||!playerSearch.func_146206_l())return false;if(key==Keyboard.KEY_RETURN){java.util.List<PlayerRecord> list=filtered();scroll=Math.max(0,Math.min(scroll,Math.max(0,list.size()-4)));if(!list.isEmpty())head(list.get(0));return true;}playerSearch.func_146201_a(c,key);return true;}
    @Override public void func_73876_c(){super.func_73876_c();if(playerSearch!=null)playerSearch.func_146178_a();}
    public boolean choose(int x,int y){
        if(NeiBridge.alt())return false;
        try{ItemStack item=NeiBridge.underMouse(this,x,y);if(item==null)return false;
            ((IconReceiver)parent).icon(item.func_77946_l());finish();return true;
        }catch(ReflectiveOperationException e){error=Text.tr("pizzamenu.icon.api.error");return false;}
    }
    public void finish(){NeiBridge.clearFocus();MenuControls.back(parent);Keyboard.enableRepeatEvents(true);}
    @Override public void func_146274_d(){
        if(Mouse.getEventButtonState()&&Mouse.getEventButton()==1){finish();return;}
        if(Mouse.getEventButtonState()&&Mouse.getEventButton()==0&&!NeiBridge.alt()){
            int x=Mouse.getEventX()*field_146294_l/field_146297_k.field_71443_c,y=field_146295_m-Mouse.getEventY()*field_146295_m/field_146297_k.field_71440_d-1;
            if(headClick(x,y)||choose(x,y))return;
        }
        if(Mouse.getEventDWheel()!=0){int x=Mouse.getEventX()*field_146294_l/field_146297_k.field_71443_c,y=field_146295_m-Mouse.getEventY()*field_146295_m/field_146297_k.field_71440_d-1;if(MenuStyle.inside(x,y,field_147003_i,field_147009_r,210,174)){scroll=Math.max(0,Math.min(Math.max(0,filtered().size()-4),scroll+(Mouse.getEventDWheel()<0?1:-1)));return;}}
        super.func_146274_d();
    }
    @Override protected void func_73869_a(char c,int key) {
        if(key==Keyboard.KEY_ESCAPE)finish();
        else if(!headKey(c,key))super.func_73869_a(c,key);
    }
    @Override public void func_146281_b() { NeiBridge.clearFocus(); /* no server container was opened */ }
    @Override protected void func_146984_a(net.minecraft.inventory.Slot slot,int id,int button,int mode) { }
    @Override public boolean func_73868_f() { return false; }
}
