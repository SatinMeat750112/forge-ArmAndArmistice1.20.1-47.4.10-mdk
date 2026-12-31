package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.nbt.*;
import net.satinmeat750112.armsandarmistice.item.FuelCans;
/** Each can damage-unit supplies 200 moving ticks; idle engines consume nothing. */
public final class ShipEngineInventory extends SimpleContainer {
 public int burn;private boolean availabilityDirty=true,cachedAvailable;
 @Override public void setChanged(){availabilityDirty=true;super.setChanged();}
 public ShipEngineInventory(){super(128);}
 @Override public boolean canPlaceItem(int slot,ItemStack stack){return FuelCans.diesel(stack);}
 public boolean available(){if(burn>0)return true;if(availabilityDirty){cachedAvailable=false;for(int i=0;i<128;i++)if(FuelCans.diesel(getItem(i))){cachedAvailable=true;break;}availabilityDirty=false;}return cachedAvailable;}
 public void consume(){if(burn<=0){for(int i=0;i<128;i++){ItemStack stack=getItem(i);if(!FuelCans.diesel(stack))continue;burn=200;if(stack.getDamageValue()+1>=stack.getMaxDamage()){setItem(i,new ItemStack(FuelCans.emptyFor(stack)));}else stack.setDamageValue(stack.getDamageValue()+1);setChanged();break;}}if(burn>0)burn--;}
 public static final int CAPACITY=128*25;
 public int remainingTicks(){int total=burn;for(int i=0;i<128;i++){var s=getItem(i);if(FuelCans.diesel(s))total+=Math.max(0,s.getMaxDamage()-s.getDamageValue())*200;}return total;}
 public int percent(){double fuel=burn/200.0;for(int i=0;i<128;i++){var s=getItem(i);if(FuelCans.diesel(s))fuel+=Math.max(0,s.getMaxDamage()-s.getDamageValue());}return (int)Math.min(100,Math.round(100*fuel/(128*25)));}
 public void read(CompoundTag tag){clearContent();burn=Math.max(0,tag.getInt("EngineBurn"));for(var entry:tag.getList("DieselItems",Tag.TAG_COMPOUND)){var row=(CompoundTag)entry;int slot=row.getInt("Slot");if(slot>=0&&slot<128){ItemStack s=ItemStack.of(row);if(FuelCans.diesel(s)||FuelCans.emptyDiesel(s))setItem(slot,s);}}}
 public void write(CompoundTag tag){tag.putInt("EngineBurn",burn);ListTag items=new ListTag();for(int i=0;i<128;i++)if(!getItem(i).isEmpty()){var row=getItem(i).save(new CompoundTag());row.putInt("Slot",i);items.add(row);}tag.put("DieselItems",items);}
}
