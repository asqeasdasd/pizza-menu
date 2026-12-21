package ru.pizzamenu.program;

import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;

/** Tick scheduler: a barrier per action/group and independent leases for every held key. */
final class MacroPlayback {
    private final List<MacroProgram.Step> steps;
    private final Map<Integer,Integer> held=new LinkedHashMap<>();
    private final Map<Integer,Boolean> waiting=new LinkedHashMap<>();
    private int position,delay;
    private boolean inputPaused,finished;

    MacroPlayback(List<MacroProgram.Step> steps){this.steps=steps;}

    MacroProgram.Step advance(boolean menuPaused,boolean paused,IntPredicate keyDown,KeyState output){
        Iterator<Map.Entry<Integer,Boolean>> keys=waiting.entrySet().iterator();
        while(keys.hasNext()){
            Map.Entry<Integer,Boolean> key=keys.next();boolean down=keyDown.test(key.getKey());
            if(!paused&&!menuPaused&&!inputPaused&&down&&!key.getValue())keys.remove();else key.setValue(down);
        }
        if(paused){
            if(!inputPaused)for(int key:held.keySet())output.set(key,keyDown.test(key));
            inputPaused=true;return null;
        }
        if(inputPaused){for(int key:held.keySet())output.set(key,true);inputPaused=false;}
        Iterator<Map.Entry<Integer,Integer>> holds=held.entrySet().iterator();
        while(holds.hasNext()){
            Map.Entry<Integer,Integer> hold=holds.next();
            if(hold.getValue()<0)continue;
            int left=hold.getValue()-1;
            if(left==0){output.set(hold.getKey(),keyDown.test(hold.getKey()));holds.remove();}else hold.setValue(left);
        }
        if(delay>0)delay--;
        if(delay>0||!waiting.isEmpty())return null;
        if(position>=steps.size()){finished=held.isEmpty();return null;}
        MacroProgram.Step step=steps.get(position++);delay=Math.max(1,step.ticks);return step;
    }

    void hold(int key){hold(key,Math.max(1,delay));}
    void hold(int key,int ticks){
        Integer old=held.get(key);int duration=ticks==0?-1:ticks;
        held.put(key,old==null?duration:old<0||duration<0?-1:Math.max(old,duration));
    }
    void releaseKey(int key,IntPredicate physical,KeyState output){
        if(held.remove(key)!=null)output.set(key,physical.test(key));
    }
    void releaseHolds(IntPredicate physical,KeyState output){
        for(int key:held.keySet())output.set(key,physical.test(key));held.clear();
    }
    void release(IntPredicate physical,KeyState output){releaseHolds(physical,output);waiting.clear();}
    void jump(int offset){position+=offset;}
    void waitForKey(int key,boolean down){waiting.put(key,down);}
    boolean finished(){return finished;}
    interface KeyState {void set(int key,boolean down);}
}