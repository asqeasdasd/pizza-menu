package ru.pizzamenu.command;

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
import ru.pizzamenu.nei.NeiBridge;
import ru.pizzamenu.player.ClientPlayerDirectory;
import ru.pizzamenu.player.PlayerHeads;
import ru.pizzamenu.player.PlayerRecord;
import ru.pizzamenu.program.ProgramVisuals;
import ru.pizzamenu.program.ProgrammingEditorScreen;

import ru.pizzamenu.command.CommandText;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.client.gui.*;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.util.*;

public final class CommandEditorScreen extends CompletionScreen implements IconReceiver,HotkeyReceiver {
    private final PizzaMenuScreen parent;
    private final int menu,sector;
    private SlotConfig draft;
    private int left,top,panelWidth,panelHeight;
    private GuiTextField name,search;
    private WrappedCommandField command;
    private String nameValue,commandValue,message="";
    private boolean binding,players;
    private int playerScroll;
    @Override protected WrappedCommandField completionField(){return command;}
    public CommandEditorScreen(PizzaMenuScreen parent,int menu,int sector){
        this.parent=parent;this.menu=menu;this.sector=sector;
        SlotConfig old=ClientProxy.state.slot(menu,sector,false);draft=old==null?new SlotConfig():old.copy();
        draft.type="command";
        if(old==null)draft.icon=MenuStyle.encode(new ItemStack(GameRegistry.findBlock("minecraft","command_block")));
        nameValue=draft.name;commandValue=old!=null&&old.isCommand()?old.command:"/";
    }
    public CommandEditorScreen(PizzaMenuScreen parent,int menu,int sector,SlotConfig config){
        this(parent,menu,sector);draft=config;draft.type="command";nameValue=draft.name;commandValue=draft.command.isEmpty()?"/":draft.command;
    }
    @Override public void initGui(){
        NeiBridge.clearFocus();
        Keyboard.enableRepeatEvents(true);panelWidth=Math.min(352,width-12);left=(width-panelWidth)/2;panelHeight=Math.max(166,Math.min(268,height-56));top=Math.max(48,(height-panelHeight)/2+16);
        name=new GuiTextField(fontRendererObj,left+70,top+24,panelWidth-84,18);name.setMaxStringLength(48);name.setText(nameValue);
        command=new WrappedCommandField(fontRendererObj,left+12,top+116,panelWidth-24,Math.max(20,panelHeight-154),commandValue);
        search=new GuiTextField(fontRendererObj,left+20,top+59,popupWidth()-16,14);search.setMaxStringLength(32);
    }
    private void remember(){if(name!=null)nameValue=name.getText();if(command!=null)commandValue=command.text();}
    @Override public void onGuiClosed(){remember();Keyboard.enableRepeatEvents(false);}
    @Override public void updateScreen(){NeiBridge.clearFocus();name.updateCursorCounter();if(search!=null)search.updateCursorCounter();}
    @Override public void drawScreen(int mx,int my,float partial){
        parent.drawScreen(-100,-100,partial);MenuStyle.overlay(width,height,0xc0080705);MenuStyle.panel(left,top,panelWidth,panelHeight);
        MenuStyle.rect(left+1,top+1,panelWidth-2,16,0xff302719);
        MenuStyle.button("",left+12,top+24,44,44,mx,my,true);MenuStyle.item(MenuStyle.decode(draft.icon),left+34,top+46,1.7f);
        MenuStyle.centered(Text.tr("pizzamenu.type.commands"),left+panelWidth/2,top+4,MenuStyle.TEXT);name.drawTextBox();
        ButtonIcons.button(ButtonIcons.KEYBOARD,left+70,top+51,mx,my);
        ButtonIcons.button(ButtonIcons.COPY,left+96,top+51,mx,my);
        ButtonIcons.button(ButtonIcons.PASTE,left+122,top+51,mx,my);
        String key=binding?Text.tr("pizzamenu.key.capture"):HotkeyModifiers.name(draft.hotkey,draft.hotkeyModifiers);
        MenuStyle.button(MenuStyle.trim(key,panelWidth-168),left+148,top+51,panelWidth-160,22,mx,my,true);
        MenuStyle.button("@p",left+12,top+81,28,18,mx,my,true);MenuStyle.button("@a",left+44,top+81,28,18,mx,my,true);
        MenuStyle.button(Text.tr("pizzamenu.command.players"),left+76,top+81,40,18,mx,my,true);
        MenuStyle.text(Text.tr("pizzamenu.command.text"),left+12,top+103,MenuStyle.TEXT);command.draw();
        MenuStyle.button(Text.tr("pizzamenu.save"),left+12,top+panelHeight-30,panelWidth-24,20,mx,my,true);
        String hint=message;
        if(MenuStyle.inside(mx,my,left+70,top+51,22,22))hint=Text.tr("pizzamenu.keyboard.open");
        if(MenuStyle.inside(mx,my,left+96,top+51,22,22))hint=Text.tr("pizzamenu.command.copy.hint");
        if(MenuStyle.inside(mx,my,left+122,top+51,22,22))hint=Text.tr("pizzamenu.command.paste.hint");
        MenuStyle.centered(MenuStyle.trim(hint,panelWidth-14),left+panelWidth/2,top+panelHeight-9,0xffddbd74);
        ProgramVisuals.header(left+panelWidth/2,top-3,false);
        if(players)drawPlayers(mx,my);else command.drawSuggestions();
    }
    private int popupWidth(){return Math.min(240,panelWidth-24);}
    private List<PlayerRecord> filtered(){
        String filter=search.getText().toLowerCase(Locale.ROOT);List<PlayerRecord> result=new ArrayList<PlayerRecord>();
        for(PlayerRecord player:ClientPlayerDirectory.players())if(player.name.toLowerCase(Locale.ROOT).contains(filter))result.add(player);
        playerScroll=Math.max(0,Math.min(playerScroll,Math.max(0,result.size()-4)));return result;
    }
    private void drawPlayers(int mx,int my){
        int x=left+12,y=top+36,w=popupWidth();MenuStyle.overlayDepth();MenuStyle.panel(x,y,w,132);
        MenuStyle.text(Text.tr("pizzamenu.command.players.title"),x+8,y+7,MenuStyle.TEXT);search.drawTextBox();
        List<PlayerRecord> list=filtered();
        for(int row=0;row<4&&row+playerScroll<list.size();row++){
            PlayerRecord record=list.get(row+playerScroll);int yy=y+42+row*17;
            if(MenuStyle.inside(mx,my,x+4,yy-1,w-8,17))MenuStyle.rect(x+4,yy-1,w-8,17,0xff58472d);
            PlayerHeads.draw(record,x+8,yy);MenuStyle.text(record.name,x+26,yy+2,MenuStyle.TEXT);
        }
        String status=list.isEmpty()?Text.tr("pizzamenu.command.players.empty"):Text.tr(ClientPlayerDirectory.complete?"pizzamenu.command.players.full":"pizzamenu.command.players.observed",list.size());
        MenuStyle.text(MenuStyle.trim(status,w-16),x+8,y+116,0xffb5a27a);
    }
    @Override protected void mouseClicked(int x,int y,int button){
        if(command.captureMouse(button))return;
        if(players&&button==1){players=false;return;}
        if(MenuControls.right(parent,button))return;
        if(players){
            if(button==1){players=false;return;}
            if(!MenuStyle.inside(x,y,left+12,top+36,popupWidth(),132)){players=false;return;}
            search.mouseClicked(x,y,button);
            if(button==0&&MenuStyle.inside(x,y,left+16,top+78,popupWidth()-8,68)){
                List<PlayerRecord> list=filtered();int row=(y-(top+78))/17;
                if(row>=0&&row<4&&row+playerScroll<list.size()){command.preset(list.get(row+playerScroll).name);players=false;}
            }return;
        }
        if(binding){binding=false;return;}if(button!=0)return;
        if(MenuStyle.inside(x,y,left+panelWidth/2-20,top-34,40,34)){
            remember();draft.name=nameValue;draft.command=commandValue;
            mc.displayGuiScreen(new ProgramVisuals.Transition(this,new ProgrammingEditorScreen(parent,menu,sector,draft),true));return;
        }
        name.mouseClicked(x,y,button);command.click(x,y,button);
        if(MenuStyle.inside(x,y,left+12,top+24,44,44)){
            remember();if(Loader.isModLoaded("NotEnoughItems"))mc.displayGuiScreen(new IconPickerScreen(this));else message=Text.tr("pizzamenu.icon.nei.required");
        }else if(MenuStyle.inside(x,y,left+70,top+51,22,22)){
            remember();mc.displayGuiScreen(new KeyboardPickerScreen(this,draft.hotkey,draft.hotkeyModifiers,menu,sector,false));
        }else if(MenuStyle.inside(x,y,left+96,top+51,22,22)){setClipboardString(command.text());message=Text.tr("pizzamenu.command.copied");}
        else if(MenuStyle.inside(x,y,left+122,top+51,22,22))command.paste(getClipboardString());
        else if(MenuStyle.inside(x,y,left+148,top+51,panelWidth-160,22)){binding=true;name.setFocused(false);command.focus(false);}
        else if(MenuStyle.inside(x,y,left+12,top+81,28,18))command.preset("@p");
        else if(MenuStyle.inside(x,y,left+44,top+81,28,18))command.preset("@a");
        else if(MenuStyle.inside(x,y,left+76,top+81,40,18)){players=true;search.setText("");search.setFocused(true);playerScroll=0;ClientPlayerDirectory.request();}
        else if(MenuStyle.inside(x,y,left+12,top+panelHeight-30,panelWidth-24,20))save();
    }
    private void save(){
        remember();draft.name=nameValue.trim();draft.command=CommandText.normalize(commandValue);
        if(draft.icon.isEmpty()){message=Text.tr("pizzamenu.icon.title");return;}
        if(!draft.valid()){message=Text.tr("pizzamenu.command.invalid");return;}
        if(ClientProxy.state.hotkeyUsed(draft.hotkey,draft.hotkeyModifiers,menu,sector,false)||draft.hotkey!=0&&draft.hotkey==ClientProxy.OPEN.getKeyCode()){message=Text.tr("pizzamenu.key.used");return;}
        ClientProxy.state.configure(menu,sector,false,draft);MenuControls.back(parent);
    }
    @Override protected void keyTyped(char c,int key){
        if(command.capturing()){command.key(c,key);return;}
        if(players){if(key==Keyboard.KEY_ESCAPE)players=false;else{search.textboxKeyTyped(c,key);playerScroll=0;}return;}
        if(binding){if(Keyboard.isRepeatEvent())return;if(key==Keyboard.KEY_ESCAPE||key==Keyboard.KEY_BACK||key==Keyboard.KEY_DELETE){hotkey(0,0);binding=false;}else if(HotkeyModifiers.bit(key)==0){hotkey(key,HotkeyModifiers.current(key));binding=false;}return;}
        if(key==Keyboard.KEY_ESCAPE){MenuControls.back(parent);return;}
        if(command.focused()&&(key==Keyboard.KEY_TAB||key==Keyboard.KEY_UP||key==Keyboard.KEY_DOWN)&&command.key(c,key))return;
        if(key==Keyboard.KEY_TAB){boolean was=name.isFocused();name.setFocused(!was);command.focus(was);return;}
        if(!name.textboxKeyTyped(c,key))command.key(c,key);
    }
    @Override public void handleMouseInput(){
        super.handleMouseInput();int scroll=Mouse.getEventDWheel();if(scroll!=0){if(players)playerScroll=Math.max(0,playerScroll+(scroll<0?1:-1));else command.wheel(scroll);}
    }
    @Override public void icon(ItemStack stack){draft.icon=MenuStyle.encode(stack);}
    @Override public void hotkey(int key,int modifiers){draft.hotkey=key;draft.hotkeyModifiers=key==0?0:modifiers;}
    @Override public boolean doesGuiPauseGame(){return false;}
}
