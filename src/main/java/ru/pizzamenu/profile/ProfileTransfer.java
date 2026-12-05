package ru.pizzamenu.profile;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;
/** Small Forge packets plus bounded reassembly; avoids 1.7.10 custom-payload size limits. */
public final class ProfileTransfer {
    public static final int CHUNK=24000,MAX_PACKED=2*1024*1024,MAX_PLAIN=8*1024*1024,MAX_PARTS=(MAX_PACKED+CHUNK-1)/CHUNK;
    public static byte[] pack(String value){
        byte[] plain=value.getBytes(StandardCharsets.UTF_8);if(plain.length>MAX_PLAIN)throw new IllegalArgumentException("Profile too large");
        try{ByteArrayOutputStream out=new ByteArrayOutputStream();try(GZIPOutputStream zip=new GZIPOutputStream(out)){zip.write(plain);}byte[] result=out.toByteArray();if(result.length>MAX_PACKED)throw new IllegalArgumentException("Profile too large");return result;}catch(IOException e){throw new IllegalArgumentException(e);}
    }
    public static String unpack(byte[] bytes){
        if(bytes.length>MAX_PACKED)throw new IllegalArgumentException("Profile too large");
        try(InputStream zip=new GZIPInputStream(new ByteArrayInputStream(bytes));ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[4096];int count,total=0;while((count=zip.read(buffer))!=-1){total+=count;if(total>MAX_PLAIN)throw new IllegalArgumentException("Profile too large");out.write(buffer,0,count);}return new String(out.toByteArray(),StandardCharsets.UTF_8);
        }catch(IOException e){throw new IllegalArgumentException(e);}
    }
    public static byte[][] split(String value){byte[] bytes=pack(value);int count=(bytes.length+CHUNK-1)/CHUNK;byte[][] result=new byte[count][];for(int i=0;i<count;i++)result[i]=java.util.Arrays.copyOfRange(bytes,i*CHUNK,Math.min(bytes.length,(i+1)*CHUNK));return result;}
    public static final class Parts {
        private final byte[][] parts;private int received,total;public final long started=System.currentTimeMillis();
        public Parts(int count){if(count<1||count>MAX_PARTS)throw new IllegalArgumentException("Profile parts");parts=new byte[count][];}
        public String add(int index,int count,byte[] bytes){
            if(count!=parts.length||index<0||index>=count||bytes.length>CHUNK||bytes.length==0)throw new IllegalArgumentException("Profile part");
            if(parts[index]!=null)throw new IllegalArgumentException("Duplicate profile part");
            total+=bytes.length;if(total>MAX_PACKED)throw new IllegalArgumentException("Profile too large");parts[index]=bytes;received++;
            if(received!=parts.length)return null;ByteArrayOutputStream out=new ByteArrayOutputStream(total);for(byte[] part:parts)out.write(part,0,part.length);return unpack(out.toByteArray());
        }
    }
}
