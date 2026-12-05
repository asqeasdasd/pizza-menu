package ru.pizzamenu.menu;
import java.util.*;
/** Shared insertion/swap semantics for previews and persistent menu movement. */
public final class Reorder {
    public static int[] move(int[] original,int source,int destination,boolean insert){
        List<Integer> ids=new ArrayList<Integer>();for(int id:original)ids.add(id);int from=ids.indexOf(source);
        if(from<0||destination<0||destination>(insert?ids.size():ids.size()-1))return original.clone();
        if(insert){ids.remove(from);if(destination>from)destination--;ids.add(destination,source);}
        else{int other=ids.get(destination);ids.set(from,other);ids.set(destination,source);}
        int[] result=new int[ids.size()];for(int i=0;i<result.length;i++)result[i]=ids.get(i);return result;
    }
}
