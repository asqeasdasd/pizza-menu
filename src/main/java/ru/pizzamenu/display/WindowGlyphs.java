package ru.pizzamenu.display;

import ru.pizzamenu.menu.MenuStyle;

public final class WindowGlyphs {
    public static void controls(int x,int y,int mx,int my){
        for(int i=0;i<3;i++){int xx=x+i*18;if(MenuStyle.inside(mx,my,xx,y,16,15))MenuStyle.rect(xx,y,16,15,i==2?0xff853d2e:0xff695331);}
        MenuStyle.rect(x+5,y+10,7,1,MenuStyle.TEXT);
        MenuStyle.rect(x+23,y+4,6,6,MenuStyle.TEXT);MenuStyle.rect(x+24,y+5,4,4,0xff352b1e);MenuStyle.rect(x+21,y+6,6,6,MenuStyle.TEXT);MenuStyle.rect(x+22,y+7,4,4,0xff352b1e);
        cross(x+43,y+7,MenuStyle.TEXT);
    }
    public static void cross(int x,int y,int color){for(int i=-3;i<=3;i++){MenuStyle.rect(x+i,y+i,1,1,color);MenuStyle.rect(x+i,y-i,1,1,color);}}
    public static void stack64(int x,int y,int color){
        MenuStyle.rect(x-9,y-7,18,14,color);MenuStyle.rect(x-8,y-6,16,12,0xff352b1e);
        MenuStyle.centered("64",x,y-4,color);
    }
    public static void stacks(int x,int y,int color){
        for(int layer=1;layer>=-1;layer--)for(int dx=-7;dx<=7;dx++){
            int dy=(7-Math.abs(dx))/2;MenuStyle.rect(x+dx,y+layer*3+dy,1,1,color);MenuStyle.rect(x+dx,y+layer*3-dy,1,1,color);
        }
    }
}
