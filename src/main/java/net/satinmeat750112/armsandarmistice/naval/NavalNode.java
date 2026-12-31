package net.satinmeat750112.armsandarmistice.naval;
import java.util.*;import net.minecraft.core.*;import net.minecraft.nbt.*;import net.minecraft.world.level.block.entity.*;import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;import software.bernie.geckolib.core.animation.*;import software.bernie.geckolib.util.GeckoLibUtil;
public class NavalNode extends BlockEntity implements GeoBlockEntity {
 public UUID id=UUID.randomUUID(),owner;public final List<CompoundTag> links=new ArrayList<>();public long readyAt,lastShot=-1000;public int barrel;public final long[] barrelReady=new long[NavalGunType.MAX_BARRELS],barrelShot={-1000,-1000,-1000,-1000};public float yaw,pitch;public String visualOverride;
 private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 public NavalNode(BlockPos p,BlockState s){super(NavalContent.NODE.get(),p,s);}
 public boolean gun(){return getBlockState().getBlock() instanceof NavalBlock block&&block.gun;}
 public NavalGunType kind(){return NavalGunType.from(getBlockState());}
 public String asset(){return visualOverride!=null?visualOverride:gun()?kind().asset:"gun_control_station";}
 public void changed(){setChanged();var a=net.satinmeat750112.armsandarmistice.ship.ShipBlockAccess.owner(this);if(a!=null)a.flush();else if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
 @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);t.putUUID("NavalId",id);if(owner!=null)t.putUUID("NavalOwner",owner);ListTag list=new ListTag();links.forEach(v->list.add(v.copy()));t.put("GunLinks",list);t.putLong("ReadyAt",readyAt);t.putLong("LastShot",lastShot);t.putInt("Barrel",barrel);t.putLongArray("BarrelReady",barrelReady);t.putLongArray("BarrelShot",barrelShot);t.putFloat("GunYaw",yaw);t.putFloat("GunPitch",pitch);}
 @Override public void load(CompoundTag t){super.load(t);if(t.hasUUID("NavalId"))id=t.getUUID("NavalId");owner=t.hasUUID("NavalOwner")?t.getUUID("NavalOwner"):null;links.clear();for(var v:t.getList("GunLinks",10))if(links.size()<32)links.add(((CompoundTag)v).copy());readyAt=t.getLong("ReadyAt");lastShot=t.contains("LastShot")?t.getLong("LastShot"):-1000;barrel=t.getInt("Barrel");var shots=t.getLongArray("BarrelShot");for(int i=0;i<NavalGunType.MAX_BARRELS;i++)barrelShot[i]=i<shots.length?shots[i]:-1000;var loaded=t.getLongArray("BarrelReady");for(int i=0;i<NavalGunType.MAX_BARRELS;i++)barrelReady[i]=i<loaded.length?loaded[i]:i<kind().barrels?readyAt:0;yaw=t.getFloat("GunYaw");pitch=t.getFloat("GunPitch");}
 @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
 @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar c){c.add(new AnimationController<>(this,"idle",0,s->s.setAndContinue(RawAnimation.begin().thenLoop("idle"))));}
 @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(){return new net.minecraft.world.phys.AABB(worldPosition).inflate(gun()?16:5);}
}
