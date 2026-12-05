package ru.pizzamenu.dimension;

/** Shared validation and formatting for /tpd; independent of client classes. */
public final class TeleportRequest {
    public final double x,y,z;
    public final int dimension;
    public final float yaw,pitch;
    public TeleportRequest(double x,double y,double z,int dimension,float yaw,float pitch) {
        if(!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(z)||Math.abs(x)>29999984||Math.abs(z)>29999984||y<0||y>=256
                ||!Float.isFinite(yaw)||!Float.isFinite(pitch)||pitch < -90||pitch > 90)
            throw new IllegalArgumentException("pizzamenu.error.coordinates");
        this.x=x; this.y=y; this.z=z; this.dimension=dimension;
        this.yaw=(yaw%360+540)%360-180; this.pitch=pitch;
    }
    public static TeleportRequest parse(String[] args,float yaw,float pitch) {
        if(args.length!=5 && args.length!=7) throw new IllegalArgumentException("pizzamenu.command.usage");
        try { return new TeleportRequest(Double.parseDouble(args[1]),Double.parseDouble(args[2]),Double.parseDouble(args[3]),
                Integer.parseInt(args[4]),args.length==7?Float.parseFloat(args[5]):yaw,args.length==7?Float.parseFloat(args[6]):pitch); }
        catch(NumberFormatException e) { throw new IllegalArgumentException("pizzamenu.error.numbers"); }
    }
    public String command(String name) {
        return String.format(java.util.Locale.ROOT,"/tpd %s %.3f %.3f %.3f %d %.3f %.3f",name,x,y,z,dimension,yaw,pitch);
    }
}
