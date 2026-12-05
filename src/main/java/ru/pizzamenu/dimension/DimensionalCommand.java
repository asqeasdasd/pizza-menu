package ru.pizzamenu.dimension;
import net.minecraft.command.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import java.util.*;
public final class DimensionalCommand extends CommandBase {
    public int compareTo(Object other){return getCommandName().compareTo(((ICommand)other).getCommandName());}
    public String getCommandName(){return "dimensional";}
    public String getCommandUsage(ICommandSender sender){return "pizzamenu.dimensional.usage";}
    public int getRequiredPermissionLevel(){return 2;}
    public boolean isUsernameIndex(String[] args,int index){return index==0;}
    public List addTabCompletionOptions(ICommandSender sender,String[] args){
        if(args.length==1)return getListOfStringsMatchingLastWord(args,MinecraftServer.getServer().getConfigurationManager().getAllUsernames());
        if(args.length==3)return getListOfStringsMatchingLastWord(args,"Unlock","Lock");
        if(args.length==2){List<String> ids=new ArrayList<String>();ids.add("ALL");for(int id:net.minecraftforge.common.DimensionManager.getStaticDimensionIDs())ids.add(Integer.toString(id));return getListOfStringsMatchingLastWord(args,ids.toArray(new String[0]));}
        return null;
    }
    public void processCommand(ICommandSender sender,String[] args){
        if(args.length!=3||!args[2].equalsIgnoreCase("Unlock")&&!args[2].equalsIgnoreCase("Lock"))throw new WrongUsageException(getCommandUsage(sender));
        EntityPlayerMP player=getPlayer(sender,args[0]);String dimension="ALL";
        if(!args[1].equalsIgnoreCase("ALL")){
            String raw=args[1].toUpperCase(Locale.ROOT);if(raw.startsWith("DIM"))raw=raw.substring(3);
            try{dimension=Integer.toString(Integer.parseInt(raw));}catch(NumberFormatException e){throw new WrongUsageException(getCommandUsage(sender));}
        }
        try{DimensionAccess.change(player.getUniqueID().toString(),dimension,args[2].equalsIgnoreCase("Unlock"));}
        catch(java.io.IOException e){throw new CommandException("pizzamenu.dimensional.error");}
        DimensionAccessWire.send(player);
        sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("pizzamenu.dimensional.changed",player.getCommandSenderName(),dimension,args[2]));
    }
}
