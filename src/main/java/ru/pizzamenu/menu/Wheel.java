package ru.pizzamenu.menu;

import ru.pizzamenu.menu.MenuStyle;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

/** Shared geometry for rendering and hit testing, including the hover displacement. */
public final class Wheel {
    public final int x, y, radius, count;
    private static final double GAP = .045;
    private final double[] angles, spans;
    public Wheel(int x, int y, int radius, int count) {
        this.x=x; this.y=y; this.radius=radius; this.count=count;
        angles=new double[count]; spans=new double[count];
        for(int i=0;i<count;i++) { angles[i]=-Math.PI/2+Math.PI*2*i/count; spans[i]=Math.PI*2/count; }
    }
    public static Wheel settings(int x,int y,int radius) {
        Wheel w=new Wheel(x,y,radius,4);
        double start=Math.toRadians(110), span=Math.toRadians(320.0/3);
        // Traveller's anchor on the left, teleport at the top, commands on the right.
        int[] order={2,0,1};
        for(int i=0;i<3;i++) { w.angles[order[i]]=start+span*(i+.5); w.spans[order[i]]=span; }
        w.angles[3]=Math.PI/2; w.spans[3]=Math.toRadians(40);
        return w;
    }
    public static Wheel configuredSettings(int x,int y,int radius) {
        Wheel wheel=new Wheel(x,y,radius,2);
        wheel.angles[0]=-Math.PI/2;wheel.spans[0]=Math.toRadians(240);
        wheel.angles[1]=Math.PI/2;wheel.spans[1]=Math.toRadians(120);
        return wheel;
    }
    public double angle(int i) { return angles[i]; }
    /** Returns a boundary index for insertion, or -1 when aimed at a sector. */
    public int insertion(int mx,int my) {
        if(count==0) return -1;
        double dx=mx-x,dy=my-y,r=Math.sqrt(dx*dx+dy*dy);
        if(r<radius*.25||r>radius+16) return -1;
        double step=Math.PI*2/count;
        double value=(Math.atan2(dy,dx)+Math.PI/2+step/2+Math.PI*2)%(Math.PI*2)/step;
        int index=(int)Math.floor(value); double fraction=value-index;
        if(fraction<.20) return index;
        if(fraction>.80) return index+1;
        return -1;
    }
    public int hit(int mx, int my) {
        double dx=mx-x, dy=my-y, r=Math.sqrt(dx*dx+dy*dy);
        if (r < radius*.25 || r > radius+5) return -1;
        for(int i=0;i<count;i++) {
            double delta=Math.atan2(Math.sin(Math.atan2(dy,dx)-angles[i]),Math.cos(Math.atan2(dy,dx)-angles[i]));
            if(Math.abs(delta)<spans[i]/2-GAP) return i;
        }
        return -1;
    }
    public void sector(int i, float hover, boolean enabled, boolean selected) {
        double a=angle(i), step=spans[i], shift=hover*3;
        double cx=x+Math.cos(a)*shift, cy=y+Math.sin(a)*shift;
        double outer=radius+hover*1.5, inner=radius*.25;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D); GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_LIGHTING); GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            band(cx,cy,inner,outer,a-step/2+GAP,a+step/2-GAP, selected ? 0xffddbb69 : 0xff987336);
            band(cx,cy,inner+1,outer-1,a-step/2+GAP+.007,a+step/2-GAP-.007,
                    !enabled ? (hover>.1 ? 0xf0332c21 : 0xee181611) : hover>.1 ? 0xf05a472a : 0xee30271b);
        } finally {
            GL11.glPopAttrib();
        }
    }
    private static void band(double x,double y,double inner,double outer,double start,double end,int color) {
        GL11.glColor4f((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);
        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for(int j=0;j<=32;j++) { double a=start+(end-start)*j/32;
            GL11.glVertex2d(x+Math.cos(a)*outer,y+Math.sin(a)*outer);
            GL11.glVertex2d(x+Math.cos(a)*inner,y+Math.sin(a)*inner);
        } GL11.glEnd();
    }
    public int px(int i,double fraction,float hover) { return x+(int)(Math.cos(angle(i))*(radius*fraction+hover*3)); }
    public int py(int i,double fraction,float hover) { return y+(int)(Math.sin(angle(i))*(radius*fraction+hover*3)); }
    public void label(int i,String text,float hover) {
        GL11.glPushMatrix(); GL11.glTranslatef(px(i,.85,hover),py(i,.85,hover),0);
        float scale=count==12?.58f:.65f; GL11.glScalef(scale,scale,1);
        String value=MenuStyle.trim(text,(int)(radius*spans[i]*.75/scale));
        MenuStyle.centered(value,0,-4,MenuStyle.TEXT); GL11.glPopMatrix();
    }
    public void caption(int i,String text,float hover) {
        GL11.glPushMatrix();GL11.glTranslatef(px(i,.57,hover),py(i,.57,hover)+14,0);GL11.glScalef(.65f,.65f,1);
        int width=(int)(radius*.72/.65);String first=MenuStyle.trim(text,width),second="";
        if(first.length()<text.length()) {
            int space=first.lastIndexOf(' ');if(space>0) first=first.substring(0,space);
            second=MenuStyle.trim(text.substring(first.length()).trim(),width);
        }
        MenuStyle.centered(first,0,0,MenuStyle.TEXT);if(!second.isEmpty())MenuStyle.centered(second,0,9,MenuStyle.TEXT);
        GL11.glPopMatrix();
    }
}
