package ru.pizzamenu.toolbox;

import ru.pizzamenu.item.ModItems;

import java.util.*;
import net.minecraft.item.*;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.world.World;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.OreDictionary;
public final class ToolboxDyeRecipe implements IRecipe {
    private static final String[] DYES={"dyeBlack","dyeRed","dyeGreen","dyeBrown","dyeBlue","dyePurple","dyeCyan","dyeLightGray","dyeGray","dyePink","dyeLime","dyeYellow","dyeLightBlue","dyeMagenta","dyeOrange","dyeWhite"};
    public static int dye(ItemStack stack){if(stack==null)return -1;if(stack.getItem() instanceof ItemDye){int m=stack.getItemDamage();return m>=0&&m<16?m:-1;}for(int id:OreDictionary.getOreIDs(stack)){String ore=OreDictionary.getOreName(id);for(int i=0;i<16;i++)if(DYES[i].equals(ore))return i;}return -1;}
    public static int rgb(int dye){float[] color=net.minecraft.entity.passive.EntitySheep.fleeceColorTable[15-dye];return (int)(color[0]*255)<<16|(int)(color[1]*255)<<8|(int)(color[2]*255);}
    public boolean matches(InventoryCrafting grid,World world){return getCraftingResult(grid)!=null;}
    public ItemStack getCraftingResult(InventoryCrafting grid){ItemStack box=null;List<Integer> colors=new ArrayList<Integer>();int dyes=0;for(int i=0;i<grid.getSizeInventory();i++){ItemStack item=grid.getStackInSlot(i);if(item==null)continue;if(item.getItem()==ModItems.toolbox){if(box!=null||item.stackSize!=1)return null;box=item;int old=ToolboxColors.stored(item);if(old>=0)colors.add(old);}else{int d=dye(item);if(d<0)return null;colors.add(rgb(d));dyes++;}}if(box==null||dyes==0)return null;int[] values=new int[colors.size()];for(int i=0;i<values.length;i++)values[i]=colors.get(i);ToolboxData data=ToolboxData.read(box);data.color=ToolboxColors.mix(values);return data.wrap(box);}
    public int getRecipeSize(){return 10;}
    public ItemStack getRecipeOutput(){return new ItemStack(ModItems.toolbox);}
}
