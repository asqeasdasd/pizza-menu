package ru.pizzamenu.menu;
/** Small crisp glyphs matching the menu's gold frame and parchment text. */
public final class ButtonIcons {
    public static final int KEYBOARD=0,COPY=1,PASTE=2,BOOK=3;
    public static void button(int icon,int x,int y,int mx,int my){
        MenuStyle.button("",x,y,22,22,mx,my,true);
        int color=MenuStyle.inside(mx,my,x,y,22,22)?0xffffedba:MenuStyle.TEXT;
        draw(icon,x+3,y+3,0xff17130d,1);
        draw(icon,x+3,y+3,color,0);
    }
    private static void draw(int icon,int x,int y,int color,int shadow){
        x+=shadow;y+=shadow;
        if(icon==KEYBOARD){
            line(x+7,y,4,1,color);line(x+6,y+1,1,3,color);
            frame(x+1,y+4,14,10,color);
            for(int row=0;row<2;row++)for(int col=0;col<4;col++)line(x+3+col*3,y+6+row*3,2,1,color);
            line(x+5,y+11,6,1,color);
        }else if(icon==COPY){
            line(x+11,y+4,3,1,color);line(x+13,y+5,1,10,color);line(x+5,y+14,8,1,color);line(x+4,y+12,1,2,color);
            line(x+5,y+1,6,1,color);line(x+2,y+4,1,8,color);line(x+3,y+12,8,1,color);line(x+11,y+2,1,10,color);
            line(x+2,y+3,1,1,color);line(x+3,y+2,1,1,color);line(x+4,y+1,1,4,color);line(x+2,y+4,3,1,color);
            line(x+5,y+6,4,1,color);line(x+5,y+8,4,1,color);line(x+5,y+10,3,1,color);
        }else if(icon==BOOK){
            // Open pages with a separate information medallion, readable at 16 pixels.
            line(x+1,y+5,6,1,color);line(x+9,y+5,6,1,color);line(x,y+6,1,8,color);line(x+15,y+6,1,8,color);
            line(x+1,y+14,6,1,color);line(x+9,y+14,6,1,color);line(x+7,y+7,2,9,color);
            line(x+2,y+8,3,1,color);line(x+2,y+10,3,1,color);line(x+11,y+8,3,1,color);line(x+11,y+10,3,1,color);
            line(x+6,y,4,1,color);line(x+5,y+1,1,5,color);line(x+10,y+1,1,5,color);line(x+6,y+6,4,1,color);
            line(x+7,y+1,2,1,color);line(x+7,y+3,2,2,color);
        }else{
            line(x+2,y+3,2,1,color);line(x+1,y+3,1,10,color);line(x+2,y+12,4,1,color);line(x+9,y+3,2,1,color);
            frame(x+4,y+1,5,4,color);
            line(x+6,y+6,5,1,color);line(x+6,y+6,1,9,color);line(x+7,y+14,7,1,color);line(x+14,y+9,1,6,color);
            line(x+11,y+6,1,4,color);line(x+12,y+7,1,1,color);line(x+13,y+8,1,1,color);line(x+11,y+9,3,1,color);
            line(x+8,y+11,5,1,color);line(x+8,y+13,4,1,color);
        }
    }
    private static void line(int x,int y,int w,int h,int color){MenuStyle.rect(x,y,w,h,color);}
    private static void frame(int x,int y,int w,int h,int color){line(x+1,y,w-2,1,color);line(x,y+1,1,h-2,color);line(x+w-1,y+1,1,h-2,color);line(x+1,y+h-1,w-2,1,color);}
}
