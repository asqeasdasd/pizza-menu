package ru.pizzamenu.program;

import ru.pizzamenu.Text;
import ru.pizzamenu.menu.MenuControls;
import ru.pizzamenu.menu.MenuStyle;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
public final class ProgrammingBookScreen extends GuiScreen {
    private final ProgrammingEditorScreen parent;private int left,top,panelWidth,panelHeight,page,next;private long flip;
    private final java.util.List<InstructionHit> instructions=new java.util.ArrayList<InstructionHit>();
    private long copiedUntil;
    private static final class InstructionHit {
        final int x,y,width,height;final String text;
        InstructionHit(int x,int y,int width,int height,String text){this.x=x;this.y=y;this.width=width;this.height=height;this.text=text;}
    }
    public static final String[] TEMPLATES={
        "# Left click every 0.5 seconds, 20 times\nrepeat 20\n  click left\n  wait 0.5s\nend",
        "# Use the held item 10 times\nrepeat 10\n  click right\n  wait 1s\nend",
        "# Delayed reminder\nmessage Timer started\nwait 10s\nmessage Timer finished!",
        "# Command sequence (requires server permissions)\n/time set 18000\nwait 1s\n/give {player} 346",
        "# Walk forward, then jump\nhold W 1s\npress SPACE\nwait 1s\nmessage Done",
        "# Switch hotbar slots and use items\nslot 1\nclick right\nwait 1s\nslot 2\nclick right",
        "calculator sqrt(144)+2^3",
        "calc sqrt(144)+2^3\nmessage {result}",
        "display 180 44 6\ncalc 2^10\ndisplay text {result}",
        "display 180 44 6\ntimer 60s"};
    public ProgrammingBookScreen(ProgrammingEditorScreen parent){this.parent=parent;}
    public void initGui(){panelWidth=Math.min(440,width-16);panelHeight=Math.min(256,height-20);left=(width-panelWidth)/2;top=(height-panelHeight)/2;}
    public void drawScreen(int mx,int my,float partial){
        instructions.clear();
        parent.drawScreen(-100,-100,partial);MenuStyle.overlay(width,height,0xb0080705);
        MenuStyle.rect(left-3,top-3,panelWidth+6,panelHeight+6,0xff65482d);MenuStyle.rect(left-2,top-2,panelWidth+4,panelHeight+4,MenuStyle.GOLD);
        int half=panelWidth/2;float progress=flip==0?0:Math.min(1,(System.nanoTime()-flip)/420000000f);
        int shown=flip!=0&&progress>.5f?next:page;
        drawPage(shown*2,left,half,mx,my);drawPage(shown*2+1,left+half,panelWidth-half,mx,my);
        MenuStyle.rect(left+half-2,top,4,panelHeight,0xff8f744e);
        if(flip!=0){
            boolean forward=next>page;
            float cosine=(float)Math.cos(progress*Math.PI),span=Math.abs(cosine)*(half-2);
            int direction=(forward?1:-1)*(cosine>=0?1:-1);
            int shadowWidth=(int)(span+8);
            MenuStyle.rect(direction>0?left+half:left+half-shadowWidth,top+3,shadowWidth,panelHeight-6,0x30564126);
            GL11.glPushMatrix();GL11.glTranslatef(left+half,0,0);GL11.glScalef(Math.max(.012f,Math.abs(cosine)),1,1);
            int leafIndex=progress<.5f?(forward?page*2+1:page*2):(forward?next*2:next*2+1);
            drawPage(leafIndex,direction>0?0:-half,half,-100,-100);
            for(int strip=0;strip<14;strip++){
                int shade=(int)(Math.sin(progress*Math.PI)*(12+strip*3));
                int xx=direction>0?strip*half/14:-half+strip*half/14;
                MenuStyle.rect(xx,top+2,half/14+1,panelHeight-4,(shade<<24)|0x604522);
            }
            GL11.glPopMatrix();
            int curl=(int)(Math.sin(progress*Math.PI)*7);
            MenuStyle.rect(left+half+direction*(int)span-(direction<0?2:0),top+curl,2,panelHeight-curl*2,0xffb69a6d);
            if(progress>=1){page=next;flip=0;}
        }
        // Draw controls last, above all printed/folding leaves and parent item rendering.
        MenuStyle.overlayDepth();
        for(int side=0;side<2;side++){
            int index=page*2+side;if(templateForPage(index)!=null){int x=left+side*half;MenuStyle.button(Text.tr("pizzamenu.program.use"),x+12,top+panelHeight-50,half-24,19,mx,my,flip==0);}
        }
        if(System.currentTimeMillis()<copiedUntil)MenuStyle.centered(Text.tr("pizzamenu.program.copied"),left+half,Math.max(1,top-12),MenuStyle.TEXT);
        MenuStyle.button("<",left+8,top+panelHeight-23,22,16,mx,my,page>0&&flip==0);
        MenuStyle.button(">",left+panelWidth-30,top+panelHeight-23,22,16,mx,my,page<12&&flip==0);

    }
    private void drawPage(int index,int x,int w,int mx,int my){
        MenuStyle.rect(x,top,w,panelHeight,0xffeadbb4);MenuStyle.rect(x+3,top+3,w-6,panelHeight-6,0xfff1e4c3);

        String content=Text.tr("pizzamenu.program.page."+index).replace("\\n","\n");
        if(index==0){
            MenuStyle.text(Text.tr("pizzamenu.program.start"),x+12,top+12,0xff553d22);
            MenuStyle.text(Text.tr("pizzamenu.program.contents"),x+12,top+34,0xff6b4a24);
            int[] destinations={1,2,3,4,5,6,8,10,12,13,14,15,16,18,20,22};
            for(int i=0;i<destinations.length;i++){
                int yy=top+51+i*10;String label=Text.tr("pizzamenu.program.toc."+i)+"  "+(destinations[i]+1);
                MenuStyle.text(MenuStyle.trim(label,w-26),x+12,yy,MenuStyle.inside(mx,my,x+9,yy-1,w-18,11)?0xffa56320:0xff665030);
            }
            return;
        }
        GL11.glPushMatrix();GL11.glTranslatef(x+12,top+14,0);GL11.glScalef(.8f,.8f,1);
        int y=0;
        for(String paragraph:content.split("\n",-1)){
            String code=instruction(paragraph);
            String remaining=paragraph;
            if(remaining.isEmpty()){y+=5;continue;}
            while(!remaining.isEmpty()&&y<(panelHeight-68)/.8f){
                String part=fontRendererObj.trimStringToWidth(remaining,(int)((w-24)/.8f));if(part.isEmpty())break;
                if(part.length()<remaining.length()){int space=part.lastIndexOf(' ');if(space>0)part=part.substring(0,space);}
                int hitX=x+12,hitY=top+14+(int)(y*.8f),hitW=Math.max(8,(int)(fontRendererObj.getStringWidth(part)*.8f));
                boolean hover=code!=null&&flip==0&&MenuStyle.inside(mx,my,hitX,hitY,hitW,8);
                MenuStyle.text(part,0,y,hover?0xffad6b20:code==null?0xff483824:0xff775124);
                if(code!=null&&flip==0){
                    boolean inline=paragraph.trim().startsWith("{")||paragraph.trim().matches("(?:sqrt|cbrt|abs|floor|ceil|sin|cos|tan|log|ln)\\(.*");
                    if(inline){
                        java.util.regex.Matcher tokens=java.util.regex.Pattern.compile("\\{[^}]+\\}|(?:sqrt|cbrt|abs|floor|ceil|sin|cos|tan|log|ln)\\([^)]*\\)").matcher(part);
                        while(tokens.find()){
                            int xx=hitX+(int)(fontRendererObj.getStringWidth(part.substring(0,tokens.start()))*.8f);
                            instructions.add(new InstructionHit(xx,hitY,Math.max(5,(int)(fontRendererObj.getStringWidth(tokens.group())*.8f)),8,tokens.group()));
                        }
                    }else instructions.add(new InstructionHit(hitX,hitY,hitW,8,code));
                }
                remaining=remaining.substring(part.length()).trim();y+=10;
            }
        }
        GL11.glPopMatrix();

        MenuStyle.centered(Integer.toString(index+1),x+w/2,top+panelHeight-28,0xff846b42);
    }
    private void turn(int direction){if(flip!=0)return;next=Math.max(0,Math.min(12,page+direction));if(next!=page)flip=System.nanoTime();}
    protected void mouseClicked(int x,int y,int button){
        if(MenuControls.right(parent,button))return;
        if(button==1){MenuControls.back(parent);return;}if(button!=0||flip!=0)return;
        if(MenuStyle.inside(x,y,left+8,top+panelHeight-23,22,16)){turn(-1);return;}
        if(MenuStyle.inside(x,y,left+panelWidth-30,top+panelHeight-23,22,16)){turn(1);return;}
        if(page==0){
            int[] destinations={1,2,3,4,5,6,8,10,12,13,14,15,16,18,20,22};
            for(int i=0;i<destinations.length;i++)if(MenuStyle.inside(x,y,left+9,top+50+i*10,panelWidth/2-18,11)){
                next=destinations[i]/2;if(next!=page)flip=System.nanoTime();return;
            }
        }
        for(int side=0;side<2;side++){
            int index=page*2+side;if(templateForPage(index)!=null&&MenuStyle.inside(x,y,left+side*(panelWidth/2)+12,top+panelHeight-50,panelWidth/2-24,19)){
                parent.template(templateForPage(index));MenuControls.back(parent);return;
            }
        }
        for(InstructionHit hit:instructions)if(MenuStyle.inside(x,y,hit.x,hit.y,hit.width,hit.height)){
            setClipboardString(hit.text);copiedUntil=System.currentTimeMillis()+1300;return;
        }
    }
    public static String templateForPage(int index){if(index==23)return "|hold #LSHIFT 2s\n|press #LCLICK\nrepeat 2\n  |hold #LSHIFT 2s\n  |press #RCLICK\nend\nhold W";if(index==24)return "hold W\nwait 2s\nrelease W";if(index==20)return "trash";if(index==18)return "wait (E)\nif health < 10 and not key(LSHIFT)\n  message Low health\nelse\n  message Ready\nend";if(index==19)return "repeat\n  wait (F)\n  if key(LSHIFT) or key(LCONTROL)\n    message Modifier pressed\n  else\n    message F pressed\n  end\nend";return index>=6&&index<6+TEMPLATES.length?TEMPLATES[index-6]:null;}
    public static String instruction(String text){
        String line=text.trim();int separator=line.indexOf('\u2014');if(separator>=0)line=line.substring(0,separator).trim();
        if(line.startsWith("|")&&instruction(line.substring(1))!=null)return line;
        if(line.startsWith("/"))return line;
        if(line.startsWith("{")){int end=line.indexOf('}');return end>=0?line.substring(0,end+1):null;}
        if(line.startsWith("repeat")){String[] parts=line.split(" +");return parts.length>1&&parts[1].matches("[0-9]+")?"repeat "+parts[1]:"repeat";}
        if(line.equals("end"))return line;
        if(line.matches("(?:if|else|wait|click|press|hold|release|slot|command|say|message|calculator|calc|display|timer|trash)(?: .*|$)"))return line;
        if(line.matches("(?:sqrt|cbrt|abs|floor|ceil|sin|cos|tan|log|ln)\\(.*")){
            int end=line.indexOf(')');return end>=0?line.substring(0,end+1):line;
        }
        return null;
    }
    public void handleMouseInput(){super.handleMouseInput();int scroll=Mouse.getEventDWheel();if(scroll!=0)turn(scroll<0?1:-1);}
    protected void keyTyped(char c,int key){if(key==Keyboard.KEY_ESCAPE)MenuControls.back(parent);else if(key==Keyboard.KEY_A||key==Keyboard.KEY_LEFT)turn(-1);else if(key==Keyboard.KEY_D||key==Keyboard.KEY_RIGHT)turn(1);}
    public boolean doesGuiPauseGame(){return false;}
}
