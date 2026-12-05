package ru.pizzamenu.player;

import ru.pizzamenu.profile.ClientProfiles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.util.ResourceLocation;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import org.lwjgl.opengl.GL11;
import java.util.*;
public final class PlayerHeads extends Gui {
    private static final Map<String,ResourceLocation> SKINS=new java.util.concurrent.ConcurrentHashMap<String,ResourceLocation>();
    private static final Map<String,Long> REQUESTED=new HashMap<String,Long>();
    private static final Map<String,Long> SEEN=new HashMap<String,Long>();
    private static final Map<String,String> SAVED=new HashMap<String,String>();
    private static final Set<String> FILES=new HashSet<String>();
    private static final ResourceLocation STEVE=new ResourceLocation("minecraft","textures/entity/steve.png");
    private static final Map<ResourceLocation,DynamicTexture> OWNED = new HashMap<>();
    private static final Queue<Runnable> UPLOADS = new ConcurrentLinkedQueue<>();
    private static long session;
    private static final java.util.concurrent.Executor SKIN_FILES = java.util.concurrent.Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task,"Pizza Menu skin files");
        thread.setDaemon(true);
        return thread;
    });

    public static void reset() {
        session++;
        UPLOADS.clear();
        TextureManager textures = Minecraft.getMinecraft().getTextureManager();
        for (Map.Entry<ResourceLocation,DynamicTexture> entry : OWNED.entrySet()) {
            entry.getValue().deleteGlTexture();
            if (textures.getTexture(entry.getKey()) == entry.getValue())
                textures.loadTexture(entry.getKey(),TextureUtil.missingTexture);
        }
        OWNED.clear();
        SKINS.clear();REQUESTED.clear();SAVED.clear();FILES.clear();SEEN.clear();
    }

    public static void tick() {
        Runnable upload;
        while ((upload = UPLOADS.poll()) != null) upload.run();
    }
    private static String key(PlayerRecord player){return player.uuid+":"+player.texture.hashCode();}
    public static ResourceLocation skin(final PlayerRecord player){
        final String key=key(player);Minecraft mc=Minecraft.getMinecraft();
        final long requestSession = session;
        // Native player textures also respect skin-replacement mods used by offline servers.
        if(mc.theWorld!=null)for(Object object:mc.theWorld.playerEntities){net.minecraft.entity.player.EntityPlayer online=(net.minecraft.entity.player.EntityPlayer)object;
            if(online.getUniqueID().toString().equals(player.uuid)||online.getCommandSenderName().equals(player.name))if(online instanceof net.minecraft.client.entity.AbstractClientPlayer){ResourceLocation nativeSkin=((net.minecraft.client.entity.AbstractClientPlayer)online).getLocationSkin();if(!nativeSkin.equals(STEVE))SKINS.put(key,nativeSkin);return nativeSkin;}
        }
        if(!SKINS.containsKey(key)&&ClientProfiles.directory()!=null&&FILES.add(key)){
            java.io.File file=new java.io.File(ClientProfiles.directory(),"skins/"+player.uuid+".png");
            CompletableFuture.runAsync(() -> {
                if (!file.isFile()) return;
                try {
                    java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(file);
                    if (image == null || image.getWidth() > 512 || image.getHeight() > 512) return;
                    UPLOADS.add(() -> {
                        if (session != requestSession || SKINS.containsKey(key)) return;
                        ResourceLocation location = new ResourceLocation("pizzamenu","cached-head/" + OWNED.size());
                        DynamicTexture texture = new DynamicTexture(image);
                        mc.getTextureManager().loadTexture(location,texture);
                        OWNED.put(location,texture);
                        SKINS.put(key,location);
                    });
                } catch (java.io.IOException e) {
                    org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").debug("Cannot read cached player skin",e);
                }
            },SKIN_FILES);
        }
        Long last=REQUESTED.get(key);if(last==null||!SKINS.containsKey(key)&&System.currentTimeMillis()-last>60000){
            REQUESTED.put(key,System.currentTimeMillis());
            try{Class<?> callback=Class.forName("net.minecraft.client.resources.SkinManager$SkinAvailableCallback");Object listener=java.lang.reflect.Proxy.newProxyInstance(callback.getClassLoader(),new Class<?>[]{callback},(proxy,method,args)->{
                if(method.getDeclaringClass()==Object.class){if(method.getName().equals("hashCode"))return System.identityHashCode(proxy);if(method.getName().equals("equals"))return proxy==args[0];return "PizzaMenuSkin";}
                if(args!=null&&args.length>=2&&args[0]==MinecraftProfileTexture.Type.SKIN) {
                    ResourceLocation location = (ResourceLocation)args[1];
                    UPLOADS.add(() -> { if (session == requestSession) SKINS.put(key,location); });
                }
                return null;
            });mc.func_152342_ad().getClass().getMethod("func_152790_a",com.mojang.authlib.GameProfile.class,callback,boolean.class).invoke(mc.func_152342_ad(),player.profile(),listener,false);}catch(ReflectiveOperationException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").debug("Skin request failed",e);}
        }
        return SKINS.containsKey(key)?SKINS.get(key):STEVE;
    }
    public static float bind(PlayerRecord player){
        ResourceLocation texture=skin(player);Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        int w=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH),h=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);
        String resourceKey=player.uuid+":"+texture;Long seen=SEEN.get(resourceKey);if(seen==null){seen=System.currentTimeMillis();SEEN.put(resourceKey,seen);}
        if(System.currentTimeMillis()-seen>2000&&w>0&&h>0&&w<=512&&h<=512&&!texture.equals(STEVE)&&!OWNED.containsKey(texture)&&ClientProfiles.directory()!=null&&!texture.toString().equals(SAVED.get(player.uuid))){
            try{
                java.nio.ByteBuffer pixels=org.lwjgl.BufferUtils.createByteBuffer(w*h*4);GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
                java.nio.file.Path folder = new java.io.File(ClientProfiles.directory(),"skins").toPath();
                CompletableFuture.runAsync(() -> writeSkin(folder,player.uuid,w,h,pixels),SKIN_FILES);
                SAVED.put(player.uuid,texture.toString());
            }catch(RuntimeException e){SAVED.put(player.uuid,texture.toString());org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").debug("Cannot cache observed player skin",e);}
        }
        return w>0&&h>0?h*64f/w:32;
    }
    private static void writeSkin(java.nio.file.Path folder,String uuid,int width,int height,java.nio.ByteBuffer pixels) {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(width,height,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y=0;y<height;y++) {
            for (int x=0;x<width;x++) {
                int i=(y*width+x)*4;
                image.setRGB(x,y,(pixels.get(i+3)&255)<<24|(pixels.get(i)&255)<<16|(pixels.get(i+1)&255)<<8|pixels.get(i+2)&255);
            }
        }
        try {
            java.nio.file.Files.createDirectories(folder);
            java.nio.file.Path temp = java.nio.file.Files.createTempFile(folder,"skin-",".png");
            try {
                javax.imageio.ImageIO.write(image,"png",temp.toFile());
                java.nio.file.Files.move(temp,folder.resolve(uuid+".png"),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } finally {
                java.nio.file.Files.deleteIfExists(temp);
            }
        } catch (java.io.IOException e) {
            org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").debug("Cannot cache observed player skin",e);
        }
    }

    public static void draw(PlayerRecord player,int x,int y){
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);GL11.glPushMatrix();
        try{GL11.glTranslatef(x,y,0);GL11.glScalef(1.5f,1.5f,1);GL11.glDisable(GL11.GL_LIGHTING);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);GL11.glColor4f(1,1,1,1);float h=bind(player);func_146110_a(0,0,8,8,8,8,64,h);func_146110_a(0,0,40,8,8,8,64,h);}finally{GL11.glPopMatrix();GL11.glPopAttrib();}
    }
    public static ItemStack stack(PlayerRecord player){ItemStack stack=new ItemStack(cpw.mods.fml.common.registry.GameRegistry.findItem("minecraft","skull"),1,3);NBTTagCompound tag=new NBTTagCompound();tag.setString("PizzaName",player.name);tag.setString("PizzaUUID",player.uuid);NBTTagCompound owner=new NBTTagCompound();NBTUtil.func_152460_a(owner,player.profile());tag.setTag("SkullOwner",owner);stack.setTagCompound(tag);return stack;}
    public static PlayerRecord record(ItemStack stack){
        try{NBTTagCompound tag=stack.getTagCompound();PlayerRecord player=PlayerRecord.from(NBTUtil.func_152459_a(tag.getCompoundTag("SkullOwner")));return player.valid()?player:null;}catch(RuntimeException e){return null;}
    }
}
