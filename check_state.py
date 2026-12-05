"""Check persistence using temporary files; never changes game preferences."""
import hashlib
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile

root = Path(__file__).resolve().parent
cache = Path(tempfile.gettempdir()) / ('pizza-menu-build-' + hashlib.sha256(str(root).encode()).hexdigest()[:12])
with tempfile.TemporaryDirectory(prefix='pizza-menu-test-') as directory:
    work = Path(directory)
    source = work / 'StateCheck.java'
    source.write_text('''
import java.io.*;
import ru.pizzamenu.MenuState;
import ru.pizzamenu.SlotConfig;
import ru.pizzamenu.Wheel;
import ru.pizzamenu.Dimensions;
import ru.pizzamenu.TeleportRequest;
import ru.pizzamenu.TeleportDimensionCommand;
import ru.pizzamenu.VisitHistory;
import ru.pizzamenu.AccessIcons;
import ru.pizzamenu.PlanetIcons;
import ru.pizzamenu.SpecialWorldIcons;
import ru.pizzamenu.HotkeyUsage;
import ru.pizzamenu.HotkeyModifiers;
import ru.pizzamenu.CommandText;
import ru.pizzamenu.PlayerRecord;
import ru.pizzamenu.ServerBridge;
import ru.pizzamenu.AnchorInfo;
import ru.pizzamenu.AnchorWire;
import ru.pizzamenu.EnderAnchorAdapter;
import ru.pizzamenu.ConnectionCapabilities;
import ru.pizzamenu.LoadedTileScan;
public class StateCheck {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        check(ru.pizzamenu.CommandInsertion.preset("/give",5,"@p").equals(" @p"));
        check(ru.pizzamenu.CommandInsertion.preset("/give ",6,"@a").equals("@a"));
        check(ru.pizzamenu.CommandInsertion.preset("",0,"Player").equals("Player"));
        check(ru.pizzamenu.CommandInsertion.preset("/give xyz",6,"Player").equals("Player"));
        check(java.util.Arrays.equals(ru.pizzamenu.CommandInsertion.pasteRange("/",1,1,"/time"),new int[]{0,1}));
        check(java.util.Arrays.equals(ru.pizzamenu.CommandInsertion.pasteRange("/",0,0,"/time"),new int[]{0,1}));
        check(java.util.Arrays.equals(ru.pizzamenu.CommandInsertion.pasteRange("/give ",6,6,"@p"),new int[]{6,6}));
        check(java.util.Arrays.equals(ru.pizzamenu.CommandInsertion.pasteRange("/give /old",7,10,"/time"),new int[]{6,10}));
        File accessRoot=new File(args[0],"server-world");accessRoot.mkdirs();
        ru.pizzamenu.DimensionAccess.start(accessRoot);
        check(!ru.pizzamenu.DimensionAccess.allowed(ru.pizzamenu.DimensionAccess.rules("alice"),1,false));
        ru.pizzamenu.DimensionAccess.change("alice","ALL",true);
        ru.pizzamenu.DimensionAccess.change("alice","1",false);
        check(!ru.pizzamenu.DimensionAccess.allowed(ru.pizzamenu.DimensionAccess.rules("alice"),1,true));
        check(ru.pizzamenu.DimensionAccess.allowed(ru.pizzamenu.DimensionAccess.rules("alice"),-1,false));
        check(!ru.pizzamenu.DimensionAccess.allowed(ru.pizzamenu.DimensionAccess.rules("bob"),-1,false));
        ru.pizzamenu.DimensionAccess.start(accessRoot);
        check(!ru.pizzamenu.DimensionAccess.allowed(ru.pizzamenu.DimensionAccess.rules("alice"),1,true));
        ru.pizzamenu.DimensionAccess.change("alice","ALL",false);
        ru.pizzamenu.DimensionAccess.change("alice","1",true);
        check(ru.pizzamenu.DimensionAccess.allowed(ru.pizzamenu.DimensionAccess.rules("alice"),1,false));
        check(!ru.pizzamenu.DimensionAccess.allowed(ru.pizzamenu.DimensionAccess.rules("alice"),0,true));
        ru.pizzamenu.DimensionAccessWire.Reply accessMessage=new ru.pizzamenu.DimensionAccessWire.Reply("alice",ru.pizzamenu.DimensionAccess.rules("alice"));
        io.netty.buffer.ByteBuf accessBuffer=io.netty.buffer.Unpooled.buffer();accessMessage.toBytes(accessBuffer);
        ru.pizzamenu.DimensionAccessWire.Reply accessDecoded=new ru.pizzamenu.DimensionAccessWire.Reply();accessDecoded.fromBytes(accessBuffer);accessBuffer.release();
        check(accessDecoded.uuid.equals("alice")&&accessDecoded.rules.equals(accessMessage.rules));
        System.out.println("PASS: preset spacing, slash paste, persistent dimension overrides, network rules");
        ru.pizzamenu.MacroCondition.Context conditionContext=new ru.pizzamenu.MacroCondition.Context(){public double number(String name){return name.equals("health")?7:name.equals("result")?42:0;}public boolean key(String name){return name.equals("E");}};
        check(ru.pizzamenu.MacroCondition.evaluate("health < 10 and not key(LSHIFT)",conditionContext));
        check(ru.pizzamenu.MacroCondition.evaluate("false or (result == 42 and key(E))",conditionContext));
        check(!ru.pizzamenu.MacroCondition.evaluate("true and false or not true",conditionContext));
        check(ru.pizzamenu.MacroCondition.evaluate("!(health >= 10) && result != 0",conditionContext));
        for(String badCondition:new String[]{"health <", "key()", "java.lang.Runtime", "true garbage", "(true", "result = 2", "true or bad"}){boolean rejected=false;try{ru.pizzamenu.MacroCondition.validate(badCondition);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(ru.pizzamenu.MacroProgram.compile("wait (e)").get(0).operation.equals("waitkey")&&ru.pizzamenu.MacroProgram.compile("wait (e)").get(0).value.equals("E"));
        for(boolean truth:new boolean[]{false,true}){
            java.util.List<ru.pizzamenu.MacroProgram.Step> flow=ru.pizzamenu.MacroProgram.compile("repeat 3\\nif "+truth+"\\nif true\\nmessage yes\\nelse\\nmessage bad\\nend\\nelse\\nmessage no\\nend\\nend\\nmessage after");
            java.util.List<String> output=new java.util.ArrayList<String>();int pc=0,guard=0;
            while(pc<flow.size()&&guard++<100){ru.pizzamenu.MacroProgram.Step step=flow.get(pc++);if(step.operation.equals("if")){if(!ru.pizzamenu.MacroCondition.evaluate(step.value,conditionContext))pc+=step.jump;}else if(step.operation.equals("jump"))pc+=step.jump;else if(step.operation.equals("message"))output.add(step.value);}
            check(output.equals(java.util.Arrays.asList(truth?"yes":"no",truth?"yes":"no",truth?"yes":"no","after")));
        }
        for(String brokenFlow:new String[]{"else", "if true\\nmessage ok", "if true\\nelse\\nelse\\nend", "wait ()", "if unknown\\nmessage test\\nend"}){boolean rejected=false;try{ru.pizzamenu.MacroProgram.compile(brokenFlow);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(ru.pizzamenu.ProgrammingBookScreen.templateForPage(18)!=null&&ru.pizzamenu.MacroProgram.compile(ru.pizzamenu.ProgrammingBookScreen.templateForPage(19)).size()>3);
        System.out.println("PASS: key waits, boolean precedence, comparisons, nested if/else and repeat branch targets");
        java.util.List<ru.pizzamenu.MacroProgram.Step> macro=ru.pizzamenu.MacroProgram.compile("repeat 3\\nclick left\\nwait 500ms\\nend");
        check(macro.size()==6&&macro.get(1).ticks==10);
        check(ru.pizzamenu.MacroProgram.compile("# comment\\n!disabled\\nrepeat 2\\nrepeat 2\\npress SPACE\\nend\\nend").size()==4);
        check(ru.pizzamenu.MacroProgram.compile("/give {player} 346\\nwait 2t\\nmessage Done").get(1).ticks==2);
        for(String template:ru.pizzamenu.ProgrammingBookScreen.TEMPLATES)check(!ru.pizzamenu.MacroProgram.compile(template).isEmpty());
        for(String invalid:new String[]{"repeat 2\\nclick left","end","wait NaN","wait -1s","click unknown","repeat 1000\\nrepeat 1000\\nclick left\\nend\\nend","wait 72001t","slot 10","# only comment"}){
            boolean rejected=false;try{ru.pizzamenu.MacroProgram.compile(invalid);}catch(ru.pizzamenu.MacroProgram.Invalid e){rejected=true;check(e.line>0);}check(rejected);
        }
        File programFile=new File(args[0],"program-preferences.properties");MenuState programs=new MenuState(programFile);
        SlotConfig programSlot=new SlotConfig();programSlot.type="program";programSlot.icon="icon";programSlot.program="repeat 3\\nclick right\\nwait 1s\\nend";
        check(programSlot.valid());programs.configure(0,0,false,programSlot);programs=new MenuState(programFile);
        check(programs.slot(0,0,false).isProgram()&&programs.slot(0,0,false).program.equals(programSlot.program));
        check(new ru.pizzamenu.SlotConfig().program.equals(""));
        System.out.println("PASS: macro grammar, nested repeats, timing, limits, templates, program persistence");
        java.util.List<ru.pizzamenu.MacroProgram.Step> forever=ru.pizzamenu.MacroProgram.compile("message start\\nrepeat\\nclick left\\nwait 1s\\nend");
        check(forever.size()==4&&forever.get(3).operation.equals("again")&&forever.get(3).value.equals("3"));
        int cursor=1;for(int i=0;i<100;i++){ru.pizzamenu.MacroProgram.Step step=forever.get(cursor++);if(step.operation.equals("again"))cursor-=Integer.parseInt(step.value);check(cursor>=1&&cursor<=4);}
        boolean zeroRejected=false;try{ru.pizzamenu.MacroProgram.compile("repeat 0\\nclick left\\nend");}catch(IllegalArgumentException e){zeroRejected=true;}check(zeroRejected);
        check(ru.pizzamenu.CalculatorMath.evaluate("sqrt(144)+2^3")==20);
        check(ru.pizzamenu.CalculatorMath.evaluate("2^3^2")==512);
        check(ru.pizzamenu.CalculatorMath.evaluate("-2^2")==-4);
        check(ru.pizzamenu.CalculatorMath.evaluate("cbrt(-27)+abs(-2)")==-1);
        check(Math.abs(ru.pizzamenu.CalculatorMath.evaluate("sin(pi/2)")-1)<1e-12);
        for(String bad:new String[]{"1/0","sqrt(-1)","2+","unknown(2)","(2+3"}){boolean rejected=false;try{ru.pizzamenu.CalculatorMath.evaluate(bad);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(ru.pizzamenu.MacroProgram.compile("display 180 44 6\\ncalc sqrt(144)+2^3\\ndisplay text {result}\\ntimer 60s\\ncalculator\\ndisplay off").size()==6);
        check(java.util.Arrays.equals(ru.pizzamenu.DisplayLayout.parse("180 44 6"),new int[]{180,44,6}));
        check(ru.pizzamenu.DisplayLayout.parse("text 123.45")==null);
        for(String invalidSize:new String[]{"40 44 16","500 44 6","180 10 6","180 44 0","180 44 17"}){boolean rejected=false;try{ru.pizzamenu.DisplayLayout.parse(invalidSize);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        System.out.println("PASS: single commands, legacy migration, infinite-loop targets, calculator and display instructions");
        check(ru.pizzamenu.CalculatorValues.convertStacks("129").equals("2\u0441+1"));
        check(ru.pizzamenu.CalculatorValues.convertStacks("2\u0441+1").equals("129"));
        check(ru.pizzamenu.CalculatorValues.convertStacks("2s+1").equals("129"));
        for(String integer:new String[]{"0","1","64","128","129","-129","123456789012345678901234567890"})check(ru.pizzamenu.CalculatorValues.convertStacks(ru.pizzamenu.CalculatorValues.convertStacks(integer)).equals(integer));
        check(ru.pizzamenu.CalculatorValues.negate("2+3").equals("-(2+3)"));
        check(ru.pizzamenu.CalculatorValues.negate("-(2+3)").equals("2+3"));
        check(ru.pizzamenu.CalculatorValues.negate("-(2)+3").equals("-(-(2)+3)"));
        check(ru.pizzamenu.CalculatorValues.negate("-129").equals("129"));
        for(String invalidStacks:new String[]{"1.5","2s+","abc"}){boolean rejected=false;try{ru.pizzamenu.CalculatorValues.convertStacks(invalidStacks);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        for(int pageIndex=6;pageIndex<16;pageIndex++)check(ru.pizzamenu.ProgrammingBookScreen.templateForPage(pageIndex)!=null&&!ru.pizzamenu.MacroProgram.compile(ru.pizzamenu.ProgrammingBookScreen.templateForPage(pageIndex)).isEmpty());
        check(ru.pizzamenu.ProgrammingBookScreen.templateForPage(5)==null&&ru.pizzamenu.ProgrammingBookScreen.templateForPage(16)==null);
        check(ru.pizzamenu.ProgrammingBookScreen.instruction("wait 1s \u2014 one second").equals("wait 1s"));
        check(ru.pizzamenu.ProgrammingBookScreen.instruction("repeat without a count").equals("repeat"));
        check(ru.pizzamenu.ProgrammingBookScreen.instruction("sqrt(x) \u2014 square root").equals("sqrt(x)"));
        check(ru.pizzamenu.ProgrammingBookScreen.instruction("/give {player} 346").equals("/give {player} 346"));
        check(ru.pizzamenu.ProgrammingBookScreen.instruction("An explanation")==null);
        System.out.println("PASS: stack conversion round trips, sign toggle, all ten template mappings, instruction copying");
        check(ru.pizzamenu.CalculatorMath.evaluate("190\u0441+29+68")==12257);
        check(ru.pizzamenu.CalculatorMath.evaluate("2s*3+1c")==448);
        check(ru.pizzamenu.CalculatorMath.evaluate("(1+2)\u0441-4")==188);
        check(ru.pizzamenu.CalculatorMath.evaluate("-2\u0441+1")==-127);
        check(ru.pizzamenu.CalculatorValues.convertStacks("190\u0441+29+68").equals("12257"));
        check(ru.pizzamenu.CalculatorValues.convertStacks("2+3").equals("0\u0441+5"));
        check(ru.pizzamenu.CalculatorValues.convertStacks("sqrt(4096)").equals("1\u0441"));
        System.out.println("PASS: stack literals inside arithmetic and stack-expression conversion");
        for(String suffix:new String[]{"s","S","\u0441","\u0421","c","C"}){
            String sum="190"+suffix+"+29+68 ";double value=ru.pizzamenu.CalculatorMath.evaluate(sum);
            check(value==12257);
            check(ru.pizzamenu.CalculatorValues.result(sum,value).equals("191\u0441+33"));
            check(ru.pizzamenu.CalculatorValues.convertStacks(sum).equals("12257"));
        }
        check(ru.pizzamenu.CalculatorValues.result("1s/2",32).equals("0\u0441+32"));
        check(ru.pizzamenu.CalculatorValues.result("1s/128",.5).equals("0\u0441+0.5"));
        check(ru.pizzamenu.CalculatorValues.result("2+3",5).equals("5"));
        check(ru.pizzamenu.CalculatorValues.result("-2s-1",-129).equals("-(2\u0441+1)"));
        System.out.println("PASS: equals retains stack notation; conversion returns counts; Cyrillic/Latin case-insensitive suffixes");
        File menuMoveFile=new File(args[0],"move-menus.properties");MenuState menuMoves=new MenuState(menuMoveFile);
        for(int i=0;i<8;i++){
            SlotConfig menuIcon=new SlotConfig();menuIcon.icon="menu-icon-"+i;menuIcon.name="Menu "+i;menuIcon.y=64;menuMoves.configure(0,i,true,menuIcon);
            SlotConfig content=new SlotConfig();content.icon="content-"+i;content.name="Contents "+i;content.y=64;menuMoves.configure(i,0,false,content);
            menuMoves.switchMenu(i);menuMoves.select(0);menuMoves.resetOrDelete(i,11);
        }
        menuMoves.switchMenu(2);menuMoves.moveMenu(2,6,false);
        check(menuMoves.activeMenu==6&&menuMoves.slot(0,6,true).name.equals("Menu 2")&&menuMoves.slot(6,0,false).name.equals("Contents 2"));
        check(menuMoves.slot(0,2,true).name.equals("Menu 6")&&menuMoves.slot(2,0,false).name.equals("Contents 6"));
        check(menuMoves.deleted(6,11)&&menuMoves.selected()==0);
        menuMoves.moveMenu(6,1,true);menuMoves=new MenuState(menuMoveFile);
        check(menuMoves.activeMenu==1&&menuMoves.slot(0,1,true).name.equals("Menu 2")&&menuMoves.slot(1,0,false).name.equals("Contents 2"));
        check(menuMoves.deleted(1,11)&&menuMoves.selected()==0);
        check(java.util.Arrays.equals(ru.pizzamenu.Reorder.move(new int[]{0,1,2,3},1,4,true),new int[]{0,2,3,1}));
        check(java.util.Arrays.equals(ru.pizzamenu.Reorder.move(new int[]{0,1,2,3},1,3,false),new int[]{0,3,2,1}));
        System.out.println("PASS: small menu swaps/insertion preserve contents, icons, active menu, deleted sectors and persistence");
        File configRoot=new File(args[0],"profiles-config");String profileUUID="12345678-1234-1234-1234-123456789012";
        File firstProfile=ru.pizzamenu.ProfileFiles.directory(configRoot,"server:example.org",profileUUID);
        check(!firstProfile.equals(ru.pizzamenu.ProfileFiles.directory(configRoot,"server:other.org",profileUUID)));
        check(!firstProfile.equals(ru.pizzamenu.ProfileFiles.directory(configRoot,"server:example.org","12345678-1234-1234-1234-123456789013")));
        File originalSettings=new File(configRoot,"legacy.properties"),migrated=new File(firstProfile,"menus.properties");
        ru.pizzamenu.ProfileFiles.write(originalSettings,"activeMenu=3");ru.pizzamenu.ProfileFiles.migrate(originalSettings,migrated);
        check(ru.pizzamenu.ProfileFiles.read(migrated).equals("activeMenu=3")&&originalSettings.isFile());
        ru.pizzamenu.ProfileFiles.write(originalSettings,"activeMenu=7");ru.pizzamenu.ProfileFiles.migrate(originalSettings,migrated);check(ru.pizzamenu.ProfileFiles.read(migrated).equals("activeMenu=3"));
        ru.pizzamenu.ProfileData profile=new ru.pizzamenu.ProfileData();profile.menus.setProperty("activeMenu","4");profile.preferences.setProperty("calculator.scale","0.65");profile.preferences.setProperty("calculator.memory.0","12257");profile.visited.add(112);
        profile=ru.pizzamenu.ProfileData.parse(profile.json());check(profile.valid()&&profile.menus.getProperty("activeMenu").equals("4")&&profile.visited.contains(112));
        ru.pizzamenu.ServerProfiles.start(new File(args[0],"server-config"));check(ru.pizzamenu.ServerProfiles.get(profileUUID)==null);
        profile=ru.pizzamenu.ServerProfiles.save(profileUUID,profile);long revision=profile.revision;check(revision>0);
        check(ru.pizzamenu.ServerProfiles.get("12345678-1234-1234-1234-123456789013")==null);
        ru.pizzamenu.ServerProfiles.start(new File(args[0],"server-config"));check(ru.pizzamenu.ServerProfiles.get(profileUUID).preferences.getProperty("calculator.memory.0").equals("12257"));
        ru.pizzamenu.ProfileData stale=new ru.pizzamenu.ProfileData();boolean conflict=false;try{ru.pizzamenu.ServerProfiles.save(profileUUID,stale);}catch(java.util.ConcurrentModificationException e){conflict=true;}check(conflict);
        ru.pizzamenu.ProfileData updated=ru.pizzamenu.ProfileData.parse(profile.json());updated.preferences.setProperty("calculator.memory.1","42");updated=ru.pizzamenu.ServerProfiles.save(profileUUID,updated);check(updated.revision>revision);
        ru.pizzamenu.ProfileData invalidProfile=new ru.pizzamenu.ProfileData();invalidProfile.preferences.setProperty("../outside","bad");check(!invalidProfile.valid());
        invalidProfile=new ru.pizzamenu.ProfileData();invalidProfile.visited.add(null);check(!invalidProfile.valid());
        boolean nestingRejected=false;try{ru.pizzamenu.ProfileData.parse(String.join("",java.util.Collections.nCopies(40,"[")));}catch(IllegalArgumentException e){nestingRejected=true;}check(nestingRejected);
        StringBuilder bulk=new StringBuilder();java.util.Random random=new java.util.Random(42);for(int i=0;i<300000;i++)bulk.append((char)(' '+random.nextInt(90)));
        byte[][] parts=ru.pizzamenu.ProfileTransfer.split(bulk.toString());check(parts.length>1);ru.pizzamenu.ProfileTransfer.Parts transfer=new ru.pizzamenu.ProfileTransfer.Parts(parts.length);String assembled=null;
        for(int i=parts.length-1;i>=0;i--){check(parts[i].length<=24000);assembled=transfer.add(i,parts.length,parts[i]);}check(assembled.equals(bulk.toString()));
        ru.pizzamenu.ProfileTransfer.Parts duplicate=new ru.pizzamenu.ProfileTransfer.Parts(2);duplicate.add(0,2,parts[0]);boolean duplicateRejected=false;try{duplicate.add(0,2,parts[0]);}catch(IllegalArgumentException e){duplicateRejected=true;}check(duplicateRejected);
        io.netty.buffer.ByteBuf packet=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.ProfileWire.Save(17,0,parts.length,parts[0]).toBytes(packet);check(packet.readableBytes()<32767);
        ru.pizzamenu.ProfileWire.Save savedPacket=new ru.pizzamenu.ProfileWire.Save();savedPacket.fromBytes(packet);check(savedPacket.token==17&&savedPacket.count==parts.length&&java.util.Arrays.equals(savedPacket.bytes,parts[0]));packet.release();
        packet=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.ProfileWire.Reply(17,0,revision,0,parts.length,parts[0]).toBytes(packet);check(packet.readableBytes()<32767);
        ru.pizzamenu.ProfileWire.Reply replyPacket=new ru.pizzamenu.ProfileWire.Reply();replyPacket.fromBytes(packet);check(replyPacket.revision==revision&&replyPacket.index==0);packet.release();
        ru.pizzamenu.ServerProfiles.clear();
        System.out.println("PASS: per-player/server isolation, legacy migration, server profile revisions, conflicts, bounded chunked packets and window preferences");
        boolean compressedLimit=false;java.io.ByteArrayOutputStream bombBytes=new java.io.ByteArrayOutputStream();
        try(java.util.zip.GZIPOutputStream zip=new java.util.zip.GZIPOutputStream(bombBytes)){byte[] zeros=new byte[4096];for(int i=0;i<2049;i++)zip.write(zeros);}
        try{ru.pizzamenu.ProfileTransfer.unpack(bombBytes.toByteArray());}catch(IllegalArgumentException e){compressedLimit=true;}check(compressedLimit);
        java.util.List<java.net.URL> serverURLs=new java.util.ArrayList<java.net.URL>();for(String path:System.getProperty("java.class.path").split(java.util.regex.Pattern.quote(File.pathSeparator)))serverURLs.add(new File(path).toURI().toURL());
        try(java.net.URLClassLoader dedicated=new java.net.URLClassLoader(serverURLs.toArray(new java.net.URL[0]),null){
            protected Class<?> loadClass(String name,boolean resolve)throws ClassNotFoundException{if(name.startsWith("java.")||name.startsWith("javax."))return Class.forName(name,false,ClassLoader.getSystemClassLoader());if(name.startsWith("net.minecraft.client."))throw new ClassNotFoundException("Client class on dedicated server: "+name);return super.loadClass(name,resolve);}
        }){
            for(String name:new String[]{"PizzaMenuMod","CommonProxy","ServerProfiles","ProfileWire","ProfileWire$SaveHandler","ModItems","DimensionalCommand","ServerPlayerDirectory","DimensionAccess","PlayerSkinsWire","PlayerRecord","MacroCondition","ShareData","ShareWire","ShareWire$In","ToolboxData","ToolboxWire","ToolboxWire$Handler","ToolboxColors","ToolboxDyeRecipe"})Class.forName("ru.pizzamenu."+name,true,dedicated).getDeclaredMethods();
            Class<?> profileType=Class.forName("ru.pizzamenu.ProfileData",true,dedicated);Object serverOnlyProfile=profileType.getConstructor().newInstance();check((Boolean)profileType.getMethod("valid").invoke(serverOnlyProfile));
        }
        System.out.println("PASS: decompression limits and common/server classes load with Minecraft client classes forbidden");
        for(String broken:new String[]{"{", "null", "{\\"visited\\":\\"bad\\"}", "{\\"preferences\\":{\\"scale\\":null}}"}){boolean rejected=false;try{ru.pizzamenu.ProfileData.parse(broken);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(CommandText.valid("//wand")&&CommandText.commands("//wand").get(0).equals("//wand"));
        check(ru.pizzamenu.MacroProgram.compile("//wand").get(0).value.equals("//wand"));
        check(!CommandText.valid("//")&&!CommandText.valid("/"));
        PlayerRecord skinned=new PlayerRecord("12345678-1234-1234-1234-123456789012","SkinUser");skinned.texture="base64-textures";skinned.signature="signature";check(skinned.valid());
        PlayerRecord copiedSkin=PlayerRecord.from(skinned.profile());check(copiedSkin.texture.equals(skinned.texture)&&copiedSkin.signature.equals(skinned.signature));
        check(ru.pizzamenu.DecorativeItems.KEYS.length==186);
        check(ru.pizzamenu.UnknownDimensionIcon.frame(0)==0&&ru.pizzamenu.UnknownDimensionIcon.frame(15)==15&&ru.pizzamenu.UnknownDimensionIcon.frame(16)==15&&ru.pizzamenu.UnknownDimensionIcon.frame(31)==0&&ru.pizzamenu.UnknownDimensionIcon.frame(32)==0);
        System.out.println("PASS: WorldEdit double slashes, stored skin properties, 186 decorative variants and original LootGames frame sequence");
        MenuState sharedState=new MenuState(new File(args[0],"shared.properties"));SlotConfig sharedSlot=new SlotConfig();sharedSlot.type="command";sharedSlot.icon="valid-icon";sharedSlot.command="//wand";sharedSlot.name="Shared tool";sharedSlot.hotkey=18;sharedState.configure(2,0,false,sharedSlot);
        sharedState.resetOrDelete(2,1);sharedState.move(2,0,3,true);
        ru.pizzamenu.ShareData sharedMenu=ru.pizzamenu.ShareData.parse(sharedState.exportShare(2,0,true).json());check(sharedMenu.valid()&&sharedMenu.deleted[1]);
        sharedState.importShare(0,0,5,sharedMenu);check(sharedState.activeMenu==5&&sharedState.deleted(5,1)&&sharedState.slot(5,0,false).command.equals("//wand")&&sharedState.slot(5,0,false).hotkey==0);
        ru.pizzamenu.ShareData sharedSector=ru.pizzamenu.ShareData.parse(sharedState.exportShare(2,0,false).json());sharedState.importShare(1,4,-1,sharedSector);check(sharedState.slot(1,4,false).name.equals("Shared tool")&&sharedState.slot(1,4,false).hotkey==0);
        sharedState=new MenuState(new File(args[0],"shared.properties"));check(sharedState.deleted(5,1)&&sharedState.slot(1,4,false).isCommand());
        sharedMenu.order[0]=sharedMenu.order[1];check(!sharedMenu.valid());sharedSector.sector.command="/";check(!sharedSector.valid());
        for(String invalidShare:new String[]{"null","{}","{\\"menu\\":true}","{\\"menu\\":false,\\"sector\\":{}}"}){boolean rejected=false;try{ru.pizzamenu.ShareData.parse(invalidShare);}catch(RuntimeException e){rejected=true;}check(rejected);}
        byte[][] shareParts=ru.pizzamenu.ProfileTransfer.split(sharedState.exportShare(1,4,false).json());io.netty.buffer.ByteBuf shareBuffer=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.ShareWire.Packet(2,"12345678-1234-1234-1234-123456789012:12345678-1234-1234-1234-123456789012",0,shareParts.length,shareParts[0]).toBytes(shareBuffer);ru.pizzamenu.ShareWire.Packet decodedShare=new ru.pizzamenu.ShareWire.Packet();decodedShare.fromBytes(shareBuffer);check(decodedShare.mode==2&&decodedShare.count==shareParts.length&&java.util.Arrays.equals(decodedShare.bytes,shareParts[0]));shareBuffer.release();
        System.out.println("PASS: validated menu/sector sharing, order/deletion preservation, import persistence, cleared hotkeys and packet round trip");
        net.minecraft.item.Item boxItem=new net.minecraft.item.Item().func_77625_d(1),stackItem=new net.minecraft.item.Item(),toolItem=new net.minecraft.item.Item(){{func_77625_d(1);func_77656_e(100);}};
        net.minecraft.item.Item.field_150901_e.func_148756_a(31000,"pizzamenu_test_box",boxItem);net.minecraft.item.Item.field_150901_e.func_148756_a(31001,"pizzamenu_test_stack",stackItem);net.minecraft.item.Item.field_150901_e.func_148756_a(31002,"pizzamenu_test_tool",toolItem);ru.pizzamenu.ModItems.toolbox=boxItem;
        ru.pizzamenu.ToolboxData boxData=new ru.pizzamenu.ToolboxData();boxData.items[0]=new net.minecraft.item.ItemStack(stackItem,64,0);boxData.items[1]=new net.minecraft.item.ItemStack(toolItem,1,7);
        net.minecraft.item.ItemStack closedBox=boxData.wrap(null);String boxId=boxData.id;check(ru.pizzamenu.ToolboxData.isBox(closedBox)&&!boxId.equals(new ru.pizzamenu.ToolboxData().id));
        net.minecraft.item.ItemStack activeItem=boxData.select(0);check(activeItem.field_77994_a==1&&activeItem.func_77973_b()==stackItem&&boxData.items[0].field_77994_a==63);
        ru.pizzamenu.ToolboxData restoredBox=ru.pizzamenu.ToolboxData.read(net.minecraft.item.ItemStack.func_77949_a(activeItem.func_77955_b(new net.minecraft.nbt.NBTTagCompound())));check(restoredBox.id.equals(boxId)&&restoredBox.active==0&&restoredBox.shown(activeItem,0).field_77994_a==64);
        check(restoredBox.storeHeld(activeItem)==null&&restoredBox.items[0].field_77994_a==64&&restoredBox.active==-1);
        net.minecraft.item.ItemStack damaged=restoredBox.select(1);damaged.func_77964_b(19);check(restoredBox.storeHeld(damaged)==null&&restoredBox.items[1].func_77960_j()==19);
        net.minecraft.item.ItemStack altered=restoredBox.select(0);altered.func_77982_d(new net.minecraft.nbt.NBTTagCompound());altered.func_77978_p().func_74778_a("changed","yes");net.minecraft.item.ItemStack overflow=restoredBox.storeHeld(altered);check(overflow!=null&&!ru.pizzamenu.ToolboxData.isBox(overflow)&&restoredBox.items[0].field_77994_a==63);
        net.minecraft.item.ItemStack fresh=restoredBox.select(1);restoredBox.storeHeld(fresh);restoredBox.active=1;restoredBox.move(1,5,false);check(restoredBox.active==5&&restoredBox.items[5].func_77960_j()==19);restoredBox.move(5,0,true);check(restoredBox.active==0&&restoredBox.items[0].func_77960_j()==19);
        net.minecraft.item.ItemStack selectedAgain=restoredBox.select(0);check(ru.pizzamenu.ToolboxData.read(selectedAgain).active==0&&ru.pizzamenu.ToolboxData.read(selectedAgain).id.equals(boxId));
        ru.pizzamenu.ToolboxData independent=ru.pizzamenu.ToolboxData.read(closedBox);check(independent.items[0].field_77994_a==64&&independent.items[1].func_77960_j()==7);
        io.netty.buffer.ByteBuf boxPacket=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.ToolboxWire.Request(5,2,boxId,1,7,true).toBytes(boxPacket);ru.pizzamenu.ToolboxWire.Request boxDecoded=new ru.pizzamenu.ToolboxWire.Request();boxDecoded.fromBytes(boxPacket);check(boxDecoded.operation==5&&boxDecoded.hand==2&&boxDecoded.insert&&boxDecoded.slot==1&&boxDecoded.target==7&&boxDecoded.id.equals(boxId));boxPacket.release();
        net.minecraft.item.ItemStack namedBox=closedBox.func_77946_l().func_151001_c("Workshop");ru.pizzamenu.ToolboxData namedData=ru.pizzamenu.ToolboxData.read(namedBox);check(namedData.name.equals("Workshop"));namedData.items[1].func_151001_c("Original tool");net.minecraft.item.ItemStack namedTool=namedData.select(1);check(namedTool.func_82833_r().equals("Original tool")&&ru.pizzamenu.ToolboxData.read(namedTool).name.equals("Workshop"));
        ru.pizzamenu.ToolboxData renameRoundTrip=ru.pizzamenu.ToolboxData.read(namedTool);renameRoundTrip.storeHeld(namedTool);net.minecraft.item.ItemStack resetNamed=renameRoundTrip.wrap(null);check(resetNamed.func_82837_s()&&resetNamed.func_82833_r().equals("Workshop")&&ru.pizzamenu.ToolboxData.read(resetNamed).name.equals("Workshop"));
        namedTool.func_151001_c("Travel kit");check(ru.pizzamenu.ToolboxData.read(namedTool).name.equals("Travel kit"));
        check(ru.pizzamenu.ToolboxItemRenderer.boxed(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY));check(!ru.pizzamenu.ToolboxItemRenderer.boxed(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED));check(!ru.pizzamenu.ToolboxItemRenderer.boxed(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON));check(!ru.pizzamenu.ToolboxItemRenderer.boxed(ru.pizzamenu.ToolboxData.clean(namedTool),net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY));
        final int[] delegated={0};net.minecraftforge.client.IItemRenderer previousRenderer=new net.minecraftforge.client.IItemRenderer(){public boolean handleRenderType(net.minecraft.item.ItemStack item,ItemRenderType type){return type==ItemRenderType.EQUIPPED;}public boolean shouldUseRenderHelper(ItemRenderType type,net.minecraft.item.ItemStack item,ItemRendererHelper helper){return true;}public void renderItem(ItemRenderType type,net.minecraft.item.ItemStack item,Object... data){delegated[0]++;}};
        java.lang.reflect.Constructor<ru.pizzamenu.ToolboxItemRenderer> rendererConstructor=ru.pizzamenu.ToolboxItemRenderer.class.getDeclaredConstructor(net.minecraftforge.client.IItemRenderer.class);rendererConstructor.setAccessible(true);ru.pizzamenu.ToolboxItemRenderer wrappedRenderer=rendererConstructor.newInstance(previousRenderer);check(wrappedRenderer.handleRenderType(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY)&&wrappedRenderer.handleRenderType(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED));wrappedRenderer.renderItem(net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED,namedTool);check(delegated[0]==1);check(!wrappedRenderer.handleRenderType(ru.pizzamenu.ToolboxData.clean(namedTool),net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY));
        System.out.println("PASS: toolbox rename persistence, original tool names, inventory-only icon substitution and existing equipped renderer delegation");
        net.minecraft.item.ItemDye paint=new net.minecraft.item.ItemDye();net.minecraft.item.Item.field_150901_e.func_148756_a(31003,"pizzamenu_test_dye",paint);
        net.minecraft.inventory.Container paintContainer=new net.minecraft.inventory.Container(){public boolean func_75145_c(net.minecraft.entity.player.EntityPlayer p){return true;}};
        net.minecraft.inventory.InventoryCrafting paintGrid=new net.minecraft.inventory.InventoryCrafting(paintContainer,3,3);ru.pizzamenu.ToolboxDyeRecipe painting=new ru.pizzamenu.ToolboxDyeRecipe();
        net.minecraft.item.ItemStack sourceBox=closedBox.func_77946_l().func_151001_c("Painted workshop");net.minecraft.nbt.NBTTagCompound beforePainting=sourceBox.func_77955_b(new net.minecraft.nbt.NBTTagCompound());
        paintGrid.func_70299_a(0,sourceBox);paintGrid.func_70299_a(1,new net.minecraft.item.ItemStack(paint,1,1));net.minecraft.item.ItemStack redBox=painting.func_77572_b(paintGrid);check(redBox!=null&&ru.pizzamenu.ToolboxColors.stored(redBox)==ru.pizzamenu.ToolboxDyeRecipe.rgb(1));check(sourceBox.func_77955_b(new net.minecraft.nbt.NBTTagCompound()).equals(beforePainting));
        check(ru.pizzamenu.ToolboxColors.mix(0)==0&&ru.pizzamenu.ToolboxColors.mix(0xff0000)==0xff0000&&ru.pizzamenu.ToolboxColors.mix(0xff0000,0x0000ff)==0xff00ff);
        paintGrid.func_70299_a(0,redBox);paintGrid.func_70299_a(1,new net.minecraft.item.ItemStack(paint,1,5));paintGrid.func_70299_a(2,new net.minecraft.item.ItemStack(paint,1,4));paintGrid.func_70299_a(3,new net.minecraft.item.ItemStack(paint,1,3));net.minecraft.item.ItemStack mixedBox=painting.func_77572_b(paintGrid);
        int mixedColor=ru.pizzamenu.ToolboxColors.mix(ru.pizzamenu.ToolboxDyeRecipe.rgb(1),ru.pizzamenu.ToolboxDyeRecipe.rgb(5),ru.pizzamenu.ToolboxDyeRecipe.rgb(4),ru.pizzamenu.ToolboxDyeRecipe.rgb(3));check(ru.pizzamenu.ToolboxColors.stored(mixedBox)==mixedColor&&mixedColor==0x905898);
        ru.pizzamenu.ToolboxData paintData=ru.pizzamenu.ToolboxData.read(mixedBox);check(paintData.name.equals("Painted workshop")&&paintData.id.equals(boxId)&&paintData.items[0].field_77994_a==64&&paintData.items[1].func_77960_j()==7);
        net.minecraft.item.ItemStack paintSelected=paintData.select(1);check(ru.pizzamenu.ToolboxColors.stored(paintSelected)==mixedColor&&ru.pizzamenu.ToolboxColors.stored(ru.pizzamenu.ToolboxColors.icon(paintSelected))==mixedColor&&ru.pizzamenu.ToolboxColors.stored(ru.pizzamenu.ToolboxData.clean(paintSelected))==-1);paintData=ru.pizzamenu.ToolboxData.read(paintSelected);paintData.storeHeld(paintSelected);check(ru.pizzamenu.ToolboxColors.stored(paintData.wrap(null))==mixedColor);
        paintGrid.func_70299_a(4,closedBox);check(painting.func_77572_b(paintGrid)==null);paintGrid.func_70299_a(4,null);for(int i=1;i<=3;i++)paintGrid.func_70299_a(i,null);check(painting.func_77572_b(paintGrid)==null);paintGrid.func_70299_a(0,null);paintGrid.func_70299_a(1,new net.minecraft.item.ItemStack(paint,1,1));check(painting.func_77572_b(paintGrid)==null);paintGrid.func_70299_a(0,closedBox);paintGrid.func_70299_a(1,new net.minecraft.item.ItemStack(paint,1,16));check(painting.func_77572_b(paintGrid)==null);
        java.lang.reflect.Constructor<?> boxItemConstructor=Class.forName("ru.pizzamenu.ModItems$ToolboxItem").getDeclaredConstructor();boxItemConstructor.setAccessible(true);net.minecraft.item.Item realBoxItem=(net.minecraft.item.Item)boxItemConstructor.newInstance();net.minecraft.item.Item savedBoxItem=ru.pizzamenu.ModItems.toolbox;ru.pizzamenu.ModItems.toolbox=realBoxItem;net.minecraft.item.ItemStack renderBox=new net.minecraft.item.ItemStack(realBoxItem);ru.pizzamenu.ToolboxColors.display(renderBox,mixedColor);check(realBoxItem.func_77623_v()&&realBoxItem.func_82790_a(renderBox,0)==mixedColor&&realBoxItem.func_82790_a(renderBox,1)==0xffffff);ru.pizzamenu.ModItems.toolbox=savedBoxItem;
        System.out.println("PASS: leather-style dye mixing, recolouring, crafting constraints, unchanged source NBT, contents/name/identity preservation and active tool colour round trip");
        System.out.println("PASS: independent physical toolbox inventories, NBT round trip, stack conservation, tool wear, swap/insertion and server request encoding");
        File file = new File(args[0], "preferences.properties");
        MenuState state = new MenuState(file);
        check(state.activeMenu == 0 && state.selected() == -1);
        for (int i = 0; i < 8; i++) { state.switchMenu(i); state.select(i + 4); }
        state = new MenuState(file);
        check(state.activeMenu == 7 && state.selected() == 11);
        for (int i=0;i<96;i++) {
            SlotConfig c=new SlotConfig(); c.name="Sector "+i; c.icon="example-nbt";
            c.x=100.125+i; c.z=-300.75; c.y=64; c.dimension=-1;
            c.hotkey=20+i; c.captureRotation=true; c.yaw=123.5f; c.pitch=-32;
            state.configure(i/12,i%12,false,c);
        }
        SlotConfig mini=new SlotConfig(); mini.name="Menu Eight"; mini.icon="icon"; mini.hotkey=200;
        state.configure(0,7,true,mini);
        state=new MenuState(file);
        for(int i=0;i<96;i++) {
            SlotConfig c=state.slot(i/12,i%12,false);
            check(c!=null && c.x==100.125+i && c.dimension==-1 && c.z==-300.75 && c.y==64);
            check(c.captureRotation && c.yaw==123.5f && c.pitch==-32 && c.hotkey==20+i && c.name.equals("Sector "+i));
        }
        check(state.slot(0,7,true).name.equals("Menu Eight"));
        check(state.hotkeyUsed(20,1,0,false) && !state.hotkeyUsed(20,0,0,false));
        SlotConfig invalid=new SlotConfig(); invalid.name="Invalid"; invalid.icon="icon"; invalid.x=Double.NaN; check(!invalid.valid());
        invalid.x=0; invalid.y=256; check(!invalid.valid());
        for(int count:new int[]{3,8,12}) {
            Wheel wheel=new Wheel(150,150,100,count);
            check(wheel.hit(150,150)==-1 && wheel.hit(300,300)==-1);
            for(int i=0;i<count;i++) check(wheel.hit(wheel.px(i,.6,0),wheel.py(i,.6,0))==i);
        }
        check(Dimensions.name(-1).contains("Nether"));
        check(Dimensions.name(28).contains("Moon"));
        // Reset clears configuration first; only an empty sector can be deleted.
        state.resetOrDelete(2,5);
        check(state.slot(2,5,false)==null && !state.deleted(2,5));
        check(state.visible(2).length==12);
        state.resetOrDelete(2,5);
        state=new MenuState(file);
        check(state.deleted(2,5) && state.visible(2).length==11);
        check(state.visible(1).length==12 && state.slot(2,6,false)!=null);
        for(int id:state.visible(2)) check(id!=5);
        state.restoreDeleted(2); state=new MenuState(file);
        check(!state.deleted(2,5) && state.visible(2).length==12 && state.slot(2,5,false)==null);
        for(int i=0;i<12;i++) { state.resetOrDelete(3,i); state.resetOrDelete(3,i); }
        check(state.visible(3).length==0);
        Wheel empty=new Wheel(100,100,80,0); check(empty.hit(100,50)==-1);
        state.restoreDeleted(3); check(state.visible(3).length==12);
        Wheel settings=Wheel.settings(150,150,100);
        for(int i=0;i<4;i++) check(settings.hit(settings.px(i,.6,0),settings.py(i,.6,0))==i);
        check(settings.hit(150,210)==3);
        check(settings.hit(150,90)==0);
        check(settings.hit(192,200)!=3 && settings.hit(108,200)!=3);
        SlotConfig unnamed=new SlotConfig(); unnamed.icon="icon"; check(unnamed.valid());
        unnamed.icon=""; check(!unnamed.valid());
        state.move(4,48%12,3,true);
        check(state.visible(4)[0]==1 && state.visible(4)[1]==2 && state.visible(4)[2]==0);
        state=new MenuState(file);
        check(state.visible(4)[2]==0 && state.slot(4,0,false).name.equals("Sector 48"));
        state.move(4,0,0,false);
        check(state.visible(4).length==12 && state.visible(4)[0]==0 && state.visible(4)[2]==1 && !state.deleted(4,1));
        check(state.slot(4,1,false).name.equals("Sector 49") && state.slot(4,0,false).name.equals("Sector 48"));
        state=new MenuState(file);
        check(state.visible(4)[0]==0 && state.visible(4)[2]==1 && state.visible(4).length==12);
        state.resetOrDelete(6,9); state.resetOrDelete(6,9);
        check(state.visible(6)[9]==10 && state.visible(6)[10]==11);
        Wheel dragWheel=new Wheel(150,150,100,12);
        check(dragWheel.insertion(150,90)==-1);
        double boundary=-Math.PI/2+Math.PI/12;
        check(dragWheel.insertion(150+(int)(Math.cos(boundary)*70),150+(int)(Math.sin(boundary)*70))==1);
        TeleportRequest request=TeleportRequest.parse(new String[]{"Steve","10.25","64","-4.5","-1","450","-35"},0,0);
        check(request.dimension==-1 && request.x==10.25 && request.z==-4.5 && request.yaw==90 && request.pitch==-35);
        check(request.command("Steve").equals("/tpd Steve 10.250 64.000 -4.500 -1 90.000 -35.000"));
        request=TeleportRequest.parse(new String[]{"Steve","0","70","0","28"},-123,40);
        check(request.yaw==-123 && request.pitch==40 && request.dimension==28);
        String[][] bad={{"Steve","NaN","64","0","0"},{"Steve","0","64","0","0","0","91"},
            {"Steve","30000000","64","0","0"},{"Steve","0","64","0","DIM1"},{"Steve"}};
        for(String[] args2:bad) {
            boolean rejected=false; try { TeleportRequest.parse(args2,0,0); } catch(IllegalArgumentException e) { rejected=true; }
            check(rejected);
        }
        TeleportDimensionCommand command=new TeleportDimensionCommand();
        check(command.func_71517_b().equals("tpd") && command.func_82362_a()==2 && command.compareTo(command)==0);
        check(command.func_82358_a(new String[]{"Steve"},0));
        VisitHistory visits=new VisitHistory(new File(args[0],"visits/world-a.properties"));
        check(!visits.has(-1)); visits.visit(0); visits.visit(-1); visits.visit(-1);
        visits=new VisitHistory(new File(args[0],"visits/world-a.properties"));
        check(visits.has(0) && visits.has(-1) && visits.ids().size()==2 && !visits.has(28));
        VisitHistory other=new VisitHistory(new File(args[0],"visits/world-b.properties"));
        check(!other.has(0) && !other.has(-1));
        java.util.List<Integer> dimensions=Dimensions.ordered(java.util.Arrays.asList(999,-5));
        check(dimensions.get(0)==0 && dimensions.get(1)==-1 && dimensions.contains(999));
        for(int i=3;i<dimensions.size();i++) check(dimensions.get(i-1)<dimensions.get(i));
        check(!Dimensions.ordered(java.util.Arrays.asList(228)).contains(228));
        check(Dimensions.excluded(228,"Australia",""));
        check(Dimensions.excluded(1001,"DIM_SPACESTATION1001",""));
        check(Dimensions.excluded(1002,"UW_GARDEN_1002",""));
        check(Dimensions.excluded(1003,"UW_VOID_1003",""));
        check(Dimensions.excluded(1004,"Overworld Orbit","micdoodle8.mods.galacticraft.core.dimension.WorldProviderOverworldOrbit"));
        check(!Dimensions.excluded(100,"Deep Dark","WorldProviderUnderdark"));
        check(!Dimensions.excluded(1,"The End","WorldProviderEnd"));
        int[] badges={-1,1,2,55,5,7,56,60,69,70,100,112,227};
        String[] expected={"nether","end","dreamcatcher","dreamcatcher","spatial","twilight","strength","pickaxe","rift","mirror","deepdark","millennium","toxic"};
        for(int i=0;i<badges.length;i++) check(AccessIcons.kind(badges[i]).equals(expected[i]));
        check(AccessIcons.kind(28).equals("rocket"));
        check(PlanetIcons.cube(0).equals("Ow") && PlanetIcons.cube(1).equals("ED") && PlanetIcons.cube(227).equals("Eg"));
        check(PlanetIcons.cube(55)==null);
        check(!Dimensions.ordered(java.util.Arrays.asList(50,95)).contains(50));
        check(!Dimensions.ordered(java.util.Arrays.asList(50,95)).contains(95));
        check(Dimensions.excluded(50,"Outer Lands","") && Dimensions.excluded(95,"Amun-Ra",""));
        for(int id:new int[]{56,69,70}) check(SpecialWorldIcons.handles(id));
        for(int id:new int[]{51,71,74,77}) check(SpecialWorldIcons.handles(id));
        check(!Dimensions.ordered(java.util.Arrays.asList(5,69)).contains(5));
        check(!Dimensions.ordered(java.util.Arrays.asList(5,69)).contains(69));
        check(Dimensions.excluded(5,"Spatial Cell","") && Dimensions.excluded(69,"Pocket Plane",""));
        HotkeyUsage usage=new HotkeyUsage();
        usage.add(30,0,"A action");usage.add(30,1,"Ctrl+A action");usage.add(31,-1,"Vanilla S");
        check(usage.count(30,0)==1 && usage.count(30,1)==1 && usage.count(30,2)==0);
        usage.add(30,0,"Duplicate A");check(usage.count(30,0)==2);
        check(usage.count(31,0)==1 && usage.count(31,7)==1 && usage.count(32,0)==0);
        usage.add(0,0,"Unbound");check(usage.count(0,0)==0);
        SlotConfig ctrl=new SlotConfig();ctrl.icon="icon";ctrl.hotkey=70;ctrl.hotkeyModifiers=1;
        SlotConfig shift=ctrl.copy();shift.hotkeyModifiers=2;
        state.configure(7,0,false,ctrl);state.configure(7,1,false,shift);
        state=new MenuState(file);
        check(state.slot(7,0,false).hotkeyModifiers==1 && state.slot(7,1,false).hotkeyModifiers==2);
        check(state.hotkeyUsed(70,1,7,2,false) && state.hotkeyUsed(70,2,7,2,false));
        check(!state.hotkeyUsed(70,4,7,2,false) && !state.hotkeyUsed(70,1,7,0,false));
        check(HotkeyModifiers.bit(29)==1 && HotkeyModifiers.bit(42)==2 && HotkeyModifiers.bit(56)==4 && HotkeyModifiers.bit(30)==0);
        ctrl.hotkeyModifiers=8;check(!ctrl.valid());
        SlotConfig legacyTeleport=new com.google.gson.Gson().fromJson("{\\"icon\\":\\"icon\\",\\"name\\":\\"old\\",\\"y\\":64}",SlotConfig.class);
        check(legacyTeleport.valid() && !legacyTeleport.isCommand());
        SlotConfig executable=new SlotConfig();executable.icon="icon";executable.type="command";executable.command="/give @p minecraft:stone 4";executable.hotkey=45;executable.hotkeyModifiers=3;
        check(executable.valid());state.configure(0,0,false,executable);state=new MenuState(file);
        check(state.slot(0,0,false).isCommand() && state.slot(0,0,false).command.equals(executable.command) && state.slot(0,0,false).hotkeyModifiers==3);
        check(!state.slot(7,0,false).isCommand());
        check(CommandText.normalize("  give @a minecraft:stone 1  ").equals("/give @a minecraft:stone 1"));
        check(!CommandText.valid("/") && CommandText.valid("//give") && !CommandText.valid("/say one\\n/say two"));
        check(!CommandText.valid("!/say disabled")&&!CommandText.valid("->/give @p 346"));
        check(CommandText.commands("/say one").equals(java.util.Arrays.asList("/say one")));
        String sequence="/time set 18000\\n->/give @p 346\\n->!/say disabled";
        SlotConfig legacyCommand=new SlotConfig();legacyCommand.type="command";legacyCommand.icon="icon";legacyCommand.command=sequence;
        CommandText.migrate(legacyCommand);check(legacyCommand.isProgram()&&legacyCommand.valid());
        check(legacyCommand.program.equals("/time set 18000\\n/give @p 346\\n!/say disabled"));
        check(ru.pizzamenu.MacroProgram.compile(legacyCommand.program).size()==2);
        java.util.Properties legacyCommandData=new java.util.Properties();SlotConfig old=new SlotConfig();old.type="command";old.icon="icon";old.command=sequence;
        legacyCommandData.setProperty("slot.1",new com.google.gson.Gson().toJson(old));
        File legacyCommandFile=new File(args[0],"legacyCommand-commands.properties");try(java.io.OutputStream out=new java.io.FileOutputStream(legacyCommandFile)){legacyCommandData.store(out,"");}
        check(new MenuState(legacyCommandFile).slot(0,1,false).isProgram());
        executable.command="/";check(!executable.valid());
        PlayerRecord known=new PlayerRecord("12345678-1234-1234-1234-123456789012","Steve");check(known.valid());
        check(!new PlayerRecord("bad","Steve").valid() && !new PlayerRecord(known.uuid,"bad name").valid());
        io.netty.buffer.ByteBuf buffer=io.netty.buffer.Unpooled.buffer();
        ServerBridge.Roster roster=new ServerBridge.Roster(42,java.util.Arrays.asList(known));roster.toBytes(buffer);
        ServerBridge.Roster decoded=new ServerBridge.Roster();decoded.fromBytes(buffer);check(decoded.token==42 && decoded.players.size()==1 && decoded.players.get(0).name.equals("Steve"));buffer.release();
        buffer=io.netty.buffer.Unpooled.buffer();new ServerBridge.Execute("/give @p minecraft:stone 4").toBytes(buffer);
        ServerBridge.Execute execute=new ServerBridge.Execute();execute.fromBytes(buffer);check(execute.command.equals("/give @p minecraft:stone 4"));buffer.release();
        java.util.UUID owner=java.util.UUID.fromString("12345678-1234-1234-1234-123456789012"),stranger=java.util.UUID.fromString("12345678-1234-1234-1234-123456789013");
        check(EnderAnchorAdapter.permitted("PUBLIC",owner,stranger));
        check(EnderAnchorAdapter.permitted("PRIVATE",owner,owner));
        check(!EnderAnchorAdapter.permitted("PRIVATE",owner,stranger) && !EnderAnchorAdapter.permitted("PRIVATE",null,owner));
        check(!EnderAnchorAdapter.permitted("PROTECTED",owner,owner));
        SlotConfig linked=new SlotConfig();linked.type="anchor";linked.icon="icon";
        check(!linked.valid());linked.anchorLinked=true;linked.x=12;linked.y=64;linked.z=-30;linked.dimension=-1;check(linked.valid());
        state.configure(0,2,false,linked);state=new MenuState(file);check(state.slot(0,2,false).isAnchor()&&state.slot(0,2,false).anchorLinked&&state.slot(0,2,false).dimension==-1);
        linked.anchorResonant=true;linked.anchorLinked=false;check(linked.valid());state.configure(0,3,false,linked);state=new MenuState(file);check(state.slot(0,3,false).anchorResonant);
        linked.x=Double.NaN;check(!linked.valid());
        AnchorInfo target=new AnchorInfo(0,12,64,-30,"Home","icon");check(target.valid());
        AnchorWire.Reply anchorReply=new AnchorWire.Reply(55,0);anchorReply.available=true;anchorReply.range=256;anchorReply.anchors.add(target);
        buffer=io.netty.buffer.Unpooled.buffer();anchorReply.toBytes(buffer);AnchorWire.Reply anchorDecoded=new AnchorWire.Reply();anchorDecoded.fromBytes(buffer);buffer.release();
        check(anchorDecoded.token==55&&anchorDecoded.range==256&&anchorDecoded.anchors.size()==1&&anchorDecoded.anchors.get(0).x==12&&anchorDecoded.anchors.get(0).label.equals("Home"));
        buffer=io.netty.buffer.Unpooled.buffer();new AnchorWire.Choose(56,target,true).toBytes(buffer);AnchorWire.Choose choice=new AnchorWire.Choose();choice.fromBytes(buffer);buffer.release();
        check(choice.token==56&&choice.teleport&&choice.target.x==12&&choice.target.z==-30);
        ConnectionCapabilities capabilities=new ConnectionCapabilities();
        capabilities.commandSupport(true);capabilities.anchorSupport(true);capabilities.connected(false,false);
        check(capabilities.commands()&&capabilities.anchors());
        capabilities.disconnected();check(!capabilities.commands()&&!capabilities.anchors());
        capabilities.connected(true,true);check(capabilities.commands()&&capabilities.anchors());
        capabilities.connected(true,false);check(capabilities.commands()&&!capabilities.anchors());
        capabilities.disconnected();capabilities.connected(false,false);check(!capabilities.commands()&&!capabilities.anchors());
        net.minecraft.world.chunk.Chunk nearby=new net.minecraft.world.chunk.Chunk(null,-1,-2);
        net.minecraft.world.chunk.Chunk distant=new net.minecraft.world.chunk.Chunk(null,100,100);
        net.minecraft.tileentity.TileEntity nonTicking=new net.minecraft.tileentity.TileEntity();
        nearby.field_150816_i.put("anchor",nonTicking);distant.field_150816_i.put("far",new net.minecraft.tileentity.TileEntity());
        java.util.List<net.minecraft.tileentity.TileEntity> found=LoadedTileScan.find(java.util.Arrays.asList(nearby,distant),-5,-20,64,net.minecraft.tileentity.TileEntity.class);
        check(found.size()==1&&found.get(0)==nonTicking);
        check(!SpecialWorldIcons.handles(0) && !SpecialWorldIcons.handles(2));
        for (int i = 0; i < 8; i++) { state.switchMenu(i); check(state.selected() == (i==3?-1:i+4)); }
        state.switchMenu(-1); state.switchMenu(8); state.select(12);
        check(state.activeMenu == 7 && state.selected() == 11);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("activeMenu=100\\nmenu.0.selected=broken\\nmenu.1.selected=999\\n");
        }
        state = new MenuState(file);
        check(state.activeMenu == 0 && state.selected() == -1);
        state.switchMenu(1); check(state.selected() == -1);
        System.out.println("PASS: defaults, all 8 menus, all saved choices, reload, invalid values");
    }
}
''', encoding='utf-8')
    cp = os.pathsep.join([str(cache / 'classes'), str(cache / 'tools/compile-api.jar'), str(cache / 'tools/lib') + '/*', str(root / 'src/main/resources')])
    subprocess.run(['javac', '--release', '8', '-cp', cp, '-d', str(work), str(source)], check=True)
    subprocess.run(['java', '-cp', os.pathsep.join([str(work), cp]), 'StateCheck', str(work)], check=True)

with zipfile.ZipFile(root.parent / 'pizza-menu-1.7.10-0.1.0.jar') as jar:
    assert jar.testzip() is None
    classes = [name for name in jar.namelist() if name.endswith('.class')]
    assert len(classes) >= 13
    assert all(name.startswith('ru/pizzamenu/') for name in classes)
    assert '????' not in jar.read('assets/pizzamenu/lang/ru_RU.lang').decode('utf-8')
    translations={}
    for locale in ['ru_RU','en_US']:
        translations[locale]=dict(line.split('=',1) for line in jar.read('assets/pizzamenu/lang/'+locale+'.lang').decode('utf-8').splitlines() if '=' in line)
    assert translations['ru_RU'].keys()==translations['en_US'].keys()
    import re
    for source in (root/'src/main/java').rglob('*.java'):
        for key in re.findall(r'"(pizzamenu\.[a-zA-Z0-9_.-]+)"',source.read_text(encoding='utf-8')):
            if key.endswith(('.', 'properties')) or 'item.'+key+'.name' in translations['en_US']: continue
            assert key in translations['en_US'],(source.name,key)
    assert len([n for n in jar.namelist() if '/textures/items/icons/' in n and n.endswith('.png')])==187
    assert 'assets/pizzamenu/textures/gui/puzzle_master.png' in jar.namelist()
    assert 'assets/pizzamenu/textures/items/calculator.png' in jar.namelist()
    assert 'assets/pizzamenu/textures/items/toolbox.png' in jar.namelist()
    assert 'assets/pizzamenu/textures/items/toolbox_body.png' in jar.namelist()
    assert 'assets/pizzamenu/textures/items/toolbox_overlay.png' in jar.namelist()
    from PIL import Image
    import io
    body=Image.open(io.BytesIO(jar.read('assets/pizzamenu/textures/items/toolbox_body.png'))).convert('RGBA')
    overlay=Image.open(io.BytesIO(jar.read('assets/pizzamenu/textures/items/toolbox_overlay.png'))).convert('RGBA')
    assert body.size==overlay.size==(64,64)
    assert any(body.getpixel((x,y))[3] for y in range(64) for x in range(64))
    assert any(overlay.getpixel((x,y))[3] for y in range(64) for x in range(64))
    for y in range(64):
        for x in range(64):
            r,g,b,a=body.getpixel((x,y))
            assert not a or r==g==b
            assert not (a and overlay.getpixel((x,y))[3]),'Tint and fixed hardware masks overlap'
    assert jar.read('assets/pizzamenu/textures/gui/computer.png')==(root/'src/main/resources/assets/pizzamenu/textures/gui/computer.png').read_bytes()
    assert translations['en_US']['item.pizzamenu.calculator.name']=='Calculator'
    assert translations['ru_RU']['pizzamenu.world.title']!=translations['en_US']['pizzamenu.world.title']
    assert len([n for n in jar.namelist() if '/planets/' in n and n.endswith('.png')])==37
    assert len([n for n in jar.namelist() if '/dimension-cubes/' in n and n.endswith('.png')])==132
    catalog=jar.read('assets/pizzamenu/dimensions.txt').decode('utf-8')
    assert all(name not in catalog for name in ['DIM228','DIM173','DIM50\t','DIM95\t','DIM5\t','DIM69\t','DIM_SPACESTATION','UW_GARDEN','UW_VOID'])
    for texture in ['BlockSpatialPylon.png','BlockSpatialPylon_end.png','dark_portal.png','light_portal.png']:
        assert 'assets/pizzamenu/special-worlds/'+texture in jar.namelist()
    icon_source=(root/'src/main/java/ru/pizzamenu/AccessIcons.java').read_text(encoding='utf-8')
    for sprite in re.findall(r'private static final String\[\] \w+=\{(.*?)\};',icon_source,re.S):
        rows=re.findall(r'"([.A-Za-z*]+)"',sprite)
        assert len(rows)==16 and all(len(row)==16 for row in rows),rows
assert not list(root.rglob('*.jar')) and not list(root.rglob('*.class'))
print('PASS: JAR contents, Russian strings, no build artifacts inside project')
