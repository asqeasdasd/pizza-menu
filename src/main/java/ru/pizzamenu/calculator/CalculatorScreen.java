package ru.pizzamenu.calculator;

import ru.pizzamenu.Text;
import ru.pizzamenu.display.HudDisplay;
import ru.pizzamenu.display.WindowGlyphs;
import ru.pizzamenu.menu.MenuStyle;
import ru.pizzamenu.profile.ClientPreferences;
import ru.pizzamenu.profile.ClientProfiles;
import ru.pizzamenu.program.MacroRunner;

import ru.pizzamenu.calculator.CalculatorMath;
import ru.pizzamenu.calculator.CalculatorValues;
import net.minecraft.client.gui.*;
import org.lwjgl.input.Keyboard;
public final class CalculatorScreen extends GuiScreen {
    static final int WIDTH=204,HEIGHT=170;
    private static final Double[] MEMORY=new Double[2];
    private GuiTextField expression;private final String initial;private String errorExpression;private int left,top,dragX,dragY;private boolean positioned,dragging;
    private double result;
    private float scale=.65f,resizeScale;private boolean resizing;private int resizeX,resizeY;
    boolean minimized,backgroundMode;
    private GuiScreen returnScreen;
    private static final String[] KEYS={"7","8","9","/","sqrt(","4","5","6","*","^","1","2","3","-","(","0",".","pi","+",")"};
    private static final String[] EXTRA={"","M1","M2","+-"};
    public static void loadPreferences(){for(int i=0;i<2;i++){String value=ClientPreferences.get("calculator.memory."+i,"");try{double number=Double.parseDouble(value);MEMORY[i]=Double.isFinite(number)?number:null;}catch(NumberFormatException e){MEMORY[i]=null;}}}
    public CalculatorScreen(String expression){
        initial=expression.isEmpty()?ClientPreferences.get("calculator.expression",""):expression;result=MacroRunner.result();
        scale=(float)ClientPreferences.number("calculator.scale",.65);left=(int)ClientPreferences.number("calculator.left",0);top=(int)ClientPreferences.number("calculator.top",0);
        positioned=!ClientPreferences.get("calculator.left","").isEmpty();
    }
    private void persist(){
        if(expression==null||ClientProfiles.directory()==null)return;
        ClientPreferences.put("calculator.expression",errorExpression==null?expression.getText():errorExpression);
        ClientPreferences.put("calculator.scale",scale);ClientPreferences.put("calculator.left",left);ClientPreferences.put("calculator.top",top);ClientPreferences.put("calculator.result",result);ClientPreferences.put("calculator.lastMinimized",minimized);ClientPreferences.put("calculator.lastBackground",backgroundMode);
        for(int i=0;i<2;i++)ClientPreferences.put("calculator.memory."+i,MEMORY[i]==null?"":CalculatorMath.format(MEMORY[i]));
    }
    public void initGui(){
        Keyboard.enableRepeatEvents(true);String value=expression==null?initial:expression.getText();
        if(!positioned){left=(int)((width-WIDTH*scale)/2);top=(int)((height-HEIGHT*scale)/2);positioned=true;}
        clamp();field(value,value.length(),value.length(),true);dragging=false;
    }
    private void clamp(){
        float max=Math.min(2f,Math.min(width/(float)WIDTH,height/(float)HEIGHT));scale=Math.min(max,Math.max(.45f,scale));
        left=Math.max(0,Math.min(left,Math.max(0,width-(int)Math.ceil(WIDTH*scale))));top=Math.max(0,Math.min(top,Math.max(0,height-(int)Math.ceil((minimized?20:HEIGHT)*scale))));
    }
    private int localX(int x){return left+(int)Math.floor((x-left)/scale);}
    private int localY(int y){return top+(int)Math.floor((y-top)/scale);}
    boolean resizeHandle(int x,int y){return !minimized&&MenuStyle.inside(x,y,left+(int)(WIDTH*scale)-9,top+(int)(HEIGHT*scale)-9,9,9);}

    private void field(String value,int cursor,int selection,boolean focused){
        expression=new GuiTextField(fontRendererObj,left+9,top+23,WIDTH-18,16);expression.setMaxStringLength(512);expression.setText(value);expression.setCursorPosition(cursor);expression.setSelectionPos(selection);expression.setFocused(focused);if(errorExpression!=null)expression.setTextColor(0xffff9988);
    }
    public void onGuiClosed(){persist();dragging=resizing=false;Keyboard.enableRepeatEvents(false);}
    public void updateScreen(){expression.updateCursorCounter();}
    public void drawScreen(int mx,int my,float partial){
        if(backgroundMode&&returnScreen!=null)returnScreen.drawScreen(-100,-100,partial);
        renderWindow(mx,my);
    }
    void renderWindow(int mx,int my){
        org.lwjgl.opengl.GL11.glPushMatrix();
        try{org.lwjgl.opengl.GL11.glTranslatef(left,top,0);org.lwjgl.opengl.GL11.glScalef(scale,scale,1);org.lwjgl.opengl.GL11.glTranslatef(-left,-top,0);drawContents(localX(mx),localY(my));}
        finally{org.lwjgl.opengl.GL11.glPopMatrix();}
    }
    private void drawContents(int mx,int my){
        MenuStyle.overlayDepth();MenuStyle.panel(left,top,WIDTH,minimized?20:HEIGHT);MenuStyle.rect(left+1,top+1,WIDTH-2,18,dragging?0xff59432b:0xff352b1e);
        MenuStyle.text(Text.tr("pizzamenu.calc.title"),left+7,top+6,MenuStyle.TEXT);
        WindowGlyphs.controls(left+WIDTH-54,top+2,mx,my);
        if(minimized)return;
        expression.drawTextBox();
        for(int i=0;i<EXTRA.length;i++){
            int x=left+9+i*46;boolean stored=i>=1&&i<=2&&MEMORY[i-1]!=null;
            MenuStyle.button(EXTRA[i],x,top+44,43,17,mx,my,true);
            if(stored){MenuStyle.rect(x+1,top+45,41,15,MenuStyle.inside(mx,my,x,top+44,43,17)?0xff9a804d:0xff77633e);MenuStyle.centered(EXTRA[i],x+21,top+48,0xffffedba);}
        }
        WindowGlyphs.stack64(left+30,top+52,MenuStyle.TEXT);
        for(int i=0;i<KEYS.length;i++)MenuStyle.button(KEYS[i],left+9+i%5*37,top+66+i/5*19,34,17,mx,my,true);
        MenuStyle.button("C",left+9,top+148,34,17,mx,my,true);MenuStyle.button("=",left+46,top+148,108,17,mx,my,true);MenuStyle.button("<",left+157,top+148,34,17,mx,my,true);
        for(int i=0;i<3;i++){MenuStyle.rect(left+WIDTH-4-i*2,top+HEIGHT-3,1,1,MenuStyle.TEXT);MenuStyle.rect(left+WIDTH-3,top+HEIGHT-4-i*2,1,1,MenuStyle.TEXT);}

    }
    private void restoreExpression(){if(errorExpression!=null){expression.setText(errorExpression);errorExpression=null;expression.setTextColor(0xffe0e0e0);}}
    private void error(String key){if(errorExpression==null)errorExpression=expression.getText();expression.setText(MenuStyle.trim(Text.tr(key),WIDTH-24));expression.setTextColor(0xffff9988);expression.setFocused(false);}
    private void insert(String value){restoreExpression();expression.writeText(value);expression.setFocused(true);}
    private void calculate(){restoreExpression();try{String source=expression.getText();result=CalculatorMath.evaluate(source);MacroRunner.result(result);expression.setText(CalculatorValues.result(source,result));expression.setFocused(true);errorExpression=null;persist();}catch(IllegalArgumentException e){error("pizzamenu.calc.invalid");}}
    protected void mouseClicked(int x,int y,int button){
        if(WindowDesk.alt()&&HudDisplay.mouseDown(x,y,button))return;
        if(button==0&&resizeHandle(x,y)){resizing=true;resizeX=x;resizeY=y;resizeScale=scale;return;}
        if(button==0&&header(x,y)){headerClick(x,y);return;}
        if(backgroundMode&&!inside(x,y)){defocus();return;}
        x=localX(x);y=localY(y);
        if(button==0&&MenuStyle.inside(x,y,left+9,top+23,WIDTH-18,16))restoreExpression();
        for(int i=0;i<EXTRA.length;i++)if(MenuStyle.inside(x,y,left+9+i*46,top+44,43,17)){
            if(i==1||i==2){if(button==2)MEMORY[i-1]=null;else if(button==0){if(MEMORY[i-1]==null)MEMORY[i-1]=result;else insert(CalculatorMath.format(MEMORY[i-1]));}persist();return;}
            if(button!=0)return;
            restoreExpression();
            if(i==0)try{expression.setText(CalculatorValues.convertStacks(expression.getText()));errorExpression=null;}catch(IllegalArgumentException e){error("pizzamenu.calc.stack.invalid");}
            else if(i==3)expression.setText(CalculatorValues.negate(expression.getText()));
            expression.setFocused(true);return;
        }
        if(button!=0)return;expression.mouseClicked(x,y,button);
        for(int i=0;i<KEYS.length;i++)if(MenuStyle.inside(x,y,left+9+i%5*37,top+66+i/5*19,34,17)){insert(KEYS[i]);return;}
        if(MenuStyle.inside(x,y,left+9,top+148,34,17)){restoreExpression();expression.setText("");errorExpression=null;}
        else if(MenuStyle.inside(x,y,left+46,top+148,108,17))calculate();
        else if(MenuStyle.inside(x,y,left+157,top+148,34,17)){restoreExpression();expression.deleteFromCursor(-1);}
        expression.setFocused(true);
    }
    protected void mouseClickMove(int x,int y,int button,long elapsed){
        HudDisplay.mouseDrag(x,y);
        if(resizing&&button==0){scale=resizeScale+((x-resizeX)*(float)WIDTH+(y-resizeY)*(float)HEIGHT)/(WIDTH*WIDTH+HEIGHT*HEIGHT);clamp();return;}
        if(!dragging||button!=0)return;String value=expression.getText();int cursor=expression.getCursorPosition(),selection=expression.getSelectionEnd();boolean focused=expression.isFocused();
        left=x-dragX;top=y-dragY;clamp();field(value,cursor,selection,focused);
    }
    protected void mouseMovedOrUp(int x,int y,int button){if(button==0){dragging=resizing=false;persist();HudDisplay.mouseUp();}}
    protected void keyTyped(char c,int key){if(key==Keyboard.KEY_ESCAPE){MacroRunner.dismissCalculator();if(backgroundMode)defocus();else close();}else if(key==Keyboard.KEY_RETURN||key==Keyboard.KEY_NUMPADENTER)calculate();else{restoreExpression();expression.textboxKeyTyped(c,key);persist();}}
    boolean header(int x,int y){return MenuStyle.inside(x,y,left,top,(int)(WIDTH*scale),(int)Math.ceil(20*scale));}
    boolean inside(int x,int y){return MenuStyle.inside(x,y,left,top,(int)Math.ceil(WIDTH*scale),(int)Math.ceil((minimized?20:HEIGHT)*scale));}
    void activate(GuiScreen parent){returnScreen=parent;backgroundMode=true;minimized=false;WindowDesk.push(this,parent);}
    void headerClick(int x,int y){
        int physicalX=x,physicalY=y;x=localX(x);y=localY(y);
        if(x>=left+WIDTH-18){close();return;}
        if(x>=left+WIDTH-36){minimized=false;backgroundMode=true;WindowDesk.keep(this);defocus();return;}
        if(x>=left+WIDTH-54){minimized=!minimized;backgroundMode=true;WindowDesk.keep(this);defocus();return;}
        if(minimized){minimized=false;return;}
        dragging=true;dragX=physicalX-left;dragY=physicalY-top;
    }
    void close(){WindowDesk.remove(this);MacroRunner.dismissCalculator();WindowDesk.restore(returnScreen);}
    private void defocus(){dragging=false;expression.setFocused(false);WindowDesk.keep(this);WindowDesk.restore(returnScreen);}
    void backgroundClick(int x,int y,GuiScreen parent){
        if(resizeHandle(x,y)){activate(parent);mouseClicked(x,y,0);return;}
        int logicalX=localX(x);
        if(header(x,y)&&logicalX>=left+WIDTH-18){WindowDesk.remove(this);return;}
        if(header(x,y)&&logicalX>=left+WIDTH-54&&logicalX<left+WIDTH-36){minimized=!minimized;return;}
        boolean title=header(x,y);activate(parent);if(title)headerClick(x,y);
    }
    void resizeFor(int width,int height){
        if(this.width==width&&this.height==height)return;
        boolean repeats=Keyboard.areRepeatEventsEnabled();setWorldAndResolution(net.minecraft.client.Minecraft.getMinecraft(),width,height);
        Keyboard.enableRepeatEvents(repeats);expression.setFocused(false);
    }
    public boolean doesGuiPauseGame(){return false;}
}
