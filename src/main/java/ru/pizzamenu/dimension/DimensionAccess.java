package ru.pizzamenu.dimension;

import ru.pizzamenu.network.ServerSettings;

import java.io.*;
import java.nio.file.*;
import java.util.*;
/** Persistent tri-state overrides. An explicit lock wins over visit history. */
public final class DimensionAccess {
    private static Properties data=new Properties();
    private static File file;
    public static void start(){
        ServerSettings.migrate("pizzamenu-dimension-access.properties");start(ServerSettings.root());
    }
    public static void start(File root){
        data=new Properties();
        file=root==null?null:new File(root,"pizzamenu-dimension-access.properties");
        if(file!=null&&file.isFile())try(InputStream in=new FileInputStream(file)){data.load(in);}catch(IOException e){throw new IllegalStateException(e);}
    }
    public static Map<String,Boolean> rules(String uuid){
        Map<String,Boolean> result=new HashMap<String,Boolean>();String prefix=uuid+".";
        for(String key:data.stringPropertyNames())if(key.startsWith(prefix))result.put(key.substring(prefix.length()),Boolean.parseBoolean(data.getProperty(key)));
        return result;
    }
    public static boolean allowed(Map<String,Boolean> rules,int id,boolean visited){
        Boolean value=rules.get(Integer.toString(id));if(value==null)value=rules.get("ALL");return value==null?visited:value;
    }
    public static void change(String uuid,String dimension,boolean unlock)throws IOException{
        Properties next=new Properties();next.putAll(data);
        if(dimension.equals("ALL"))for(String key:new HashSet<String>(next.stringPropertyNames()))if(key.startsWith(uuid+"."))next.remove(key);
        next.setProperty(uuid+"."+dimension,Boolean.toString(unlock));
        if(file==null)throw new IOException("Save root unavailable");
        Path temp=Files.createTempFile(file.getParentFile().toPath(),"pizzamenu-dim-",".tmp");
        try{
            try(OutputStream out=Files.newOutputStream(temp)){next.store(out,"Pizza Menu dimension selection overrides");}
            Files.move(temp,file.toPath(),StandardCopyOption.REPLACE_EXISTING);data=next;
        }finally{Files.deleteIfExists(temp);}
    }
}
