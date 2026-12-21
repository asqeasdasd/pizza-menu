package ru.pizzamenu.command;

import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class CompletionSuggestionsTest {
    @Test public void instructionCompletionReplacesOnlyTheCurrentWord(){
        String source="ho W\nmessage later";
        CompletionSuggestions.Context context=CompletionSuggestions.context(source,2,true);
        CompletionSuggestions.Choice hold=CompletionSuggestions.local(context).get(0);
        assertEquals("hold ",hold.text);assertEquals("hold W\nmessage later",context.apply(source,hold));
    }
    @Test public void parallelAndIndentedInstructionPrefixesArePreserved(){
        String source="repeat 2\n  |ho\nend";
        CompletionSuggestions.Context context=CompletionSuggestions.context(source,source.indexOf("\nend"),true);
        assertEquals("repeat 2\n  |hold \nend",context.apply(source,CompletionSuggestions.local(context).get(0)));
    }
    @Test public void aBareHashOffersCaptureAndAPrefixOffersSpecificKeys(){
        CompletionSuggestions.Context bare=CompletionSuggestions.context("press #",7,true);
        assertTrue(CompletionSuggestions.local(bare).get(0).capture);
        CompletionSuggestions.Context prefix=CompletionSuggestions.context("hold #r",7,true);
        List<CompletionSuggestions.Choice> keys=CompletionSuggestions.local(prefix);
        assertEquals("#R",keys.get(0).text);assertEquals("#RALT",keys.get(1).text);assertTrue(keys.stream().anyMatch(key->key.text.equals("#RCLICK")));
        assertTrue(keys.stream().anyMatch(key->key.text.equals("#RCTRL")));
        assertTrue(keys.stream().anyMatch(key->key.text.equals("#RSHIFT")));
    }
    @Test public void keyTokensInsideConditionsAndAtMidTokenUseTheWholeReplacementRange(){
        String source="if key(#rshift)\nmessage next\nend";
        CompletionSuggestions.Context context=CompletionSuggestions.context(source,source.indexOf("shift"),true);
        assertEquals("#r",context.prefix);
        assertEquals("if key(#RSHIFT)\nmessage next\nend",context.apply(source,new CompletionSuggestions.Choice("#RSHIFT")));
    }
    @Test public void serverCommandsCompleteInsideParallelProgramsWithoutChangingOtherLines(){
        String source="repeat 2\n|command /tiZZ\nend";
        CompletionSuggestions.Context context=CompletionSuggestions.context(source,source.indexOf("ZZ"),true);
        assertEquals("/ti",context.query);
        List<CompletionSuggestions.Choice> choices=CompletionSuggestions.commands(context,Arrays.asList("time","/title","/give"));
        assertEquals(2,choices.size());
        assertEquals("repeat 2\n|command /time\nend",context.apply(source,choices.get(0)));
    }
    @Test public void argumentsAndFormattingFromVanillaCompletionAreHandled(){
        CompletionSuggestions.Context root=CompletionSuggestions.context("/ti",3,false);
        assertEquals("/time",CompletionSuggestions.commands(root,Arrays.asList("\u00a77/time\u00a7r")).get(0).text);
        CompletionSuggestions.Context argument=CompletionSuggestions.context("/time s",7,false);
        List<CompletionSuggestions.Choice> choices=CompletionSuggestions.commands(argument,Arrays.asList("set","add","query"));
        assertEquals(1,choices.size());assertEquals("/time set",argument.apply("/time s",choices.get(0)));
    }
    @Test public void normalTextAndHoldDurationsDoNotTriggerKeySuggestions(){
        assertEquals(CompletionSuggestions.Kind.NONE,CompletionSuggestions.context("message hello",13,true).kind);
        assertEquals(CompletionSuggestions.Kind.NONE,CompletionSuggestions.context("hold W 2s",9,true).kind);
    }
}
