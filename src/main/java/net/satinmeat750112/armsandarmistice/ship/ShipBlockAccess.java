package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
import net.minecraft.world.InteractionHand;
/** Scoped block-space access: native interactions operate on ship parts, never terrain. */
public final class ShipBlockAccess {
 private static final ThreadLocal<ShipBlockAccess> CURRENT=new ThreadLocal<>();
 private static final Map<BlockEntity,java.lang.ref.WeakReference<ShipBlockAccess>> OWNERS=Collections.synchronizedMap(new WeakHashMap<>());
 public final BuiltShipEntity ship;private final BlockPos anchor;
 private List<BuiltShipEntity.Part> source;private final Map<BlockPos,BuiltShipEntity.Part> parts=new HashMap<>();
 private final Map<BlockPos,BlockEntity> entities=new HashMap<>();
 private boolean pending,pendingGeometry;private final Map<BlockPos,Long> pulses=new HashMap<>();private List<BuiltShipEntity.Part> ticking=List.of();
 public ShipBlockAccess(BuiltShipEntity ship){this.ship=ship;this.anchor=ship.blockPosition();}
 public static ShipBlockAccess current(Level level){var a=CURRENT.get();return a!=null&&a.ship.level()==level?a:null;}
 public static ShipBlockAccess owner(BlockEntity be){var ref=OWNERS.get(be);return ref==null?null:ref.get();}
 private void refresh(){if(source==ship.parts())return;source=ship.parts();parts.clear();for(var p:source)parts.put(p.offset(),p);ticking=source.stream().filter(p->p.state().getBlock() instanceof AbstractFurnaceBlock||p.state().getBlock() instanceof BrewingStandBlock).toList();
  entities.entrySet().removeIf(e->{var p=parts.get(e.getKey());boolean remove=p==null||p.state().getBlock()!=e.getValue().getBlockState().getBlock();if(remove){OWNERS.remove(e.getValue());e.getValue().setRemoved();}return remove;});
 }
 public BlockPos local(BlockPos p){return p.subtract(anchor);}
 public BlockPos position(BlockPos local){return anchor.offset(local);}
 public BlockState state(BlockPos p){refresh();var part=parts.get(local(p));return part==null?Blocks.AIR.defaultBlockState():part.state();}
 public BlockEntity entity(BlockPos p){refresh();BlockPos local=local(p);var part=parts.get(local);if(part==null||!(part.state().getBlock() instanceof EntityBlock factory))return null;
  return entities.computeIfAbsent(local,k->{var be=factory.newBlockEntity(p,part.state());if(be!=null){be.setLevel(ship.level());if(part.data()!=null){var tag=part.data().copy();tag.putInt("x",p.getX());tag.putInt("y",p.getY());tag.putInt("z",p.getZ());be.load(tag);}OWNERS.put(be,new java.lang.ref.WeakReference<>(this));}return be;});
 }
 public boolean set(BlockPos p,BlockState state){refresh();var local=local(p);var old=parts.get(local);if(old==null)return false;
  if(!old.state().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)||!state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)||old.state().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT,state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT))!=state)pendingGeometry=true;
  if(state.getBlock() instanceof ButtonBlock&&state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED))pulses.put(local,ship.level().getGameTime()+30);
  parts.put(local,new BuiltShipEntity.Part(local,state,old.data()));var be=entities.get(local);if(be!=null)be.setBlockState(state);pending=true;return true;
 }
 public <T>T run(Supplier<T> task){var old=CURRENT.get();CURRENT.set(this);try{return task.get();}finally{CURRENT.set(old);if(old!=this)commit();}}
 private void commit(){if(!pending)return;pending=false;flush();var next=parts.values().stream().filter(p->!p.state().isAir()).toList();if(pendingGeometry)ship.replaceParts(next,null,null);else ship.updateVisualStates(next);pendingGeometry=false;source=null;}
 public void flush(){refresh();for(var e:entities.entrySet()){var p=parts.get(e.getKey());if(p!=null&&p.data()!=null){var data=e.getValue().saveWithFullMetadata();for(var key:new ArrayList<>(p.data().getAllKeys()))p.data().remove(key);p.data().merge(data);}}}
 public boolean valid(Player player,BlockPos local,double reach){refresh();return !ship.isRemoved()&&ship.level()==player.level()&&ship.permitted(player)&&parts.containsKey(local)&&player.distanceToSqr(ship.localToWorld(new Vec3(local.getX(),local.getY()+.5,local.getZ())))<=reach*reach;}
 public ContainerLevelAccess access(BlockPos p){return new Access(this,local(p));}
 public record Access(ShipBlockAccess blocks,BlockPos local) implements ContainerLevelAccess {
  public <T>Optional<T> evaluate(BiFunction<Level,BlockPos,T> action){return blocks.run(()->Optional.ofNullable(action.apply(blocks.ship.level(),blocks.position(local))));}
  public boolean valid(Player player){return blocks.valid(player,local,8);}
 }
 private static final Map<ServerPlayer,Long> LAST_USE=new WeakHashMap<>();
 public static void use(ServerPlayer player,int id){long tick=player.level().getGameTime();var last=LAST_USE.get(player);if(last!=null&&tick-last<2)return;LAST_USE.put(player,tick);var hit=ShipEditing.pick(player);if(hit==null||hit.ship().getId()!=id||!hit.ship().permitted(player)||player.isSpectator())return;
  var ship=hit.ship();var world=BlockPos.containing(hit.point());if(!net.satinmeat750112.armsandarmistice.claims.Territories.build(player.level(),world,player))return;
  var a=ship.blockAccess();a.run(()->{var p=a.position(hit.part().offset());var state=a.state(p);var point=ship.worldToLocal(hit.point()).add(a.anchor.getX()+.5,a.anchor.getY(),a.anchor.getZ()+.5);
   var provider=state.getMenuProvider(ship.level(),p);
   if(provider!=null)player.openMenu(provider);
   else if(state.getBlock() instanceof net.satinmeat750112.armsandarmistice.naval.NavalBlock||state.getBlock() instanceof UboatBatteryBlock||state.getBlock() instanceof ShipFuelStorageBlock||state.getBlock() instanceof ShipEngineBlock||ShipConstruction.surface(state)||state.getBlock() instanceof SignalLightBlock||state.getBlock() instanceof DoorBlock||state.getBlock() instanceof TrapDoorBlock||state.getBlock() instanceof FenceGateBlock||state.getBlock() instanceof LeverBlock||state.getBlock() instanceof ButtonBlock)state.use(ship.level(),player,InteractionHand.MAIN_HAND,new BlockHitResult(point,hit.face(),p,false));
   else player.displayClientMessage(net.minecraft.network.chat.Component.literal("This block's interaction is not supported on moving ships yet."),true);
   return null;});a.flush();
 }
 @SuppressWarnings({"rawtypes","unchecked"}) public void tick(){refresh();
  if(!pulses.isEmpty())for(var entry:new ArrayList<>(pulses.entrySet()))if(ship.level().getGameTime()>=entry.getValue()){pulses.remove(entry.getKey());run(()->{var p=position(entry.getKey());var s=state(p);if(s.getBlock() instanceof ButtonBlock)set(p,s.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED,false));return null;});}

  // Only player-operated processing blocks tick; no unsolicited redstone/automation simulation.
  for(var part:ticking){
   run(()->{BlockPos p=position(part.offset());var be=entity(p);if(be!=null){var ticker=((EntityBlock)part.state().getBlock()).getTicker(ship.level(),state(p),(BlockEntityType)be.getType());if(ticker!=null)ticker.tick(ship.level(),p,state(p),be);}return null;});
  }
 }
}
