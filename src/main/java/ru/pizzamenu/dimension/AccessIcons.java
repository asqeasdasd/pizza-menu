package ru.pizzamenu.dimension;

import ru.pizzamenu.menu.MenuStyle;

import org.lwjgl.opengl.GL11;

/** Native 16-pixel access badges; independent of whether the source mods are installed. */
public final class AccessIcons {
    public static String kind(int id) {
        switch(id) {
            case -1:return "nether"; case 1:return "end";
            case 2:case 55:return "dreamcatcher"; case 5:return "spatial";
            case 7:return "twilight"; case 56:return "strength";
            case 60:return "pickaxe"; case 69:return "rift";
            case 70:return "mirror"; case 100:return "deepdark";
            case 112:return "millennium"; case 227:return "toxic";
            default:return "rocket";
        }
    }
    private static final String[] NETHER={
        "..OOOOOOOOOOOO..","..OQOOOOOOOQOO..","..OOppPppPppOO..","..OOpPPpppPpOO..",
        "..OOPppPpPppOO..","..OOpppPPppPOO..","..OOppPpppPpOO..","..OOpPPpPpppOO..",
        "..OOpppPPppPOO..","..OOPppppPppOO..","..OOppPpPpPpOO..","..OOpPPpppPpOO..",
        "..OOpppPPpppOO..","..OOOOQOOOQOOO..","..OOOOOOOOOOOO..","................"};
    private static final String[] END={
        "................",".......gg.......",".....ggGGgg.....","...ggGGddGGgg...",
        ".ggGGdd..ddGGgg.","ggGGdd.*...dGGgg","gGdd....*...ddGg","ggd...*...*..dgg",
        "gGgd.....*..dgGg",".gGGdd.*..ddGGg.","..ggGGddddGGgg..","....ggGGGGgg....",
        "......gggg......","................","................","................"};
    private static final String[] DREAM={
        ".....ssssss.....","....swsswwss....","....sswsswss....","....swswwsws....",
        "....sswsswss....","....swwsswss....",".....ssssss.....","......s.ss......",
        "......s.s.......",".....ww.ww......","....wws.sww.....","....wss.ssw.....",
        ".....ww.ww......","......w.w.......","................","................"};
    private static final String[] SPATIAL={
        ".......s........","......sws.......",".....swwws......","....swsswws.....",
        "...swsooswws....","..swsoRRoswws...",".swsoRYYRoswws..",".swssoRRosswws..",
        ".swwssoosswwws..","..swwsssswwws...","...swwsswwws....","....swsswws.....",
        ".....swwss......","......sss.......",".......s........","................"};
    private static final String[] TWILIGHT={
        "................","................","......tftf......","....tftGGtft....",
        "..tftGGbbGGtft..","tftGGbbbbbbGGtft","tGGbbBbbbBbbbGGt","tftbbbBbbbBbbtft",
        ".tGGbbbbBbbbGGt.","..tftGGbbGGtft..","....tftGGtft....","......tftf......",
        "................","................","................","................"};
    private static final String[] POTION={
        "......oooo......","......oRRo......",".....wwwwww.....","......w..w......",
        "......w..w......",".....ww..ww.....","....ww.RR.ww....","...ww.RRRR.ww...",
        "...w.RRRrRR.w...","...w.RRrrRR.w...","...w.RRRRRR.w...","...w.RRrRRR.w...",
        "...ww.RRRR.ww...","....wwwwwwww....","................","................"};
    private static final String[] PICK={
        "....YYYYY.......","...YYoYYYoo.....","..YYoYYYYYYo....","..YoYoYYYYYYo...",
        "...oossoYYYYYo..",".....ss..oYYYYo.",".....ss...oYYYo.","....ss.....oYYo.",
        "....ss......oYo.","...ss........o..","...ss...........","..ss............",
        "..so............",".oRo............",".oo.............","................"};
    private static final String[] MIRROR={
        "...YYYYYYYYYY...","..YooooooooooY..","..YoYbbbbbbYoY..","..YobBbbbbBboY..",
        "..YobbbBbbbboY..","..YobbbbBbbboY..","..YobbbbbBbboY..","..YobbbBbbbboY..",
        "..YobbbbBbbboY..","..YobbbbbBbboY..","..YobBbbbbBboY..","..YoYbbbbbbYoY..",
        "..YooooooooooY..","...YYYYYYYYYY...","................","................"};
    private static final String[] DARK={
        "....ssssssss....","...swwsssswws...","..swssddddssws..","..swsddddddsws..",
        ".swsddOOOdddsws.",".sssddOOQOddsss.",".sssddOOOdddsss.",".sssdddOOdddsss.",
        ".sssddOOQOddsss.",".swsdddOOdddsws.","..swsddddddsws..","..swssddddssws..",
        "...swwsssswws...","....ssssssss....","................","................"};
    private static final String[] MILLENNIUM={
        ".......Q........",".....QOOQQ......","...QOOQQOOQQ....",".QOOQQOOQQOOQQ..",
        ".OOQQOOQQOOQQO..",".QOOQQOOQQOOQQ..",".OOQQOOQQOOQQO..",".QOOQQOOQQOOQQ..",
        ".OOQQOOQQOOQQO..",".QOOQQOOQQOOQQ..","..OOQQOOQQOOQ...","....OOQQOOQ.....",
        "......OOQ.......","................","................","................"};
    private static final String[] TOXIC={
        ".bbbbbbbbbbbbbb.",".bBBbBBbBBbBBbb.",".bBbbbbbbbbbbBb.",".bbbbggGGggbbbb.",
        ".bBBbgGgggGbBbb.",".bBbbgGgYgGbbBb.",".bbbbgggGggbbbb.",".bBBbgGgggGbBbb.",
        ".bBbbgYgGgGbbBb.",".bbbbggGgggbbbb.",".bBBbgGggYGbBbb.",".bBbbgGgGgGbbBb.",
        ".bbbbggGGggbbbb.",".bBBbBBbBBbBBbb.",".bbbbbbbbbbbbbb.","................"};
    public static void draw(int id,int x,int y,float scale) {
        String kind=kind(id);
        if(kind.equals("rocket")) { PlanetIcons.rocket(x,y,scale); return; }
        GL11.glPushMatrix();GL11.glTranslatef(x-8*scale,y-8*scale,0);GL11.glScalef(scale,scale,1);
        if(kind.equals("rift")) {
            for(int yy=0;yy<16;yy++) for(int xx=0;xx<16;xx++) {
                double r=Math.hypot(xx-7.5,yy-7.5);
                if(r<7) MenuStyle.rect(xx,yy,1,1,r<1.5?0xffffe1ff:r<3?0xffc972c9:r<4.5?0xff6d286f:r<5.5?0xff421547:0xff230c2c);
            }
        } else {
            String[] sprite=kind.equals("nether")?NETHER:kind.equals("end")?END:kind.equals("dreamcatcher")?DREAM:
                kind.equals("spatial")?SPATIAL:kind.equals("twilight")?TWILIGHT:kind.equals("strength")?POTION:
                kind.equals("pickaxe")?PICK:kind.equals("mirror")?MIRROR:kind.equals("deepdark")?DARK:
                kind.equals("millennium")?MILLENNIUM:TOXIC;
            for(int yy=0;yy<sprite.length;yy++) for(int xx=0;xx<sprite[yy].length();xx++) {
                char pixel=sprite[yy].charAt(xx);if(pixel!='.') MenuStyle.rect(xx,yy,1,1,color(pixel));
            }
        }
        GL11.glPopMatrix();
    }
    private static int color(char c) {
        switch(c) {
            case 'O':return 0xff161322;case 'Q':return 0xff4b375c;
            case 'p':return 0xff6c2999;case 'P':return 0xffa452cf;
            case 'g':return 0xff2e5747;case 'G':return 0xff799963;
            case 'd':return 0xff080e15;case '*':return 0xff9cbfc6;
            case 's':return 0xff706d68;case 'w':return 0xffdddacf;
            case 'o':return 0xff87552d;case 'R':return 0xffa22d29;
            case 'r':return 0xffd45048;case 'Y':return 0xffffbc45;
            case 'b':return 0xff173556;case 'B':return 0xff396c93;
            case 't':return 0xff423a2a;case 'f':return 0xffd8c565;
            default:return 0xffbebcaa;
        }
    }
}
