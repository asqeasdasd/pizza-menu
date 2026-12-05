package ru.pizzamenu.dimension;

import java.io.*;
import java.util.*;
import java.nio.file.*;

/** Visits are local UI preferences, isolated by player and world/server identity. */
public final class VisitHistory {
    private final File file;
    private final Set<Integer> visited=new HashSet<Integer>();
    public VisitHistory(File file) {
        this.file=file;
        if(file.isFile()) try(InputStream in=new FileInputStream(file)) {
            Properties p=new Properties(); p.load(in);
            for(String key:p.stringPropertyNames()) try { if(Boolean.parseBoolean(p.getProperty(key))) visited.add(Integer.parseInt(key)); } catch(NumberFormatException ignored) { }
        } catch(IOException e) { org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot load visited dimensions",e); }
    }
    public boolean has(int id) { return visited.contains(id); }
    public Set<Integer> ids() { return new HashSet<Integer>(visited); }
    public void visit(int id) {
        if(!visited.add(id)) return;
        try {
            Files.createDirectories(file.toPath().getParent());
            Properties p=new Properties(); for(int value:visited) p.setProperty(Integer.toString(value),"true");
            Path tmp=Files.createTempFile(file.toPath().getParent(),"visits-",".tmp");
            try(OutputStream out=Files.newOutputStream(tmp)) { p.store(out,"Visited dimensions for one world/server and player"); }
            Files.move(tmp,file.toPath(),StandardCopyOption.REPLACE_EXISTING);
        } catch(IOException e) { org.apache.logging.log4j.LogManager.getLogger("PizzaMenu").warn("Cannot save visited dimensions",e); }
    }
}
