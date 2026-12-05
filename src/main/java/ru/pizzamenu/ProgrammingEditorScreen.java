package ru.pizzamenu;
import net.minecraft.client.gui.*;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
public final class ProgrammingEditorScreen extends GuiScreen implements IconReceiver,HotkeyReceiver {
    private final PizzaMenuScreen parent;private final int menu,sector;private final SlotConfig draft;
    private GuiTextField name;private WrappedCommandField program;
    private int left,top,width,height;private String message="";private boolean binding;
    ProgrammingEditorScreen(PizzaMenuScreen parent,int menu,int sector,SlotConfig draft){this.parent=parent;this.menu=menu;this.sector=sector;this.draft=draft;draft.type="program";}
    public void func_73866_w_(){
        NeiBridge.clearFocus();
        Keyboard.enableRepeatEvents(true);width=Math.min(352,field_146294_l-12);height=Math.min(268,field_146295_m-56);height=Math.max(166,height);left=(field_146294_l-width)/2;top=Math.max(48,(field_146295_m-height)/2+16);
        name=new GuiTextField(field_146289_q,left+70,top+24,width-84,18);name.func_146203_f(48);name.func_146180_a(draft.name);
        program=new WrappedCommandField(field_146289_q,left+12,top+86,width-24,height-124,"");program.programming();program.content(draft.program);
    }
    private void remember(){if(name!=null)draft.name=name.func_146179_b();if(program!=null)draft.program=program.text();}
    public void func_146281_b(){remember();Keyboard.enableRepeatEvents(false);}
    public void func_73876_c(){NeiBridge.clearFocus();name.func_146178_a();}
    public void template(String value){draft.program=value;if(program!=null)program.content(value);}
    public void func_73863_a(int mx,int my,float partial){
        parent.func_73863_a(-100,-100,partial);MenuStyle.overlay(field_146294_l,field_146295_m,0xc0080705);MenuStyle.panel(left,top,width,height);
        MenuStyle.rect(left+1,top+1,width-2,16,0xff302719);MenuStyle.centered(Text.tr("pizzamenu.program.title"),left+width/2,top+4,MenuStyle.TEXT);
        MenuStyle.button("",left+12,top+24,44,44,mx,my,true);MenuStyle.item(MenuStyle.decode(draft.icon),left+34,top+46,1.7f);name.func_146194_f();
        ButtonIcons.button(ButtonIcons.BOOK,left+70,top+51,mx,my);ButtonIcons.button(ButtonIcons.COPY,left+96,top+51,mx,my);ButtonIcons.button(ButtonIcons.PASTE,left+122,top+51,mx,my);ButtonIcons.button(ButtonIcons.KEYBOARD,left+148,top+51,mx,my);
        MenuStyle.button(MenuStyle.trim(binding?Text.tr("pizzamenu.key.capture"):HotkeyModifiers.name(draft.hotkey,draft.hotkeyModifiers),width-190),left+178,top+51,width-190,22,mx,my,true);
        program.draw();MenuStyle.button(Text.tr("pizzamenu.program.save"),left+12,top+height-30,width-24,20,mx,my,true);
        String hint=message;
        if(MenuStyle.inside(mx,my,left+70,top+51,22,22))hint=Text.tr("pizzamenu.program.guide");
        if(MenuStyle.inside(mx,my,left+96,top+51,22,22))hint=Text.tr("pizzamenu.command.copy.hint");
        if(MenuStyle.inside(mx,my,left+122,top+51,22,22))hint=Text.tr("pizzamenu.command.paste.hint");
        if(MenuStyle.inside(mx,my,left+148,top+51,22,22))hint=Text.tr("pizzamenu.keyboard.open");
        MenuStyle.centered(MenuStyle.trim(hint,width-14),left+width/2,top+height-9,0xffddbd74);ProgramVisuals.header(left+width/2,top-3,true);
    }
    protected void func_73864_a(int x,int y,int button){
        if(MenuControls.right(parent,button))return;
        if(button!=0)return;if(binding){binding=false;return;}
        if(MenuStyle.inside(x,y,left+width/2-20,top-48,40,48)){
            remember();field_146297_k.func_147108_a(new ProgramVisuals.Transition(this,new CommandEditorScreen(parent,menu,sector,draft),false));return;
        }
        name.func_146192_a(x,y,button);program.click(x,y,button);
        if(MenuStyle.inside(x,y,left+12,top+24,44,44)){remember();if(cpw.mods.fml.common.Loader.isModLoaded("NotEnoughItems"))field_146297_k.func_147108_a(new IconPickerScreen(this));}
        else if(MenuStyle.inside(x,y,left+70,top+51,22,22)){remember();field_146297_k.func_147108_a(new ProgrammingBookScreen(this));}
        else if(MenuStyle.inside(x,y,left+96,top+51,22,22))func_146275_d(program.text());
        else if(MenuStyle.inside(x,y,left+122,top+51,22,22))program.paste(func_146277_j());
        else if(MenuStyle.inside(x,y,left+148,top+51,22,22)){remember();field_146297_k.func_147108_a(new KeyboardPickerScreen(this,draft.hotkey,draft.hotkeyModifiers,menu,sector,false));}
        else if(MenuStyle.inside(x,y,left+178,top+51,width-190,22)){binding=true;name.func_146195_b(false);program.focus(false);}
        else if(MenuStyle.inside(x,y,left+12,top+height-30,width-24,20))save();
    }
    private void save(){
        remember();try{MacroProgram.compile(draft.program);}catch(MacroProgram.Invalid e){message=Text.tr("pizzamenu.program.line",e.line);return;}
        if(draft.icon.isEmpty()){message=Text.tr("pizzamenu.icon.title");return;}
        if(ClientProxy.state.hotkeyUsed(draft.hotkey,draft.hotkeyModifiers,menu,sector,false)||draft.hotkey!=0&&draft.hotkey==ClientProxy.OPEN.func_151463_i()){message=Text.tr("pizzamenu.key.used");return;}
        draft.type="program";ClientProxy.state.configure(menu,sector,false,draft);MenuControls.back(parent);
    }
    protected void func_73869_a(char c,int key){
        if(binding){if(HotkeyModifiers.bit(key)!=0)return;hotkey(key==Keyboard.KEY_ESCAPE||key==Keyboard.KEY_BACK||key==Keyboard.KEY_DELETE?0:key,HotkeyModifiers.current(key));binding=false;return;}
        if(key==Keyboard.KEY_ESCAPE){MenuControls.back(parent);return;}
        if(key==Keyboard.KEY_TAB){boolean focused=name.func_146206_l();name.func_146195_b(!focused);program.focus(focused);return;}
        if(!name.func_146201_a(c,key))program.key(c,key);
    }
    public void func_146274_d(){super.func_146274_d();int wheel=Mouse.getEventDWheel();if(wheel!=0)program.wheel(wheel);}
    public void icon(ItemStack stack){draft.icon=MenuStyle.encode(stack);}
    public void hotkey(int key,int modifiers){draft.hotkey=key;draft.hotkeyModifiers=key==0?0:modifiers;}
    public boolean func_73868_f(){return false;}
}
