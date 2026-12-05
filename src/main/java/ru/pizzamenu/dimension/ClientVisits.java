package ru.pizzamenu.dimension;

import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.profile.ClientProfiles;

import net.minecraft.client.Minecraft;

public final class ClientVisits {
    private static final java.util.concurrent.ConcurrentLinkedQueue<DimensionAccessWire.Reply> replies=new java.util.concurrent.ConcurrentLinkedQueue<DimensionAccessWire.Reply>();
    private static java.util.Map<String,Boolean> access=new java.util.HashMap<String,Boolean>();
    private static long lastRequest;
    public static void accept(DimensionAccessWire.Reply reply){replies.add(reply);}
    public static void resetAccess(){replies.clear();access.clear();lastRequest=0;}
    public static void tick() {
        Minecraft mc=Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        DimensionAccessWire.Reply reply;
        while((reply=replies.poll())!=null)if(reply.uuid.equals(mc.thePlayer.getUniqueID().toString()))access=new java.util.HashMap<String,Boolean>(reply.rules);
        if(DimensionAccessWire.supported&&System.currentTimeMillis()-lastRequest>5000){lastRequest=System.currentTimeMillis();ServerBridge.NET.sendToServer(new DimensionAccessWire.Query());}
        ClientProfiles.visit(mc.thePlayer.dimension);
    }
    public static boolean has(int id) { return DimensionAccess.allowed(access,id,ClientProfiles.visited(id)); }
    public static java.util.Set<Integer> ids() { java.util.Set<Integer> result=ClientProfiles.visits();for(String key:access.keySet())try{result.add(Integer.parseInt(key));}catch(NumberFormatException ignored){}return result; }
}
