package net.satinmeat750112.armsandarmistice.ship;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;

public final class BuiltShipEntity extends Entity {
 private static final EntityDataAccessor<CompoundTag> BUILD=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.COMPOUND_TAG);
 private static final EntityDataAccessor<CompoundTag> DRY=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.COMPOUND_TAG);
 private java.util.BitSet dryCells=new java.util.BitSet();
 public java.util.BitSet drySnapshot(){return (java.util.BitSet)dryCells.clone();}
 public Object dryIdentity(){return dryCells;}
 public boolean dryCell(int i){return dryCells.get(i);}
 public void setDryCells(long[] bits){dryCells=java.util.BitSet.valueOf(bits);CompoundTag tag=new CompoundTag();tag.putLongArray("Cells",bits);entityData.set(DRY,tag);}
 private static final EntityDataAccessor<Float> DRIVE=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Float> RUDDER=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.FLOAT);
 private float propellerAngle,previousPropellerAngle,rudderAngle,previousRudderAngle;
 private Map<BlockPos,Part> rudderRoots;
 public float propellerAngle(float partial){return previousPropellerAngle+(propellerAngle-previousPropellerAngle)*partial;}
 public float rudderAngle(float partial){return previousRudderAngle+(rudderAngle-previousRudderAngle)*partial;}
 public Part rudderRoot(Part part){
  if(!isRudder(part.state))return null;
  if(rudderRoots==null){rudderRoots=new HashMap<>();Map<BlockPos,Part> blades=new HashMap<>();ArrayDeque<Part> queue=new ArrayDeque<>();for(Part p:parts)if(isRudder(p.state)){blades.put(p.offset,p);if(p.state.getValue(ShipPartBlock.MOUNTED)){rudderRoots.put(p.offset,p);queue.add(p);}}
   while(!queue.isEmpty()){Part current=queue.removeFirst(),root=rudderRoots.get(current.offset);for(Direction direction:Direction.values()){Part next=blades.get(current.offset.relative(direction));if(next!=null&&!rudderRoots.containsKey(next.offset)&&next.state.getValue(ShipPartBlock.FACING)==root.state.getValue(ShipPartBlock.FACING)){rudderRoots.put(next.offset,root);queue.add(next);}}}
  }return rudderRoots.get(part.offset);
 }
 private List<Part> prepareParts(List<Part> next){Map<BlockPos,BlockState> states=new HashMap<>();for(Part p:next)states.put(p.offset,canonical(p.state));return next.stream().map(p->{BlockState state=states.get(p.offset);if(isRudder(state)){BlockPos back=p.offset.relative(state.getValue(ShipPartBlock.FACING).getOpposite());BlockState neighbor=states.get(back);state=state.setValue(ShipPartBlock.MOUNTED,neighbor!=null&&!isRudder(neighbor)&&!neighbor.getCollisionShape(level(),back).isEmpty());}return new Part(p.offset,state,state.hasBlockEntity()&&p.data==null?new CompoundTag():p.data);}).toList();}

 public static boolean isRudder(BlockState state){return state.is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER.get())||state.is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER_SOURCE.get());}
 public static BlockState canonical(BlockState state){return state.is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER_SOURCE.get())?net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER.get().defaultBlockState().setValue(ShipPartBlock.FACING,state.getValue(ShipPartBlock.FACING)).setValue(ShipPartBlock.WATERLOGGED,state.getValue(ShipPartBlock.WATERLOGGED)):state;}
 private static final EntityDataAccessor<Float> SINK_PITCH=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.FLOAT),SINK_ROLL=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.FLOAT);
 public float sinkPitch(){return entityData.get(SINK_PITCH);}public float sinkRoll(){return entityData.get(SINK_ROLL);}
 private double massX,massZ,shipWeight;public double shipWeight(){return shipWeight;}public double maximumSpeed(){return net.minecraft.util.Mth.clamp(.12*Math.sqrt(Math.max(1,componentCounts[0])*200D/Math.max(1,shipWeight*(1+flooding()/100D))),.025,.3);}private int massCount;private Vec3 tiltPivot=Vec3.ZERO;public Vec3 tiltPivot(){return tiltPivot;}
 private void calculateMass(){massX=massZ=shipWeight=0;massCount=parts.size();for(Part p:parts){shipWeight+=ShipConstruction.weight(p.state);massX+=p.offset.getX();massZ+=p.offset.getZ();}if(massCount>0){massX/=massCount;massZ/=massCount;double minX=Double.MAX_VALUE,minY=minX,minZ=minX,maxX=-minX,maxY=-minX,maxZ=-minX;for(Part p:parts){minX=Math.min(minX,p.offset.getX()-.5);maxX=Math.max(maxX,p.offset.getX()+.5);minY=Math.min(minY,p.offset.getY());maxY=Math.max(maxY,p.offset.getY()+1);minZ=Math.min(minZ,p.offset.getZ()-.5);maxZ=Math.max(maxZ,p.offset.getZ()+.5);}tiltPivot=new Vec3((minX+maxX)/2,(minY+maxY)/2,(minZ+maxZ)/2);massX-=tiltPivot.x;massZ-=tiltPivot.z;}}
 public Vec3 rotateLocal(Vec3 v){return v.zRot((float)-Math.toRadians(sinkRoll())).xRot((float)-Math.toRadians(sinkPitch())).yRot((float)-Math.toRadians(getYRot()));}
 public AABB worldBox(AABB b){AABB result=null;for(int i=0;i<8;i++){Vec3 v=localToWorld(new Vec3((i&1)==0?b.minX:b.maxX,(i&2)==0?b.minY:b.maxY,(i&4)==0?b.minZ:b.maxZ));AABB q=new AABB(v,v);result=result==null?q:result.minmax(q);}return result;}
 private boolean seabedContact;private int settledTicks,settleRetry;
 public UUID ownerId(){return owner;}
 public boolean groundedWreck(){if(!wreck)return false;AABB box=getBoundingBox().inflate(.1);for(int x=net.minecraft.util.Mth.floor(box.minX/16);x<=net.minecraft.util.Mth.floor(box.maxX/16);x++)for(int z=net.minecraft.util.Mth.floor(box.minZ/16);z<=net.minecraft.util.Mth.floor(box.maxZ/16);z++)if(!level().hasChunk(x,z))return false;for(AABB local:worldCollisionBoxes())if(level().getBlockCollisions(this,local.move(0,-.025,0).deflate(.001)).iterator().hasNext())return true;return false;}
 private void settleTick(Vec3 before,float pitch,float roll){if(!wreck)return;boolean still=before.distanceToSqr(position())<1e-10&&Math.abs(pitch-sinkPitch())<.0001&&Math.abs(roll-sinkRoll())<.0001;if(!still||!groundedWreck()){settledTicks=0;settleRetry=0;return;}if(settledTicks<1200)settledTicks++;if(settledTicks>=1200&&settleRetry--<=0){settleRetry=100;ShipWreckRestoration.restore(this);}}
 private void tiltStep(){if(!wreck&&buoyancy.trimPitch()==0&&buoyancy.trimRoll()==0&&sinkPitch()==0&&sinkRoll()==0)return;seabedContact=groundedWreck();double magnitude=Math.min(55,12+Math.sqrt(massCount)*.8),length=Math.hypot(massX,massZ);float pitch=(float)(length<.1?magnitude*.7:massZ/length*magnitude),roll=(float)(length<.1?magnitude*.3:-massX/length*magnitude);if(!wreck){pitch=buoyancy.trimPitch();roll=buoyancy.trimRoll();}if(seabedContact){pitch=0;roll=0;}float oldP=sinkPitch(),oldR=sinkRoll();Vec3 oldPosition=position();double oldBottom=getBoundingBox().minY;float step=(float)Math.max(.025,.4/Math.max(1,Math.sqrt(massCount)/8));entityData.set(SINK_PITCH,oldP+net.minecraft.util.Mth.clamp(pitch-oldP,-step,step));entityData.set(SINK_ROLL,oldR+net.minecraft.util.Mth.clamp(roll-oldR,-step,step));if(seabedContact){refreshBounds();setPos(position().add(0,oldBottom-getBoundingBox().minY,0));}if(!clearVertical(0)){setPos(oldPosition);entityData.set(SINK_PITCH,oldP);entityData.set(SINK_ROLL,oldR);}else if(seabedContact)restingTicks=0;cachedWorldBounds=null;}
 private boolean wreck,structureDirty,uboat;
 public boolean isUboat(){return uboat;}
 public void setUboat(boolean value){uboat=value;driveReady=hasRequiredComponents();syncBuild();}
 public boolean hasRequiredComponents(){return ShipAssembly.hasRequirements(requiredMask,uboat);}
 private int originalBlocks,breakupTicks;
 // Structural fatigue is deliberately rare: major material loss AND heavy flooding.
 private void breakupStep(){if(wreck||originalBlocks<24||parts.size()*10L>originalBlocks*6L||flooding()<60){breakupTicks=0;return;}if(++breakupTicks<200)return;breakupTicks=0;
  boolean alongX=localBounds().getXsize()>=localBounds().getZsize();var slices=new TreeMap<Integer,Integer>();for(Part p:parts)slices.merge(alongX?p.offset.getX():p.offset.getZ(),1,Integer::sum);if(slices.size()<3)return;int total=parts.size(),before=0,best=Integer.MAX_VALUE,cut=0;for(var e:slices.entrySet()){if(before>=total/5&&total-before-e.getValue()>=total/5&&e.getValue()<best){best=e.getValue();cut=e.getKey();}before+=e.getValue();}if(best==Integer.MAX_VALUE)return;
  var detached=new ArrayList<Part>();var retained=new ArrayList<Part>();Part helm=helmPart();boolean keepLow=helm==null||(alongX?helm.offset.getX():helm.offset.getZ())<=cut;for(Part p:parts){boolean low=(alongX?p.offset.getX():p.offset.getZ())<=cut;(low==keepLow?retained:detached).add(p);}if(detached.isEmpty()||retained.isEmpty())return;
  flushEngines();var fragment=net.satinmeat750112.armsandarmistice.entity.ModEntities.BUILT_SHIP.get().create(level());if(fragment==null)return;fragment.wreck=true;fragment.setYRot(getYRot());fragment.initialize(owner,heading,detached);fragment.setOwnership(owner,ownerFaction);fragment.entityData.set(SINK_PITCH,sinkPitch());fragment.entityData.set(SINK_ROLL,sinkRoll());fragment.setPos(position());Vec3 anchor=new Vec3(detached.get(0).offset.getX(),detached.get(0).offset.getY(),detached.get(0).offset.getZ());fragment.setPos(fragment.position().add(localToWorld(anchor).subtract(fragment.localToWorld(anchor))));if(!level().addFreshEntity(fragment))return;
  Vec3 oldAnchor=localToWorld(Vec3.ZERO);parts=prepareParts(retained);pruneEngines();recountComponents();invalidateParts();setPos(position().add(oldAnchor.subtract(localToWorld(Vec3.ZERO))));originalBlocks=parts.size();structureDirty=true;syncBuild();
 }

 private ShipBlockAccess blockAccess;
 public ShipBlockAccess blockAccess(){if(blockAccess==null)blockAccess=new ShipBlockAccess(this);return blockAccess;}
 private final ShipBuoyancy buoyancy=new ShipBuoyancy(this);
 private final ShipPower power=new ShipPower(this);public ShipPower power(){return power;}public int engineCount(){return componentCounts[0];}
 ShipFuelStorageBlockEntity fuelForDrive(){return fueledEngine();}
 private static final EntityDataAccessor<Integer> BATTERY_PERCENT=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> BATTERY_MODE=SynchedEntityData.defineId(BuiltShipEntity.class,EntityDataSerializers.BOOLEAN);
 public int batteryPercent(){return entityData.get(BATTERY_PERCENT);}public boolean batteryMode(){return entityData.get(BATTERY_MODE);}
 private final Map<BlockPos,ShipEngineInventory> engines=new HashMap<>();
 public void captureCompartments(){buoyancy.captureInitial();}
 public boolean wreck(){return wreck;}
 public float flooding(){return buoyancy.flooding();}
 private List<Part> fuelParts;private boolean legacyFuelPending=true;
 private List<Part> fuelParts(){if(fuelParts==null)fuelParts=parts.stream().filter(p->p.state.is(ShipConstruction.FUEL_STORAGE.get())).toList();return fuelParts;}
 public ShipFuelStorageBlockEntity fuelStorage(Part p){return (ShipFuelStorageBlockEntity)blockAccess().entity(blockAccess().position(p.offset));}
 public int fuelCapacity(){return fuelParts().size()*ShipFuelStorageBlockEntity.CAPACITY;}
 public long fuelRemainingTicks(){long total=0;for(Part p:fuelParts())total+=fuelStorage(p).remainingTicks();return total;}
 public int fuelPercent(){int capacity=fuelCapacity();return capacity==0?0:(int)Math.min(100,Math.round(100.0*fuelRemainingTicks()/(capacity*200L)));}
 private static boolean engine(BlockState state){return state.is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_ENGINE.get());}
 public ShipEngineInventory engineInventory(Part part){return engines.computeIfAbsent(part.offset,k->{var fuel=new ShipEngineInventory();if(part.data!=null)fuel.read(part.data);fuel.addListener(c->{if(part.data!=null)fuel.write(part.data);});return fuel;});}
 private void pruneEngines(){Set<BlockPos> positions=new HashSet<>();for(Part p:parts)if(engine(p.state))positions.add(p.offset);engines.keySet().retainAll(positions);}
 public void flushEngines(){if(blockAccess!=null)blockAccess.flush();for(Part p:parts)if(engine(p.state)&&engines.containsKey(p.offset)&&p.data!=null)engines.get(p.offset).write(p.data);}
 public boolean openEngine(net.minecraft.server.level.ServerPlayer player){var hit=ShipEditing.pick(player);if(hit==null||hit.ship()!=this||!engine(hit.part().state())||!permitted(player))return false;player.displayClientMessage(net.minecraft.network.chat.Component.literal("Ship fuel: "+fuelPercent()+"% ("+Math.round(fuelRemainingTicks()/200.0)+" / "+fuelCapacity()+" units). Fill Ship Fuel Storage blocks with diesel."),true);return true;}
 private ShipFuelStorageBlockEntity activeFuel;private long nextFuelSearch;
 public void fuelStorageChanged(){nextFuelSearch=0;}
 private ShipFuelStorageBlockEntity fueledEngine(){if(activeFuel!=null&&activeFuel.available())return activeFuel;if(activeFuel!=null){activeFuel=null;nextFuelSearch=0;}if(level().getGameTime()<nextFuelSearch)return null;nextFuelSearch=level().getGameTime()+20;for(Part p:fuelParts()){var tank=fuelStorage(p);if(tank.available()){activeFuel=tank;return tank;}}return null;}
 // Preserve legacy fuel, but it cannot power the ship until transferred to dedicated storage.
 void migrateLegacyFuel(){if(fuelParts().isEmpty())return;for(Part p:parts)if(engine(p.state)){
  var legacy=engineInventory(p);
  for(Part target:fuelParts()){
   var tank=fuelStorage(target);int moved=tank.addFuel(legacy.burn);legacy.burn-=moved;
   for(int i=0;i<legacy.getContainerSize()&&tank.space()>=200;i++){
    var can=legacy.getItem(i);if(!net.satinmeat750112.armsandarmistice.item.FuelCans.diesel(can))continue;
    int units=Math.min(can.getMaxDamage()-can.getDamageValue(),tank.space()/200);if(units<=0)continue;
    tank.addFuel(units*200);if(can.getDamageValue()+units>=can.getMaxDamage())legacy.setItem(i,new net.minecraft.world.item.ItemStack(net.satinmeat750112.armsandarmistice.item.FuelCans.emptyFor(can)));else can.setDamageValue(can.getDamageValue()+units);
   }
  }legacy.setChanged();
 }legacyFuelPending=false;for(Part p:parts)if(engine(p.state)&&engineInventory(p).remainingTicks()>0){legacyFuelPending=true;break;}flushEngines();}
 private void splitDisconnected(){structureDirty=false;flushEngines();var groups=ShipStructure.groups(parts);Part helm=helmPart();List<Part> keep=null;for(var group:groups)if(helm!=null&&group.contains(helm)){keep=group;break;}
  if(keep==null&&!groups.isEmpty()){keep=groups.stream().max(java.util.Comparator.comparingInt(List::size)).orElseThrow();ejectPassengers();}
  if(keep==null)return;Vec3 previousAnchor=localToWorld(Vec3.ZERO);var retained=new ArrayList<>(keep);
  for(var group:groups)if(group!=keep){var fragment=net.satinmeat750112.armsandarmistice.entity.ModEntities.BUILT_SHIP.get().create(level());if(fragment==null){retained.addAll(group);structureDirty=true;continue;}fragment.wreck=true;fragment.setPos(position());fragment.setYRot(getYRot());fragment.initialize(owner,heading,group);fragment.setOwnership(owner,ownerFaction);fragment.entityData.set(SINK_PITCH,sinkPitch());fragment.entityData.set(SINK_ROLL,sinkRoll());fragment.setPos(fragment.position().add(previousAnchor.subtract(fragment.localToWorld(Vec3.ZERO))));if(!level().addFreshEntity(fragment)){fragment.discard();retained.addAll(group);structureDirty=true;}}
  parts=prepareParts(retained);pruneEngines();recountComponents();invalidateParts();setPos(position().add(previousAnchor.subtract(localToWorld(Vec3.ZERO))));syncBuild();driveReady=!wreck&&hasRequiredComponents();
 }
 private List<AABB> collisionSource,collisionWorld;
 private double collisionX,collisionY,collisionZ;private float collisionYaw,collisionPitch,collisionRoll;
 private ShipCollisionIndex collisionIndex;
 List<AABB> worldCollisionBoxes(){
  var source=localBoxes();
  if(collisionWorld==null||collisionSource!=source||collisionX!=getX()||collisionY!=getY()||collisionZ!=getZ()
      ||collisionYaw!=getYRot()||collisionPitch!=sinkPitch()||collisionRoll!=sinkRoll()){
   collisionWorld=source.stream().map(this::worldBox).toList();collisionSource=source;
   collisionX=getX();collisionY=getY();collisionZ=getZ();collisionYaw=getYRot();collisionPitch=sinkPitch();collisionRoll=sinkRoll();collisionIndex=null;
  }return collisionWorld;
 }
 private ShipCollisionIndex collisionIndex(){var boxes=worldCollisionBoxes();if(collisionIndex==null)collisionIndex=new ShipCollisionIndex(boxes);return collisionIndex;}
 private boolean clearVertical(double dy){
  var boxes=worldCollisionBoxes();AABB sweep=null;
  for(AABB b:boxes){var moved=b.move(0,dy,0);sweep=sweep==null?moved:sweep.minmax(moved);}
  var others=new ArrayList<ShipCollisionIndex>();
  if(sweep!=null)for(var other:nearby(level(),sweep))if(other!=this)others.add(other.collisionIndex());
  for(AABB b:boxes){AABB box=b.move(0,dy,0).deflate(.001);if(box.minY<level().getMinBuildHeight())return false;
   // Loadedness is a chunk property; do not walk every enclosed block to test it.
   for(int x=net.minecraft.util.Mth.floor(box.minX/16);x<=net.minecraft.util.Mth.floor(box.maxX/16);x++)
    for(int z=net.minecraft.util.Mth.floor(box.minZ/16);z<=net.minecraft.util.Mth.floor(box.maxZ/16);z++)if(!level().hasChunk(x,z))return false;
   if(level().getBlockCollisions(this,box).iterator().hasNext())return false;
   for(var other:others)if(other.intersects(box))return false;
  }return true;
 }
 private int restingTicks;
 private void verticalStep(){double dy=wreck?-Math.min(.09,.015+Math.sqrt(parts.size())*.0015):buoyancy.step();if(!wreck){buoyancy.syncDry();if(uboat&&hasRequiredComponents())dy=buoyancy.ballastMotion(dy,vertical);}if(Math.abs(dy)<.0001)return;if(restingTicks>0){restingTicks--;return;}if(!clearVertical(dy)){double low=0,high=Math.abs(dy);for(int i=0;i<6;i++){double middle=(low+high)/2;if(clearVertical(Math.copySign(middle,dy)))low=middle;else high=middle;}dy=Math.copySign(low,dy);}if(Math.abs(dy)<.0001){restingTicks=19;return;}var aboard=new HashMap<Entity,Vec3>();for(Entity e:level().getEntities(this,getBoundingBox().inflate(.3),this::supports))aboard.put(e,worldToLocal(e.position()));if(uboat&&vertical!=0&&getDeltaMovement().lengthSqr()==0&&!power.spend())return;setPos(position().add(0,dy,0));refreshBounds();for(var entry:aboard.entrySet())carry(entry.getKey(),entry.getValue());}
 private int requiredMask;
 private final int[] componentCounts=new int[8];
 private boolean driveReady;
 private void recountComponents(){java.util.Arrays.fill(componentCounts,0);for(Part p:parts)adjustComponent(p.state,1);}
 private void adjustComponent(BlockState state,int amount){int bits=ShipAssembly.checks(List.of(state));for(int i=0;i<8;i++)if((bits&(1<<i))!=0)componentCounts[i]+=amount;requiredMask=0;for(int i=0;i<8;i++)if(componentCounts[i]>0)requiredMask|=1<<i;}
 private Map<Long,List<AABB>> deckColumns;
 public int requiredMask(){return requiredMask;}
 public void updateVisualStates(List<Part> next){flushEngines();parts=prepareParts(next);syncBuild();}
 public void destroyBlastParts(Set<BlockPos> positions){if(level().isClientSide)return;flushEngines();positions=new HashSet<>(positions);for(var p:parts)if(positions.contains(p.offset)&&p.state.getBlock() instanceof WallHatch)positions.add(p.offset.relative(p.state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER?Direction.UP:Direction.DOWN));var destroyed=positions;var next=parts.stream().filter(p->!destroyed.contains(p.offset)).toList();replaceParts(next,null,null);recountComponents();driveReady=!wreck&&hasRequiredComponents();if(helmPart()==null)ejectPassengers();}
 public void replaceParts(List<Part> next,BlockState removed,BlockState added){flushEngines();if(uboat&&!level().isClientSide)buoyancy.ballastChanged(parts,next);structureDirty|=next.size()!=parts.size()||removed!=null||added!=null;parts=prepareParts(next);recountComponents();pruneEngines();invalidateParts();if(parts.isEmpty()){discard();return;}syncBuild();driveReady=hasRequiredComponents();if((requiredMask&2)==0)ejectPassengers();}
 @Override protected void addPassenger(Entity passenger){super.addPassenger(passenger);if(!level().isClientSide){driveReady=hasRequiredComponents();if(driveReady&&fueledEngine()==null&&!ShipPower.submerged(this)&&passenger instanceof Player p)p.displayClientMessage(net.minecraft.network.chat.Component.literal("Ship needs diesel. Right-click a Ship Fuel Storage block with a diesel can."),true);if(!driveReady&&passenger instanceof Player p)p.displayClientMessage(net.minecraft.network.chat.Component.literal("Ship cannot move: missing required components."),true);}}
 private void invalidateParts(){power.changed();activeFuel=null;nextFuelSearch=0;fuelParts=null;legacyFuelPending=true;settledTicks=0;settleRetry=0;calculateMass();cachedLocalBoxes=null;rudderRoots=null;deckColumns=null;cachedWorldBounds=null;localBoundsCache=null;buoyancy.changed();}
 public Part helmPart(){for(Part p:parts)if(p.state.is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.HELM.get()))return p;return null;}
 public boolean supports(Entity entity){
  if(ShipPassengerBlocks.climbing(this,entity))return true;
  if(entity.isPassenger()||entity.isSpectator()||entity instanceof net.minecraft.world.entity.projectile.Projectile||entity.getDeltaMovement().y>.12)return false;
  if(deckColumns==null){deckColumns=new HashMap<>();for(AABB b:localBoxes())for(int x=net.minecraft.util.Mth.floor(b.minX);x<=net.minecraft.util.Mth.floor(b.maxX);x++)for(int z=net.minecraft.util.Mth.floor(b.minZ);z<=net.minecraft.util.Mth.floor(b.maxZ);z++)deckColumns.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(x,z),k->new ArrayList<>()).add(b);}
  Vec3 foot=worldToLocal(entity.position());double radius=entity.getBbWidth()*.5;
  for(int x=net.minecraft.util.Mth.floor(foot.x-radius);x<=net.minecraft.util.Mth.floor(foot.x+radius);x++)for(int z=net.minecraft.util.Mth.floor(foot.z-radius);z<=net.minecraft.util.Mth.floor(foot.z+radius);z++)for(AABB b:deckColumns.getOrDefault(net.minecraft.world.level.ChunkPos.asLong(x,z),List.of()))if(foot.x+radius>b.minX&&foot.x-radius<b.maxX&&foot.z+radius>b.minZ&&foot.z-radius<b.maxZ&&Math.abs(foot.y-b.maxY)<.18)return true;
  return false;
 }
 private void carry(Entity entity,Vec3 foot){Vec3 delta=localToWorld(foot).subtract(entity.position());ShipDeckTransport.move(this,entity,delta);}
 private static final Map<Level,Set<BuiltShipEntity>> TRACKED=Collections.synchronizedMap(new WeakHashMap<>());
 private void track(){TRACKED.computeIfAbsent(level(),l->Collections.newSetFromMap(new WeakHashMap<>())).add(this);}
 public static List<BuiltShipEntity> nearby(net.minecraft.world.level.EntityGetter level,AABB query){
  var ships=TRACKED.get(level);if(ships==null)return List.of();
  return ships.stream().filter(s->!s.isRemoved() && s.getBoundingBox().intersects(query)).toList();
 }
 public record Part(BlockPos offset,BlockState state,CompoundTag data) {}
 private List<Part> parts=List.of();
 private List<AABB> cachedLocalBoxes;
 private AABB cachedWorldBounds,localBoundsCache;
 public AABB localBounds(){if(localBoundsCache==null)localBoundsCache=ShipBounds.union(localBoxes(),Vec3.ZERO,0);return localBoundsCache;}
 private List<AABB> boundsSource;
 private double boundsX,boundsY,boundsZ;private float boundsYaw;
 private String shipName="Unnamed ship",shipClass="Unclassified";
 private boolean registered;
 public String shipName(){return shipName;}public String shipClass(){return shipClass;}
 public void rename(String name,String type){shipName=name;shipClass=type;syncBuild();ShipRegistry.get(level().getServer()).update(this);}
 private UUID owner;
 private String ownerFaction="";
 private double designWaterline;
 public double designWaterline(){return designWaterline;}
 public void setDesignWaterline(double value){designWaterline=Double.isFinite(value)?value:0;}
 public String ownerFaction(){return ownerFaction;}
 public void setOwnership(UUID owner,String faction){this.owner=owner;this.ownerFaction=faction==null?"":faction;syncBuild();}
 private Direction heading=Direction.NORTH;
 private float throttle,steering,vertical; private long inputTick;
 private int lerpSteps;private double targetX,targetY,targetZ;private float targetYaw;
 public BuiltShipEntity(EntityType<? extends BuiltShipEntity> type,Level level){super(type,level);setNoGravity(true);}
 @Override protected void defineSynchedData(){entityData.define(BATTERY_PERCENT,0);entityData.define(BATTERY_MODE,false);entityData.define(BUILD,new CompoundTag());entityData.define(DRY,new CompoundTag());entityData.define(DRIVE,0F);entityData.define(RUDDER,0F);entityData.define(SINK_PITCH,0F);entityData.define(SINK_ROLL,0F);}
 public List<Part> parts(){return parts;}
 public boolean permitted(Player p){return net.satinmeat750112.armsandarmistice.port.ShipOwnership.allows(p,owner,ownerFaction);}
 public void initialize(UUID owner,Direction heading,List<Part> parts){this.owner=owner;if(!level().isClientSide&&owner!=null){var creator=level().getServer().getPlayerList().getPlayer(owner);if(creator!=null)ownerFaction=net.satinmeat750112.armsandarmistice.port.ShipOwnership.faction(creator);}this.heading=heading;this.parts=prepareParts(parts);originalBlocks=parts.size();recountComponents();invalidateParts();syncBuild();track();}
 private CompoundTag buildTag(boolean inventories){
  if(inventories)flushEngines();CompoundTag tag=new CompoundTag();tag.putBoolean("Wreck",wreck);tag.putBoolean("Uboat",uboat);tag.putString("ShipName",shipName);tag.putString("ShipClass",shipClass);if(owner!=null)tag.putUUID("Owner",owner);tag.putString("Faction",ownerFaction);tag.putString("Heading",heading.getName());ListTag list=new ListTag();
  for(Part p:parts){CompoundTag row=new CompoundTag();row.putLong("Pos",p.offset.asLong());row.put("State",NbtUtils.writeBlockState(p.state));if(p.data!=null){if(inventories)row.put("Data",p.data.copy());else if(p.data.contains("Materials")||p.data.contains("NavalId")){var appearance=new CompoundTag();if(p.data.contains("Materials"))appearance.put("Materials",p.data.getCompound("Materials").copy());for(String k:java.util.List.of("NavalId","GunYaw","GunPitch","LastShot","Barrel"))if(p.data.contains(k))appearance.put(k,p.data.get(k).copy());row.put("Data",appearance);}}list.add(row);}tag.put("Blocks",list);return tag;
 }
 private void syncBuild(){entityData.set(BUILD,buildTag(false));refreshBounds();}
 private void readBuild(CompoundTag tag){engines.clear();blockAccess=null;
  wreck=tag.getBoolean("Wreck");uboat=tag.getBoolean("Uboat");shipName=tag.contains("ShipName")?tag.getString("ShipName"):"Unnamed ship";shipClass=tag.contains("ShipClass")?tag.getString("ShipClass"):"Unclassified";
  owner=tag.hasUUID("Owner")?tag.getUUID("Owner"):null;ownerFaction=tag.getString("Faction");heading=Direction.byName(tag.getString("Heading"));if(heading==null||heading.getAxis().isVertical())heading=Direction.NORTH;
  List<Part> next=new ArrayList<>();for(Tag entry:tag.getList("Blocks",Tag.TAG_COMPOUND)){var row=(CompoundTag)entry;next.add(new Part(BlockPos.of(row.getLong("Pos")),NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK),row.getCompound("State")),row.contains("Data")?row.getCompound("Data").copy():null));}parts=prepareParts(next);recountComponents();invalidateParts();refreshBounds();
 }
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(DRY.equals(key))dryCells=java.util.BitSet.valueOf(entityData.get(DRY).getLongArray("Cells"));if(BUILD.equals(key)&&level().isClientSide)readBuild(entityData.get(BUILD));}
 @Override protected void addAdditionalSaveData(CompoundTag tag){tag.put("Ship",buildTag(true));tag.putDouble("DesignWaterline",designWaterline);buoyancy.save(tag);tag.putFloat("SinkPitch",sinkPitch());tag.putFloat("SinkRoll",sinkRoll());tag.putInt("SettledTicks",settledTicks);tag.putInt("OriginalBlocks",originalBlocks);}
 @Override protected void readAdditionalSaveData(CompoundTag tag){readBuild(tag.getCompound("Ship"));setDesignWaterline(tag.getDouble("DesignWaterline"));originalBlocks=Math.max(parts.size(),tag.getInt("OriginalBlocks"));buoyancy.load(tag);entityData.set(SINK_PITCH,tag.getFloat("SinkPitch"));entityData.set(SINK_ROLL,tag.getFloat("SinkRoll"));settledTicks=Math.min(1199,Math.max(0,tag.getInt("SettledTicks")));structureDirty=true;syncBuild();}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
 public Vec3 localToWorld(Vec3 v){return v.subtract(tiltPivot).zRot((float)-Math.toRadians(sinkRoll())).xRot((float)-Math.toRadians(sinkPitch())).add(tiltPivot).yRot((float)-Math.toRadians(getYRot())).add(position());}
 public Vec3 transformed(Vec3 v,Vec3 position,float yaw){return localToWorld(v).subtract(this.position()).yRot((float)Math.toRadians(getYRot()-yaw)).add(position);}
 public AABB transformedBox(AABB b,Vec3 position,float yaw){AABB out=null;for(int i=0;i<8;i++){Vec3 v=transformed(new Vec3((i&1)==0?b.minX:b.maxX,(i&2)==0?b.minY:b.maxY,(i&4)==0?b.minZ:b.maxZ),position,yaw);AABB q=new AABB(v,v);out=out==null?q:out.minmax(q);}return out;}
 public Vec3 worldToLocal(Vec3 v){return v.subtract(position()).yRot((float)Math.toRadians(getYRot())).subtract(tiltPivot).xRot((float)Math.toRadians(sinkPitch())).zRot((float)Math.toRadians(sinkRoll())).add(tiltPivot);}
 public float headingYaw(){return heading.toYRot()+getYRot()+180F;}
 public List<AABB> localBoxes(){
  if(cachedLocalBoxes!=null)return cachedLocalBoxes;
  List<AABB> boxes=new ArrayList<>();
  for(Part p:parts)for(AABB b:p.state.getCollisionShape(level(),blockPosition()).toAabbs())boxes.add(b.move(p.offset.getX()-.5,p.offset.getY(),p.offset.getZ()-.5));
  cachedLocalBoxes=List.copyOf(boxes);return cachedLocalBoxes;
 }
 public void refreshBounds(){
  if(parts.isEmpty())return;
  if(sinkPitch()!=0||sinkRoll()!=0){AABB bounds=null;for(AABB q:worldCollisionBoxes()){bounds=bounds==null?q:bounds.minmax(q);}if(bounds!=null)setBoundingBox(bounds.inflate(.05));cachedWorldBounds=null;return;}
  List<AABB> source=localBoxes();
  if(cachedWorldBounds!=null && boundsSource==source && boundsX==getX() && boundsY==getY() && boundsZ==getZ() && boundsYaw==getYRot()) {
   setBoundingBox(cachedWorldBounds);return;
  }
  if(cachedWorldBounds!=null&&boundsSource==source&&boundsYaw==getYRot())cachedWorldBounds=cachedWorldBounds.move(getX()-boundsX,getY()-boundsY,getZ()-boundsZ);
  else cachedWorldBounds=ShipBounds.union(source,position(),getYRot()).inflate(.05);
  boundsSource=source;boundsX=getX();boundsY=getY();boundsZ=getZ();boundsYaw=getYRot();setBoundingBox(cachedWorldBounds);
 }
 public void input(Player p,float forward,float turn){input(p,forward,turn,0);}
 public void input(Player p,float forward,float turn,float vertical){if(getFirstPassenger()!=p||!permitted(p)||!Float.isFinite(forward)||!Float.isFinite(turn)||!Float.isFinite(vertical))return;throttle=net.minecraft.util.Mth.clamp(forward,-1,1);steering=net.minecraft.util.Mth.clamp(turn,-1,1);this.vertical=uboat?net.minecraft.util.Mth.clamp(vertical,-1,1):0;inputTick=level().getGameTime();}
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){targetX=x;targetY=y;targetZ=z;targetYaw=yaw;lerpSteps=Math.max(1,steps);}
 @Override public void tick(){
  super.tick();track();
  if(level().isClientSide){previousPropellerAngle=propellerAngle;propellerAngle+=entityData.get(DRIVE)*24F;
   if(Math.abs(propellerAngle)>36000){propellerAngle%=360;previousPropellerAngle=propellerAngle-entityData.get(DRIVE)*24F;}
   previousRudderAngle=rudderAngle;rudderAngle+=net.minecraft.util.Mth.clamp(entityData.get(RUDDER)*30F-rudderAngle,-4F,4F);
  }
  if(level().isClientSide){Entity deckPlayer=ShipDeckTransport.localPlayer(this);Vec3 deckFoot=deckPlayer==null?null:worldToLocal(deckPlayer.position());if(lerpSteps>0){setPos(getX()+(targetX-getX())/lerpSteps,getY()+(targetY-getY())/lerpSteps,getZ()+(targetZ-getZ())/lerpSteps);setYRot(getYRot()+net.minecraft.util.Mth.wrapDegrees(targetYaw-getYRot())/lerpSteps);lerpSteps--;}refreshBounds();if(deckPlayer!=null)carry(deckPlayer,deckFoot);return;}
  if(parts.isEmpty())return;
  if(structureDirty)splitDisconnected();
  blockAccess().tick();
  if(!wreck&&!registered){ShipRegistry.get(level().getServer()).update(this);registered=true;}
  if(getFirstPassenger()==null||level().getGameTime()-inputTick>10){throttle=0;steering=0;vertical=0;}
  if(legacyFuelPending&&tickCount%20==0)migrateLegacyFuel();
  power.beginTick();entityData.set(BATTERY_MODE,power.batteryMode());if(uboat&&tickCount%20==0)entityData.set(BATTERY_PERCENT,power.percent());
  if(wreck||!driveReady||!power.available()){throttle=0;steering=0;vertical=0;}
  entityData.set(DRIVE,throttle);entityData.set(RUDDER,steering);
  Vec3 old=position();float yaw=getYRot();
  float nextYaw=yaw-steering*1.25F*(throttle==0?0:Math.signum(throttle));double angle=Math.toRadians(heading.toYRot()+nextYaw+180F);
  Vec3 motion=new Vec3(-Math.sin(angle)*throttle*maximumSpeed(),0,Math.cos(angle)*throttle*maximumSpeed());
  if(motion.lengthSqr()>0 && ShipAssembly.canMove(this,old.add(motion),nextYaw)) {
   var aboard=new java.util.HashMap<Entity,Vec3>();
   for(Entity entity:level().getEntities(this,getBoundingBox().inflate(.3),this::supports))aboard.put(entity,worldToLocal(entity.position()));
   power.spend();
   setYRot(nextYaw);setPos(old.add(motion));setDeltaMovement(motion);refreshBounds();
   for(var entry:aboard.entrySet())carry(entry.getKey(),entry.getValue());
  } else setDeltaMovement(Vec3.ZERO);
  Vec3 settlePosition=position();float settlePitch=sinkPitch(),settleRoll=sinkRoll();tiltStep();verticalStep();refreshBounds();settleTick(settlePosition,settlePitch,settleRoll);breakupStep();
 }
 @Override public void remove(RemovalReason reason){if(!level().isClientSide && reason.shouldDestroy())ShipRegistry.get(level().getServer()).remove(getUUID());super.remove(reason);}
 @Override public boolean isPickable(){return true;}
 @Override public boolean canBeCollidedWith(){return true;}
 @Override public boolean isPushable(){return false;}
 @Override public InteractionResult interactAt(Player p,Vec3 hit,InteractionHand hand){
  if(!level().isClientSide&&p instanceof net.minecraft.server.level.ServerPlayer sp&&openEngine(sp))return InteractionResult.CONSUME;
  Part h=helmPart();if(wreck||h==null)return InteractionResult.PASS;Vec3 helm=localToWorld(new Vec3(h.offset.getX(),h.offset.getY()+.8,h.offset.getZ()));
  if(!permitted(p)||p.distanceToSqr(helm)>16||isVehicle())return InteractionResult.PASS;
  if(!level().isClientSide)p.startRiding(this);return InteractionResult.sidedSuccess(level().isClientSide);
 }
 @Override protected boolean canAddPassenger(Entity passenger){return getPassengers().isEmpty()&&passenger instanceof Player p&&permitted(p);}
 @Override protected void positionRider(Entity rider,MoveFunction move){
  if(!hasPassenger(rider))return;Part h=helmPart();if(h==null)return;var direction=h.state.getValue(ShipPartBlock.FACING);Vec3 seat=localToWorld(new Vec3(h.offset.getX()+direction.getStepX()*.8,h.offset.getY(),h.offset.getZ()+direction.getStepZ()*.8));VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y,seat.z);
 }
 @Override public boolean shouldRenderAtSqrDistance(double distance){return distance<512D*512D;}
}
