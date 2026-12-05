package ru.pizzamenu.dimension;

import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.profile.ClientProfiles;

import ru.pizzamenu.dimension.VisitHistory;
import ru.pizzamenu.profile.ProfileFiles;

import net.minecraft.client.Minecraft;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class ClientVisits {
    private static final java.util.concurrent.ConcurrentLinkedQueue<DimensionAccessWire.Reply> replies=new java.util.concurrent.ConcurrentLinkedQueue<DimensionAccessWire.Reply>();
    private static java.util.Map<String,Boolean> access=new java.util.HashMap<String,Boolean>();
    private static long lastRequest;
    public static void accept(DimensionAccessWire.Reply reply){replies.add(reply);}
    public static void resetAccess(){replies.clear();access.clear();lastRequest=0;context=null;history=null;}
    public static void reload(){context=null;history=null;}
    private static String context;
    private static VisitHistory history;
    public static void tick() {
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.thePlayer==null || mc.theWorld==null) { context=null; history=null; return; }
        String world=mc.getIntegratedServer()!=null?"save:"+mc.getIntegratedServer().getFolderName():mc.func_147104_D()!=null?"server:"+mc.func_147104_D().serverIP:"local";
        String identity=world+":"+mc.thePlayer.getUniqueID();
        if(!identity.equals(context)) {
            context=identity;
            String key=UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8)).toString();
            File next=new File(ClientProfiles.directory(),"visits.properties"),old=new File(mc.mcDataDir,"config/pizzamenu-visits/"+key+".properties");
            try{ProfileFiles.migrate(old,next);}catch(java.io.IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot migrate visits",e);}
            history=new VisitHistory(next);
        }
        DimensionAccessWire.Reply reply;
        while((reply=replies.poll())!=null)if(reply.uuid.equals(mc.thePlayer.getUniqueID().toString()))access=new java.util.HashMap<String,Boolean>(reply.rules);
        if(DimensionAccessWire.supported&&System.currentTimeMillis()-lastRequest>5000){lastRequest=System.currentTimeMillis();ServerBridge.NET.sendToServer(new DimensionAccessWire.Query());}
        boolean visited=history.has(mc.thePlayer.dimension);history.visit(mc.thePlayer.dimension);if(!visited)ClientProfiles.dirty();
    }
    public static boolean has(int id) { return DimensionAccess.allowed(access,id,history!=null&&history.has(id)); }
    public static java.util.Set<Integer> ids() { java.util.Set<Integer> result=history==null?new java.util.HashSet<Integer>():history.ids();for(String key:access.keySet())try{result.add(Integer.parseInt(key));}catch(NumberFormatException ignored){}return result; }
}
