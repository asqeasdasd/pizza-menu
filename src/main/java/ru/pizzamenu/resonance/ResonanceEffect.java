package ru.pizzamenu.resonance;

import ru.pizzamenu.menu.MenuStyle;

import org.lwjgl.opengl.GL11;
/** Bounded, irregular signal interference; shared by the editor and sector. */
public final class ResonanceEffect {
    private static long mix(long value){value=(value^(value>>>30))*0xbf58476d1ce4e5b9L;value=(value^(value>>>27))*0x94d049bb133111ebL;return value^(value>>>31);}
    private static float noise(long frame,int seed){return ((mix(frame+seed*1009L)>>>40)/8388607.5f)-1f;}
    public static float cameraNoise(int seed){
        double time=System.nanoTime()/45000000.0;long frame=(long)time;float fraction=(float)(time-frame);
        fraction=fraction*fraction*(3-2*fraction);
        return noise(frame,seed)*(1-fraction)+noise(frame+1,seed)*fraction;
    }
    public static void shake(int seed){
        long frame=System.nanoTime()/45000000L;
        float burst=noise(frame/7,seed+13)>.3f?1.4f:.4f;
        GL11.glTranslatef(noise(frame,seed)*burst,noise(frame,seed+71)*burst*.7f,0);
    }
    public static void glitch(int x,int y,int width,int height,int seed){
        long frame=System.nanoTime()/65000000L;
        if(noise(frame/3,seed+6)<.05f)return;
        for(int i=0;i<3;i++){
            int yy=y+(int)((noise(frame,seed+i+20)+1)*.5f*Math.max(1,height-2));
            int start=x+(int)((noise(frame,seed+i+40)+1)*.3f*width);
            int length=Math.max(2,(int)(width*(.08f+(noise(frame,seed+i+80)+1)*.12f)));
            MenuStyle.rect(start,yy,Math.min(length,x+width-start),1,i%2==0?0x7048ded8:0x70e15b6e);
            if(i==0)MenuStyle.rect(x-1,yy-1,2,3,0x8095f1e6);
        }
    }
}
