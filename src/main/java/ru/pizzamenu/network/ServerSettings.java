package ru.pizzamenu.network;

import ru.pizzamenu.profile.ProfileFiles;
import java.io.File;
public final class ServerSettings {
    public static File config;
    public static File root(){
        File save=net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory();
        if(save==null||config==null)throw new IllegalStateException("Server world unavailable");
        File root=new File(config,"server/"+ProfileFiles.key(save.getName()));if(!root.isDirectory()&&!root.mkdirs())throw new IllegalStateException("Cannot create server profile directory");return root;
    }
    public static File migrate(String filename){
        File next=new File(root(),filename),save=net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory();
        try{ProfileFiles.migrate(new File(save,filename),next);}catch(java.io.IOException e){org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot migrate server config",e);}
        return next;
    }
}
