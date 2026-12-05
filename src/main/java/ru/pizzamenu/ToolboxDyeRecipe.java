package ru.pizzamenu;
import java.util.*;
import net.minecraft.item.*;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.world.World;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.OreDictionary;
public final class ToolboxDyeRecipe implements IRecipe {
    private static final String[] DYES={"dyeBlack","dyeRed","dyeGreen","dyeBrown","dyeBlue","dyePurple","dyeCyan","dyeLightGray","dyeGray","dyePink","dyeLime","dyeYellow","dyeLightBlue","dyeMagenta","dyeOrange","dyeWhite"};
    public static int dye(ItemStack stack){if(stack==null)return -1;if(stack.func_77973_b() instanceof ItemDye){int m=stack.func_77960_j();return m>=0&&m<16?m:-1;}for(int id:OreDictionary.getOreIDs(stack)){String ore=OreDictionary.getOreName(id);for(int i=0;i<16;i++)if(DYES[i].equals(ore))return i;}return -1;}
    public static int rgb(int dye){float[] color=net.minecraft.entity.passive.EntitySheep.field_70898_d[15-dye];return (int)(color[0]*255)<<16|(int)(color[1]*255)<<8|(int)(color[2]*255);}
    public boolean func_77569_a(InventoryCrafting grid,World world){return func_77572_b(grid)!=null;}
    public ItemStack func_77572_b(InventoryCrafting grid){ItemStack box=null;List<Integer> colors=new ArrayList<Integer>();int dyes=0;for(int i=0;i<grid.func_70302_i_();i++){ItemStack item=grid.func_70301_a(i);if(item==null)continue;if(item.func_77973_b()==ModItems.toolbox){if(box!=null||item.field_77994_a!=1)return null;box=item;int old=ToolboxColors.stored(item);if(old>=0)colors.add(old);}else{int d=dye(item);if(d<0)return null;colors.add(rgb(d));dyes++;}}if(box==null||dyes==0)return null;int[] values=new int[colors.size()];for(int i=0;i<values.length;i++)values[i]=colors.get(i);ToolboxData data=ToolboxData.read(box);data.color=ToolboxColors.mix(values);return data.wrap(box);}
    public int func_77570_a(){return 10;}
    public ItemStack func_77571_b(){return new ItemStack(ModItems.toolbox);}
}
