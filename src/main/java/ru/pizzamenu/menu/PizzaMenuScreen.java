package ru.pizzamenu.menu;

import ru.pizzamenu.ClientProxy;
import ru.pizzamenu.Text;
import ru.pizzamenu.resonance.ResonanceEffect;
import ru.pizzamenu.share.ClientShares;
import ru.pizzamenu.share.ShareData;

import ru.pizzamenu.menu.Reorder;
import ru.pizzamenu.menu.Wheel;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class PizzaMenuScreen extends GuiScreen {
    static final String[] LABELS={"1","2","3","4","5","6","7","8","9","0","-","="};
    public static String label(int menu,int id) {
        int[] shown=ClientProxy.state.visible(menu);
        for(int i=0;i<shown.length;i++) if(shown[i]==id) return LABELS[i];
        return "";
    }
    private final float[] animation=new float[20];
    private long lastFrame;
    private boolean dragSmall;
    private int trackedMenu=-1;
    private float ghostX,ghostY;
    private final float[] contentX=new float[20],contentY=new float[20];
    private final boolean[] contentReady=new boolean[20];
    private Wheel big, small;
    private int pointerX,pointerY;
    private String status="";
    private int dragged=-1, shake=-1;
    private long shakeStart;
    private void layout() {
        int r=Math.max(24,Math.min(124,Math.min((int)(width*.275),height/2-31)));
        int sr=Math.max(16,(int)(r*.49));
        big=new Wheel((int)(width*.56),height/2,r,ClientProxy.state.visible(ClientProxy.state.activeMenu).length);
        small=new Wheel(Math.max(sr+8,big.x-r-sr-13),big.y-r+sr,sr,8);
    }
    Wheel mainWheel() { layout(); return big; }
    @Override public void drawScreen(int mx,int my,float partial) {
        pointerX=mx;pointerY=my;layout(); MenuStyle.overlay(width,height,0x880c0b08);
        long now=System.nanoTime(); float amount=lastFrame==0?1:Math.min(1,(now-lastFrame)/100000000f); lastFrame=now;
        if(trackedMenu!=ClientProxy.state.activeMenu){for(int i=0;i<12;i++)contentReady[i]=false;trackedMenu=ClientProxy.state.activeMenu;}
        draw(big,mx,my,false,amount); draw(small,mx,my,true,amount);
        if(dragged>=0) {
            Wheel wheel=dragSmall?small:big;
            ghostX+=(mx-ghostX)*Math.min(1,amount*1.7f);ghostY+=(my-ghostY)*Math.min(1,amount*1.7f);
            SlotConfig c=ClientProxy.state.slot(ClientProxy.state.activeMenu,dragged,dragSmall);
            int gx=(int)ghostX,gy=(int)ghostY;
            MenuStyle.rect(gx-13,gy-13,28,28,0x8820180c);MenuStyle.rect(gx-12,gy-12,25,25,MenuStyle.GOLD);MenuStyle.rect(gx-11,gy-11,23,23,0xe02b2419);
            if(c==null){if(dragSmall)MenuStyle.centered(Integer.toString(dragged+1),gx,gy-4,MenuStyle.TEXT);else MenuStyle.lock(gx,gy,1);}
            else MenuStyle.sectorIcon(c,gx,gy,1.15f);
            int boundary=wheel.insertion(mx,my),target=wheel.hit(mx,my);
            if(boundary>=0){
                double angle=-Math.PI/2+Math.PI*2*(boundary-.5)/wheel.count;
                for(int radius=(int)(wheel.radius*.29);radius<wheel.radius+5;radius++){
                    int x=wheel.x+(int)(Math.cos(angle)*radius),y=wheel.y+(int)(Math.sin(angle)*radius);
                    MenuStyle.rect(x-1,y-1,3,3,0x5532dab2);MenuStyle.rect(x,y,1,1,0xffffdf8d);
                }
                status=Text.tr("pizzamenu.drag.insert");
            }else status=target>=0?Text.tr("pizzamenu.drag.swap"):Text.tr("pizzamenu.drag.cancel");
        }
        SlotConfig menu=ClientProxy.state.slot(0,ClientProxy.state.activeMenu,true);
        String title=menu!=null&&!menu.name.trim().isEmpty()?menu.name:Text.tr("pizzamenu.menu.prefix")+(ClientProxy.state.activeMenu+1);
        MenuStyle.centered(MenuStyle.trim(title,Math.max(40,big.radius*2)),big.x,big.y-big.radius-22,MenuStyle.TEXT);
        MenuStyle.centered(Text.tr("pizzamenu.menus"),small.x,small.y-small.radius-15,MenuStyle.TEXT);
        MenuStyle.centered(Integer.toString(ClientProxy.state.activeMenu+1),small.x,small.y-4,MenuStyle.TEXT);
        MenuStyle.centered(status.isEmpty()?Text.tr("pizzamenu.wheel.hint"):status,width/2,big.y+big.radius+10,MenuStyle.TEXT);
        MenuStyle.centered(Text.tr("pizzamenu.wheel.keys"),width/2,big.y+big.radius+22,0xffae9b76);
        ClientShares.draw(mx,my);
    }
    private int[] preview(Wheel wheel,boolean mini,int mx,int my){
        int[] ids=mini?new int[]{0,1,2,3,4,5,6,7}:ClientProxy.state.visible(ClientProxy.state.activeMenu);
        if(dragged<0||dragSmall!=mini)return ids;
        int boundary=wheel.insertion(mx,my),target=wheel.hit(mx,my);
        return boundary>=0?Reorder.move(ids,dragged,boundary,true):target>=0?Reorder.move(ids,dragged,target,false):ids;
    }
    private void draw(Wheel wheel,int mx,int my,boolean mini,float amount) {
        int hover=wheel.hit(mx,my),offset=mini?12:0;
        int[] shown=preview(wheel,mini,mx,my);
        for(int i=0;i<wheel.count;i++){
            animation[offset+i]+=((i==hover?1:0)-animation[offset+i])*amount;
            int id=shown[i],key=offset+id;
            SlotConfig c=ClientProxy.state.slot(ClientProxy.state.activeMenu,id,mini);float a=animation[offset+i];
            boolean moving=dragged>=0&&mini==dragSmall&&id==dragged;
            boolean replacement=dragged>=0&&mini==dragSmall&&wheel.insertion(mx,my)<0&&hover==i;
            GL11.glPushMatrix();
            if(!mini&&shake==id){double t=(System.nanoTime()-shakeStart)/1e9;if(t<.38)GL11.glTranslatef((float)(Math.sin(t*90)*3*(1-t/.38)),0,0);}
            wheel.sector(i,moving?0:a,!moving&&(mini||c!=null),replacement||(mini?id==ClientProxy.state.activeMenu:id==ClientProxy.state.selected()));
            MenuStyle.centered(mini?Integer.toString(i+1):LABELS[i],wheel.px(i,.43,a),wheel.py(i,.43,a)-4,0xffd1c19d);
            int x=wheel.px(i,.65,a),y=wheel.py(i,.65,a);float scale=mini?.55f:Math.min(1.1f,wheel.radius/100f);
            if(!contentReady[key]){contentX[key]=x;contentY[key]=y;contentReady[key]=true;}
            float ease=Math.min(1,amount*1.2f);
            double currentAngle=Math.atan2(contentY[key]-wheel.y,contentX[key]-wheel.x),targetAngle=Math.atan2(y-wheel.y,x-wheel.x);
            double delta=Math.atan2(Math.sin(targetAngle-currentAngle),Math.cos(targetAngle-currentAngle));
            double radius=Math.hypot(contentX[key]-wheel.x,contentY[key]-wheel.y),targetRadius=Math.hypot(x-wheel.x,y-wheel.y);
            double angle=currentAngle+delta*ease;radius+=(targetRadius-radius)*ease;
            contentX[key]=(float)(wheel.x+Math.cos(angle)*radius);contentY[key]=(float)(wheel.y+Math.sin(angle)*radius);
            if(!moving){
                GL11.glPushMatrix();GL11.glTranslatef(contentX[key]-x,contentY[key]-y,0);
                if(c!=null&&c.isAnchor()&&c.anchorResonant)ResonanceEffect.shake(ClientProxy.state.activeMenu*12+id);
                if(c==null){if(!mini)MenuStyle.lock(x,y,scale);}else if(!c.icon.isEmpty())MenuStyle.sectorIcon(c,x,y,scale);
                wheel.label(i,c==null?"":c.name,a);
                if(c!=null&&c.isAnchor()&&c.anchorResonant)ResonanceEffect.glitch(x-12,y-12,24,24,id);
                GL11.glPopMatrix();
            }
            GL11.glPopMatrix();
        }
    }
    @Override protected void mouseClicked(int x,int y,int button) {
        layout(); int b=big.hit(x,y), s=small.hit(x,y);
        if(button==0&&ClientShares.active()){ClientShares.place(ClientProxy.state.activeMenu,b<0?-1:ClientProxy.state.visible(ClientProxy.state.activeMenu)[b],s);return;}
        if(button==0 && (b>=0||s>=0) && (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))) {
            dragSmall=s>=0;dragged=dragSmall?s:ClientProxy.state.visible(ClientProxy.state.activeMenu)[b];ghostX=x;ghostY=y;return;
        }
        if(dragged>=0) return;
        if(button==2 && s>=0) mc.displayGuiScreen(new MenuEditorScreen(this,s));
        else if(button==2 && b>=0) mc.displayGuiScreen(new ActionTypeScreen(this,ClientProxy.state.activeMenu,ClientProxy.state.visible(ClientProxy.state.activeMenu)[b],false));
        else if(button==1) close();
        else if(button==0) {
            if(s>=0) { ClientProxy.state.switchMenu(s); status=""; }
            else if(b>=0) select(ClientProxy.state.visible(ClientProxy.state.activeMenu)[b]);
        }
    }
    @Override protected void keyTyped(char c,int key) {
        if(key==Keyboard.KEY_L&&(Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)||Keyboard.isKeyDown(Keyboard.KEY_RCONTROL))&&!Keyboard.isRepeatEvent()){layout();int b=big.hit(pointerX,pointerY),s=small.hit(pointerX,pointerY);int m=s>=0?s:ClientProxy.state.activeMenu;ShareData data=ClientProxy.state.exportShare(m,b>=0?ClientProxy.state.visible(ClientProxy.state.activeMenu)[b]:0,b<0||s>=0);if(data!=null){if(data.menu&&(data.icon==null||data.icon.name.trim().isEmpty()))data.name=Text.tr("pizzamenu.menu.prefix")+(m+1);else if(data.name.trim().isEmpty())data.name=Text.tr("pizzamenu.sector.word")+label(m,ClientProxy.state.visible(m)[b]);ClientShares.publish(data);}return;}
        if(dragged>=0) { if(key==Keyboard.KEY_ESCAPE) { dragged=-1; status=""; } return; }
        if(key==Keyboard.KEY_ESCAPE) { close(); return; }
        if(key>=Keyboard.KEY_1 && key<=Keyboard.KEY_EQUALS) {
            int[] shown=ClientProxy.state.visible(ClientProxy.state.activeMenu); int position=key-Keyboard.KEY_1;
            if(position<shown.length) select(shown[position]);
        }
    }
    @Override protected void mouseMovedOrUp(int x,int y,int button) {
        if(button!=0||dragged<0) return;
        layout();Wheel wheel=dragSmall?small:big;int boundary=wheel.insertion(x,y),target=wheel.hit(x,y);
        int key=(dragSmall?12:0)+dragged;contentX[key]=ghostX;contentY[key]=ghostY;contentReady[key]=true;
        if(dragSmall){
            int[] order=boundary>=0?Reorder.move(new int[]{0,1,2,3,4,5,6,7},dragged,boundary,true):target>=0?Reorder.move(new int[]{0,1,2,3,4,5,6,7},dragged,target,false):new int[]{0,1,2,3,4,5,6,7};
            float[] oldX=contentX.clone(),oldY=contentY.clone();boolean[] oldReady=contentReady.clone();
            if(boundary>=0)ClientProxy.state.moveMenu(dragged,boundary,true);else if(target>=0)ClientProxy.state.moveMenu(dragged,target,false);
            for(int i=0;i<8;i++){contentX[12+i]=oldX[12+order[i]];contentY[12+i]=oldY[12+order[i]];contentReady[12+i]=oldReady[12+order[i]];}
            trackedMenu=ClientProxy.state.activeMenu;
        }else{
            if(boundary>=0)ClientProxy.state.move(ClientProxy.state.activeMenu,dragged,boundary,true);
            else if(target>=0)ClientProxy.state.move(ClientProxy.state.activeMenu,dragged,target,false);
        }
        if(boundary>=0||target>=0)mc.thePlayer.playSound("random.click",.25f,1.25f);
        dragged=-1; status="";
    }
    @Override public void handleMouseInput(){
        super.handleMouseInput();int scroll=Mouse.getEventDWheel();
        if(scroll==0||dragged>=0||mc.currentScreen!=this)return;
        ClientProxy.state.switchMenu((ClientProxy.state.activeMenu+(scroll<0?1:7))%8);
        status="";java.util.Arrays.fill(animation,0);shake=-1;
    }
    private void select(int index) {
        if(ClientProxy.state.deleted(ClientProxy.state.activeMenu,index)) return;
        SlotConfig config=ClientProxy.state.slot(ClientProxy.state.activeMenu,index,false);
        if(config==null) {
            status=Text.tr("pizzamenu.wheel.locked"); shake=index; shakeStart=System.nanoTime();
            mc.thePlayer.playSound("random.door_close",.45f,1.8f);
            mc.thePlayer.playSound("random.click",.35f,.7f); return;
        }
        ClientProxy.state.select(index); close(); SectorActions.activate(config);
    }
    private void close() { ClientShares.cancel();MenuControls.back(null); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
