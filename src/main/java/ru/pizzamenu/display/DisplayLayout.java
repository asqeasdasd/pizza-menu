package ru.pizzamenu.display;
/** Shared validation for the display compiler and HUD. */
public final class DisplayLayout {
    public static int[] parse(String value){
        String[] args=value.split(" +");if(args.length!=3||!args[0].matches("[0-9]+"))return null;
        try{
            int w=Integer.parseInt(args[0]),h=Integer.parseInt(args[1]),c=Integer.parseInt(args[2]);
            if(w<40||w>400||h<20||h>120||c<1||c>16||w<c*8+12)throw new IllegalArgumentException("Display size");
            return new int[]{w,h,c};
        }catch(NumberFormatException e){throw new IllegalArgumentException("Display size");}
    }
}
