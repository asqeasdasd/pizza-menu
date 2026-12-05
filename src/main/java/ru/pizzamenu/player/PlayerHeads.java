package ru.pizzamenu.player;

import ru.pizzamenu.profile.ClientProfiles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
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
    public static void reset(){SKINS.clear();REQUESTED.clear();SAVED.clear();FILES.clear();SEEN.clear();}
    private static String key(PlayerRecord player){return player.uuid+":"+player.texture.hashCode();}
    public static ResourceLocation skin(final PlayerRecord player){
        final String key=key(player);Minecraft mc=Minecraft.getMinecraft();
        // Native player textures also respect skin-replacement mods used by offline servers.
        if(mc.theWorld!=null)for(Object object:mc.theWorld.playerEntities){net.minecraft.entity.player.EntityPlayer online=(net.minecraft.entity.player.EntityPlayer)object;
            if(online.getUniqueID().toString().equals(player.uuid)||online.getCommandSenderName().equals(player.name))if(online instanceof net.minecraft.client.entity.AbstractClientPlayer){ResourceLocation nativeSkin=((net.minecraft.client.entity.AbstractClientPlayer)online).getLocationSkin();if(!nativeSkin.equals(STEVE))SKINS.put(key,nativeSkin);return nativeSkin;}
        }
        if(!SKINS.containsKey(key)&&FILES.add(key)&&ClientProfiles.directory()!=null){
            java.io.File file=new java.io.File(ClientProfiles.directory(),"skins/"+player.uuid+".png");
            if(file.isFile())try{java.awt.image.BufferedImage image=javax.imageio.ImageIO.read(file);if(image!=null&&image.getWidth()<=512&&image.getHeight()<=512)SKINS.put(key,mc.getTextureManager().getDynamicTextureLocation("pizzamenu-head",new net.minecraft.client.renderer.texture.DynamicTexture(image)));}catch(java.io.IOException ignored){}
        }
        Long last=REQUESTED.get(key);if(last==null||!SKINS.containsKey(key)&&System.currentTimeMillis()-last>60000){
            REQUESTED.put(key,System.currentTimeMillis());
            try{Class<?> callback=Class.forName("net.minecraft.client.resources.SkinManager$SkinAvailableCallback");Object listener=java.lang.reflect.Proxy.newProxyInstance(callback.getClassLoader(),new Class<?>[]{callback},(proxy,method,args)->{
                if(method.getDeclaringClass()==Object.class){if(method.getName().equals("hashCode"))return System.identityHashCode(proxy);if(method.getName().equals("equals"))return proxy==args[0];return "PizzaMenuSkin";}
                if(args!=null&&args.length>=2&&args[0]==MinecraftProfileTexture.Type.SKIN)SKINS.put(key,(ResourceLocation)args[1]);return null;
            });mc.func_152342_ad().getClass().getMethod("func_152790_a",com.mojang.authlib.GameProfile.class,callback,boolean.class).invoke(mc.func_152342_ad(),player.profile(),listener,false);}catch(ReflectiveOperationException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").debug("Skin request failed",e);}
        }
        return SKINS.containsKey(key)?SKINS.get(key):STEVE;
    }
    public static float bind(PlayerRecord player){
        ResourceLocation texture=skin(player);Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        int w=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH),h=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);
        String resourceKey=player.uuid+":"+texture;Long seen=SEEN.get(resourceKey);if(seen==null){seen=System.currentTimeMillis();SEEN.put(resourceKey,seen);}
        if(System.currentTimeMillis()-seen>2000&&w>0&&h>0&&w<=512&&h<=512&&!texture.equals(STEVE)&&!texture.toString().contains("dynamic/pizzamenu-head")&&ClientProfiles.directory()!=null&&!texture.toString().equals(SAVED.get(player.uuid))){
            try{
                java.nio.ByteBuffer pixels=org.lwjgl.BufferUtils.createByteBuffer(w*h*4);GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
                java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_ARGB);
                for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=(y*w+x)*4;image.setRGB(x,y,(pixels.get(i+3)&255)<<24|(pixels.get(i)&255)<<16|(pixels.get(i+1)&255)<<8|pixels.get(i+2)&255);}
                java.nio.file.Path folder=new java.io.File(ClientProfiles.directory(),"skins").toPath();java.nio.file.Files.createDirectories(folder);java.nio.file.Path temp=java.nio.file.Files.createTempFile(folder,"skin-",".png");
                try{javax.imageio.ImageIO.write(image,"png",temp.toFile());java.nio.file.Files.move(temp,folder.resolve(player.uuid+".png"),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}finally{java.nio.file.Files.deleteIfExists(temp);}
                SAVED.put(player.uuid,texture.toString());
            }catch(java.io.IOException|RuntimeException e){SAVED.put(player.uuid,texture.toString());org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").debug("Cannot cache observed player skin",e);}
        }
        return w>0&&h>0?h*64f/w:32;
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
