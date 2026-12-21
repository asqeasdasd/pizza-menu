package ru.pizzamenu.program;

import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class ParallelProgramTest {
    private static void inputs(MacroPlayback playback,MacroProgram.Step step,List<String> output){
        List<MacroProgram.Step> actions=step.parallel.isEmpty()?Arrays.asList(step):step.parallel;
        for(MacroProgram.Step action:actions)if(action.operation.equals("hold")||action.operation.equals("press")){
            int key=SystemKeys.code(action.value);
            playback.hold(key,action.operation.equals("press")?1:action.ticks);
            output.add(key+":true");
        }
    }
    @Test public void parallelHoldsStartTogetherAndReleaseAtIndependentDeadlines(){
        MacroPlayback playback=new MacroPlayback(MacroProgram.compile("|hold #Lshift 4t\n|hold #Rclick 2t\nmessage after"));
        List<String> output=new ArrayList<>();MacroPlayback.KeyState keys=(key,down)->output.add(key+":"+down);
        MacroProgram.Step group=playback.advance(false,false,key->false,keys);
        assertEquals("parallel",group.operation);assertEquals(2,group.parallel.size());assertEquals(4,group.ticks);
        inputs(playback,group,output);
        assertEquals(Arrays.asList("42:true","-99:true"),output);
        assertNull(playback.advance(false,false,key->false,keys));
        assertNull(playback.advance(false,false,key->false,keys));
        assertEquals("-99:false",output.get(2));
        assertNull(playback.advance(false,false,key->false,keys));
        assertEquals("message",playback.advance(false,false,key->false,keys).operation);
        assertEquals("42:false",output.get(3));
    }
    @Test public void repeatedParallelGroupsWaitBeforeTheFollowingHold(){
        String source="|hold #Lshift 2s\n|press #Lclick\nrepeat 2\n|hold #Lshift 2s\n|press #Rclick\nend\nhold W";
        List<MacroProgram.Step> steps=MacroProgram.compile(source);
        assertEquals(4,steps.size());
        MacroPlayback playback=new MacroPlayback(steps);List<Integer> starts=new ArrayList<>();List<String> output=new ArrayList<>();
        for(int tick=0;tick<=120;tick++){
            MacroProgram.Step step=playback.advance(false,false,key->false,(key,down)->{});
            if(step!=null){starts.add(tick);inputs(playback,step,output);}
        }
        assertEquals(Arrays.asList(0,40,80,120),starts);
        assertEquals(0,steps.get(3).ticks);
        assertFalse(playback.finished());
    }
    @Test public void duplicateKeysStayHeldUntilTheLongestLeaseEnds(){
        MacroPlayback playback=new MacroPlayback(MacroProgram.compile("|hold #RSHIFT 2t\n|hold #rshift 5t\nmessage done"));
        List<String> output=new ArrayList<>();MacroPlayback.KeyState keys=(key,down)->output.add(key+":"+down);
        inputs(playback,playback.advance(false,false,key->false,keys),output);
        for(int i=1;i<5;i++)assertNull(playback.advance(false,false,key->false,keys));
        assertEquals(2,output.size());
        assertEquals("message",playback.advance(false,false,key->false,keys).operation);
        assertEquals(Arrays.asList("54:true","54:true","54:false"),output);
    }
    @Test public void aPersistentHoldSurvivesEndOfSourceUntilReleased(){
        MacroPlayback playback=new MacroPlayback(MacroProgram.compile("hold W\nmessage ready"));
        List<String> output=new ArrayList<>();MacroPlayback.KeyState keys=(key,down)->output.add(key+":"+down);
        inputs(playback,playback.advance(false,false,key->false,keys),output);
        assertEquals("message",playback.advance(false,false,key->false,keys).operation);
        for(int i=0;i<20;i++)assertNull(playback.advance(false,false,key->false,keys));
        assertFalse(playback.finished());
        playback.releaseKey(SystemKeys.code("W"),key->false,keys);
        assertNull(playback.advance(false,false,key->false,keys));assertTrue(playback.finished());
        assertEquals(Arrays.asList("17:true","17:false"),output);
    }
    @Test public void pausingFreezesEveryTimerAndRestoresEveryHeldKey(){
        MacroPlayback playback=new MacroPlayback(MacroProgram.compile("|hold #LSHIFT 4t\n|hold #RCLICK 2t\nmessage done"));
        List<String> output=new ArrayList<>();MacroPlayback.KeyState keys=(key,down)->output.add(key+":"+down);
        inputs(playback,playback.advance(false,false,key->false,keys),output);
        assertNull(playback.advance(false,false,key->false,keys));
        for(int i=0;i<10;i++)assertNull(playback.advance(true,true,key->false,keys));
        assertEquals(Arrays.asList("42:true","-99:true","42:false","-99:false"),output);
        assertNull(playback.advance(false,false,key->false,keys));
        assertNull(playback.advance(false,false,key->false,keys));
        assertEquals("message",playback.advance(false,false,key->false,keys).operation);
        assertEquals("42:false",output.get(output.size()-1));
    }
    @Test public void parallelKeyWaitDoesNotExtendATimedHold(){
        MacroPlayback playback=new MacroPlayback(MacroProgram.compile("|hold W 2t\n|wait #E\nmessage done"));
        List<String> output=new ArrayList<>();MacroPlayback.KeyState keys=(key,down)->output.add(key+":"+down);
        MacroProgram.Step group=playback.advance(false,false,key->false,keys);inputs(playback,group,output);
        playback.waitForKey(SystemKeys.code("E"),false);
        assertNull(playback.advance(false,false,key->false,keys));
        assertNull(playback.advance(false,false,key->false,keys));
        assertEquals("17:false",output.get(output.size()-1));
        assertEquals("message",playback.advance(false,false,key->key==SystemKeys.code("E"),keys).operation);
    }
    @Test public void blankLinesSeparateGroupsAndBranchJumpsCountGroupsAsOneStep(){
        assertEquals(2,MacroProgram.compile("|press W\n\n|press S").size());
        List<MacroProgram.Step> steps=MacroProgram.compile("if false\n|hold W 1s\n|press #RCLICK\nelse\nmessage chosen\nend\nmessage after");
        assertEquals("if",steps.get(0).operation);assertEquals(2,steps.get(0).jump);
        assertEquals("parallel",steps.get(1).operation);assertEquals("jump",steps.get(2).operation);
    }
    @Test public void groupDurationUsesMaximumInsteadOfSum(){
        assertEquals(40000,MacroProgram.compile("|wait 40000t\n|wait 40000t").get(0).ticks);
    }
    @Test(expected=MacroProgram.Invalid.class) public void parallelControlFlowIsRejected(){MacroProgram.compile("|repeat 2");}
    @Test(expected=MacroProgram.Invalid.class) public void expandedParallelActionsRespectStepBudget(){
        MacroProgram.compile("repeat 1000\n|press W\n|press S\n|press A\n|press D\n|press #SPACE\nend");
    }
    @Test public void releaseSyntaxAndMouseAliasesAreCaseInsensitive(){
        List<MacroProgram.Step> steps=MacroProgram.compile("hold #rShIfT\npress #lClick\nrelease #Rshift\nrelease all\nwait (#rCtrl)");
        assertEquals("RSHIFT",steps.get(0).value);assertEquals(0,steps.get(0).ticks);
        assertEquals(-100,SystemKeys.code(steps.get(1).value));assertEquals("ALL",steps.get(3).value);
        assertEquals("RCTRL",steps.get(4).value);
        assertEquals(157,SystemKeys.code("RCONTROL"));assertEquals(184,SystemKeys.code("#rAlt"));
        assertEquals("#LSHIFT",SystemKeys.token(42));
        assertTrue(SystemKeys.suggestions("#r").containsAll(Arrays.asList("#R","#RALT","#RCTRL","#RSHIFT")));
    }
    @Test public void conditionsAcceptTheNewKeyTokens(){
        assertTrue(MacroCondition.evaluate("key(#rShIfT)",new MacroCondition.Context(){
            public boolean key(String key){return key.equals("RSHIFT");}public double number(String key){return 0;}
        }));
    }
}
