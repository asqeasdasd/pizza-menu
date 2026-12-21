package ru.pizzamenu.command;

import ru.pizzamenu.menu.MenuStyle;

import ru.pizzamenu.command.CommandInsertion;
import ru.pizzamenu.command.CommandText;
import ru.pizzamenu.program.MacroProgram;
import ru.pizzamenu.program.SystemKeys;
import ru.pizzamenu.Text;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.network.play.client.C14PacketTabComplete;
import org.lwjgl.opengl.GL11;
import org.lwjgl.input.Keyboard;
import java.util.*;

/** Multiline command sequence with visual wrapping and caret insertion. */
public final class WrappedCommandField {
    private final GuiTextField edit;
    private final FontRenderer font;
    private final int x,y,width,height;
    private int scroll;
    private boolean programming;
    private CompletionSuggestions.Context completion;
    private List<CompletionSuggestions.Choice> suggestions=Collections.emptyList();
    private int selectedSuggestion,captureFrom,captureTo;
    private boolean capturing,tabConsumed;
    private String completionText,inFlight,acceptQuery,layoutText;
    private int completionCaret=-1;
    private long changedAt,sentAt;
    private final Map<String,List<String>> serverCache=new LinkedHashMap<String,List<String>>(32,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<String,List<String>> entry){return size()>32;}
    };
    public void programming(){programming=true;edit.setMaxStringLength(MacroProgram.MAX_SOURCE);}
    public void content(String text){edit.setText(text);completionText=null;layout();showCaret();}
    private final List<int[]> lines=new ArrayList<int[]>();
    public WrappedCommandField(FontRenderer font,int x,int y,int width,int height,String text){
        this.font=font;this.x=x;this.y=y;this.width=width;this.height=height;
        edit=new GuiTextField(font,x+5,y+5,width-10,14);edit.setMaxStringLength(CommandText.MAX);edit.setText(text);layout();
    }
    public String text(){return edit.getText();}
    public void insert(String text){
        text=text.replace("\r\n","\n").replace('\r','\n').replace('\t',' ');
        if(!programming&&text.indexOf('\n')>=0)text=text.substring(0,text.indexOf('\n'));
        int from=Math.min(edit.getCursorPosition(),edit.getSelectionEnd()),to=Math.max(edit.getCursorPosition(),edit.getSelectionEnd());
        int available=(programming?MacroProgram.MAX_SOURCE:CommandText.MAX)-(text().length()-(to-from));if(text.length()>available)text=text.substring(0,Math.max(0,available));
        String value=text().substring(0,from)+text+text().substring(to);
        edit.setText(value);edit.setCursorPosition(from+text.length());edit.setFocused(true);completionText=null;acceptQuery=null;layout();showCaret();
    }
    public void preset(String value){
        int from=Math.min(edit.getCursorPosition(),edit.getSelectionEnd());
        insert(CommandInsertion.preset(text(),from,value));
    }
    public void paste(String value){
        int from=Math.min(edit.getCursorPosition(),edit.getSelectionEnd()),to=Math.max(edit.getCursorPosition(),edit.getSelectionEnd());
        int[] range=CommandInsertion.pasteRange(text(),from,to,value);
        edit.setCursorPosition(range[0]);edit.setSelectionPos(range[1]);
        insert(value);
    }
    public void focus(boolean focus){edit.setFocused(focus);if(!focus){capturing=false;acceptQuery=null;}}
    public boolean focused(){return edit.isFocused();}
    public boolean capturing(){return capturing;}
    /** A focused editor owns Tab for the entire press, including after focus changes. */
    public boolean ownsMenuTab(boolean down){
        if(!down){tabConsumed=false;return false;}
        if(edit.isFocused())tabConsumed=true;
        return tabConsumed;
    }
    private void refreshSuggestions(boolean immediate){
        if(!edit.isFocused()||capturing)return;
        long now=System.currentTimeMillis();
        String source=text();int caret=edit.getCursorPosition();
        if(!source.equals(completionText)||caret!=completionCaret){
            CompletionSuggestions.Context next=CompletionSuggestions.context(source,caret,programming);
            completion=next;completionText=source;completionCaret=caret;selectedSuggestion=0;changedAt=now;
            if(next.kind==CompletionSuggestions.Kind.COMMAND){
                List<String> candidates=new ArrayList<>();
                Minecraft mc=Minecraft.getMinecraft();
                if(mc.thePlayer!=null){
                    try{
                        List<String> local=net.minecraftforge.client.ClientCommandHandler.instance.getPossibleCommands(mc.thePlayer,next.query.substring(1));
                        if(local!=null)candidates.addAll(local);
                    }catch(RuntimeException ignored){}
                }
                if(serverCache.containsKey(next.query))candidates.addAll(serverCache.get(next.query));
                suggestions=CompletionSuggestions.commands(next,candidates);
            }else suggestions=CompletionSuggestions.local(next);
        }
        if(inFlight!=null&&now-sentAt>3000)inFlight=null;
        if(completion.kind==CompletionSuggestions.Kind.COMMAND&&!serverCache.containsKey(completion.query)
                &&inFlight==null&&completion.query.length()<=CommandText.MAX&&(immediate||now-changedAt>=180)){
            Minecraft mc=Minecraft.getMinecraft();
            if(mc.thePlayer!=null&&mc.getNetHandler()!=null){
                inFlight=completion.query;sentAt=now;
                mc.thePlayer.sendQueue.addToSendQueue(new C14PacketTabComplete(inFlight));
            }
        }
    }

    public void serverSuggestions(String[] values){
        if(inFlight==null)return;
        String query=inFlight;inFlight=null;
        serverCache.put(query,values==null?Collections.<String>emptyList():new ArrayList<>(Arrays.asList(values)));
        completionText=null;
        if(edit.isFocused()&&!capturing){
            refreshSuggestions(false);
            if(query.equals(acceptQuery)&&query.equals(completion.query)&&!suggestions.isEmpty())acceptSuggestion();
        }
        acceptQuery=null;
    }

    private void acceptSuggestion(){
        if(suggestions.isEmpty())return;
        CompletionSuggestions.Choice choice=suggestions.get(selectedSuggestion);
        if(choice.capture){capturing=true;captureFrom=completion.from;captureTo=completion.to;acceptQuery=null;return;}
        String insertion=completion.insertion(text(),choice);
        edit.setCursorPosition(completion.from);edit.setSelectionPos(completion.to);insert(insertion);
    }

    private boolean captureCode(int code){
        String token=SystemKeys.token(code);
        if(token!=null){capturing=false;edit.setCursorPosition(captureFrom);edit.setSelectionPos(captureTo);insert(token);}
        return true;
    }
    public boolean captureMouse(int button){return capturing&&captureCode(button-100);}

    public void drawSuggestions(){
        if(!edit.isFocused())return;
        refreshSuggestions(false);
        if(!capturing&&suggestions.isEmpty())return;
        int line=caretLine(),caretY=y+5+(line-scroll)*10;
        int rows=capturing?1:Math.min(5,suggestions.size());
        int popupWidth=Math.min(width,Math.max(180,width-20)),popupHeight=rows*11+6;
        int start=lines.get(line)[0],anchor=capturing?edit.getCursorPosition():Math.max(start,completion.from);
        int left=Math.min(x+width-popupWidth,x+5+font.getStringWidth(text().substring(start,anchor)));
        int top=Math.max(2,caretY-popupHeight-2);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try{
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            MenuStyle.rect(left,top,popupWidth,popupHeight,0xb02a2115);
            MenuStyle.rect(left,top,popupWidth,1,0x90b58a39);
            if(capturing){
                GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
                font.drawString(font.trimStringToWidth(Text.tr("pizzamenu.complete.capture"),popupWidth-8),left+4,top+4,0xd8f1dcaa);
            }else{
                int first=Math.max(0,Math.min(selectedSuggestion-2,suggestions.size()-rows));
                for(int row=0;row<rows;row++){
                    int index=first+row;CompletionSuggestions.Choice choice=suggestions.get(index);
                    if(index==selectedSuggestion)MenuStyle.rect(left+1,top+2+row*11,popupWidth-2,11,0xa066502d);
                    String label=choice.capture?Text.tr("pizzamenu.complete.pick_key"):choice.text;
                    GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
                    font.drawString(font.trimStringToWidth((index==selectedSuggestion?"> ":"  ")+label,popupWidth-8),left+4,top+4+row*11,0xc8f1dcaa);
                }
            }
        }finally{GL11.glPopAttrib();}
    }
    private void layout(){
        String text=text();if(text.equals(layoutText))return;layoutText=text;
        lines.clear();int start=0;
        while(start<text.length()){
            int newline=text.indexOf('\n',start),limit=newline<0?text.length():newline;
            int count=Math.max(1,font.trimStringToWidth(text.substring(start,limit),width-12).length());
            int end=Math.min(limit,start+count);
            if(end<limit){
                int space=text.lastIndexOf(' ',end-1);if(space>=start+count/2)end=space+1;
            }
            lines.add(new int[]{start,end});start=end==newline?end+1:end;
        }
        if(text.endsWith("\n"))lines.add(new int[]{text.length(),text.length()});
        if(lines.isEmpty())lines.add(new int[]{0,0});
        scroll=Math.max(0,Math.min(scroll,Math.max(0,lines.size()-visible())));
    }
    private int visible(){return Math.max(1,(height-10)/10);}
    private int caretLine(){int caret=edit.getCursorPosition();for(int i=0;i<lines.size();i++){int end=lines.get(i)[1];if(caret<end||caret==end&&(end==text().length()||text().charAt(end)=='\n')||i==lines.size()-1)return i;}return 0;}
    private void showCaret(){int line=caretLine();if(line<scroll)scroll=line;if(line>=scroll+visible())scroll=line-visible()+1;}
    public void draw(){
        layout();MenuStyle.rect(x,y,width,height,edit.isFocused()?MenuStyle.GOLD:0xff766b53);MenuStyle.rect(x+1,y+1,width-2,height-2,0xff0b0b09);
        int anchor=edit.getCursorPosition(),selection=edit.getSelectionEnd();String text=text();
        for(int line=scroll;line<Math.min(lines.size(),scroll+visible());line++){
            int[] bounds=lines.get(line);int yy=y+5+(line-scroll)*10;
            int from=Math.max(bounds[0],Math.min(anchor,selection)),to=Math.min(bounds[1],Math.max(anchor,selection));
            if(to>from){int xx=font.getStringWidth(text.substring(bounds[0],from));int w=font.getStringWidth(text.substring(from,to));MenuStyle.rect(x+5+xx,yy-1,Math.max(1,w),9,0xff615b36);}
            MenuStyle.text(text.substring(bounds[0],bounds[1]),x+5,yy,0xffeee7d4);
            if(edit.isFocused()&&line==caretLine()&&System.currentTimeMillis()/500%2==0){int xx=font.getStringWidth(text.substring(bounds[0],anchor));MenuStyle.rect(x+5+xx,yy-1,1,9,0xffffde83);}
        }
        if(lines.size()>visible()){
            int bar=Math.max(4,(height-6)*visible()/lines.size()),offset=(height-6-bar)*scroll/Math.max(1,lines.size()-visible());
            MenuStyle.rect(x+width-4,y+3+offset,2,bar,MenuStyle.GOLD);
        }
    }
    public boolean click(int mx,int my,int button){
        boolean inside=MenuStyle.inside(mx,my,x,y,width,height);edit.setFocused(inside);
        completionText=null;acceptQuery=null;
        if(!inside||button!=0)return false;layout();int line=Math.max(0,Math.min(lines.size()-1,scroll+(my-y-5)/10));int[] b=lines.get(line);
        String value=text().substring(b[0],b[1]);int offset=font.trimStringToWidth(value,Math.max(0,mx-x-5)).length();
        edit.setCursorPosition(b[0]+offset);return true;
    }
    public boolean key(char c,int key){
        if(capturing){
            if(key==Keyboard.KEY_TAB)tabConsumed=true;
            if(key==Keyboard.KEY_ESCAPE){capturing=false;completionText=null;return true;}
            if(Keyboard.isRepeatEvent())return true;
            return captureCode(key);
        }
        if(!edit.isFocused())return false;
        refreshSuggestions(key==Keyboard.KEY_TAB);
        if(key==Keyboard.KEY_TAB){
            tabConsumed=true;
            if(!suggestions.isEmpty()){tabConsumed=true;acceptSuggestion();return true;}
            if(completion.kind==CompletionSuggestions.Kind.COMMAND){tabConsumed=true;acceptQuery=completion.query;return true;}
            return true;
        }
        acceptQuery=null;
        if((key==Keyboard.KEY_UP||key==Keyboard.KEY_DOWN)&&!suggestions.isEmpty()){
            selectedSuggestion=(selectedSuggestion+(key==Keyboard.KEY_UP?-1:1)+suggestions.size())%suggestions.size();return true;
        }
        if(key==Keyboard.KEY_RETURN||key==Keyboard.KEY_NUMPADENTER){if(programming)insert("\n");return true;}
        if(key==Keyboard.KEY_V&&(Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)||Keyboard.isKeyDown(Keyboard.KEY_RCONTROL))){paste(GuiScreen.getClipboardString());return true;}
        if(key==Keyboard.KEY_UP||key==Keyboard.KEY_DOWN){
            int line=caretLine(),column=edit.getCursorPosition()-lines.get(line)[0],target=Math.max(0,Math.min(lines.size()-1,line+(key==Keyboard.KEY_UP?-1:1)));
            int[] b=lines.get(target);edit.setCursorPosition(Math.min(b[1],b[0]+column));completionText=null;showCaret();return true;
        }
        boolean handled=edit.textboxKeyTyped(c,key);if(handled){completionText=null;layout();showCaret();}return handled;
    }
    public void wheel(int amount){scroll=Math.max(0,Math.min(Math.max(0,lines.size()-visible()),scroll+(amount<0?1:-1)));}
}
