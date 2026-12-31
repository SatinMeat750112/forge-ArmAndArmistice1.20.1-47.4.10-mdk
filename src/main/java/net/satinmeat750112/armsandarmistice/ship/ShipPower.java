package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
/** U-boat power routing; battery membership is rebuilt only after ship edits. */
public final class ShipPower {
 private final BuiltShipEntity ship;
 private List<BuiltShipEntity.Part> source;
 private List<UboatBatteryBlockEntity> batteries=List.of();
 private boolean batteryMode,spent,allFull,allEmpty,totalsDirty=true;
 private int chargeCursor,dischargeCursor;
 private long stored;
 public ShipPower(BuiltShipEntity ship){this.ship=ship;}
 public void changed(){source=null;energyChanged();}
 public void energyChanged(){allFull=allEmpty=false;totalsDirty=true;}
 private void refresh(){if(source==ship.parts())return;source=ship.parts();var next=new ArrayList<UboatBatteryBlockEntity>();for(var p:source)if(p.state().is(ShipConstruction.BATTERY.get()))next.add((UboatBatteryBlockEntity)ship.blockAccess().entity(ship.blockAccess().position(p.offset())));batteries=List.copyOf(next);chargeCursor=dischargeCursor=0;energyChanged();}
 public long capacity(){refresh();return (long)batteries.size()*UboatBatteryBlockEntity.CAPACITY;}
 public long stored(){refresh();if(totalsDirty){stored=0;for(var b:batteries)stored+=b.charge();totalsDirty=false;}return stored;}
 public int percent(){long cap=capacity();return cap==0?0:(int)Math.round(stored()*100.0/cap);}
 public boolean batteryMode(){return batteryMode;}
 // Five constant-cost probes at the craft's top, rather than scanning its entire hull.
 static boolean submerged(BuiltShipEntity ship){var box=ship.getBoundingBox();double y=box.maxY;
  for(int i=0;i<5;i++){double x=i==4?(box.minX+box.maxX)/2:(i&1)==0?box.minX+.05:box.maxX-.05;double z=i==4?(box.minZ+box.maxZ)/2:(i&2)==0?box.minZ+.05:box.maxZ-.05;var at=BlockPos.containing(x,y,z);if(!ship.level().hasChunkAt(at))return false;var f=ship.level().getFluidState(at);if(!f.is(FluidTags.WATER)||at.getY()+f.getHeight(ship.level(),at)<y)return false;}return true;}
 public void beginTick(){spent=false;batteryMode=ship.isUboat()&&submerged(ship);}
 private UboatBatteryBlockEntity availableBattery(){refresh();if(allEmpty||batteries.isEmpty())return null;for(int n=0;n<batteries.size();n++){var b=batteries.get(dischargeCursor);if(b.charge()>0)return b;dischargeCursor=(dischargeCursor+1)%batteries.size();}allEmpty=true;return null;}
 public boolean available(){return batteryMode?availableBattery()!=null:ship.fuelForDrive()!=null;}
 public boolean spend(){if(spent)return true;
  if(batteryMode){var b=availableBattery();if(b==null||!b.consume())return false;}
  else{var fuel=ship.fuelForDrive();if(fuel==null)return false;fuel.consume();if(ship.isUboat())charge(Math.max(1,ship.engineCount())*4);}
  spent=true;return true;
 }
 private void charge(int amount){refresh();if(allFull||batteries.isEmpty())return;for(int n=0;n<batteries.size()&&amount>0;n++){var b=batteries.get(chargeCursor);amount-=b.add(amount);if(amount==0)return;chargeCursor=(chargeCursor+1)%batteries.size();}if(amount>0)allFull=true;}
}
