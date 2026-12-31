package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.world.entity.*;import net.minecraft.world.level.Level;import net.minecraft.world.phys.Vec3;import net.minecraft.nbt.CompoundTag;import net.minecraft.server.level.ServerPlayer;import net.satinmeat750112.armsandarmistice.ship.ShipBlockAccess;
public final class NavalSeat extends Entity {
 private NavalNode station;private Vec3 next;private int lerp;private float nextYaw;
 public NavalSeat(EntityType<? extends NavalSeat> type,Level level){super(type,level);noPhysics=true;setNoGravity(true);}
 public static boolean sit(ServerPlayer p,NavalNode n){if(p.getVehicle() instanceof NavalSeat old&&old.station==n)return true;
  for(var seat:p.level().getEntitiesOfClass(NavalSeat.class,new net.minecraft.world.phys.AABB(NavalControl.position(n),NavalControl.position(n)).inflate(2)))if(seat.station==n&&!seat.getPassengers().isEmpty())return false;
  var seat=NavalContent.SEAT.get().create(p.level());seat.station=n;seat.anchor();if(!p.level().addFreshEntity(seat))return false;if(!p.startRiding(seat,true)){seat.discard();return false;}return true;
 }
 private boolean valid(){if(station==null||station.isRemoved())return false;var a=ShipBlockAccess.owner(station);return a==null?level().getBlockEntity(station.getBlockPos())==station:!a.ship.isRemoved()&&a.entity(station.getBlockPos())==station;}
 private void anchor(){var a=ShipBlockAccess.owner(station);Vec3 pos;if(a==null)pos=Vec3.atBottomCenterOf(station.getBlockPos()).add(0,11.5/16,0);else{var at=a.local(station.getBlockPos());pos=a.ship.localToWorld(new Vec3(at.getX(),at.getY()+11.5/16,at.getZ()));}setPos(pos);setYRot(station.getBlockState().getValue(NavalBlock.FACING).toYRot()+(a==null?0:a.ship.getYRot()));}
 @Override public void tick(){super.tick();if(level().isClientSide){if(lerp>0){setPos(position().lerp(next,1.0/lerp));setYRot(net.minecraft.util.Mth.rotLerp(1F/lerp,getYRot(),nextYaw));lerp--;}return;}if(!valid()||getPassengers().isEmpty()){discard();return;}anchor();}
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){next=new Vec3(x,y,z);nextYaw=yaw;lerp=Math.max(1,steps);}
 @Override public double getPassengersRidingOffset(){return -.55;}
 @Override protected boolean canAddPassenger(Entity e){return getPassengers().isEmpty();}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity e){return position().add(Vec3.directionFromRotation(0,getYRot()+90).scale(1.25)).add(0,.2,0);}
 @Override protected void defineSynchedData(){}@Override protected void readAdditionalSaveData(CompoundTag t){}@Override protected void addAdditionalSaveData(CompoundTag t){}
 @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket(){return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);}
}
