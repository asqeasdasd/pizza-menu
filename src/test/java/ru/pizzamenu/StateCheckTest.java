package ru.pizzamenu;

import ru.pizzamenu.anchor.AnchorInfo;
import ru.pizzamenu.anchor.AnchorWire;
import ru.pizzamenu.anchor.EnderAnchorAdapter;
import ru.pizzamenu.anchor.LoadedTileScan;
import ru.pizzamenu.dimension.AccessIcons;
import ru.pizzamenu.dimension.DimensionAccess;
import ru.pizzamenu.dimension.DimensionalCommand;
import ru.pizzamenu.dimension.PlanetIcons;
import ru.pizzamenu.dimension.SpecialWorldIcons;
import ru.pizzamenu.dimension.TeleportDimensionCommand;
import ru.pizzamenu.input.HotkeyModifiers;
import ru.pizzamenu.item.ModItems;
import ru.pizzamenu.menu.MenuState;
import ru.pizzamenu.menu.SlotConfig;
import ru.pizzamenu.network.ConnectionCapabilities;
import ru.pizzamenu.network.ServerBridge;
import ru.pizzamenu.player.PlayerRecord;
import ru.pizzamenu.player.PlayerSkinsWire;
import ru.pizzamenu.player.ServerPlayerDirectory;
import ru.pizzamenu.profile.ProfileWire;
import ru.pizzamenu.profile.ServerProfiles;
import ru.pizzamenu.share.ShareData;
import ru.pizzamenu.share.ShareWire;
import ru.pizzamenu.toolbox.ToolboxColors;
import ru.pizzamenu.toolbox.ToolboxData;
import ru.pizzamenu.toolbox.ToolboxDyeRecipe;
import ru.pizzamenu.toolbox.ToolboxWire;

import ru.pizzamenu.command.CommandText;
import ru.pizzamenu.dimension.Dimensions;
import ru.pizzamenu.dimension.TeleportRequest;
import ru.pizzamenu.dimension.VisitHistory;
import ru.pizzamenu.menu.HotkeyUsage;
import ru.pizzamenu.menu.Wheel;
import ru.pizzamenu.program.MacroCondition;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Method;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import net.minecraft.item.Item;
public class StateCheckTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    static void check(boolean value) { if (!value) throw new AssertionError(); }
    @Test
    public void preservesStateAndProtocols() throws Exception {
        check(ru.pizzamenu.command.CommandInsertion.preset("/give",5,"@p").equals(" @p"));
        check(ru.pizzamenu.command.CommandInsertion.preset("/give ",6,"@a").equals("@a"));
        check(ru.pizzamenu.command.CommandInsertion.preset("",0,"Player").equals("Player"));
        check(ru.pizzamenu.command.CommandInsertion.preset("/give xyz",6,"Player").equals("Player"));
        check(java.util.Arrays.equals(ru.pizzamenu.command.CommandInsertion.pasteRange("/",1,1,"/time"),new int[]{0,1}));
        check(java.util.Arrays.equals(ru.pizzamenu.command.CommandInsertion.pasteRange("/",0,0,"/time"),new int[]{0,1}));
        check(java.util.Arrays.equals(ru.pizzamenu.command.CommandInsertion.pasteRange("/give ",6,6,"@p"),new int[]{6,6}));
        check(java.util.Arrays.equals(ru.pizzamenu.command.CommandInsertion.pasteRange("/give /old",7,10,"/time"),new int[]{6,10}));
        File accessRoot=new File(folder.getRoot(),"server-world");accessRoot.mkdirs();
        ru.pizzamenu.dimension.DimensionAccess.start(accessRoot);
        check(!ru.pizzamenu.dimension.DimensionAccess.allowed(ru.pizzamenu.dimension.DimensionAccess.rules("alice"),1,false));
        ru.pizzamenu.dimension.DimensionAccess.change("alice","ALL",true);
        ru.pizzamenu.dimension.DimensionAccess.change("alice","1",false);
        check(!ru.pizzamenu.dimension.DimensionAccess.allowed(ru.pizzamenu.dimension.DimensionAccess.rules("alice"),1,true));
        check(ru.pizzamenu.dimension.DimensionAccess.allowed(ru.pizzamenu.dimension.DimensionAccess.rules("alice"),-1,false));
        check(!ru.pizzamenu.dimension.DimensionAccess.allowed(ru.pizzamenu.dimension.DimensionAccess.rules("bob"),-1,false));
        ru.pizzamenu.dimension.DimensionAccess.start(accessRoot);
        check(!ru.pizzamenu.dimension.DimensionAccess.allowed(ru.pizzamenu.dimension.DimensionAccess.rules("alice"),1,true));
        ru.pizzamenu.dimension.DimensionAccess.change("alice","ALL",false);
        ru.pizzamenu.dimension.DimensionAccess.change("alice","1",true);
        check(ru.pizzamenu.dimension.DimensionAccess.allowed(ru.pizzamenu.dimension.DimensionAccess.rules("alice"),1,false));
        check(!ru.pizzamenu.dimension.DimensionAccess.allowed(ru.pizzamenu.dimension.DimensionAccess.rules("alice"),0,true));
        ru.pizzamenu.dimension.DimensionAccessWire.Reply accessMessage=new ru.pizzamenu.dimension.DimensionAccessWire.Reply("alice",ru.pizzamenu.dimension.DimensionAccess.rules("alice"));
        io.netty.buffer.ByteBuf accessBuffer=io.netty.buffer.Unpooled.buffer();accessMessage.toBytes(accessBuffer);
        ru.pizzamenu.dimension.DimensionAccessWire.Reply accessDecoded=new ru.pizzamenu.dimension.DimensionAccessWire.Reply();accessDecoded.fromBytes(accessBuffer);accessBuffer.release();
        check(accessDecoded.uuid.equals("alice")&&accessDecoded.rules.equals(accessMessage.rules));
        System.out.println("PASS: preset spacing, slash paste, persistent dimension overrides, network rules");
        ru.pizzamenu.program.MacroCondition.Context conditionContext=new ru.pizzamenu.program.MacroCondition.Context(){public double number(String name){return name.equals("health")?7:name.equals("result")?42:0;}public boolean key(String name){return name.equals("E");}};
        check(ru.pizzamenu.program.MacroCondition.evaluate("health < 10 and not key(LSHIFT)",conditionContext));
        check(ru.pizzamenu.program.MacroCondition.evaluate("false or (result == 42 and key(E))",conditionContext));
        check(!ru.pizzamenu.program.MacroCondition.evaluate("true and false or not true",conditionContext));
        check(ru.pizzamenu.program.MacroCondition.evaluate("!(health >= 10) && result != 0",conditionContext));
        for(String badCondition:new String[]{"health <", "key()", "java.lang.Runtime", "true garbage", "(true", "result = 2", "true or bad"}){boolean rejected=false;try{ru.pizzamenu.program.MacroCondition.validate(badCondition);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(ru.pizzamenu.program.MacroProgram.compile("wait (e)").get(0).operation.equals("waitkey")&&ru.pizzamenu.program.MacroProgram.compile("wait (e)").get(0).value.equals("E"));
        for(boolean truth:new boolean[]{false,true}){
            java.util.List<ru.pizzamenu.program.MacroProgram.Step> flow=ru.pizzamenu.program.MacroProgram.compile("repeat 3\nif "+truth+"\nif true\nmessage yes\nelse\nmessage bad\nend\nelse\nmessage no\nend\nend\nmessage after");
            java.util.List<String> output=new java.util.ArrayList<String>();int pc=0,guard=0;
            while(pc<flow.size()&&guard++<100){ru.pizzamenu.program.MacroProgram.Step step=flow.get(pc++);if(step.operation.equals("if")){if(!ru.pizzamenu.program.MacroCondition.evaluate(step.value,conditionContext))pc+=step.jump;}else if(step.operation.equals("jump"))pc+=step.jump;else if(step.operation.equals("message"))output.add(step.value);}
            check(output.equals(java.util.Arrays.asList(truth?"yes":"no",truth?"yes":"no",truth?"yes":"no","after")));
        }
        for(String brokenFlow:new String[]{"else", "if true\nmessage ok", "if true\nelse\nelse\nend", "wait ()", "if unknown\nmessage test\nend"}){boolean rejected=false;try{ru.pizzamenu.program.MacroProgram.compile(brokenFlow);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(ru.pizzamenu.program.ProgrammingBookScreen.templateForPage(18)!=null&&ru.pizzamenu.program.MacroProgram.compile(ru.pizzamenu.program.ProgrammingBookScreen.templateForPage(19)).size()>3);
        System.out.println("PASS: key waits, boolean precedence, comparisons, nested if/else and repeat branch targets");
        java.util.List<ru.pizzamenu.program.MacroProgram.Step> macro=ru.pizzamenu.program.MacroProgram.compile("repeat 3\nclick left\nwait 500ms\nend");
        check(macro.size()==6&&macro.get(1).ticks==10);
        check(ru.pizzamenu.program.MacroProgram.compile("# comment\n!disabled\nrepeat 2\nrepeat 2\npress SPACE\nend\nend").size()==4);
        check(ru.pizzamenu.program.MacroProgram.compile("/give {player} 346\nwait 2t\nmessage Done").get(1).ticks==2);
        for(String template:ru.pizzamenu.program.ProgrammingBookScreen.TEMPLATES)check(!ru.pizzamenu.program.MacroProgram.compile(template).isEmpty());
        for(String invalid:new String[]{"repeat 2\nclick left","end","wait NaN","wait -1s","click unknown","repeat 1000\nrepeat 1000\nclick left\nend\nend","wait 72001t","slot 10","# only comment"}){
            boolean rejected=false;try{ru.pizzamenu.program.MacroProgram.compile(invalid);}catch(ru.pizzamenu.program.MacroProgram.Invalid e){rejected=true;check(e.line>0);}check(rejected);
        }
        File programFile=new File(folder.getRoot(),"program-preferences.properties");MenuState programs=new MenuState(programFile);
        SlotConfig programSlot=new SlotConfig();programSlot.type="program";programSlot.icon="icon";programSlot.program="repeat 3\nclick right\nwait 1s\nend";
        check(programSlot.valid());programs.configure(0,0,false,programSlot);programs=new MenuState(programFile);
        check(programs.slot(0,0,false).isProgram()&&programs.slot(0,0,false).program.equals(programSlot.program));
        check(new ru.pizzamenu.menu.SlotConfig().program.equals(""));
        System.out.println("PASS: macro grammar, nested repeats, timing, limits, templates, program persistence");
        java.util.List<ru.pizzamenu.program.MacroProgram.Step> forever=ru.pizzamenu.program.MacroProgram.compile("message start\nrepeat\nclick left\nwait 1s\nend");
        check(forever.size()==4&&forever.get(3).operation.equals("again")&&forever.get(3).value.equals("3"));
        int cursor=1;for(int i=0;i<100;i++){ru.pizzamenu.program.MacroProgram.Step step=forever.get(cursor++);if(step.operation.equals("again"))cursor-=Integer.parseInt(step.value);check(cursor>=1&&cursor<=4);}
        boolean zeroRejected=false;try{ru.pizzamenu.program.MacroProgram.compile("repeat 0\nclick left\nend");}catch(IllegalArgumentException e){zeroRejected=true;}check(zeroRejected);
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("sqrt(144)+2^3")==20);
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("2^3^2")==512);
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("-2^2")==-4);
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("cbrt(-27)+abs(-2)")==-1);
        check(Math.abs(ru.pizzamenu.calculator.CalculatorMath.evaluate("sin(pi/2)")-1)<1e-12);
        for(String bad:new String[]{"1/0","sqrt(-1)","2+","unknown(2)","(2+3"}){boolean rejected=false;try{ru.pizzamenu.calculator.CalculatorMath.evaluate(bad);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(ru.pizzamenu.program.MacroProgram.compile("display 180 44 6\ncalc sqrt(144)+2^3\ndisplay text {result}\ntimer 60s\ncalculator\ndisplay off").size()==6);
        check(java.util.Arrays.equals(ru.pizzamenu.display.DisplayLayout.parse("180 44 6"),new int[]{180,44,6}));
        check(ru.pizzamenu.display.DisplayLayout.parse("text 123.45")==null);
        for(String invalidSize:new String[]{"40 44 16","500 44 6","180 10 6","180 44 0","180 44 17"}){boolean rejected=false;try{ru.pizzamenu.display.DisplayLayout.parse(invalidSize);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        System.out.println("PASS: single commands, legacy migration, infinite-loop targets, calculator and display instructions");
        check(ru.pizzamenu.calculator.CalculatorValues.convertStacks("129").equals("2с+1"));
        check(ru.pizzamenu.calculator.CalculatorValues.convertStacks("2с+1").equals("129"));
        check(ru.pizzamenu.calculator.CalculatorValues.convertStacks("2s+1").equals("129"));
        for(String integer:new String[]{"0","1","64","128","129","-129","123456789012345678901234567890"})check(ru.pizzamenu.calculator.CalculatorValues.convertStacks(ru.pizzamenu.calculator.CalculatorValues.convertStacks(integer)).equals(integer));
        check(ru.pizzamenu.calculator.CalculatorValues.negate("2+3").equals("-(2+3)"));
        check(ru.pizzamenu.calculator.CalculatorValues.negate("-(2+3)").equals("2+3"));
        check(ru.pizzamenu.calculator.CalculatorValues.negate("-(2)+3").equals("-(-(2)+3)"));
        check(ru.pizzamenu.calculator.CalculatorValues.negate("-129").equals("129"));
        for(String invalidStacks:new String[]{"1.5","2s+","abc"}){boolean rejected=false;try{ru.pizzamenu.calculator.CalculatorValues.convertStacks(invalidStacks);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        for(int pageIndex=6;pageIndex<16;pageIndex++)check(ru.pizzamenu.program.ProgrammingBookScreen.templateForPage(pageIndex)!=null&&!ru.pizzamenu.program.MacroProgram.compile(ru.pizzamenu.program.ProgrammingBookScreen.templateForPage(pageIndex)).isEmpty());
        check(ru.pizzamenu.program.ProgrammingBookScreen.templateForPage(5)==null&&ru.pizzamenu.program.ProgrammingBookScreen.templateForPage(16)==null);
        check(ru.pizzamenu.program.ProgrammingBookScreen.instruction("wait 1s — one second").equals("wait 1s"));
        check(ru.pizzamenu.program.ProgrammingBookScreen.instruction("repeat without a count").equals("repeat"));
        check(ru.pizzamenu.program.ProgrammingBookScreen.instruction("sqrt(x) — square root").equals("sqrt(x)"));
        check(ru.pizzamenu.program.ProgrammingBookScreen.instruction("/give {player} 346").equals("/give {player} 346"));
        check(ru.pizzamenu.program.ProgrammingBookScreen.instruction("An explanation")==null);
        System.out.println("PASS: stack conversion round trips, sign toggle, all ten template mappings, instruction copying");
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("190с+29+68")==12257);
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("2s*3+1c")==448);
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("(1+2)с-4")==188);
        check(ru.pizzamenu.calculator.CalculatorMath.evaluate("-2с+1")==-127);
        check(ru.pizzamenu.calculator.CalculatorValues.convertStacks("190с+29+68").equals("12257"));
        check(ru.pizzamenu.calculator.CalculatorValues.convertStacks("2+3").equals("0с+5"));
        check(ru.pizzamenu.calculator.CalculatorValues.convertStacks("sqrt(4096)").equals("1с"));
        System.out.println("PASS: stack literals inside arithmetic and stack-expression conversion");
        for(String suffix:new String[]{"s","S","с","С","c","C"}){
            String sum="190"+suffix+"+29+68 ";double value=ru.pizzamenu.calculator.CalculatorMath.evaluate(sum);
            check(value==12257);
            check(ru.pizzamenu.calculator.CalculatorValues.result(sum,value).equals("191с+33"));
            check(ru.pizzamenu.calculator.CalculatorValues.convertStacks(sum).equals("12257"));
        }
        check(ru.pizzamenu.calculator.CalculatorValues.result("1s/2",32).equals("0с+32"));
        check(ru.pizzamenu.calculator.CalculatorValues.result("1s/128",.5).equals("0с+0.5"));
        check(ru.pizzamenu.calculator.CalculatorValues.result("2+3",5).equals("5"));
        check(ru.pizzamenu.calculator.CalculatorValues.result("-2s-1",-129).equals("-(2с+1)"));
        System.out.println("PASS: equals retains stack notation; conversion returns counts; Cyrillic/Latin case-insensitive suffixes");
        File menuMoveFile=new File(folder.getRoot(),"move-menus.properties");MenuState menuMoves=new MenuState(menuMoveFile);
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
        check(java.util.Arrays.equals(ru.pizzamenu.menu.Reorder.move(new int[]{0,1,2,3},1,4,true),new int[]{0,2,3,1}));
        check(java.util.Arrays.equals(ru.pizzamenu.menu.Reorder.move(new int[]{0,1,2,3},1,3,false),new int[]{0,3,2,1}));
        System.out.println("PASS: small menu swaps/insertion preserve contents, icons, active menu, deleted sectors and persistence");
        File configRoot=new File(folder.getRoot(),"profiles-config");String profileUUID="12345678-1234-1234-1234-123456789012";
        File firstProfile=ru.pizzamenu.profile.ProfileFiles.directory(configRoot,"server:example.org",profileUUID);
        check(!firstProfile.equals(ru.pizzamenu.profile.ProfileFiles.directory(configRoot,"server:other.org",profileUUID)));
        check(!firstProfile.equals(ru.pizzamenu.profile.ProfileFiles.directory(configRoot,"server:example.org","12345678-1234-1234-1234-123456789013")));
        File originalSettings=new File(configRoot,"legacy.properties"),migrated=new File(firstProfile,"menus.properties");
        ru.pizzamenu.profile.ProfileFiles.write(originalSettings,"activeMenu=3");ru.pizzamenu.profile.ProfileFiles.migrate(originalSettings,migrated);
        check(ru.pizzamenu.profile.ProfileFiles.read(migrated).equals("activeMenu=3")&&originalSettings.isFile());
        ru.pizzamenu.profile.ProfileFiles.write(originalSettings,"activeMenu=7");ru.pizzamenu.profile.ProfileFiles.migrate(originalSettings,migrated);check(ru.pizzamenu.profile.ProfileFiles.read(migrated).equals("activeMenu=3"));
        ru.pizzamenu.profile.ProfileData profile=new ru.pizzamenu.profile.ProfileData();profile.menus.setProperty("activeMenu","4");profile.preferences.setProperty("calculator.scale","0.65");profile.preferences.setProperty("calculator.memory.0","12257");profile.visited.add(112);
        profile=ru.pizzamenu.profile.ProfileData.parse(profile.json());check(profile.valid()&&profile.menus.getProperty("activeMenu").equals("4")&&profile.visited.contains(112));
        ru.pizzamenu.profile.ServerProfiles.start(new File(folder.getRoot(),"server-config"));check(ru.pizzamenu.profile.ServerProfiles.get(profileUUID)==null);
        profile=ru.pizzamenu.profile.ServerProfiles.save(profileUUID,profile);long revision=profile.revision;check(revision>0);
        check(ru.pizzamenu.profile.ServerProfiles.get("12345678-1234-1234-1234-123456789013")==null);
        ru.pizzamenu.profile.ServerProfiles.start(new File(folder.getRoot(),"server-config"));check(ru.pizzamenu.profile.ServerProfiles.get(profileUUID).preferences.getProperty("calculator.memory.0").equals("12257"));
        ru.pizzamenu.profile.ProfileData stale=new ru.pizzamenu.profile.ProfileData();boolean conflict=false;try{ru.pizzamenu.profile.ServerProfiles.save(profileUUID,stale);}catch(java.util.ConcurrentModificationException e){conflict=true;}check(conflict);
        ru.pizzamenu.profile.ProfileData updated=ru.pizzamenu.profile.ProfileData.parse(profile.json());updated.preferences.setProperty("calculator.memory.1","42");updated=ru.pizzamenu.profile.ServerProfiles.save(profileUUID,updated);check(updated.revision>revision);
        ru.pizzamenu.profile.ProfileData invalidProfile=new ru.pizzamenu.profile.ProfileData();invalidProfile.preferences.setProperty("../outside","bad");check(!invalidProfile.valid());
        invalidProfile=new ru.pizzamenu.profile.ProfileData();invalidProfile.visited.add(null);check(!invalidProfile.valid());
        boolean nestingRejected=false;try{ru.pizzamenu.profile.ProfileData.parse(String.join("",java.util.Collections.nCopies(40,"[")));}catch(IllegalArgumentException e){nestingRejected=true;}check(nestingRejected);
        StringBuilder bulk=new StringBuilder();java.util.Random random=new java.util.Random(42);for(int i=0;i<300000;i++)bulk.append((char)(' '+random.nextInt(90)));
        byte[][] parts=ru.pizzamenu.profile.ProfileTransfer.split(bulk.toString());check(parts.length>1);ru.pizzamenu.profile.ProfileTransfer.Parts transfer=new ru.pizzamenu.profile.ProfileTransfer.Parts(parts.length);String assembled=null;
        for(int i=parts.length-1;i>=0;i--){check(parts[i].length<=24000);assembled=transfer.add(i,parts.length,parts[i]);}check(assembled.equals(bulk.toString()));
        ru.pizzamenu.profile.ProfileTransfer.Parts duplicate=new ru.pizzamenu.profile.ProfileTransfer.Parts(2);duplicate.add(0,2,parts[0]);boolean duplicateRejected=false;try{duplicate.add(0,2,parts[0]);}catch(IllegalArgumentException e){duplicateRejected=true;}check(duplicateRejected);
        io.netty.buffer.ByteBuf packet=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.profile.ProfileWire.Save(17,0,parts.length,parts[0]).toBytes(packet);check(packet.readableBytes()<32767);
        ru.pizzamenu.profile.ProfileWire.Save savedPacket=new ru.pizzamenu.profile.ProfileWire.Save();savedPacket.fromBytes(packet);check(savedPacket.token==17&&savedPacket.count==parts.length&&java.util.Arrays.equals(savedPacket.bytes,parts[0]));packet.release();
        packet=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.profile.ProfileWire.Reply(17,0,revision,0,parts.length,parts[0]).toBytes(packet);check(packet.readableBytes()<32767);
        ru.pizzamenu.profile.ProfileWire.Reply replyPacket=new ru.pizzamenu.profile.ProfileWire.Reply();replyPacket.fromBytes(packet);check(replyPacket.revision==revision&&replyPacket.index==0);packet.release();
        ru.pizzamenu.profile.ServerProfiles.clear();
        System.out.println("PASS: per-player/server isolation, legacy migration, server profile revisions, conflicts, bounded chunked packets and window preferences");
        boolean compressedLimit=false;java.io.ByteArrayOutputStream bombBytes=new java.io.ByteArrayOutputStream();
        try(java.util.zip.GZIPOutputStream zip=new java.util.zip.GZIPOutputStream(bombBytes)){byte[] zeros=new byte[4096];for(int i=0;i<2049;i++)zip.write(zeros);}
        try{ru.pizzamenu.profile.ProfileTransfer.unpack(bombBytes.toByteArray());}catch(IllegalArgumentException e){compressedLimit=true;}check(compressedLimit);
        java.util.List<java.net.URL> serverURLs=new java.util.ArrayList<java.net.URL>();for(String path:System.getProperty("pizzamenu.testClasspath").split(java.util.regex.Pattern.quote(File.pathSeparator)))serverURLs.add(new File(path).toURI().toURL());
        try(java.net.URLClassLoader dedicated=new java.net.URLClassLoader(serverURLs.toArray(new java.net.URL[0]),null){
            protected Class<?> loadClass(String name,boolean resolve)throws ClassNotFoundException{if(name.startsWith("java.")||name.startsWith("javax."))return Class.forName(name,false,ClassLoader.getSystemClassLoader());if(name.startsWith("net.minecraft.client."))throw new ClassNotFoundException("Client class on dedicated server: "+name);return super.loadClass(name,resolve);}
        }){
            for(String name:new String[]{"ru.pizzamenu.PizzaMenuMod","ru.pizzamenu.CommonProxy","ru.pizzamenu.profile.ServerProfiles","ru.pizzamenu.profile.ProfileWire","ru.pizzamenu.profile.ProfileWire$SaveHandler","ru.pizzamenu.item.ModItems","ru.pizzamenu.dimension.DimensionalCommand","ru.pizzamenu.player.ServerPlayerDirectory","ru.pizzamenu.dimension.DimensionAccess","ru.pizzamenu.player.PlayerSkinsWire","ru.pizzamenu.player.PlayerRecord","ru.pizzamenu.share.ShareData","ru.pizzamenu.share.ShareWire","ru.pizzamenu.share.ShareWire$In","ru.pizzamenu.toolbox.ToolboxData","ru.pizzamenu.toolbox.ToolboxWire","ru.pizzamenu.toolbox.ToolboxWire$Handler","ru.pizzamenu.toolbox.ToolboxColors","ru.pizzamenu.toolbox.ToolboxDyeRecipe"})Class.forName(name,true,dedicated).getDeclaredMethods();
            Class.forName("ru.pizzamenu.program.MacroCondition", true, dedicated).getDeclaredMethods();
            Class<?> profileType=Class.forName("ru.pizzamenu.profile.ProfileData",true,dedicated);Object serverOnlyProfile=profileType.getConstructor().newInstance();check((Boolean)profileType.getMethod("valid").invoke(serverOnlyProfile));
        }
        System.out.println("PASS: decompression limits and common/server classes load with Minecraft client classes forbidden");
        for(String broken:new String[]{"{", "null", "{\"visited\":\"bad\"}", "{\"preferences\":{\"scale\":null}}"}){boolean rejected=false;try{ru.pizzamenu.profile.ProfileData.parse(broken);}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
        check(CommandText.valid("//wand")&&CommandText.commands("//wand").get(0).equals("//wand"));
        check(ru.pizzamenu.program.MacroProgram.compile("//wand").get(0).value.equals("//wand"));
        check(!CommandText.valid("//")&&!CommandText.valid("/"));
        PlayerRecord skinned=new PlayerRecord("12345678-1234-1234-1234-123456789012","SkinUser");skinned.texture="base64-textures";skinned.signature="signature";check(skinned.valid());
        PlayerRecord copiedSkin=PlayerRecord.from(skinned.profile());check(copiedSkin.texture.equals(skinned.texture)&&copiedSkin.signature.equals(skinned.signature));
        check(ru.pizzamenu.item.DecorativeItems.KEYS.length==186);
        check(ru.pizzamenu.dimension.UnknownDimensionIcon.frame(0)==0&&ru.pizzamenu.dimension.UnknownDimensionIcon.frame(15)==15&&ru.pizzamenu.dimension.UnknownDimensionIcon.frame(16)==15&&ru.pizzamenu.dimension.UnknownDimensionIcon.frame(31)==0&&ru.pizzamenu.dimension.UnknownDimensionIcon.frame(32)==0);
        System.out.println("PASS: WorldEdit double slashes, stored skin properties, 186 decorative variants and original LootGames frame sequence");
        MenuState sharedState=new MenuState(new File(folder.getRoot(),"shared.properties"));SlotConfig sharedSlot=new SlotConfig();sharedSlot.type="command";sharedSlot.icon="valid-icon";sharedSlot.command="//wand";sharedSlot.name="Shared tool";sharedSlot.hotkey=18;sharedState.configure(2,0,false,sharedSlot);
        sharedState.resetOrDelete(2,1);sharedState.move(2,0,3,true);
        ru.pizzamenu.share.ShareData sharedMenu=ru.pizzamenu.share.ShareData.parse(sharedState.exportShare(2,0,true).json());check(sharedMenu.valid()&&sharedMenu.deleted[1]);
        sharedState.importShare(0,0,5,sharedMenu);check(sharedState.activeMenu==5&&sharedState.deleted(5,1)&&sharedState.slot(5,0,false).command.equals("//wand")&&sharedState.slot(5,0,false).hotkey==0);
        ru.pizzamenu.share.ShareData sharedSector=ru.pizzamenu.share.ShareData.parse(sharedState.exportShare(2,0,false).json());sharedState.importShare(1,4,-1,sharedSector);check(sharedState.slot(1,4,false).name.equals("Shared tool")&&sharedState.slot(1,4,false).hotkey==0);
        sharedState=new MenuState(new File(folder.getRoot(),"shared.properties"));check(sharedState.deleted(5,1)&&sharedState.slot(1,4,false).isCommand());
        sharedMenu.order[0]=sharedMenu.order[1];check(!sharedMenu.valid());sharedSector.sector.command="/";check(!sharedSector.valid());
        for(String invalidShare:new String[]{"null","{}","{\"menu\":true}","{\"menu\":false,\"sector\":{}}"}){boolean rejected=false;try{ru.pizzamenu.share.ShareData.parse(invalidShare);}catch(RuntimeException e){rejected=true;}check(rejected);}
        byte[][] shareParts=ru.pizzamenu.profile.ProfileTransfer.split(sharedState.exportShare(1,4,false).json());io.netty.buffer.ByteBuf shareBuffer=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.share.ShareWire.Packet(2,"12345678-1234-1234-1234-123456789012:12345678-1234-1234-1234-123456789012",0,shareParts.length,shareParts[0]).toBytes(shareBuffer);ru.pizzamenu.share.ShareWire.Packet decodedShare=new ru.pizzamenu.share.ShareWire.Packet();decodedShare.fromBytes(shareBuffer);check(decodedShare.mode==2&&decodedShare.count==shareParts.length&&java.util.Arrays.equals(decodedShare.bytes,shareParts[0]));shareBuffer.release();
        System.out.println("PASS: validated menu/sector sharing, order/deletion preservation, import persistence, cleared hotkeys and packet round trip");
        net.minecraft.item.Item boxItem=new net.minecraft.item.Item().setMaxStackSize(1),stackItem=new net.minecraft.item.Item(),toolItem=new net.minecraft.item.Item(){{setMaxStackSize(1);setMaxDamage(100);}};
        // Seed the Forge registry without starting the FML LaunchClassLoader in this unit test.
        Method registerItem = Item.itemRegistry.getClass().getDeclaredMethod("addObjectRaw", int.class, String.class, Object.class);
        registerItem.setAccessible(true);
        registerItem.invoke(Item.itemRegistry, 31000, "pizzamenu_test_box", boxItem);
        registerItem.invoke(Item.itemRegistry, 31001, "pizzamenu_test_stack", stackItem);
        registerItem.invoke(Item.itemRegistry, 31002, "pizzamenu_test_tool", toolItem);
        ru.pizzamenu.item.ModItems.toolbox = boxItem;
        ru.pizzamenu.toolbox.ToolboxData boxData=new ru.pizzamenu.toolbox.ToolboxData();boxData.items[0]=new net.minecraft.item.ItemStack(stackItem,64,0);boxData.items[1]=new net.minecraft.item.ItemStack(toolItem,1,7);
        net.minecraft.item.ItemStack closedBox=boxData.wrap(null);String boxId=boxData.id;check(ru.pizzamenu.toolbox.ToolboxData.isBox(closedBox)&&!boxId.equals(new ru.pizzamenu.toolbox.ToolboxData().id));
        net.minecraft.item.ItemStack activeItem=boxData.select(0);check(activeItem.stackSize==1&&activeItem.getItem()==stackItem&&boxData.items[0].stackSize==63);
        ru.pizzamenu.toolbox.ToolboxData restoredBox=ru.pizzamenu.toolbox.ToolboxData.read(net.minecraft.item.ItemStack.loadItemStackFromNBT(activeItem.writeToNBT(new net.minecraft.nbt.NBTTagCompound())));check(restoredBox.id.equals(boxId)&&restoredBox.active==0&&restoredBox.shown(activeItem,0).stackSize==64);
        check(restoredBox.storeHeld(activeItem)==null&&restoredBox.items[0].stackSize==64&&restoredBox.active==-1);
        net.minecraft.item.ItemStack damaged=restoredBox.select(1);damaged.setItemDamage(19);check(restoredBox.storeHeld(damaged)==null&&restoredBox.items[1].getItemDamage()==19);
        net.minecraft.item.ItemStack altered=restoredBox.select(0);altered.setTagCompound(new net.minecraft.nbt.NBTTagCompound());altered.getTagCompound().setString("changed","yes");net.minecraft.item.ItemStack overflow=restoredBox.storeHeld(altered);check(overflow!=null&&!ru.pizzamenu.toolbox.ToolboxData.isBox(overflow)&&restoredBox.items[0].stackSize==63);
        net.minecraft.item.ItemStack fresh=restoredBox.select(1);restoredBox.storeHeld(fresh);restoredBox.active=1;restoredBox.move(1,5,false);check(restoredBox.active==5&&restoredBox.items[5].getItemDamage()==19);restoredBox.move(5,0,true);check(restoredBox.active==0&&restoredBox.items[0].getItemDamage()==19);
        net.minecraft.item.ItemStack selectedAgain=restoredBox.select(0);check(ru.pizzamenu.toolbox.ToolboxData.read(selectedAgain).active==0&&ru.pizzamenu.toolbox.ToolboxData.read(selectedAgain).id.equals(boxId));
        ru.pizzamenu.toolbox.ToolboxData independent=ru.pizzamenu.toolbox.ToolboxData.read(closedBox);check(independent.items[0].stackSize==64&&independent.items[1].getItemDamage()==7);
        io.netty.buffer.ByteBuf boxPacket=io.netty.buffer.Unpooled.buffer();new ru.pizzamenu.toolbox.ToolboxWire.Request(5,2,boxId,1,7,true).toBytes(boxPacket);ru.pizzamenu.toolbox.ToolboxWire.Request boxDecoded=new ru.pizzamenu.toolbox.ToolboxWire.Request();boxDecoded.fromBytes(boxPacket);check(boxDecoded.operation==5&&boxDecoded.hand==2&&boxDecoded.insert&&boxDecoded.slot==1&&boxDecoded.target==7&&boxDecoded.id.equals(boxId));boxPacket.release();
        net.minecraft.item.ItemStack namedBox=closedBox.copy().setStackDisplayName("Workshop");ru.pizzamenu.toolbox.ToolboxData namedData=ru.pizzamenu.toolbox.ToolboxData.read(namedBox);check(namedData.name.equals("Workshop"));namedData.items[1].setStackDisplayName("Original tool");net.minecraft.item.ItemStack namedTool=namedData.select(1);check(namedTool.getDisplayName().equals("Original tool")&&ru.pizzamenu.toolbox.ToolboxData.read(namedTool).name.equals("Workshop"));
        ru.pizzamenu.toolbox.ToolboxData renameRoundTrip=ru.pizzamenu.toolbox.ToolboxData.read(namedTool);renameRoundTrip.storeHeld(namedTool);net.minecraft.item.ItemStack resetNamed=renameRoundTrip.wrap(null);check(resetNamed.hasDisplayName()&&resetNamed.getDisplayName().equals("Workshop")&&ru.pizzamenu.toolbox.ToolboxData.read(resetNamed).name.equals("Workshop"));
        namedTool.setStackDisplayName("Travel kit");check(ru.pizzamenu.toolbox.ToolboxData.read(namedTool).name.equals("Travel kit"));
        check(ru.pizzamenu.toolbox.ToolboxItemRenderer.boxed(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY));check(!ru.pizzamenu.toolbox.ToolboxItemRenderer.boxed(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED));check(!ru.pizzamenu.toolbox.ToolboxItemRenderer.boxed(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON));check(!ru.pizzamenu.toolbox.ToolboxItemRenderer.boxed(ru.pizzamenu.toolbox.ToolboxData.clean(namedTool),net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY));
        final int[] delegated={0};net.minecraftforge.client.IItemRenderer previousRenderer=new net.minecraftforge.client.IItemRenderer(){public boolean handleRenderType(net.minecraft.item.ItemStack item,ItemRenderType type){return type==ItemRenderType.EQUIPPED;}public boolean shouldUseRenderHelper(ItemRenderType type,net.minecraft.item.ItemStack item,ItemRendererHelper helper){return true;}public void renderItem(ItemRenderType type,net.minecraft.item.ItemStack item,Object... data){delegated[0]++;}};
        java.lang.reflect.Constructor<ru.pizzamenu.toolbox.ToolboxItemRenderer> rendererConstructor=ru.pizzamenu.toolbox.ToolboxItemRenderer.class.getDeclaredConstructor(net.minecraftforge.client.IItemRenderer.class);rendererConstructor.setAccessible(true);ru.pizzamenu.toolbox.ToolboxItemRenderer wrappedRenderer=rendererConstructor.newInstance(previousRenderer);check(wrappedRenderer.handleRenderType(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY)&&wrappedRenderer.handleRenderType(namedTool,net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED));wrappedRenderer.renderItem(net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED,namedTool);check(delegated[0]==1);check(!wrappedRenderer.handleRenderType(ru.pizzamenu.toolbox.ToolboxData.clean(namedTool),net.minecraftforge.client.IItemRenderer.ItemRenderType.INVENTORY));
        System.out.println("PASS: toolbox rename persistence, original tool names, inventory-only icon substitution and existing equipped renderer delegation");
        net.minecraft.item.ItemDye paint=new net.minecraft.item.ItemDye();registerItem.invoke(Item.itemRegistry, 31003, "pizzamenu_test_dye", paint);
        net.minecraft.inventory.Container paintContainer=new net.minecraft.inventory.Container(){public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p){return true;}};
        net.minecraft.inventory.InventoryCrafting paintGrid=new net.minecraft.inventory.InventoryCrafting(paintContainer,3,3);ru.pizzamenu.toolbox.ToolboxDyeRecipe painting=new ru.pizzamenu.toolbox.ToolboxDyeRecipe();
        net.minecraft.item.ItemStack sourceBox=closedBox.copy().setStackDisplayName("Painted workshop");net.minecraft.nbt.NBTTagCompound beforePainting=sourceBox.writeToNBT(new net.minecraft.nbt.NBTTagCompound());
        paintGrid.setInventorySlotContents(0,sourceBox);paintGrid.setInventorySlotContents(1,new net.minecraft.item.ItemStack(paint,1,1));net.minecraft.item.ItemStack redBox=painting.getCraftingResult(paintGrid);check(redBox!=null&&ru.pizzamenu.toolbox.ToolboxColors.stored(redBox)==ru.pizzamenu.toolbox.ToolboxDyeRecipe.rgb(1));check(sourceBox.writeToNBT(new net.minecraft.nbt.NBTTagCompound()).equals(beforePainting));
        check(ru.pizzamenu.toolbox.ToolboxColors.mix(0)==0&&ru.pizzamenu.toolbox.ToolboxColors.mix(0xff0000)==0xff0000&&ru.pizzamenu.toolbox.ToolboxColors.mix(0xff0000,0x0000ff)==0xff00ff);
        paintGrid.setInventorySlotContents(0,redBox);paintGrid.setInventorySlotContents(1,new net.minecraft.item.ItemStack(paint,1,5));paintGrid.setInventorySlotContents(2,new net.minecraft.item.ItemStack(paint,1,4));paintGrid.setInventorySlotContents(3,new net.minecraft.item.ItemStack(paint,1,3));net.minecraft.item.ItemStack mixedBox=painting.getCraftingResult(paintGrid);
        int mixedColor=ru.pizzamenu.toolbox.ToolboxColors.mix(ru.pizzamenu.toolbox.ToolboxDyeRecipe.rgb(1),ru.pizzamenu.toolbox.ToolboxDyeRecipe.rgb(5),ru.pizzamenu.toolbox.ToolboxDyeRecipe.rgb(4),ru.pizzamenu.toolbox.ToolboxDyeRecipe.rgb(3));check(ru.pizzamenu.toolbox.ToolboxColors.stored(mixedBox)==mixedColor&&mixedColor==0x905898);
        ru.pizzamenu.toolbox.ToolboxData paintData=ru.pizzamenu.toolbox.ToolboxData.read(mixedBox);check(paintData.name.equals("Painted workshop")&&paintData.id.equals(boxId)&&paintData.items[0].stackSize==64&&paintData.items[1].getItemDamage()==7);
        net.minecraft.item.ItemStack paintSelected=paintData.select(1);check(ru.pizzamenu.toolbox.ToolboxColors.stored(paintSelected)==mixedColor&&ru.pizzamenu.toolbox.ToolboxColors.stored(ru.pizzamenu.toolbox.ToolboxColors.icon(paintSelected))==mixedColor&&ru.pizzamenu.toolbox.ToolboxColors.stored(ru.pizzamenu.toolbox.ToolboxData.clean(paintSelected))==-1);paintData=ru.pizzamenu.toolbox.ToolboxData.read(paintSelected);paintData.storeHeld(paintSelected);check(ru.pizzamenu.toolbox.ToolboxColors.stored(paintData.wrap(null))==mixedColor);
        paintGrid.setInventorySlotContents(4,closedBox);check(painting.getCraftingResult(paintGrid)==null);paintGrid.setInventorySlotContents(4,null);for(int i=1;i<=3;i++)paintGrid.setInventorySlotContents(i,null);check(painting.getCraftingResult(paintGrid)==null);paintGrid.setInventorySlotContents(0,null);paintGrid.setInventorySlotContents(1,new net.minecraft.item.ItemStack(paint,1,1));check(painting.getCraftingResult(paintGrid)==null);paintGrid.setInventorySlotContents(0,closedBox);paintGrid.setInventorySlotContents(1,new net.minecraft.item.ItemStack(paint,1,16));check(painting.getCraftingResult(paintGrid)==null);
        java.lang.reflect.Constructor<?> boxItemConstructor=Class.forName("ru.pizzamenu.item.ModItems$ToolboxItem").getDeclaredConstructor();boxItemConstructor.setAccessible(true);net.minecraft.item.Item realBoxItem=(net.minecraft.item.Item)boxItemConstructor.newInstance();net.minecraft.item.Item savedBoxItem=ru.pizzamenu.item.ModItems.toolbox;ru.pizzamenu.item.ModItems.toolbox=realBoxItem;net.minecraft.item.ItemStack renderBox=new net.minecraft.item.ItemStack(realBoxItem);ru.pizzamenu.toolbox.ToolboxColors.display(renderBox,mixedColor);check(realBoxItem.requiresMultipleRenderPasses()&&realBoxItem.getColorFromItemStack(renderBox,0)==mixedColor&&realBoxItem.getColorFromItemStack(renderBox,1)==0xffffff);ru.pizzamenu.item.ModItems.toolbox=savedBoxItem;
        System.out.println("PASS: leather-style dye mixing, recolouring, crafting constraints, unchanged source NBT, contents/name/identity preservation and active tool colour round trip");
        System.out.println("PASS: independent physical toolbox inventories, NBT round trip, stack conservation, tool wear, swap/insertion and server request encoding");
        File file = new File(folder.getRoot(), "preferences.properties");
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
        check(command.getCommandName().equals("tpd") && command.getRequiredPermissionLevel()==2 && command.compareTo(command)==0);
        check(command.isUsernameIndex(new String[]{"Steve"},0));
        VisitHistory visits=new VisitHistory(new File(folder.getRoot(),"visits/world-a.properties"));
        check(!visits.has(-1)); visits.visit(0); visits.visit(-1); visits.visit(-1);
        visits=new VisitHistory(new File(folder.getRoot(),"visits/world-a.properties"));
        check(visits.has(0) && visits.has(-1) && visits.ids().size()==2 && !visits.has(28));
        VisitHistory other=new VisitHistory(new File(folder.getRoot(),"visits/world-b.properties"));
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
        SlotConfig legacyTeleport=new com.google.gson.Gson().fromJson("{\"icon\":\"icon\",\"name\":\"old\",\"y\":64}",SlotConfig.class);
        check(legacyTeleport.valid() && !legacyTeleport.isCommand());
        SlotConfig executable=new SlotConfig();executable.icon="icon";executable.type="command";executable.command="/give @p minecraft:stone 4";executable.hotkey=45;executable.hotkeyModifiers=3;
        check(executable.valid());state.configure(0,0,false,executable);state=new MenuState(file);
        check(state.slot(0,0,false).isCommand() && state.slot(0,0,false).command.equals(executable.command) && state.slot(0,0,false).hotkeyModifiers==3);
        check(!state.slot(7,0,false).isCommand());
        check(CommandText.normalize("  give @a minecraft:stone 1  ").equals("/give @a minecraft:stone 1"));
        check(!CommandText.valid("/") && CommandText.valid("//give") && !CommandText.valid("/say one\n/say two"));
        check(!CommandText.valid("!/say disabled")&&!CommandText.valid("->/give @p 346"));
        check(CommandText.commands("/say one").equals(java.util.Arrays.asList("/say one")));
        String sequence="/time set 18000\n->/give @p 346\n->!/say disabled";
        SlotConfig legacyCommand=new SlotConfig();legacyCommand.type="command";legacyCommand.icon="icon";legacyCommand.command=sequence;
        CommandText.migrate(legacyCommand);check(legacyCommand.isProgram()&&legacyCommand.valid());
        check(legacyCommand.program.equals("/time set 18000\n/give @p 346\n!/say disabled"));
        check(ru.pizzamenu.program.MacroProgram.compile(legacyCommand.program).size()==2);
        java.util.Properties legacyCommandData=new java.util.Properties();SlotConfig old=new SlotConfig();old.type="command";old.icon="icon";old.command=sequence;
        legacyCommandData.setProperty("slot.1",new com.google.gson.Gson().toJson(old));
        File legacyCommandFile=new File(folder.getRoot(),"legacyCommand-commands.properties");try(java.io.OutputStream out=new java.io.FileOutputStream(legacyCommandFile)){legacyCommandData.store(out,"");}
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
        nearby.chunkTileEntityMap.put(new net.minecraft.world.ChunkPosition(0, 0, 0),nonTicking);distant.chunkTileEntityMap.put(new net.minecraft.world.ChunkPosition(0, 0, 0),new net.minecraft.tileentity.TileEntity());
        java.util.List<net.minecraft.tileentity.TileEntity> found=LoadedTileScan.find(java.util.Arrays.asList(nearby,distant),-5,-20,64,net.minecraft.tileentity.TileEntity.class);
        check(found.size()==1&&found.get(0)==nonTicking);
        check(!SpecialWorldIcons.handles(0) && !SpecialWorldIcons.handles(2));
        for (int i = 0; i < 8; i++) { state.switchMenu(i); check(state.selected() == (i==3?-1:i+4)); }
        state.switchMenu(-1); state.switchMenu(8); state.select(12);
        check(state.activeMenu == 7 && state.selected() == 11);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("activeMenu=100\nmenu.0.selected=broken\nmenu.1.selected=999\n");
        }
        state = new MenuState(file);
        check(state.activeMenu == 0 && state.selected() == -1);
        state.switchMenu(1); check(state.selected() == -1);
        System.out.println("PASS: defaults, all 8 menus, all saved choices, reload, invalid values");
    }
}
