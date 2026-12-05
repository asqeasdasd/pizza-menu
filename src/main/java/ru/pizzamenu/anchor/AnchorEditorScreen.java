package ru.pizzamenu.anchor;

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
import ru.pizzamenu.resonance.ResonanceEffect;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.client.gui.*;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public final class AnchorEditorScreen extends GuiScreen implements IconReceiver,HotkeyReceiver {
    private final PizzaMenuScreen parent;
    private final int menu,sector;
    private final SlotConfig draft;
    private GuiTextField name;
    private String nameValue,message="";
    private int left,top,panelWidth;
    private boolean binding;
    public AnchorEditorScreen(PizzaMenuScreen parent,int menu,int sector){
        this.parent=parent;this.menu=menu;this.sector=sector;
        SlotConfig old=ClientProxy.state.slot(menu,sector,false);draft=old==null?new SlotConfig():old.copy();
        draft.type="anchor";draft.captureRotation=false;
        if(old==null||!old.isAnchor()){
            draft.anchorLinked=false;draft.anchorResonant=false;
            ItemStack icon=MenuStyle.anchorItem();if(icon==null)icon=new ItemStack(GameRegistry.findBlock("minecraft","ender_chest"));
            draft.icon=MenuStyle.encode(icon);
        }
        nameValue=draft.name;
    }
    @Override public void initGui(){
        Keyboard.enableRepeatEvents(true);panelWidth=Math.min(352,width-12);left=(width-panelWidth)/2;top=Math.max(26,(height-186)/2+10);
        name=new GuiTextField(fontRendererObj,left+70,top+35,panelWidth-84,18);name.setMaxStringLength(48);name.setText(nameValue);
    }
    @Override public void onGuiClosed(){if(name!=null)nameValue=name.getText();Keyboard.enableRepeatEvents(false);}
    @Override public void updateScreen(){name.updateCursorCounter();}
    @Override public void drawScreen(int mx,int my,float partial){
        parent.drawScreen(-100,-100,partial);MenuStyle.overlay(width,height,0xc0080705);
        double t=System.nanoTime()/1e9;GL11.glPushMatrix();
        if(draft.anchorResonant)ResonanceEffect.shake(menu*12+sector);
        MenuStyle.panel(left,top,panelWidth,186);MenuStyle.rect(left+1,top+1,panelWidth-2,20,0xff302719);
        MenuStyle.button("",left+12,top+35,44,44,mx,my,true);MenuStyle.sectorIcon(draft,left+34,top+57,1.7f);
        MenuStyle.text(Text.tr("pizzamenu.name"),left+70,top+24,MenuStyle.TEXT);name.drawTextBox();
        int cell=(panelWidth-94)/3;String[] labels={"X","Z","Y"};int[] coords={(int)draft.x,(int)draft.z,(int)draft.y};
        for(int i=0;i<3;i++){
            int x=left+70+i*(cell+5);MenuStyle.text(labels[i],x,top+61,0xffa6997c);MenuStyle.rect(x,top+73,cell,18,0xff17150f);
            MenuStyle.centered(draft.anchorLinked&&!draft.anchorResonant?Integer.toString(coords[i]):"—",x+cell/2,top+78,0xff918b7d);
        }
        ButtonIcons.button(ButtonIcons.KEYBOARD,left+23,top+111,mx,my);
        MenuStyle.button(MenuStyle.trim(binding?Text.tr("pizzamenu.key.capture"):HotkeyModifiers.name(draft.hotkey,draft.hotkeyModifiers),panelWidth-92),left+70,top+111,panelWidth-84,22,mx,my,true);
        MenuStyle.button(Text.tr(draft.anchorResonant?"pizzamenu.anchor.resonate":"pizzamenu.anchor.sync"),left+12,top+145,panelWidth-24,22,mx,my,AnchorWire.supported);
        String hint=message;
        if(MenuStyle.inside(mx,my,left+23,top+111,22,22))hint=Text.tr("pizzamenu.keyboard.open");
        if(!AnchorWire.supported)hint=Text.tr("pizzamenu.anchor.unavailable");
        MenuStyle.centered(MenuStyle.trim(hint,panelWidth-12),left+panelWidth/2,top+174,0xffc9b17b);
        if(draft.anchorResonant)ResonanceEffect.glitch(left,top,panelWidth,186,menu*12+sector);
        MenuStyle.anchor(left+panelWidth/2,top-3,2.2f*(draft.anchorResonant?1+(float)Math.sin(t*10)*.06f:1));GL11.glPopMatrix();
    }
    @Override protected void mouseClicked(int x,int y,int button){
        if(MenuControls.right(parent,button))return;
        if(binding){binding=false;return;}name.mouseClicked(x,y,button);if(button!=0)return;
        if(MenuStyle.inside(x,y,left+panelWidth/2-21,top-23,42,42)){draft.anchorResonant=!draft.anchorResonant;message="";}
        else if(MenuStyle.inside(x,y,left+12,top+35,44,44)){
            if(Loader.isModLoaded("NotEnoughItems"))mc.displayGuiScreen(new IconPickerScreen(this));else status("pizzamenu.icon.nei.required");
        }else if(MenuStyle.inside(x,y,left+23,top+111,22,22))mc.displayGuiScreen(new KeyboardPickerScreen(this,draft.hotkey,draft.hotkeyModifiers,menu,sector,false));
        else if(MenuStyle.inside(x,y,left+70,top+111,panelWidth-84,22)){binding=true;name.setFocused(false);}
        else if(MenuStyle.inside(x,y,left+12,top+145,panelWidth-24,22)){
            if(draft.anchorResonant)save();else ClientAnchors.start(this,true);
        }
    }
    public boolean link(AnchorInfo target){
        draft.anchorLinked=true;draft.dimension=target.dimension;draft.x=target.x;draft.y=target.y;draft.z=target.z;
        draft.name=target.label;nameValue=draft.name;if(name!=null)name.setText(nameValue);
        if(!target.icon.isEmpty()&&MenuStyle.decode(target.icon)!=null)draft.icon=target.icon;
        return save();
    }
    public void status(String key){message=Text.tr(key);}
    private boolean save(){
        draft.name=name.getText().trim();
        if(!draft.valid()){status(!draft.anchorResonant&&!draft.anchorLinked?"pizzamenu.anchor.link.required":"pizzamenu.icon.title");return false;}
        if(ClientProxy.state.hotkeyUsed(draft.hotkey,draft.hotkeyModifiers,menu,sector,false)||draft.hotkey!=0&&draft.hotkey==ClientProxy.OPEN.getKeyCode()){status("pizzamenu.key.used");return false;}
        ClientProxy.state.configure(menu,sector,false,draft);MenuControls.back(parent);
        return true;
    }
    @Override protected void keyTyped(char c,int key){
        if(binding){if(Keyboard.isRepeatEvent())return;if(key==Keyboard.KEY_ESCAPE||key==Keyboard.KEY_BACK||key==Keyboard.KEY_DELETE){hotkey(0,0);binding=false;}else if(HotkeyModifiers.bit(key)==0){hotkey(key,HotkeyModifiers.current(key));binding=false;}return;}
        if(key==Keyboard.KEY_ESCAPE){MenuControls.back(parent);return;}name.textboxKeyTyped(c,key);
    }
    @Override public void icon(ItemStack stack){draft.icon=MenuStyle.encode(stack);}
    @Override public void hotkey(int key,int modifiers){draft.hotkey=key;draft.hotkeyModifiers=key==0?0:modifiers;}
    @Override public boolean doesGuiPauseGame(){return false;}
}
