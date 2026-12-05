package ru.pizzamenu.menu;

import ru.pizzamenu.command.CommandText;
import ru.pizzamenu.program.MacroProgram;

/** Serializable preferences; no game objects are retained between worlds. */
public final class SlotConfig {
    public String name = "";
    public String icon = "";
    public String type="teleport";
    public String command="";
    public String program="";
    public double x, y, z;
    public int dimension;
    public boolean captureRotation;
    public float yaw, pitch;
    public int hotkey;
    public int hotkeyModifiers;
    public boolean anchorLinked,anchorResonant;

    public SlotConfig copy() {
        return new com.google.gson.Gson().fromJson(new com.google.gson.Gson().toJson(this), SlotConfig.class);
    }

    public boolean valid() {
        boolean common=name != null && name.length() <= 48 && icon != null && !icon.isEmpty()
                && hotkey >= 0 && hotkey < 256 && hotkeyModifiers>=0 && hotkeyModifiers<8;
        if(!common)return false;
        if(isProgram()){try{MacroProgram.compile(program);return true;}catch(IllegalArgumentException e){return false;}}
        if(isCommand())return CommandText.valid(command);
        if(isAnchor())return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z)&&(anchorResonant||anchorLinked
            &&x==(int)x&&y==(int)y&&z==(int)z&&Math.abs(x)<=29999984&&Math.abs(z)<=29999984&&y>=0&&y<255);
        return "teleport".equals(type)
                && Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)
                && Math.abs(x) <= 29999984 && Math.abs(z) <= 29999984 && y >= 0 && y < 256
                && Float.isFinite(yaw) && Float.isFinite(pitch) && pitch >= -90 && pitch <= 90;
    }
    public boolean isProgram(){return "program".equals(type);}
    public boolean isCommand(){return "command".equals(type);}
    public boolean isAnchor(){return "anchor".equals(type);}
}
