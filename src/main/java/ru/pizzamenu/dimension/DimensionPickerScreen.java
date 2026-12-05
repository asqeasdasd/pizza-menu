package ru.pizzamenu.dimension;

import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;

import ru.pizzamenu.dimension.Dimensions;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import java.util.*;

public final class DimensionPickerScreen extends GuiScreen {
    private final TeleportEditorScreen parent;
    private final int selected;
    private List<Integer> ids;
    private int left,top,panelWidth,panelHeight,columns,rows,page,hover=-1;
    private long hoverStart;
    public DimensionPickerScreen(TeleportEditorScreen parent,int selected) { this.parent=parent;this.selected=selected; }
    @Override public void initGui() {
        Set<Integer> known=ClientVisits.ids(); known.add(selected);
        try { known.addAll(Arrays.asList(net.minecraftforge.common.DimensionManager.getStaticDimensionIDs())); } catch(RuntimeException ignored) { }
        ids=Dimensions.ordered(known);
        for(java.util.Iterator<Integer> iterator=ids.iterator();iterator.hasNext();) {
            int id=iterator.next();
            try {
                if(net.minecraftforge.common.DimensionManager.isDimensionRegistered(id)) {
                    net.minecraft.world.WorldProvider provider=net.minecraftforge.common.DimensionManager.createProviderFor(id);
                    if(Dimensions.excluded(id,provider.getDimensionName(),provider.getClass().getName())) iterator.remove();
                }
            } catch(RuntimeException ignored) { }
        }
        panelWidth=Math.min(430,width-16);panelHeight=Math.min(260,height-16);
        left=(width-panelWidth)/2;top=(height-panelHeight)/2;
        columns=Math.max(3,(panelWidth-20)/48); rows=Math.max(1,(panelHeight-86)/46);
        page=Math.min(page,pages()-1);hover=-1;
    }
    private int capacity() { return columns*rows; }
    private int pages() { return Math.max(1,(ids.size()+capacity()-1)/capacity()); }
    private int cell(int mx,int my) {
        int gridLeft=left+(panelWidth-columns*48)/2,gridTop=top+29;
        if(mx<gridLeft||mx>=gridLeft+columns*48||my<gridTop||my>=gridTop+rows*46) return -1;
        int index=page*capacity()+(my-gridTop)/46*columns+(mx-gridLeft)/48;
        return index<ids.size()?index:-1;
    }
    @Override public void drawScreen(int mx,int my,float partial) {
        parent.drawScreen(-100,-100,partial);MenuStyle.overlay(width,height,0xb0080705);
        MenuStyle.panel(left,top,panelWidth,panelHeight);
        MenuStyle.centered(Text.tr("pizzamenu.world.title"),left+panelWidth/2,top+10,MenuStyle.TEXT);
        int over=cell(mx,my);if(over!=hover) { hover=over;hoverStart=System.nanoTime(); }
        float progress=Math.min(1,(System.nanoTime()-hoverStart)/180000000f);
        for(int n=0;n<capacity();n++) {
            int i=page*capacity()+n;if(i>=ids.size()) break;
            int x=left+(panelWidth-columns*48)/2+(n%columns)*48+24,y=top+29+(n/columns)*46+21,id=ids.get(i);
            if(id==selected) { MenuStyle.rect(x-20,y-19,40,40,MenuStyle.GOLD);MenuStyle.rect(x-19,y-18,38,38,0xff302719); }
            PlanetIcons.draw(id,x,y-5,i==hover?1+progress*.12f:1,!ClientVisits.has(id));
            MenuStyle.centered(Integer.toString(id),x,y+14,ClientVisits.has(id)?MenuStyle.TEXT:0xff797368);
        }
        int infoY=top+panelHeight-55;
        if(hover>=0) {
            int id=ids.get(hover);float ease=1-(1-progress)*(1-progress)*(1-progress);
            GL11.glPushMatrix();GL11.glTranslatef(left+10-(1-ease)*22,infoY,0);
            int clip=(int)((panelWidth-20)*ease);
            if(clip>2) {
                MenuStyle.panel(0,0,clip,31);
                // Reveal each item only once the expanding panel reaches it.
                if(clip>35) PlanetIcons.draw(id,19,15,.65f,!ClientVisits.has(id));
                if(clip>45) {
                    MenuStyle.text(MenuStyle.trim("DIM "+id+" • "+Dimensions.localized(id),clip-46),40,5,MenuStyle.TEXT);
                    MenuStyle.text(MenuStyle.trim(Text.tr(ClientVisits.has(id)?"pizzamenu.world.select":"pizzamenu.world.locked"),clip-46),40,18,0xffb5a27a);
                }
            }
            GL11.glPopMatrix();
        }
        MenuStyle.button("<",left+10,top+panelHeight-21,23,15,mx,my,page>0);
        MenuStyle.button(">",left+panelWidth-33,top+panelHeight-21,23,15,mx,my,page+1<pages());
        MenuStyle.centered((page+1)+" / "+pages()+" • "+Text.tr("pizzamenu.back"),left+panelWidth/2,top+panelHeight-16,MenuStyle.TEXT);
    }
    @Override protected void mouseClicked(int x,int y,int button) {
        if(MenuControls.right(parent,button))return;
        if(button==1) { MenuControls.back(parent);return; }
        if(button!=0)return;
        if(MenuStyle.inside(x,y,left+10,top+panelHeight-21,23,15)&&page>0) {page--;hover=-1;return;}
        if(MenuStyle.inside(x,y,left+panelWidth-33,top+panelHeight-21,23,15)&&page+1<pages()) {page++;hover=-1;return;}
        int index=cell(x,y);
        if(index>=0) {
            int id=ids.get(index);
            if(ClientVisits.has(id)) {parent.dimension(id);MenuControls.back(parent);}
            else mc.thePlayer.playSound("random.click",.4f,.6f);
        }
    }
    @Override public void handleMouseInput() {
        super.handleMouseInput();int scroll=Mouse.getEventDWheel();
        if(scroll!=0) {page=Math.max(0,Math.min(pages()-1,page+(scroll<0?1:-1)));hover=-1;}
    }
    @Override protected void keyTyped(char c,int key) {if(key==Keyboard.KEY_ESCAPE)MenuControls.back(parent);}
    @Override public boolean doesGuiPauseGame() {return false;}
}
