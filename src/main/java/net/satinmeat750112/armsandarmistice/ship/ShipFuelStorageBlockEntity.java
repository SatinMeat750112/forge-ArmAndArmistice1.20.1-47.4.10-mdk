package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
/** Dedicated ship diesel reservoir. No general inventory or item capability. */
public final class ShipFuelStorageBlockEntity extends BlockEntity {
 public static final int CAPACITY=27*25, TICKS_PER_UNIT=200, MAX_TICKS=CAPACITY*TICKS_PER_UNIT;
 private int ticks;
 public ShipFuelStorageBlockEntity(BlockPos pos,BlockState state){super(ShipConstruction.FUEL_ENTITY.get(),pos,state);}
 public int remainingTicks(){return ticks;}
 public int space(){return MAX_TICKS-ticks;}
 public boolean available(){return ticks>0;}
 public int addFuel(int offered){int moved=Math.min(space(),Math.max(0,offered));if(moved>0){ticks+=moved;setChanged();var owner=ShipBlockAccess.owner(this);if(owner!=null)owner.ship.fuelStorageChanged();}return moved;}
 public void consume(){if(ticks>0){ticks--;setChanged();}}
 @Override public void load(CompoundTag tag){super.load(tag);ticks=Math.max(0,Math.min(MAX_TICKS,tag.getInt("FuelTicks")));}
 @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);tag.putInt("FuelTicks",ticks);}
}
