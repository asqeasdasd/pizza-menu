package ru.pizzamenu.input;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;
import ru.pizzamenu.menu.PizzaMenuScreen;
import ru.pizzamenu.menu.SlotConfig;

import ru.pizzamenu.menu.HotkeyUsage;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import java.util.*;

/** A standalone styled keyboard; optionally understands Controlling's ComboKeyBinding API. */
public final class KeyboardPickerScreen extends GuiScreen {
    private static final int WIDTH=640,HEIGHT=328;
    private final GuiScreen parent;
    private final int menu,sector;
    private final boolean small;
    private final List<Key> keys=new ArrayList<Key>();
    private HotkeyUsage usage;
    private int chosen,modifiers,page;
    private float scale;
    private int left,top;
    private String message="";
    private static final class Key {
        final int code,x,y,w;final String label;
        Key(int code,String label,int x,int y,int w){this.code=code;this.label=label;this.x=x;this.y=y;this.w=w;}
    }
    public KeyboardPickerScreen(GuiScreen parent,int chosen,int modifiers,int menu,int sector,boolean small) {
        this.parent=parent;this.chosen=chosen;this.modifiers=modifiers;this.menu=menu;this.sector=sector;this.small=small;
    }
    @Override public void initGui() {
        scale=Math.min(1.5f,Math.min((width-12)/(float)WIDTH,(height-12)/(float)HEIGHT));
        left=(int)((width-WIDTH*scale)/2);top=(int)((height-HEIGHT*scale)/2);
        collect();layout();
    }
    private void collect() {
        usage=new HotkeyUsage();
        for(KeyBinding key:mc.gameSettings.keyBindings) {
            int modifier=-1;
            try {
                Object value=key.getClass().getMethod("controlling$getKeyModifier").invoke(key);
                String name=((Enum)value).name();
                modifier=name.equals("CONTROL")?1:name.equals("SHIFT")?2:name.equals("ALT")?4:0;
            } catch(ReflectiveOperationException ignored) { }
            usage.add(key.getKeyCode(),modifier,Text.tr(key.getKeyDescription()));
        }
        for(int i=0;i<104;i++) {
            boolean mini=i>=96;int m=mini?0:i/12,s=mini?i-96:i%12;
            if(mini==small && s==sector && (mini||m==menu))continue;
            if(!mini&&ClientProxy.state.deleted(m,s))continue;
            SlotConfig config=ClientProxy.state.slot(m,s,mini);if(config==null||config.hotkey==0)continue;
            String label=mini?Text.tr("pizzamenu.kb.menu",s+1):Text.tr("pizzamenu.kb.sector",m+1,PizzaMenuScreen.label(m,s));
            if(!config.name.isEmpty())label+=" • "+config.name;
            usage.add(config.hotkey,config.hotkeyModifiers,label);
        }
    }
    private void row(int row,String definition) {
        String[] cells=definition.split(" ");float units=0;
        for(String cell:cells){String[] p=cell.split(":");units+=p.length>2?Float.parseFloat(p[2]):1;}
        float x=10,unit=620/units;
        for(String cell:cells) {
            String[] p=cell.split(":");float width=unit*(p.length>2?Float.parseFloat(p[2]):1);
            int code=Keyboard.getKeyIndex(p[0]);
            if(code>0)keys.add(new Key(code,p.length>1?p[1]:p[0],(int)x,76+row*27,(int)width-3));
            x+=width;
        }
    }
    private void layout() {
        keys.clear();
        if(page==0) {
            row(0,"ESCAPE:Esc:1.3 F1 F2 F3 F4 F5 F6 F7 F8 F9 F10 F11 F12");
            row(1,"GRAVE:` 1 2 3 4 5 6 7 8 9 0 MINUS:- EQUALS:= BACK:Back:1.7");
            row(2,"TAB:Tab:1.5 Q W E R T Y U I O P LBRACKET:[ RBRACKET:] BACKSLASH:BSL:1.2");
            row(3,"CAPITAL:Caps:1.8 A S D F G H J K L SEMICOLON:; APOSTROPHE:' RETURN:Enter:2");
            row(4,"LSHIFT:Shift:2.3 Z X C V B N M COMMA:, PERIOD:. SLASH:/ RSHIFT:Shift:2.6");
            row(5,"LCONTROL:Ctrl:1.5 LMETA:Win:1.3 LMENU:Alt:1.3 SPACE:Space:7 RMENU:Alt:1.3 RMETA:Win:1.3 RCONTROL:Ctrl:1.5");
        } else if(page==1) {
            row(0,"NUMLOCK:NumLock DIVIDE:/ MULTIPLY:* SUBTRACT:-");
            row(1,"NUMPAD7:7 NUMPAD8:8 NUMPAD9:9 ADD:+");
            row(2,"NUMPAD4:4 NUMPAD5:5 NUMPAD6:6 NUMPADENTER:Enter");
            row(3,"NUMPAD1:1 NUMPAD2:2 NUMPAD3:3 DECIMAL:.");
            row(4,"NUMPAD0:0:2 NUMPADEQUALS:= NUMPADCOMMA:,");
        } else {
            row(0,"SYSRQ:PrtSc SCROLL:Scroll PAUSE:Pause");
            row(1,"INSERT:Ins HOME:Home PRIOR:PgUp");row(2,"DELETE:Del END:End NEXT:PgDn");
            row(3,"UP:Up LEFT:Left DOWN:Down RIGHT:Right");
            row(4,"F13 F14 F15 F16 F17 F18");row(5,"F19 F20 F21 F22 F23 F24");
        }
    }
    private Key hovered(int x,int y) {for(Key key:keys)if(MenuStyle.inside(x,y,key.x,key.y,key.w,24))return key;return null;}
    private boolean ownConflict() {
        return chosen!=0 && (chosen==ClientProxy.OPEN.getKeyCode()||ClientProxy.state.hotkeyUsed(chosen,modifiers,menu,sector,small));
    }
    @Override public void drawScreen(int mx,int my,float partial) {
        parent.drawScreen(-100,-100,partial);MenuStyle.overlay(width,height,0xc0080705);
        int x=(int)((mx-left)/scale),y=(int)((my-top)/scale);
        GL11.glPushMatrix();GL11.glTranslatef(left,top,0);GL11.glScalef(scale,scale,1);
        MenuStyle.panel(0,0,WIDTH,HEIGHT);MenuStyle.text(Text.tr("pizzamenu.kb.title"),10,14,MenuStyle.TEXT);
        String[] pages={"pizzamenu.kb.main","pizzamenu.kb.numpad","pizzamenu.kb.aux"};
        for(int i=0;i<3;i++)colored(Text.tr(pages[i]),337+i*97,8,92,23,page==i?0xffb99a30:0xff39342b,x,y);
        MenuStyle.text(Text.tr("pizzamenu.kb.modifier"),10,49,MenuStyle.TEXT);
        colored(Text.tr("pizzamenu.kb.none"),114,41,120,24,modifiers==0?0xffb99a30:0xff39342b,x,y);
        for(int i=0;i<3;i++)colored(new String[]{"Ctrl","Shift","Alt"}[i],238+i*130,41,125,24,(modifiers&(1<<i))!=0?0xffb99a30:0xff39342b,x,y);
        Key hover=hovered(x,y);
        for(Key key:keys) {
            int count=usage.count(key.code,modifiers),color=key.code==chosen?0xffc4a32c:count>1?0xff8e3431:count==1?0xff38683a:0xff47443f;
            colored(key.label,key.x,key.y,key.w,24,color,x,y);
        }
        String[] legends={"pizzamenu.kb.free","pizzamenu.kb.bound","pizzamenu.kb.conflict","pizzamenu.kb.selected"};
        int[] colors={0xff47443f,0xff38683a,0xff8e3431,0xffc4a32c};
        for(int i=0;i<4;i++){MenuStyle.rect(12+i*155,247,8,8,colors[i]);MenuStyle.text(Text.tr(legends[i]),24+i*155,247,MenuStyle.TEXT);}
        MenuStyle.text(Text.tr("pizzamenu.kb.choice",HotkeyModifiers.name(chosen,modifiers)),12,265,MenuStyle.TEXT);
        String hint=message;
        if(hover!=null) {
            List<String> labels=usage.labels(hover.code,modifiers);
            hint=labels.isEmpty()?Text.tr("pizzamenu.kb.available"):Text.tr("pizzamenu.kb.used",String.join(" • ",labels));
        } else if(hint.isEmpty()&&chosen!=0&&usage.count(chosen,modifiers)>0)hint=Text.tr("pizzamenu.kb.warning");
        MenuStyle.text(MenuStyle.trim(hint,615),12,281,0xffddbd74);
        MenuStyle.button(Text.tr("pizzamenu.kb.clear"),10,300,155,20,x,y,true);
        MenuStyle.button(Text.tr("pizzamenu.kb.cancel"),310,300,155,20,x,y,true);
        MenuStyle.button(Text.tr("pizzamenu.kb.apply"),475,300,155,20,x,y,!ownConflict());
        GL11.glPopMatrix();
    }
    private static void colored(String text,int x,int y,int w,int h,int color,int mx,int my) {
        MenuStyle.rect(x,y,w,h,MenuStyle.inside(mx,my,x,y,w,h)?MenuStyle.GOLD:0xff887a5c);
        MenuStyle.rect(x+1,y+1,w-2,h-2,color);MenuStyle.centered(MenuStyle.trim(text,w-6),x+w/2,y+(h-8)/2,0xfff5e9d0);
    }
    @Override protected void mouseClicked(int mx,int my,int button) {
        if(MenuControls.right(parent,button))return;
        if(button!=0)return;
        int x=(int)((mx-left)/scale),y=(int)((my-top)/scale);
        for(int i=0;i<3;i++)if(MenuStyle.inside(x,y,337+i*97,8,92,23)){page=i;layout();return;}
        if(MenuStyle.inside(x,y,114,41,120,24)){modifiers=0;message="";return;}
        for(int i=0;i<3;i++)if(MenuStyle.inside(x,y,238+i*130,41,125,24)){modifiers^=1<<i;modifiers&=~HotkeyModifiers.bit(chosen);message="";return;}
        Key key=hovered(x,y);if(key!=null){chosen=key.code;modifiers&=~HotkeyModifiers.bit(chosen);message="";return;}
        if(MenuStyle.inside(x,y,10,300,155,20)){chosen=0;modifiers=0;message="";}
        else if(MenuStyle.inside(x,y,310,300,155,20))MenuControls.back(parent);
        else if(MenuStyle.inside(x,y,475,300,155,20)) {
            if(ownConflict()){message=Text.tr("pizzamenu.key.used");return;}
            ((HotkeyReceiver)parent).hotkey(chosen,modifiers);MenuControls.back(parent);
        }
    }
    @Override protected void keyTyped(char c,int key) {
        if(key==Keyboard.KEY_ESCAPE){MenuControls.back(parent);return;}
        if(Keyboard.isRepeatEvent()||HotkeyModifiers.bit(key)!=0)return;
        chosen=key;modifiers=HotkeyModifiers.current(key);message="";
    }
    @Override public boolean doesGuiPauseGame(){return false;}
}
