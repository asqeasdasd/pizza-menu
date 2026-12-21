package ru.pizzamenu.program;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.Text;
import ru.pizzamenu.command.CommandEditorScreen;
import ru.pizzamenu.command.WrappedCommandField;
import ru.pizzamenu.command.CompletionScreen;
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
import ru.pizzamenu.nei.NeiBridge;

import ru.pizzamenu.program.MacroProgram;
import net.minecraft.client.gui.*;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
public final class ProgrammingEditorScreen extends CompletionScreen implements IconReceiver,HotkeyReceiver {
    private final PizzaMenuScreen parent;private final int menu,sector;private final SlotConfig draft;
    private GuiTextField name;private WrappedCommandField program;
    private int left,top,panelWidth,panelHeight;private String message="";private boolean binding;
    @Override protected WrappedCommandField completionField(){return program;}
    public ProgrammingEditorScreen(PizzaMenuScreen parent,int menu,int sector,SlotConfig draft){this.parent=parent;this.menu=menu;this.sector=sector;this.draft=draft;draft.type="program";}
    public void initGui(){
        NeiBridge.clearFocus();
        Keyboard.enableRepeatEvents(true);panelWidth=Math.min(352,width-12);panelHeight=Math.max(166,Math.min(268,height-56));left=(width-panelWidth)/2;top=Math.max(48,(height-panelHeight)/2+16);
        name=new GuiTextField(fontRendererObj,left+70,top+24,panelWidth-84,18);name.setMaxStringLength(48);name.setText(draft.name);
        program=new WrappedCommandField(fontRendererObj,left+12,top+86,panelWidth-24,panelHeight-124,"");program.programming();program.content(draft.program);
    }
    private void remember(){if(name!=null)draft.name=name.getText();if(program!=null)draft.program=program.text();}
    public void onGuiClosed(){remember();Keyboard.enableRepeatEvents(false);}
    public void updateScreen(){NeiBridge.clearFocus();name.updateCursorCounter();}
    public void template(String value){draft.program=value;if(program!=null)program.content(value);}
    public void drawScreen(int mx,int my,float partial){
        parent.drawScreen(-100,-100,partial);MenuStyle.overlay(width,height,0xc0080705);MenuStyle.panel(left,top,panelWidth,panelHeight);
        MenuStyle.rect(left+1,top+1,panelWidth-2,16,0xff302719);MenuStyle.centered(Text.tr("pizzamenu.program.title"),left+panelWidth/2,top+4,MenuStyle.TEXT);
        MenuStyle.button("",left+12,top+24,44,44,mx,my,true);MenuStyle.item(MenuStyle.decode(draft.icon),left+34,top+46,1.7f);name.drawTextBox();
        ButtonIcons.button(ButtonIcons.BOOK,left+70,top+51,mx,my);ButtonIcons.button(ButtonIcons.COPY,left+96,top+51,mx,my);ButtonIcons.button(ButtonIcons.PASTE,left+122,top+51,mx,my);ButtonIcons.button(ButtonIcons.KEYBOARD,left+148,top+51,mx,my);
        MenuStyle.button(MenuStyle.trim(binding?Text.tr("pizzamenu.key.capture"):HotkeyModifiers.name(draft.hotkey,draft.hotkeyModifiers),panelWidth-190),left+178,top+51,panelWidth-190,22,mx,my,true);
        program.draw();MenuStyle.button(Text.tr("pizzamenu.program.save"),left+12,top+panelHeight-30,panelWidth-24,20,mx,my,true);
        String hint=message;
        if(MenuStyle.inside(mx,my,left+70,top+51,22,22))hint=Text.tr("pizzamenu.program.guide");
        if(MenuStyle.inside(mx,my,left+96,top+51,22,22))hint=Text.tr("pizzamenu.command.copy.hint");
        if(MenuStyle.inside(mx,my,left+122,top+51,22,22))hint=Text.tr("pizzamenu.command.paste.hint");
        if(MenuStyle.inside(mx,my,left+148,top+51,22,22))hint=Text.tr("pizzamenu.keyboard.open");
        MenuStyle.centered(MenuStyle.trim(hint,panelWidth-14),left+panelWidth/2,top+panelHeight-9,0xffddbd74);ProgramVisuals.header(left+panelWidth/2,top-3,true);
        program.drawSuggestions();
    }
    protected void mouseClicked(int x,int y,int button){
        if(program.captureMouse(button))return;
        if(MenuControls.right(parent,button))return;
        if(button!=0)return;if(binding){binding=false;return;}
        if(MenuStyle.inside(x,y,left+panelWidth/2-20,top-48,40,48)){
            remember();mc.displayGuiScreen(new ProgramVisuals.Transition(this,new CommandEditorScreen(parent,menu,sector,draft),false));return;
        }
        name.mouseClicked(x,y,button);program.click(x,y,button);
        if(MenuStyle.inside(x,y,left+12,top+24,44,44)){remember();if(cpw.mods.fml.common.Loader.isModLoaded("NotEnoughItems"))mc.displayGuiScreen(new IconPickerScreen(this));}
        else if(MenuStyle.inside(x,y,left+70,top+51,22,22)){remember();mc.displayGuiScreen(new ProgrammingBookScreen(this));}
        else if(MenuStyle.inside(x,y,left+96,top+51,22,22))setClipboardString(program.text());
        else if(MenuStyle.inside(x,y,left+122,top+51,22,22))program.paste(getClipboardString());
        else if(MenuStyle.inside(x,y,left+148,top+51,22,22)){remember();mc.displayGuiScreen(new KeyboardPickerScreen(this,draft.hotkey,draft.hotkeyModifiers,menu,sector,false));}
        else if(MenuStyle.inside(x,y,left+178,top+51,panelWidth-190,22)){binding=true;name.setFocused(false);program.focus(false);}
        else if(MenuStyle.inside(x,y,left+12,top+panelHeight-30,panelWidth-24,20))save();
    }
    private void save(){
        remember();try{MacroProgram.compile(draft.program);}catch(MacroProgram.Invalid e){message=Text.tr("pizzamenu.program.line",e.line);return;}
        if(draft.icon.isEmpty()){message=Text.tr("pizzamenu.icon.title");return;}
        if(ClientProxy.state.hotkeyUsed(draft.hotkey,draft.hotkeyModifiers,menu,sector,false)||draft.hotkey!=0&&draft.hotkey==ClientProxy.OPEN.getKeyCode()){message=Text.tr("pizzamenu.key.used");return;}
        draft.type="program";ClientProxy.state.configure(menu,sector,false,draft);MenuControls.back(parent);
    }
    protected void keyTyped(char c,int key){
        if(program.capturing()){program.key(c,key);return;}
        if(binding){if(HotkeyModifiers.bit(key)!=0)return;hotkey(key==Keyboard.KEY_ESCAPE||key==Keyboard.KEY_BACK||key==Keyboard.KEY_DELETE?0:key,HotkeyModifiers.current(key));binding=false;return;}
        if(key==Keyboard.KEY_ESCAPE){MenuControls.back(parent);return;}
        if(program.focused()&&(key==Keyboard.KEY_TAB||key==Keyboard.KEY_UP||key==Keyboard.KEY_DOWN)&&program.key(c,key))return;
        if(key==Keyboard.KEY_TAB){boolean focused=name.isFocused();name.setFocused(!focused);program.focus(focused);return;}
        if(!name.textboxKeyTyped(c,key))program.key(c,key);
    }
    public void handleMouseInput(){super.handleMouseInput();int wheel=Mouse.getEventDWheel();if(wheel!=0)program.wheel(wheel);}
    public void icon(ItemStack stack){draft.icon=MenuStyle.encode(stack);}
    public void hotkey(int key,int modifiers){draft.hotkey=key;draft.hotkeyModifiers=key==0?0:modifiers;}
    public boolean doesGuiPauseGame(){return false;}
}
