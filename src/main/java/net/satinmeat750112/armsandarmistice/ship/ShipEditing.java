package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;
import net.satinmeat750112.armsandarmistice.claims.Territories;
public final class ShipEditing {
 public record Hit(BuiltShipEntity ship,BuiltShipEntity.Part part,Direction face,Vec3 point,double distance){}
 private record Probe(BuiltShipEntity.Part part,AABB box){}
 private record Geometry(List<BuiltShipEntity.Part> source,List<Probe> probes){}
 private static final Map<BuiltShipEntity,Geometry> GEOMETRY=Collections.synchronizedMap(new WeakHashMap<>());
 private static List<Probe> probes(BuiltShipEntity ship){var cache=GEOMETRY.get(ship);if(cache!=null&&cache.source==ship.parts())return cache.probes;List<Probe> list=new ArrayList<>();for(var p:ship.parts()){var shape=p.state().getShape(ship.level(),ship.blockPosition());for(AABB b:shape.toAabbs())list.add(new Probe(p,b.move(p.offset().getX()-.5,p.offset().getY(),p.offset().getZ()-.5)));}GEOMETRY.put(ship,new Geometry(ship.parts(),List.copyOf(list)));return list;}
 public static Hit pick(Player player){double reach=player.isCreative()?6:4.5;Vec3 start=player.getEyePosition(),end=start.add(player.getLookAngle().scale(reach));var wall=player.level().clip(new ClipContext(start,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));double max=wall.getType()==HitResult.Type.MISS?reach*reach:start.distanceToSqr(wall.getLocation());Hit best=null;
  for(var ship:BuiltShipEntity.nearby(player.level(),new AABB(start,end).inflate(.1))){Vec3 a=ship.worldToLocal(start),b=ship.worldToLocal(end);for(var probe:probes(ship)){var point=probe.box.clip(a,b);if(point.isEmpty())continue;Vec3 q=point.get();double distance=a.distanceToSqr(q);if(distance>max+.0001)continue;max=distance;best=new Hit(ship,probe.part,face(probe.box,q),ship.localToWorld(q),distance);}}
  return best;
 }
 private static Direction face(AABB b,Vec3 q){double[] d={Math.abs(q.y-b.minY),Math.abs(q.y-b.maxY),Math.abs(q.z-b.minZ),Math.abs(q.z-b.maxZ),Math.abs(q.x-b.minX),Math.abs(q.x-b.maxX)};int best=0;for(int i=1;i<6;i++)if(d[i]<d[best])best=i;return Direction.values()[best];}
 private static final Map<ServerPlayer,Long> LAST_EDIT=new WeakHashMap<>();
 private static final Map<ServerPlayer,Mining> MINING=new WeakHashMap<>();
 private record Mining(UUID ship,BlockPos pos,ItemStack tool,float progress,long tick){}
 public static void edit(ServerPlayer player,int id,boolean place){
  if(!player.getAbilities().mayBuild||player.isSpectator())return;long now=player.level().getGameTime();if(Objects.equals(LAST_EDIT.put(player,now),now))return;Hit hit=pick(player);if(hit==null||hit.ship.getId()!=id||!hit.ship.permitted(player))return;var ship=hit.ship;BlockPos world=BlockPos.containing(ship.localToWorld(new Vec3(hit.part.offset().getX(),hit.part.offset().getY()+.5,hit.part.offset().getZ())));
  if(!Territories.build(player.level(),world,player))return;
  if(place){place(player,hit);return;}
  var state=hit.part.state();if(state.getDestroySpeed(player.level(),world)<0)return;long tick=player.level().getGameTime();ItemStack tool=player.getMainHandItem();var old=MINING.get(player);float progress=0;int elapsed=1;
  if(old!=null&&old.ship.equals(ship.getUUID())&&old.pos.equals(hit.part.offset())&&ItemStack.isSameItemSameTags(tool,old.tool)&&tick-old.tick<=6){if(tick<=old.tick)return;progress=old.progress;elapsed=(int)Math.min(4,tick-old.tick);}
  progress+=state.getDestroyProgress(player,player.level(),world)*elapsed;
  if(!player.isCreative()&&progress<1){MINING.put(player,new Mining(ship.getUUID(),hit.part.offset(),tool.copy(),progress,tick));if(tick%8==0)player.displayClientMessage(Component.literal("Breaking: "+Math.round(progress*100)+"%"),true);return;}
  MINING.remove(player);ship.flushEngines();var lootPart=hit.part;if(state.getBlock() instanceof WallHatch&&state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER){var lower=hit.part.offset().below();lootPart=ship.parts().stream().filter(p->p.offset().equals(lower)).findFirst().orElse(hit.part);}var next=new ArrayList<>(ship.parts());next.remove(hit.part);if(state.getBlock() instanceof WallHatch){BlockPos peer=hit.part.offset().relative(state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER?Direction.UP:Direction.DOWN);next.removeIf(p->p.offset().equals(peer)&&p.state().getBlock() instanceof WallHatch);}ship.replaceParts(next,state,null);
  if(!player.isCreative()){
   BlockEntity be=blockEntity(lootPart.state(),world,lootPart.data(),player.serverLevel());
   if(player.hasCorrectToolForDrops(state))for(ItemStack drop:Block.getDrops(lootPart.state(),player.serverLevel(),world,be,player,tool))drop(ship,hit.point,drop);
   if(be instanceof net.minecraft.world.Container inventory && !(state.getBlock() instanceof ShulkerBoxBlock) && !(state.getBlock() instanceof net.satinmeat750112.armsandarmistice.crate.CrateBlock))for(int i=0;i<inventory.getContainerSize();i++)drop(ship,hit.point,inventory.getItem(i).copy());
   if(be!=null && !(be instanceof net.minecraft.world.Container) && !(state.getBlock() instanceof ShulkerBoxBlock) && !(state.getBlock() instanceof net.satinmeat750112.armsandarmistice.crate.CrateBlock))be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER).ifPresent(inventory->{for(int i=0;i<inventory.getSlots();i++)drop(ship,hit.point,inventory.getStackInSlot(i).copy());});
   tool.hurtAndBreak(1,player,p->p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
  }
  player.level().playSound(null,hit.point.x,hit.point.y,hit.point.z,state.getSoundType().getBreakSound(),net.minecraft.sounds.SoundSource.BLOCKS,1,1);
  if(!ship.isRemoved()&&!ship.hasRequiredComponents())player.displayClientMessage(Component.literal("Ship stopped: missing a required component."),true);
 }
 private static void drop(BuiltShipEntity ship,Vec3 at,ItemStack stack){if(!stack.isEmpty())ship.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(ship.level(),at.x,at.y+.2,at.z,stack));}
 private static BlockEntity blockEntity(BlockState state,BlockPos pos,net.minecraft.nbt.CompoundTag data,Level level){if(!(state.getBlock() instanceof EntityBlock factory))return null;var be=factory.newBlockEntity(pos,state);if(be!=null){be.setLevel(level);if(data!=null){var tag=data.copy();tag.putInt("x",pos.getX());tag.putInt("y",pos.getY());tag.putInt("z",pos.getZ());be.load(tag);}}return be;}
 private static void place(ServerPlayer player,Hit hit){var ship=hit.ship;ItemStack stack=player.getMainHandItem();if(net.satinmeat750112.armsandarmistice.economy.EconomyService.locked(player,stack))return;if(!(stack.getItem() instanceof BlockItem item))return;BlockPos target=hit.part.offset().relative(hit.face);
  if(ship.parts().size()>=ShipAssembly.MAX_BLOCKS||Math.abs(target.getX())>48||Math.abs(target.getY())>48||Math.abs(target.getZ())>48||ship.parts().stream().anyMatch(p->p.offset().equals(target)))return;
  var block=item.getBlock();if(!ShipConstruction.allowed(block.defaultBlockState(),player)){player.displayClientMessage(Component.literal("Use armor frames for ship construction. Apply this block to a frame to customize it."),true);return;}if(block instanceof DoorBlock&&!(block instanceof WallHatch)||block instanceof BedBlock||block instanceof DoublePlantBlock){player.displayClientMessage(Component.literal("Place multi-block structures before creating the ship."),true);return;}
  Vec3 center=ship.localToWorld(new Vec3(target.getX(),target.getY()+.5,target.getZ()));BlockPos world=BlockPos.containing(center);if(!ship.level().hasChunkAt(world)||!ship.level().getWorldBorder().isWithinBounds(world)||!Territories.build(player.level(),world,player))return;
  var existing=ship.level().getBlockState(world);if(!existing.canBeReplaced()&&!existing.isAir())return;
  Direction face=Direction.getNearest(new Vec3(hit.face.getStepX(),hit.face.getStepY(),hit.face.getStepZ()).yRot((float)-Math.toRadians(ship.getYRot())).x,hit.face.getStepY(),new Vec3(hit.face.getStepX(),hit.face.getStepY(),hit.face.getStepZ()).yRot((float)-Math.toRadians(ship.getYRot())).z);
  var context=new BlockPlaceContext(player,InteractionHand.MAIN_HAND,stack,new BlockHitResult(hit.point,face,world.relative(face.getOpposite()),false));BlockState state;
  if(block instanceof WallHatch||block instanceof FloorHatch){
   var access=ship.blockAccess();var localPoint=ship.worldToLocal(hit.point).add(access.position(BlockPos.ZERO).getX()+.5,access.position(BlockPos.ZERO).getY(),access.position(BlockPos.ZERO).getZ()+.5);
   var localContext=new BlockPlaceContext(player,InteractionHand.MAIN_HAND,stack,new BlockHitResult(localPoint,hit.face,access.position(hit.part.offset()),false)){
    @Override public BlockPos getClickedPos(){return access.position(target);}
    @Override public Direction getHorizontalDirection(){return Direction.fromYRot(player.getYRot()-ship.getYRot());}
   };
   state=access.run(()->block.getStateForPlacement(localContext));
  }else state=block.getStateForPlacement(context);
  if(state==null)return;state=BuiltShipEntity.canonical(state);
  if(!(block instanceof WallHatch)&&!(block instanceof FloorHatch)&&state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))state=state.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.fromYRot(state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()-ship.getYRot()));
  if(state.hasProperty(BlockStateProperties.WATERLOGGED))state=state.setValue(BlockStateProperties.WATERLOGGED,false);
  if(block instanceof WallHatch&&(ship.parts().size()+2>ShipAssembly.MAX_BLOCKS||target.getY()>=48||ship.parts().stream().anyMatch(p->p.offset().equals(target.above())))){player.displayClientMessage(Component.literal("The hatch needs two clear blocks."),true);return;}
  // Do not embed new solid blocks in players, mobs, terrain or another craft.
  var placementShape=state.getCollisionShape(ship.level(),world);if(block instanceof WallHatch)placementShape=net.minecraft.world.phys.shapes.Shapes.or(placementShape,state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER).getCollisionShape(ship.level(),world.above()).move(0,1,0));
  for(AABB box:placementShape.toAabbs()){
   AABB local=box.move(target.getX()-.5,target.getY(),target.getZ()-.5);AABB bounds=null;for(int i=0;i<8;i++){Vec3 p=ship.localToWorld(new Vec3((i&1)==0?local.minX:local.maxX,(i&2)==0?local.minY:local.maxY,(i&4)==0?local.minZ:local.maxZ));AABB point=new AABB(p,p);bounds=bounds==null?point:bounds.minmax(point);}
   if(ship.level().getBlockCollisions(ship,bounds.deflate(.001)).iterator().hasNext()||!ship.level().getEntities(ship,bounds.deflate(.001),e->!e.isSpectator()&&!(e instanceof net.minecraft.world.entity.item.ItemEntity)&&!(e instanceof net.minecraft.world.entity.projectile.Projectile)).isEmpty())return;
  }
  var be=blockEntity(state,world,BlockItem.getBlockEntityData(stack),ship.level());var data=be==null?null:be.saveWithFullMetadata();var next=new ArrayList<>(ship.parts());next.add(new BuiltShipEntity.Part(target,state,data));if(block instanceof WallHatch)next.add(new BuiltShipEntity.Part(target.above(),state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),new net.minecraft.nbt.CompoundTag()));ship.replaceParts(next,null,state);if(!player.isCreative())stack.shrink(1);
  ship.level().playSound(null,center.x,center.y,center.z,state.getSoundType().getPlaceSound(),net.minecraft.sounds.SoundSource.BLOCKS,1,1);
 }
}
