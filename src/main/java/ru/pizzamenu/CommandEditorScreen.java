package ru.pizzamenu;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.client.gui.*;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.util.*;

public final class CommandEditorScreen extends GuiScreen implements IconReceiver,HotkeyReceiver {
    private final PizzaMenuScreen parent;
    private final int menu,sector;
    private SlotConfig draft;
    private int left,top,width,height;
    private GuiTextField name,search;
    private WrappedCommandField command;
    private String nameValue,commandValue,message="";
    private boolean binding,players;
    private int playerScroll;
    public CommandEditorScreen(PizzaMenuScreen parent,int menu,int sector){
        this.parent=parent;this.menu=menu;this.sector=sector;
        SlotConfig old=ClientProxy.state.slot(menu,sector,false);draft=old==null?new SlotConfig():old.copy();
        draft.type="command";
        if(old==null)draft.icon=MenuStyle.encode(new ItemStack(GameRegistry.findBlock("minecraft","command_block")));
        nameValue=draft.name;commandValue=old!=null&&old.isCommand()?old.command:"/";
    }
    CommandEditorScreen(PizzaMenuScreen parent,int menu,int sector,SlotConfig config){
        this(parent,menu,sector);draft=config;draft.type="command";nameValue=draft.name;commandValue=draft.command.isEmpty()?"/":draft.command;
    }
    @Override public void func_73866_w_(){
        NeiBridge.clearFocus();
        Keyboard.enableRepeatEvents(true);width=Math.min(352,field_146294_l-12);left=(field_146294_l-width)/2;height=Math.max(166,Math.min(268,field_146295_m-56));top=Math.max(48,(field_146295_m-height)/2+16);
        name=new GuiTextField(field_146289_q,left+70,top+24,width-84,18);name.func_146203_f(48);name.func_146180_a(nameValue);
        command=new WrappedCommandField(field_146289_q,left+12,top+116,width-24,Math.max(20,height-154),commandValue);
        search=new GuiTextField(field_146289_q,left+20,top+59,popupWidth()-16,14);search.func_146203_f(32);
    }
    private void remember(){if(name!=null)nameValue=name.func_146179_b();if(command!=null)commandValue=command.text();}
    @Override public void func_146281_b(){remember();Keyboard.enableRepeatEvents(false);}
    @Override public void func_73876_c(){NeiBridge.clearFocus();name.func_146178_a();if(search!=null)search.func_146178_a();}
    @Override public void func_73863_a(int mx,int my,float partial){
        parent.func_73863_a(-100,-100,partial);MenuStyle.overlay(field_146294_l,field_146295_m,0xc0080705);MenuStyle.panel(left,top,width,height);
        MenuStyle.rect(left+1,top+1,width-2,16,0xff302719);
        MenuStyle.button("",left+12,top+24,44,44,mx,my,true);MenuStyle.item(MenuStyle.decode(draft.icon),left+34,top+46,1.7f);
        MenuStyle.centered(Text.tr("pizzamenu.type.commands"),left+width/2,top+4,MenuStyle.TEXT);name.func_146194_f();
        ButtonIcons.button(ButtonIcons.KEYBOARD,left+70,top+51,mx,my);
        ButtonIcons.button(ButtonIcons.COPY,left+96,top+51,mx,my);
        ButtonIcons.button(ButtonIcons.PASTE,left+122,top+51,mx,my);
        String key=binding?Text.tr("pizzamenu.key.capture"):HotkeyModifiers.name(draft.hotkey,draft.hotkeyModifiers);
        MenuStyle.button(MenuStyle.trim(key,width-168),left+148,top+51,width-160,22,mx,my,true);
        MenuStyle.button("@p",left+12,top+81,28,18,mx,my,true);MenuStyle.button("@a",left+44,top+81,28,18,mx,my,true);
        MenuStyle.button(Text.tr("pizzamenu.command.players"),left+76,top+81,40,18,mx,my,true);
        MenuStyle.text(Text.tr("pizzamenu.command.text"),left+12,top+103,MenuStyle.TEXT);command.draw();
        MenuStyle.button(Text.tr("pizzamenu.save"),left+12,top+height-30,width-24,20,mx,my,true);
        String hint=message;
        if(MenuStyle.inside(mx,my,left+70,top+51,22,22))hint=Text.tr("pizzamenu.keyboard.open");
        if(MenuStyle.inside(mx,my,left+96,top+51,22,22))hint=Text.tr("pizzamenu.command.copy.hint");
        if(MenuStyle.inside(mx,my,left+122,top+51,22,22))hint=Text.tr("pizzamenu.command.paste.hint");
        MenuStyle.centered(MenuStyle.trim(hint,width-14),left+width/2,top+height-9,0xffddbd74);
        ProgramVisuals.header(left+width/2,top-3,false);
        if(players)drawPlayers(mx,my);
    }
    private int popupWidth(){return Math.min(240,width-24);}
    private List<PlayerRecord> filtered(){
        String filter=search.func_146179_b().toLowerCase(Locale.ROOT);List<PlayerRecord> result=new ArrayList<PlayerRecord>();
        for(PlayerRecord player:ClientPlayerDirectory.players())if(player.name.toLowerCase(Locale.ROOT).contains(filter))result.add(player);
        playerScroll=Math.max(0,Math.min(playerScroll,Math.max(0,result.size()-4)));return result;
    }
    private void drawPlayers(int mx,int my){
        int x=left+12,y=top+36,w=popupWidth();MenuStyle.overlayDepth();MenuStyle.panel(x,y,w,132);
        MenuStyle.text(Text.tr("pizzamenu.command.players.title"),x+8,y+7,MenuStyle.TEXT);search.func_146194_f();
        List<PlayerRecord> list=filtered();
        for(int row=0;row<4&&row+playerScroll<list.size();row++){
            PlayerRecord record=list.get(row+playerScroll);int yy=y+42+row*17;
            if(MenuStyle.inside(mx,my,x+4,yy-1,w-8,17))MenuStyle.rect(x+4,yy-1,w-8,17,0xff58472d);
            PlayerHeads.draw(record,x+8,yy);MenuStyle.text(record.name,x+26,yy+2,MenuStyle.TEXT);
        }
        String status=list.isEmpty()?Text.tr("pizzamenu.command.players.empty"):Text.tr(ClientPlayerDirectory.complete?"pizzamenu.command.players.full":"pizzamenu.command.players.observed",list.size());
        MenuStyle.text(MenuStyle.trim(status,w-16),x+8,y+116,0xffb5a27a);
    }
    @Override protected void func_73864_a(int x,int y,int button){
        if(players&&button==1){players=false;return;}
        if(MenuControls.right(parent,button))return;
        if(players){
            if(button==1){players=false;return;}
            if(!MenuStyle.inside(x,y,left+12,top+36,popupWidth(),132)){players=false;return;}
            search.func_146192_a(x,y,button);
            if(button==0&&MenuStyle.inside(x,y,left+16,top+78,popupWidth()-8,68)){
                List<PlayerRecord> list=filtered();int row=(y-(top+78))/17;
                if(row>=0&&row<4&&row+playerScroll<list.size()){command.preset(list.get(row+playerScroll).name);players=false;}
            }return;
        }
        if(binding){binding=false;return;}if(button!=0)return;
        if(MenuStyle.inside(x,y,left+width/2-20,top-34,40,34)){
            remember();draft.name=nameValue;draft.command=commandValue;
            field_146297_k.func_147108_a(new ProgramVisuals.Transition(this,new ProgrammingEditorScreen(parent,menu,sector,draft),true));return;
        }
        name.func_146192_a(x,y,button);command.click(x,y,button);
        if(MenuStyle.inside(x,y,left+12,top+24,44,44)){
            remember();if(Loader.isModLoaded("NotEnoughItems"))field_146297_k.func_147108_a(new IconPickerScreen(this));else message=Text.tr("pizzamenu.icon.nei.required");
        }else if(MenuStyle.inside(x,y,left+70,top+51,22,22)){
            remember();field_146297_k.func_147108_a(new KeyboardPickerScreen(this,draft.hotkey,draft.hotkeyModifiers,menu,sector,false));
        }else if(MenuStyle.inside(x,y,left+96,top+51,22,22)){func_146275_d(command.text());message=Text.tr("pizzamenu.command.copied");}
        else if(MenuStyle.inside(x,y,left+122,top+51,22,22))command.paste(func_146277_j());
        else if(MenuStyle.inside(x,y,left+148,top+51,width-160,22)){binding=true;name.func_146195_b(false);command.focus(false);}
        else if(MenuStyle.inside(x,y,left+12,top+81,28,18))command.preset("@p");
        else if(MenuStyle.inside(x,y,left+44,top+81,28,18))command.preset("@a");
        else if(MenuStyle.inside(x,y,left+76,top+81,40,18)){players=true;search.func_146180_a("");search.func_146195_b(true);playerScroll=0;ClientPlayerDirectory.request();}
        else if(MenuStyle.inside(x,y,left+12,top+height-30,width-24,20))save();
    }
    private void save(){
        remember();draft.name=nameValue.trim();draft.command=CommandText.normalize(commandValue);
        if(draft.icon.isEmpty()){message=Text.tr("pizzamenu.icon.title");return;}
        if(!draft.valid()){message=Text.tr("pizzamenu.command.invalid");return;}
        if(ClientProxy.state.hotkeyUsed(draft.hotkey,draft.hotkeyModifiers,menu,sector,false)||draft.hotkey!=0&&draft.hotkey==ClientProxy.OPEN.func_151463_i()){message=Text.tr("pizzamenu.key.used");return;}
        ClientProxy.state.configure(menu,sector,false,draft);MenuControls.back(parent);
    }
    @Override protected void func_73869_a(char c,int key){
        if(players){if(key==Keyboard.KEY_ESCAPE)players=false;else{search.func_146201_a(c,key);playerScroll=0;}return;}
        if(binding){if(Keyboard.isRepeatEvent())return;if(key==Keyboard.KEY_ESCAPE||key==Keyboard.KEY_BACK||key==Keyboard.KEY_DELETE){hotkey(0,0);binding=false;}else if(HotkeyModifiers.bit(key)==0){hotkey(key,HotkeyModifiers.current(key));binding=false;}return;}
        if(key==Keyboard.KEY_ESCAPE){MenuControls.back(parent);return;}
        if(key==Keyboard.KEY_TAB){boolean was=name.func_146206_l();name.func_146195_b(!was);command.focus(was);return;}
        if(!name.func_146201_a(c,key))command.key(c,key);
    }
    @Override public void func_146274_d(){
        super.func_146274_d();int scroll=Mouse.getEventDWheel();if(scroll!=0){if(players)playerScroll=Math.max(0,playerScroll+(scroll<0?1:-1));else command.wheel(scroll);}
    }
    @Override public void icon(ItemStack stack){draft.icon=MenuStyle.encode(stack);}
    @Override public void hotkey(int key,int modifiers){draft.hotkey=key;draft.hotkeyModifiers=key==0?0:modifiers;}
    @Override public boolean func_73868_f(){return false;}
}
