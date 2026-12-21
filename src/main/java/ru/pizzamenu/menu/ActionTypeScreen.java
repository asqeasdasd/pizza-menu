package ru.pizzamenu.menu;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.Text;
import ru.pizzamenu.anchor.AnchorEditorScreen;
import ru.pizzamenu.anchor.AnchorWire;
import ru.pizzamenu.command.CommandEditorScreen;
import ru.pizzamenu.dimension.TeleportEditorScreen;
import ru.pizzamenu.program.ProgrammingEditorScreen;

import ru.pizzamenu.menu.Wheel;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;

public class ActionTypeScreen extends GuiScreen {
    private final PizzaMenuScreen parent;
    private final int menu, sector;
    private final boolean small;
    private Wheel wheel;
    private final float[] hover=new float[4];
    private long last;
    private String message="";
    public ActionTypeScreen(PizzaMenuScreen parent,int menu,int sector,boolean small) {
        this.parent=parent; this.menu=menu; this.sector=sector; this.small=small;
    }
    private SlotConfig current(){return ClientProxy.state.slot(menu,sector,small);}

    GuiScreen editorForCurrent(){
        SlotConfig current=current();
        if(current==null)return null;
        if(current.isProgram())return new ProgrammingEditorScreen(parent,menu,sector,current.copy());
        if(current.isCommand())return new CommandEditorScreen(parent,menu,sector);
        if(current.isAnchor())return new AnchorEditorScreen(parent,menu,sector);
        return new TeleportEditorScreen(parent,menu,sector,small);
    }
    @Override public void drawScreen(int mx,int my,float partial) {
        parent.drawScreen(-100,-100,partial); MenuStyle.overlay(width,height,0xb0080705);
        Wheel main=parent.mainWheel();
        boolean configured=current()!=null;
        wheel=configured?Wheel.configuredSettings(main.x,main.y,main.radius):Wheel.settings(main.x,main.y,main.radius);
        int active=wheel.hit(mx,my); long now=System.nanoTime(); float dt=last==0?1:Math.min(1,(now-last)/100000000f); last=now;
        String[] names=configured?new String[]{Text.tr("pizzamenu.sector.edit"),Text.tr("pizzamenu.reset")}
            :new String[]{Text.tr("pizzamenu.type.teleport"),Text.tr("pizzamenu.type.commands"),Text.tr("pizzamenu.type.anchor"),Text.tr("pizzamenu.delete")};
        for(int i=0;i<wheel.count;i++) {
            hover[i]+=((i==active?1:0)-hover[i])*dt; wheel.sector(i,hover[i],configured||i<2||i==2&&AnchorWire.supported,false);
            int x=wheel.px(i,.57,hover[i]), y=wheel.py(i,.57,hover[i]);
            if(configured&&i==0)MenuStyle.gear(x,y,1.25f);
            else if(configured)MenuStyle.barrier(x,y,1.2f);
            else if(i==0) MenuStyle.item(new ItemStack(GameRegistry.findItem("minecraft","ender_pearl")),x,y,1.2f);
            else if(i==1) MenuStyle.item(new ItemStack(GameRegistry.findBlock("minecraft","command_block")),x,y,1.2f);
            else if(i==2) MenuStyle.anchor(x,y,1.2f);
            else MenuStyle.barrier(x,y,1.2f);
            if(!configured&&i==2) wheel.caption(i,names[i],hover[i]); else wheel.label(i,names[i],hover[i]);
            MenuStyle.centered(Integer.toString(i+1),wheel.px(i,.33,hover[i]),wheel.py(i,.33,hover[i])-4,MenuStyle.TEXT);
        }
        MenuStyle.centered(Text.tr("pizzamenu.configure.prefix")+(small?Text.tr("pizzamenu.menu.word"):Text.tr("pizzamenu.sector.word"))+PizzaMenuScreen.label(menu,sector),wheel.x,wheel.y-wheel.radius-22,MenuStyle.TEXT);
        MenuStyle.centered(MenuStyle.trim(message.isEmpty()?Text.tr(configured?"pizzamenu.type.edit_hint":"pizzamenu.type.hint"):message,width-16),wheel.x,wheel.y+wheel.radius+14,MenuStyle.TEXT);
    }
    private void choose(int i) {
        if(current()!=null){
            if(i==0)mc.displayGuiScreen(editorForCurrent());
            else if(i==1){ClientProxy.state.resetOrDelete(menu,sector);MenuControls.back(parent);}
            return;
        }
        if(i==0) mc.displayGuiScreen(new TeleportEditorScreen(parent,menu,sector,small));
        else if(i==1) {SlotConfig current=ClientProxy.state.slot(menu,sector,false);mc.displayGuiScreen(current!=null&&current.isProgram()?new ProgrammingEditorScreen(parent,menu,sector,current.copy()):new CommandEditorScreen(parent,menu,sector));}
        else if(i==2) mc.displayGuiScreen(new AnchorEditorScreen(parent,menu,sector));
        else if(i==3) { ClientProxy.state.resetOrDelete(menu,sector); MenuControls.back(parent); }
        else if(i>=0) message=Text.tr("pizzamenu.later");
    }
    @Override protected void mouseClicked(int x,int y,int button) {
        if(button==1) MenuControls.back(parent);
        else if(button==0 && wheel!=null) choose(wheel.hit(x,y));
    }
    @Override protected void keyTyped(char c,int key) {
        if(key==Keyboard.KEY_ESCAPE) MenuControls.back(parent);
        else if(key>=Keyboard.KEY_1&&key<=(current()!=null?Keyboard.KEY_2:Keyboard.KEY_4)) choose(key-Keyboard.KEY_1);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
