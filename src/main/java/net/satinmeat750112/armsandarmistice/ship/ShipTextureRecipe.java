package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.resources.ResourceLocation;import net.minecraft.world.inventory.CraftingContainer;import net.minecraft.world.item.*;import net.minecraft.world.item.crafting.*;import net.minecraft.core.RegistryAccess;import net.minecraft.world.level.Level;import net.minecraft.nbt.CompoundTag;
public final class ShipTextureRecipe extends CustomRecipe {
 public ShipTextureRecipe(ResourceLocation id,CraftingBookCategory category){super(id,category);}
 private static ItemStack[] inputs(CraftingContainer grid){ItemStack target=ItemStack.EMPTY,material=ItemStack.EMPTY;for(int i=0;i<grid.getContainerSize();i++){var s=grid.getItem(i);if(s.isEmpty())continue;if(!(s.getItem() instanceof BlockItem b))return null;if(ShipConstruction.surface(b.getBlock().defaultBlockState())){if(!target.isEmpty())return null;target=s;}else{if(!material.isEmpty())return null;material=s;}}return target.isEmpty()||material.isEmpty()?null:new ItemStack[]{target,material};}
 public boolean matches(CraftingContainer grid,Level level){return inputs(grid)!=null;}
 public ItemStack assemble(CraftingContainer grid,RegistryAccess access){var in=inputs(grid);if(in==null)return ItemStack.EMPTY;var result=in[0].copyWithCount(1);var tag=result.getOrCreateTagElement("BlockEntityTag");var materials=new CompoundTag();materials.putString("all",net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(((BlockItem)in[1].getItem()).getBlock()).toString());tag.put("Materials",materials);return result;}
 public boolean canCraftInDimensions(int w,int h){return w*h>=2;}
 public RecipeSerializer<?> getSerializer(){return ShipConstruction.TEXTURE_RECIPE.get();}
}
