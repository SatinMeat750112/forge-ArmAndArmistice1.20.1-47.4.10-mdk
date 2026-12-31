package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public final class ShipEngineBlockEntity extends BlockEntity implements Container {
 public final ShipEngineInventory fuel=new ShipEngineInventory();
 public ShipEngineBlockEntity(BlockPos pos,BlockState state){super(net.satinmeat750112.armsandarmistice.blockentity.ModBlockEntities.SHIP_ENGINE.get(),pos,state);fuel.addListener(c->setChanged());}
 @Override public void load(CompoundTag tag){super.load(tag);fuel.read(tag);}
 @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);fuel.write(tag);}
 public int getContainerSize(){return 128;}public boolean isEmpty(){return fuel.isEmpty();}public ItemStack getItem(int i){return fuel.getItem(i);}public ItemStack removeItem(int i,int n){return fuel.removeItem(i,n);}public ItemStack removeItemNoUpdate(int i){return fuel.removeItemNoUpdate(i);}public void setItem(int i,ItemStack s){fuel.setItem(i,s);}public void clearContent(){fuel.clearContent();}public boolean canPlaceItem(int i,ItemStack s){return false;}
 public boolean stillValid(Player p){return level!=null&&level.getBlockEntity(worldPosition)==this&&p.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64;}
}
