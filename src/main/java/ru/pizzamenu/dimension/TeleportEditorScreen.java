package ru.pizzamenu.dimension;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.Text;
import ru.pizzamenu.input.HotkeyModifiers;
import ru.pizzamenu.input.HotkeyReceiver;
import ru.pizzamenu.input.KeyboardPickerScreen;
import ru.pizzamenu.menu.ButtonIcons;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;
import ru.pizzamenu.menu.PizzaMenuScreen;
import ru.pizzamenu.menu.SlotConfig;
import ru.pizzamenu.nei.IconPickerScreen;
import ru.pizzamenu.nei.IconReceiver;

import ru.pizzamenu.dimension.Dimensions;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.client.gui.*;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import java.util.Locale;

public class TeleportEditorScreen extends GuiScreen implements IconReceiver,HotkeyReceiver {
    private final PizzaMenuScreen parent;
    private final int menu, sector;
    private final boolean small, editing;
    private final SlotConfig draft;
    private GuiTextField[] fields;
    private String[] values;
    private String[] captured;
    private int left, top, panelWidth;
    private boolean binding;
    private String message="";
    private long pearlStart;
    private float worldHover;
    private long worldFrame;
    public TeleportEditorScreen(PizzaMenuScreen parent,int menu,int sector,boolean small) {
        this.parent=parent; this.menu=menu; this.sector=sector; this.small=small;
        SlotConfig old=ClientProxy.state.slot(menu,sector,small); editing=old!=null;
        draft=old==null?new SlotConfig():old.copy();
        draft.type="teleport";
        if(old==null||old.isCommand()||old.isAnchor()) {
            net.minecraft.client.entity.EntityClientPlayerMP player=net.minecraft.client.Minecraft.getMinecraft().thePlayer;
            draft.dimension=player.dimension;
            draft.x=player.posX; draft.y=player.boundingBox.minY; draft.z=player.posZ;
            draft.yaw=player.rotationYaw; draft.pitch=player.rotationPitch; draft.captureRotation=true;
            draft.icon=MenuStyle.encode(new ItemStack(GameRegistry.findItem("minecraft","ender_pearl")));
        }
        values=new String[]{draft.name,number(draft.x),number(draft.z),number(draft.y)};
        if(draft.captureRotation) captured=values.clone();
    }
    private static String number(double d) { return String.format(Locale.ROOT,"%.3f",d); }
    @Override public void initGui() {
        Keyboard.enableRepeatEvents(true);
        left=(width-Math.min(352,width-12))/2;
        panelWidth=width-left*2; top=Math.max(26,(height-210)/2+10);
        fields=new GuiTextField[4];
        fields[0]=new GuiTextField(fontRendererObj,left+70,top+35,panelWidth-84,18);
        int w=(panelWidth-94)/3;
        for(int i=1;i<4;i++) fields[i]=new GuiTextField(fontRendererObj,left+70+(i-1)*(w+5),top+73,w,18);
        for(int i=0;i<4;i++) { fields[i].setMaxStringLength(i==0?48:24); fields[i].setText(values[i]); }
    }
    private void remember() { if(fields!=null) for(int i=0;i<4;i++) values[i]=fields[i].getText(); }
    @Override public void onGuiClosed() { remember(); Keyboard.enableRepeatEvents(false); }
    @Override public void updateScreen() { for(GuiTextField f:fields) f.updateCursorCounter(); }
    @Override public void drawScreen(int mx,int my,float partial) {
        parent.drawScreen(-100,-100,partial); MenuStyle.overlay(width,height,0xc0080705);
        MenuStyle.panel(left,top,panelWidth,210);
        MenuStyle.rect(left+1,top+1,panelWidth-2,20,0xff302719);
        MenuStyle.button("",left+12,top+35,44,44,mx,my,true);
        MenuStyle.item(MenuStyle.decode(draft.icon),left+34,top+57,1.7f);
        MenuStyle.text(Text.tr("pizzamenu.name"),left+70,top+24,MenuStyle.TEXT);
        String[] labels={"X","Z","Y"}; int w=(panelWidth-94)/3;
        for(int i=0;i<3;i++) MenuStyle.text(labels[i],left+70+i*(w+5),top+61,MenuStyle.TEXT);
        for(GuiTextField f:fields) f.drawTextBox();
        long now=System.nanoTime();
        float amount=worldFrame==0?1:Math.min(1,(now-worldFrame)/120000000f);worldFrame=now;
        worldHover+=((MenuStyle.inside(mx,my,left+12,top+84,44,44)?1:0)-worldHover)*amount;
        PlanetIcons.draw(draft.dimension,left+34,top+106,.94f*(1+.12f*worldHover),false);
        MenuStyle.rect(left+70,top+106,panelWidth-84,22,0xff15130e);
        MenuStyle.centered(MenuStyle.trim("DIM "+draft.dimension+" • "+Dimensions.localized(draft.dimension),panelWidth-90),left+70+(panelWidth-84)/2,top+113,MenuStyle.TEXT);
        ButtonIcons.button(ButtonIcons.KEYBOARD,left+23,top+139,mx,my);
        String key=binding?Text.tr("pizzamenu.key.capture"):draft.hotkey==0?Text.tr("pizzamenu.key.none"):Text.tr("pizzamenu.key.prefix")+HotkeyModifiers.name(draft.hotkey,draft.hotkeyModifiers);
        MenuStyle.button(key,left+70,top+139,panelWidth-84,22,mx,my,true);
        MenuStyle.button(editing?Text.tr("pizzamenu.edit"):Text.tr("pizzamenu.create"),left+12,top+171,panelWidth-24,22,mx,my,true);
        String hint=message;
        if(MenuStyle.inside(mx,my,left+12,top+35,44,44)) hint=Text.tr("pizzamenu.icon.click");
        else if(MenuStyle.inside(mx,my,left+23,top+139,22,22)) hint=Text.tr("pizzamenu.keyboard.open");
        MenuStyle.centered(MenuStyle.trim(hint,panelWidth-14),left+panelWidth/2,top+197,0xffddbd74);
        drawPearl(left+panelWidth/2,top-3);
    }
    private void drawPearl(int x,int y) {
        double t=pearlStart==0?10:(System.nanoTime()-pearlStart)/1e9;
        float size=t<.22?1-(float)(t/.22):t<1.5?0:t<1.75?(float)((t-1.5)/.25):1;
        if(size>0) MenuStyle.item(new ItemStack(GameRegistry.findItem("minecraft","ender_pearl")),x,y,2.2f*size);
        if(t<1.75) for(int i=0;i<32;i++) {
            double a=i*2.399+t*2, r=5+(i%7)*2+t*15;
            int px=x+(int)(Math.cos(a)*r), py=y+(int)(Math.sin(a)*r*.35);
            if(px>left+2&&px<left+panelWidth-3&&py>top-25&&py<top+26) MenuStyle.rect(px,py,2,2,0xffaa48d3);
        }
    }
    @Override protected void mouseClicked(int x,int y,int button) {
        if(MenuControls.right(parent,button))return;
        if(binding) { binding=false; return; }
        for(GuiTextField f:fields) f.mouseClicked(x,y,button);
        if(button!=0) return;
        if(MenuStyle.inside(x,y,left+panelWidth/2-20,top-23,40,40)) {
            pearlStart=System.nanoTime(); mc.thePlayer.playSound("mob.endermen.portal",.45f,1f);
        } else if(MenuStyle.inside(x,y,left+12,top+35,44,44)) {
            remember();
            if(Loader.isModLoaded("NotEnoughItems")) mc.displayGuiScreen(new IconPickerScreen(this));
            else message=Text.tr("pizzamenu.icon.nei.required2");
        } else if(MenuStyle.inside(x,y,left+12,top+84,44,44)) { remember(); mc.displayGuiScreen(new DimensionPickerScreen(this,draft.dimension)); }
        else if(MenuStyle.inside(x,y,left+23,top+139,22,22)) { remember();mc.displayGuiScreen(new KeyboardPickerScreen(this,draft.hotkey,draft.hotkeyModifiers,menu,sector,small)); }
        else if(MenuStyle.inside(x,y,left+70,top+139,panelWidth-84,22)) { binding=true; for(GuiTextField f:fields) f.setFocused(false); }
        else if(MenuStyle.inside(x,y,left+12,top+171,panelWidth-24,22)) save();
    }
    public void icon(ItemStack stack) { draft.icon=MenuStyle.encode(stack); message=Text.tr("pizzamenu.icon.selected"); }
    public void dimension(int id) { draft.dimension=id; }
    public void hotkey(int key,int modifiers) { draft.hotkey=key;draft.hotkeyModifiers=key==0?0:modifiers;message=""; }
    private void save() {
        remember(); draft.name=values[0].trim();
        try { draft.x=Double.parseDouble(values[1]); draft.z=Double.parseDouble(values[2]); draft.y=Double.parseDouble(values[3]); }
        catch(NumberFormatException e) { message=Text.tr("pizzamenu.coordinates.invalid"); return; }
        if(captured==null || !values[1].equals(captured[1]) || !values[2].equals(captured[2]) || !values[3].equals(captured[3])) draft.captureRotation=false;
        if(draft.icon.isEmpty()) { message=Text.tr("pizzamenu.icon.title"); return; }
        if(!draft.valid()) { message=Text.tr("pizzamenu.coordinates.range"); return; }
        if(ClientProxy.state.hotkeyUsed(draft.hotkey,draft.hotkeyModifiers,menu,sector,small) || draft.hotkey!=0 && draft.hotkey==ClientProxy.OPEN.getKeyCode()) {
            message=Text.tr("pizzamenu.key.used"); return;
        }
        ClientProxy.state.configure(menu,sector,small,draft); MenuControls.back(parent);
    }
    @Override protected void keyTyped(char c,int key) {
        if(binding) {
            if(!Keyboard.isRepeatEvent()) {
                if(key==Keyboard.KEY_ESCAPE||key==Keyboard.KEY_DELETE||key==Keyboard.KEY_BACK) {hotkey(0,0);binding=false;}
                else if(HotkeyModifiers.bit(key)==0){hotkey(key,HotkeyModifiers.current(key));binding=false;}
            }
            return;
        }
        if(key==Keyboard.KEY_ESCAPE) { MenuControls.back(parent); return; }
        if(key==Keyboard.KEY_TAB) {
            int current=-1; for(int i=0;i<4;i++) if(fields[i].isFocused()) current=i;
            for(int i=0;i<4;i++) fields[i].setFocused(i==(current+1)%4); return;
        }
        for(GuiTextField f:fields) if(f.textboxKeyTyped(c,key)) break;
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
