package ru.pizzamenu;
import net.minecraft.command.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import java.util.*;
public final class DimensionalCommand extends CommandBase {
    public int compareTo(Object other){return func_71517_b().compareTo(((ICommand)other).func_71517_b());}
    public String func_71517_b(){return "dimensional";}
    public String func_71518_a(ICommandSender sender){return "pizzamenu.dimensional.usage";}
    public int func_82362_a(){return 2;}
    public boolean func_82358_a(String[] args,int index){return index==0;}
    public List func_71516_a(ICommandSender sender,String[] args){
        if(args.length==1)return func_71530_a(args,MinecraftServer.func_71276_C().func_71203_ab().func_72369_d());
        if(args.length==3)return func_71530_a(args,"Unlock","Lock");
        if(args.length==2){List<String> ids=new ArrayList<String>();ids.add("ALL");for(int id:net.minecraftforge.common.DimensionManager.getStaticDimensionIDs())ids.add(Integer.toString(id));return func_71530_a(args,ids.toArray(new String[0]));}
        return null;
    }
    public void func_71515_b(ICommandSender sender,String[] args){
        if(args.length!=3||!args[2].equalsIgnoreCase("Unlock")&&!args[2].equalsIgnoreCase("Lock"))throw new WrongUsageException(func_71518_a(sender));
        EntityPlayerMP player=func_82359_c(sender,args[0]);String dimension="ALL";
        if(!args[1].equalsIgnoreCase("ALL")){
            String raw=args[1].toUpperCase(Locale.ROOT);if(raw.startsWith("DIM"))raw=raw.substring(3);
            try{dimension=Integer.toString(Integer.parseInt(raw));}catch(NumberFormatException e){throw new WrongUsageException(func_71518_a(sender));}
        }
        try{DimensionAccess.change(player.func_110124_au().toString(),dimension,args[2].equalsIgnoreCase("Unlock"));}
        catch(java.io.IOException e){throw new CommandException("pizzamenu.dimensional.error");}
        DimensionAccessWire.send(player);
        sender.func_145747_a(new net.minecraft.util.ChatComponentTranslation("pizzamenu.dimensional.changed",player.func_70005_c_(),dimension,args[2]));
    }
}
