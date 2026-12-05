package ru.pizzamenu.profile;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
public final class ProfileFiles {
    public static String key(String value){return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8)).toString();}
    public static File directory(File config,String context,String uuid){return new File(config,"pizzamenu/profiles/"+key(context)+"/"+UUID.fromString(uuid));}
    public static void write(File file,String text)throws IOException{
        Path path=file.toPath().toAbsolutePath();Files.createDirectories(path.getParent());Path temporary=Files.createTempFile(path.getParent(),"pizzamenu-",".tmp");
        try{try(FileOutputStream stream=new FileOutputStream(temporary.toFile())){stream.write(text.getBytes(StandardCharsets.UTF_8));stream.getFD().sync();}
            try{Files.move(temporary,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temporary,path,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temporary);}
    }
    public static String read(File file)throws IOException{if(file.length()>8*1024*1024)throw new IOException("Profile too large");return new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8);}
    public static void migrate(File old,File next)throws IOException{if(!next.exists()&&old.isFile()){Files.createDirectories(next.toPath().getParent());Files.copy(old.toPath(),next.toPath());}}
}
