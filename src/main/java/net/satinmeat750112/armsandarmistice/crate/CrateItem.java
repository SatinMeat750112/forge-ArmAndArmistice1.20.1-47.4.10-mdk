package net.satinmeat750112.armsandarmistice.crate;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
public final class CrateItem extends BlockItem {
 private final boolean burns;
 public CrateItem(Block block,boolean burns){super(block,new Item.Properties().stacksTo(1));this.burns=burns;}
 @Override public void onDestroyed(net.minecraft.world.entity.item.ItemEntity entity){
  var tag=getBlockEntityData(entity.getItem());if(tag!=null&&tag.contains("Items",9))ItemUtils.onContainerDestroyed(entity,tag.getList("Items",10).stream().map(net.minecraft.nbt.CompoundTag.class::cast).map(ItemStack::of));
 }
 @Override public boolean canFitInsideContainerItems(){return false;}
 @Override public int getBurnTime(ItemStack stack,RecipeType<?> type){var tag=stack.getTagElement("BlockEntityTag");return burns&&(tag==null||(!tag.contains("LootTable")&&tag.getList("Items",10).isEmpty()))?300:0;}
}
