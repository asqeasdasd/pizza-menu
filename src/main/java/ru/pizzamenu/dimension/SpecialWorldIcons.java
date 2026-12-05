package ru.pizzamenu.dimension;

import ru.pizzamenu.menu.MenuStyle;

import org.lwjgl.opengl.GL11;

/** Pixel geometry drawn directly in the UI, without generated bitmap assets. */
public final class SpecialWorldIcons {
    private static final int[] JUPITER={0xffe9d8bd,0xffd4b48c,0xffa97350,0xffead9bf,0xffbf9068,0xfff0e3cc,0xffab7755,0xffd3b493};
    private static final int[] SATURN={0xffefe1b8,0xffdccb9a,0xffd0b580,0xffe7d5a7,0xffc2a777,0xffdfc896,0xffeddcb0,0xffccb789};
    private static final int[] URANUS={0xffb9e3db,0xffabdcd6,0xffa2d5d0,0xff9dcfcc,0xffa9d9d4,0xffabdcd6,0xff9bd0ce,0xffa6d8d1};
    private static final int[] NEPTUNE={0xff467fd1,0xff3570c3,0xff2c62b1,0xff3677cb,0xff24549b,0xff3168b8,0xff255baa,0xff2d65b6};
    private static final boolean[][] MAZE=new boolean[16][16];
    static { carve(0,0,new boolean[7][7],new java.util.Random(56)); }
    private static void carve(int x,int y,boolean[][] seen,java.util.Random random) {
        seen[x][y]=true;MAZE[x*2+1][y*2+1]=true;
        java.util.List<Integer> directions=new java.util.ArrayList<Integer>(java.util.Arrays.asList(0,1,2,3));
        java.util.Collections.shuffle(directions,random);
        int[] dx={1,0,-1,0},dy={0,1,0,-1};
        for(int d:directions) {
            int nx=x+dx[d],ny=y+dy[d];
            if(nx>=0&&ny>=0&&nx<7&&ny<7&&!seen[nx][ny]) { MAZE[x*2+1+dx[d]][y*2+1+dy[d]]=true;carve(nx,ny,seen,random); }
        }
    }
    public static boolean handles(int id) { return id==51||id==71||id==74||id==77||id==56||id==69||id==70; }
    public static boolean draw(int id,int x,int y,float scale,boolean locked) {
        if(!handles(id)) return false;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        GL11.glTranslatef(x,y,0);GL11.glScalef(scale,scale,1);
        GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_LIGHTING);GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
        float light=locked?.30f:1;
        if(id==69) node(light);
        else if(id==56||id==70) cube(id,light);
        else planet(id,light);
        GL11.glPopMatrix();GL11.glPopAttrib();return true;
    }
    private static int shade(int color,float light) {
        return color&0xff000000 | Math.min(255,(int)((color>>16&255)*light))<<16
            |Math.min(255,(int)((color>>8&255)*light))<<8|Math.min(255,(int)((color&255)*light));
    }
    private static void planet(int id,float light) {
        if(id==77||id==51) rings(id,light,false);
        cube(id,light);
        if(id==77||id==51) rings(id,light,true);
    }
    private static void rings(int id,float light,boolean front) {
        double tilt=id==51?Math.toRadians(64):Math.toRadians(-14);
        for(int band=0;band<3;band++) for(int a=0;a<180;a+=5) {
            double angle=Math.toRadians(a+(front?0:180)),radius=16+band*1.7;
            double dx=Math.cos(angle)*radius,dy=Math.sin(angle)*radius*.27;
            int x=(int)(dx*Math.cos(tilt)-dy*Math.sin(tilt)),y=(int)(dx*Math.sin(tilt)+dy*Math.cos(tilt));
            MenuStyle.rect(x,y,2,1,shade(id==51?0xff90b4b3:band==1?0xff9c855b:0xffdecaa0,light));
        }
    }
    private static void node(float light) {
        for(int y=-15;y<=15;y++) for(int x=-15;x<=15;x++) {
            double radius=Math.hypot(x,y),angle=Math.atan2(y,x),edge=10+Math.cos(angle*8)*2;
            if(radius>edge+3)continue;
            int color=radius<2?0xffffffff:radius<5?0xffffffad:radius<8?0xffc7ffc2:radius<edge?0xc05cf4cf:0x5540d6dc;
            MenuStyle.rect(x,y,1,1,shade(color,light));
        }
    }
    private static void cube(int id,float light) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        float[][] points={{0,-16,-14,-8,0,0,14,-8},{-14,-8,0,0,0,16,-14,8},{0,0,14,-8,14,8,0,16}};
        for(int face=0;face<3;face++) for(int y=0;y<16;y++) for(int x=0;x<16;x++) {
            int color;
            if(id==51||id==71||id==74||id==77) color=gasColor(id,face,x,y);
            else if(id==56) color=MAZE[x][y]?0xff241921:((x+y)%3==0?0xffaa9b7b:0xff82765d);
            else {
                boolean border=x<2||x>13||y<2||y>13;
                color=border?((x+y)%3==0?0xffddd5b4:0xff867c5f):0xff94b1bf;
                if(!border&&Math.abs(x-y+2)<2) color=0xffd5f0f3;
                if(!border&&x+y>18) color=0xff657d91;
            }
            color=shade(color,light*(face==0?1:face==1?.83f:.68f));
            GL11.glColor4f((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,1);
            GL11.glBegin(GL11.GL_QUADS);
            pixelVertex(points[face],x/16f,y/16f);pixelVertex(points[face],(x+1)/16f,y/16f);
            pixelVertex(points[face],(x+1)/16f,(y+1)/16f);pixelVertex(points[face],x/16f,(y+1)/16f);GL11.glEnd();
        }
    }
    private static int gasColor(int id,int face,int x,int y) {
        int[] palette=id==51?URANUS:id==71?JUPITER:id==74?NEPTUNE:SATURN;
        // Cloud belts continue across both vertical faces. The top is a polar cap.
        int row=face==0?Math.min(7,(int)(Math.hypot(x-7.5,y-7.5)*.65)):y/2;
        int color=palette[row];
        int ripple=((x*13+y*7+face*11)%5)-2;
        if(id==71&&face==2&&Math.pow((x-9)/3.3,2)+Math.pow((y-10)/1.9,2)<1) color=0xffbb6042;
        if(id==74&&face==1&&Math.pow((x-7)/3.2,2)+Math.pow((y-9)/1.7,2)<1) color=0xff1c3974;
        return shade(color,1+ripple*.012f);
    }
    private static void pixelVertex(float[] p,float u,float v) {
        GL11.glVertex2f(p[0]+(p[2]-p[0])*u+(p[6]-p[0])*v,p[1]+(p[3]-p[1])*u+(p[7]-p[1])*v);
    }
}
