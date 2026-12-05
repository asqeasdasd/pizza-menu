package ru.pizzamenu;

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
    @Override public void func_73863_a(int mx,int my,float partial) {
        parent.func_73863_a(-100,-100,partial); MenuStyle.overlay(field_146294_l,field_146295_m,0xb0080705);
        Wheel main=parent.mainWheel();
        wheel=Wheel.settings(main.x,main.y,main.radius);
        int active=wheel.hit(mx,my); long now=System.nanoTime(); float dt=last==0?1:Math.min(1,(now-last)/100000000f); last=now;
        String[] names={Text.tr("pizzamenu.type.teleport"),Text.tr("pizzamenu.type.commands"),Text.tr("pizzamenu.type.anchor"),ClientProxy.state.slot(menu,sector,false)==null?Text.tr("pizzamenu.delete"):Text.tr("pizzamenu.reset")};
        for(int i=0;i<4;i++) {
            hover[i]+=((i==active?1:0)-hover[i])*dt; wheel.sector(i,hover[i],i<2||i==2&&AnchorWire.supported,false);
            int x=wheel.px(i,.57,hover[i]), y=wheel.py(i,.57,hover[i]);
            if(i==0) MenuStyle.item(new ItemStack(GameRegistry.findItem("minecraft","ender_pearl")),x,y,1.2f);
            else if(i==1) MenuStyle.item(new ItemStack(GameRegistry.findBlock("minecraft","command_block")),x,y,1.2f);
            else if(i==2) MenuStyle.anchor(x,y,1.2f);
            else MenuStyle.barrier(x,y,1.2f);
            if(i==2) wheel.caption(i,names[i],hover[i]); else wheel.label(i,names[i],hover[i]);
            MenuStyle.centered(Integer.toString(i+1),wheel.px(i,.33,hover[i]),wheel.py(i,.33,hover[i])-4,MenuStyle.TEXT);
        }
        MenuStyle.centered(Text.tr("pizzamenu.configure.prefix")+(small?Text.tr("pizzamenu.menu.word"):Text.tr("pizzamenu.sector.word"))+PizzaMenuScreen.label(menu,sector),wheel.x,wheel.y-wheel.radius-22,MenuStyle.TEXT);
        MenuStyle.centered(message.isEmpty()?Text.tr("pizzamenu.type.hint"):message,wheel.x,wheel.y+wheel.radius+14,MenuStyle.TEXT);
    }
    private void choose(int i) {
        if(i==0) field_146297_k.func_147108_a(new TeleportEditorScreen(parent,menu,sector,small));
        else if(i==1) {SlotConfig current=ClientProxy.state.slot(menu,sector,false);field_146297_k.func_147108_a(current!=null&&current.isProgram()?new ProgrammingEditorScreen(parent,menu,sector,current.copy()):new CommandEditorScreen(parent,menu,sector));}
        else if(i==2) field_146297_k.func_147108_a(new AnchorEditorScreen(parent,menu,sector));
        else if(i==3) { ClientProxy.state.resetOrDelete(menu,sector); MenuControls.back(parent); }
        else if(i>=0) message=Text.tr("pizzamenu.later");
    }
    @Override protected void func_73864_a(int x,int y,int button) {
        if(button==1) MenuControls.back(parent);
        else if(button==0 && wheel!=null) choose(wheel.hit(x,y));
    }
    @Override protected void func_73869_a(char c,int key) {
        if(key==Keyboard.KEY_ESCAPE) MenuControls.back(parent);
        else if(key>=Keyboard.KEY_1&&key<=Keyboard.KEY_4) choose(key-Keyboard.KEY_1);
    }
    @Override public boolean func_73868_f() { return false; }
}
