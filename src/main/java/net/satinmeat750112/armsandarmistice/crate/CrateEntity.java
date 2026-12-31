package net.satinmeat750112.armsandarmistice.crate;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public final class CrateEntity extends RandomizableContainerBlockEntity {
 private NonNullList<ItemStack> items=NonNullList.withSize(27,ItemStack.EMPTY);
 public CrateEntity(BlockPos pos,BlockState state){super(Crates.ENTITY.get(),pos,state);}
 @Override public int getContainerSize(){return 27;}
 @Override protected NonNullList<ItemStack> getItems(){return items;}
 @Override protected void setItems(NonNullList<ItemStack> value){items=value;}
 @Override protected Component getDefaultName(){return Component.translatable("container.arms_and_armistice.crate");}
 @Override protected AbstractContainerMenu createMenu(int id,Inventory inventory){return ChestMenu.threeRows(id,inventory,this);}
 @Override public boolean canPlaceItem(int slot,ItemStack stack){return stack.getItem().canFitInsideContainerItems() && !(stack.getItem() instanceof CrateItem);}
 @Override public void load(CompoundTag tag){super.load(tag);items=NonNullList.withSize(27,ItemStack.EMPTY);if(!tryLoadLootTable(tag))ContainerHelper.loadAllItems(tag,items);}
 @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);if(!trySaveLootTable(tag))ContainerHelper.saveAllItems(tag,items);}
 public ItemStack packed(){unpackLootTable(null);ItemStack stack=new ItemStack(getBlockState().getBlock());saveToItem(stack);if(hasCustomName())stack.setHoverName(getCustomName());return stack;}
}
