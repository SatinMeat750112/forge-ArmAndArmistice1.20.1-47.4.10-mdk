package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;
import net.satinmeat750112.armsandarmistice.claims.Territories;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class ShipAssembly {
 public static final int MAX_BLOCKS=20_000;
 private static final int SPAN=48;
 private static final TagKey<Block> FORBIDDEN=BlockTags.create(new net.minecraft.resources.ResourceLocation("arms_and_armistice","ship_creation_forbidden"));
 public static final List<String> CHECK_LABELS=List.of("Engine","Helm","Rudder","Propeller or sails","Anchor (any size)","Ballast tank (U-boat)","Hatch (U-boat)","Fuel storage");
 private static final TagKey<Block> PROPULSION=BlockTags.create(new net.minecraft.resources.ResourceLocation("arms_and_armistice","ship_propulsion"));
 private static final TagKey<Block> ANCHORS=BlockTags.create(new net.minecraft.resources.ResourceLocation("arms_and_armistice","ship_anchors"));
 public static int checks(Collection<BlockState> states){int mask=0;for(var state:states){if(state.is(ModBlocks.SHIP_ENGINE.get()))mask|=1;if(state.is(ModBlocks.HELM.get()))mask|=2;if(state.is(ModBlocks.SHIP_RUDDER.get())||state.is(ModBlocks.SHIP_RUDDER_SOURCE.get()))mask|=4;if(state.is(PROPULSION))mask|=8;if(state.is(ANCHORS))mask|=16;if(state.is(ShipConstruction.BALLAST.get()))mask|=32;if(state.getBlock() instanceof WallHatch||state.getBlock() instanceof FloorHatch)mask|=64;if(state.is(ShipConstruction.FUEL_STORAGE.get()))mask|=128;}return mask;}
 public static int requiredChecks(boolean uboat){return uboat?255:159;}
 public static boolean hasRequirements(int mask,boolean uboat){return (mask&requiredChecks(uboat))==requiredChecks(uboat);}
 public static boolean atHelm(ServerPlayer p,BlockPos pos){return !p.isPassenger()&&p.serverLevel().hasChunkAt(pos)&&p.distanceToSqr(Vec3.atCenterOf(pos))<=36&&p.serverLevel().getBlockState(pos).is(ModBlocks.HELM.get())&&Territories.build(p.level(),pos,p);}
 public record Preview(int checks,ShipHullCheck.Result hull){}
 public static Preview preview(ServerPlayer p,BlockPos helm){
  Set<BlockPos> visited=new HashSet<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();Map<BlockPos,BlockState> states=new LinkedHashMap<>();queue.add(helm);
  while(!queue.isEmpty()&&states.size()<MAX_BLOCKS){var pos=queue.removeFirst();if(!visited.add(pos)||!p.serverLevel().hasChunkAt(pos)||Math.abs(pos.getX()-helm.getX())>SPAN||Math.abs(pos.getY()-helm.getY())>SPAN||Math.abs(pos.getZ()-helm.getZ())>SPAN)continue;var state=p.level().getBlockState(pos);if(empty(state)||forbidden(state)||!ShipConstruction.allowed(state,p))continue;states.put(pos,state);for(Direction d:Direction.values())queue.add(pos.relative(d));}
  return new Preview(checks(states.values()),ShipHullCheck.inspect(p.serverLevel(),states));
 }
 @SubscribeEvent public static void commands(RegisterCommandsEvent event){
  event.getDispatcher().register(Commands.literal("ship").then(Commands.literal("dock").executes(c->dock(c.getSource().getPlayerOrException()))));
 }
 private static int fail(ServerPlayer p,String message){p.sendSystemMessage(Component.literal("Ship: "+message));return 0;}
 private static boolean forbidden(BlockState s){var id=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock());
  return s.is(FORBIDDEN)||s.getBlock() instanceof LeavesBlock||s.getBlock() instanceof BaseCoralPlantTypeBlock||(id!=null&&(id.getPath().contains("coral")||id.getPath().contains("soil")));}
 private static boolean empty(BlockState s){return s.isAir()||s.getBlock() instanceof LiquidBlock;}
 private static String creationFailure(ServerPlayer p,String message){fail(p,message);return message;}
 public static String create(ServerPlayer player,BlockPos helm,String name,String type){return create(player,helm,name,type,false);}
 public static String create(ServerPlayer player,BlockPos helm,String name,String type,boolean uboat){
  if(!atHelm(player,helm))return creationFailure(player,"stand near an accessible helm before creating a ship.");ServerLevel level=player.serverLevel();
  LinkedHashMap<BlockPos,BlockState> blocks=new LinkedHashMap<>();Set<BlockPos> visited=new HashSet<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();queue.add(helm);Set<Block> found=new HashSet<>();int waterline=Integer.MIN_VALUE;
  while(!queue.isEmpty()){
   BlockPos pos=queue.removeFirst();if(!visited.add(pos))continue;
   if(!level.hasChunkAt(pos))return creationFailure(player,"all of the ship and surrounding water must be loaded.");
   BlockState state=level.getBlockState(pos);if(empty(state))continue;
   if(!ShipConstruction.allowed(state,player))return creationFailure(player,"replace ordinary building blocks with armor frames: "+state.getBlock().getName().getString());
   if(forbidden(state))return creationFailure(player,"touching forbidden terrain: "+state.getBlock().getName().getString()+" at "+pos.toShortString());
   if(Math.abs(pos.getX()-helm.getX())>SPAN||Math.abs(pos.getY()-helm.getY())>SPAN||Math.abs(pos.getZ()-helm.getZ())>SPAN)return creationFailure(player,"structure extends more than 48 blocks from the helm.");
   if(blocks.size()>=MAX_BLOCKS)return creationFailure(player,"maximum ship size is 20,000 blocks; detach docks or bridges.");
   if(!Territories.build(level,pos,player))return creationFailure(player,"you do not have permission to move every block in this build.");
   blocks.put(pos,state);found.add(state.getBlock());for(Direction d:Direction.values())queue.add(pos.relative(d));
   for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++){
    BlockPos neighbor=pos.offset(x,y,z);if(!level.hasChunkAt(neighbor))return creationFailure(player,"nearby chunks must be loaded.");
    if(level.getFluidState(neighbor).is(FluidTags.WATER))waterline=Math.max(waterline,neighbor.getY()+1);
    if(forbidden(level.getBlockState(neighbor)))return creationFailure(player,"touching dirt, sand, soil, gravel, leaves, coral or clay at "+neighbor.toShortString());
   }
  }
  List<String> missing=new ArrayList<>();int mask=checks(blocks.values());for(int i=0;i<CHECK_LABELS.size();i++)if((requiredChecks(uboat)&(1<<i))!=0&&(mask&(1<<i))==0)missing.add(CHECK_LABELS.get(i));if(!missing.isEmpty())return creationFailure(player,"missing: "+String.join(", ",missing));
  if(blocks.values().stream().filter(s->s.is(ModBlocks.HELM.get())).count()!=1)return creationFailure(player,"use exactly one helm per ship.");
  Map<Long,BlockPos> bottom=new HashMap<>(),top=new HashMap<>();boolean exposed=false;
  for(BlockPos p:blocks.keySet()){
   long key=net.minecraft.world.level.ChunkPos.asLong(p.getX(),p.getZ());bottom.merge(key,p,(a,b)->a.getY()<b.getY()?a:b);
   top.merge(key,p,(a,b)->a.getY()>b.getY()?a:b);
  }
  for(BlockPos p:top.values())if(level.getBlockState(p.above()).isAir())exposed=true;
  int wet=0;for(BlockPos p:bottom.values()){
   BlockPos below=p.below();if(!level.hasChunkAt(below))return creationFailure(player,"water beneath the ship must be loaded.");
   if(!level.getBlockState(below).getCollisionShape(level,below).isEmpty())return creationFailure(player,"the ship is grounded; clear all solid support beneath it.");
   if(level.getFluidState(below).is(FluidTags.WATER)||level.getFluidState(p).is(FluidTags.WATER))wet++;
  }
  // Validate model overhangs as well as placement cells (engine, anchor and propeller).
  for(var entry:blocks.entrySet())if(entry.getValue().getBlock() instanceof ShipPartBlock) {
   for(AABB shape:entry.getValue().getCollisionShape(level,entry.getKey()).toAabbs()) {
    AABB world=shape.move(entry.getKey()).inflate(.001);
    for(BlockPos at:BlockPos.betweenClosed(net.minecraft.util.Mth.floor(world.minX),net.minecraft.util.Mth.floor(world.minY),net.minecraft.util.Mth.floor(world.minZ),net.minecraft.util.Mth.floor(world.maxX),net.minecraft.util.Mth.floor(world.maxY),net.minecraft.util.Mth.floor(world.maxZ))) {
     if(!level.hasChunkAt(at))return creationFailure(player,"component overhang reaches unloaded terrain.");
     if(blocks.containsKey(at))continue;
     var touching=level.getBlockState(at);
     if(forbidden(touching)||!touching.getCollisionShape(level,at).isEmpty())return creationFailure(player,"a ship component touches terrain outside the connected build at "+at.toShortString());
    }
   }
  }
  if(!exposed||wet*2<bottom.size())return creationFailure(player,"the ship must float at the water surface, with water beneath at least half its columns.");
  var hull=ShipHullCheck.inspect(level,blocks);if(!hull.safe())return creationFailure(player,hull.message());
  List<BuiltShipEntity.Part> parts=new ArrayList<>();
  for(var entry:blocks.entrySet()){
   var be=level.getBlockEntity(entry.getKey());parts.add(new BuiltShipEntity.Part(entry.getKey().subtract(helm),entry.getValue(),be==null?null:be.saveWithFullMetadata()));
  }
  BuiltShipEntity ship=ModEntities.BUILT_SHIP.get().create(level);if(ship==null)return creationFailure(player,"could not initialize ship.");
  ship.setPos(helm.getX()+.5,helm.getY(),helm.getZ()+.5);ship.initialize(player.getUUID(),blocks.get(helm).getValue(ShipPartBlock.FACING),parts);
  if(!BuiltShipEntity.nearby(level,ship.getBoundingBox()).stream().filter(other->other!=ship).toList().isEmpty())return creationFailure(player,"build overlaps another ship.");
  if(!net.satinmeat750112.armsandarmistice.war.WarEvents.allowShip(player,type,helm))return creationFailure(player,"war deployment not authorized.");
  if(!level.addFreshEntity(ship))return creationFailure(player,"could not spawn ship; blocks were left intact.");
  ship.setUboat(uboat);
  ship.captureCompartments();
  ship.rename(name,type);
  try{net.satinmeat750112.armsandarmistice.port.ShipSaves.saveDesign(ship,waterline-ship.getY());}catch(java.io.IOException error){ship.discard();return creationFailure(player,"could not save the ship design; source blocks were left intact: "+error.getMessage());}
  net.satinmeat750112.armsandarmistice.war.WarEvents.shipSpawned(player,type);
  // Remove block entities first so container onRemove callbacks cannot drop copied inventories.
  for(BlockPos p:blocks.keySet())level.removeBlockEntity(p);
  for(var entry:blocks.entrySet())level.setBlock(entry.getKey(),(entry.getValue().getFluidState().is(FluidTags.WATER)||entry.getKey().getY()<waterline)?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState(),18);
  player.startRiding(ship);if(uboat)player.sendSystemMessage(Component.literal("U-boat: E descend, Q rise, R helm menu. Close exterior hatches before diving. Fit batteries and charge them by driving on the surface; submerged movement uses battery power."));player.sendSystemMessage(Component.literal("Ship created ("+parts.size()+" blocks). W/S: forward/reverse, A/D: steer, Shift: dismount. Right-click near helm to board. /ship dock returns it to blocks."));return "";
 }
 public static boolean canMove(BuiltShipEntity ship,Vec3 position,float yaw){
  var level=ship.level();double radians=-Math.toRadians(yaw);int wet=0;
  AABB sweep=ship.getBoundingBox().minmax(ship.getBoundingBox().move(position.subtract(ship.position()))).inflate(2);
  var vehicles=new HashSet<net.minecraft.world.entity.Entity>(level.getEntities(ship,sweep,e->e instanceof BuiltShipEntity||e instanceof net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity||e instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity));
  vehicles.addAll(BuiltShipEntity.nearby(level,sweep));vehicles.remove(ship);

  for(var part:ship.parts()){
   Vec3 at=ship.transformed(new Vec3(part.offset().getX(),part.offset().getY()+.5,part.offset().getZ()),position,yaw);BlockPos p=BlockPos.containing(at);
   if(!level.hasChunkAt(p)||!level.hasChunkAt(p.below()))return false;
   if(level.getFluidState(p.below()).is(FluidTags.WATER))wet++;
   // Full block-cell clearance keeps the mobile build away from terrain and other ships.
   if(part.state().getCollisionShape(level,p).isEmpty())continue;
   AABB box=new AABB(at,at).inflate(.71,.49,.71);
   if(level.getBlockCollisions(ship,box).iterator().hasNext())return false;
   if(vehicles.stream().anyMatch(e->e.getBoundingBox().intersects(box)))return false;
   if(!level.getWorldBorder().isWithinBounds(p))return false;
  }
  if(wet==0)return false;
  // Broad boxes per solid component also cover models larger than one placement cell.
  float cosine=net.minecraft.util.Mth.cos((float)radians),sine=net.minecraft.util.Mth.sin((float)radians);
  for(AABB local:ship.localBoxes()) {
   AABB world=ship.transformedBox(local,position,yaw);
   if(level.getBlockCollisions(ship,world.deflate(.001)).iterator().hasNext())return false;
  }
  return true;
 }
 private static int dock(ServerPlayer p){
  if(!(p.getVehicle() instanceof BuiltShipEntity ship)||!ship.permitted(p))return fail(p,"board your ship at its helm first.");
  ship.flushEngines();
  ServerLevel level=p.serverLevel();int turns=Math.floorMod(Math.round(ship.getYRot()/90),4);var rotation=Rotation.values()[turns];BlockPos origin=ship.blockPosition();
  Map<BlockPos,BuiltShipEntity.Part> targets=new LinkedHashMap<>();
  for(var part:ship.parts()){
   BlockPos offset=part.offset().rotate(rotation);BlockPos at=origin.offset(offset);
   if(!level.hasChunkAt(at)||!empty(level.getBlockState(at))||!Territories.build(level,at,p))return fail(p,"cannot dock here: destination is blocked, unloaded or protected.");
   targets.put(at,part);
  }
  for(var e:targets.entrySet())level.setBlock(e.getKey(),e.getValue().state().rotate(rotation),18);
  for(var e:targets.entrySet())if(e.getValue().data()!=null){var be=level.getBlockEntity(e.getKey());if(be!=null){var tag=e.getValue().data().copy();tag.putInt("x",e.getKey().getX());tag.putInt("y",e.getKey().getY());tag.putInt("z",e.getKey().getZ());be.load(tag);be.setChanged();}}
  ship.ejectPassengers();ship.discard();for(BlockPos at:targets.keySet())level.updateNeighborsAt(at,level.getBlockState(at).getBlock());
  p.sendSystemMessage(Component.literal("Ship docked and restored to editable blocks."));return 1;
 }
}
