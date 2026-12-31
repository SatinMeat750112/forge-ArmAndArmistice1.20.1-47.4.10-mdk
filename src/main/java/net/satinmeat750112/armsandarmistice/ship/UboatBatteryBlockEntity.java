package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public final class UboatBatteryBlockEntity extends BlockEntity {
 public static final int CAPACITY=12000; // Ten minutes of powered movement per battery.
 private int charge;
 public UboatBatteryBlockEntity(BlockPos pos,BlockState state){super(ShipConstruction.BATTERY_ENTITY.get(),pos,state);}
 public int charge(){return charge;}
 public int add(int amount){int moved=Math.min(CAPACITY-charge,Math.max(0,amount));if(moved>0){charge+=moved;changed();}return moved;}
 public boolean consume(){if(charge==0)return false;charge--;changed();return true;}
 private void changed(){setChanged();var owner=ShipBlockAccess.owner(this);if(owner!=null)owner.ship.power().energyChanged();}
 @Override public void load(CompoundTag tag){super.load(tag);charge=Math.max(0,Math.min(CAPACITY,tag.getInt("Charge")));}
 @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);tag.putInt("Charge",charge);}
}
