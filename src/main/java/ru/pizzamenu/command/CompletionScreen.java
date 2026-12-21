package ru.pizzamenu.command;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import org.lwjgl.input.Mouse;

/** GuiChat supplies vanilla C14/S3A completion routing, including unmodded servers. */
public abstract class CompletionScreen extends GuiChat {
    private int pressedButton=-1,touches;
    private long pressedAt;
    protected abstract WrappedCommandField completionField();
    public final boolean ownsMenuTab(boolean down){
        WrappedCommandField field=completionField();return field!=null&&field.ownsMenuTab(down);
    }
    @Override public void func_146406_a(String[] suggestions){
        WrappedCommandField field=completionField();
        if(field!=null)field.serverSuggestions(suggestions);
    }
    // Keep normal GuiScreen mouse dispatch; GuiChat's implementation scrolls chat history.
    @Override public void handleMouseInput(){
        int x=Mouse.getEventX()*width/mc.displayWidth,y=height-Mouse.getEventY()*height/mc.displayHeight-1;
        int button=Mouse.getEventButton();
        if(Mouse.getEventButtonState()){
            if(mc.gameSettings.touchscreen&&touches++>0)return;
            pressedButton=button;pressedAt=Minecraft.getSystemTime();mouseClicked(x,y,button);
        }else if(button!=-1){
            if(mc.gameSettings.touchscreen&&--touches>0)return;
            pressedButton=-1;mouseMovedOrUp(x,y,button);
        }else if(pressedButton!=-1&&pressedAt>0)mouseClickMove(x,y,pressedButton,Minecraft.getSystemTime()-pressedAt);
    }
}
