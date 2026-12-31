package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.world.entity.*;import net.minecraft.world.level.*;import net.minecraft.world.phys.*;import net.minecraft.world.item.*;import net.minecraft.world.entity.player.Player;import net.minecraft.server.level.ServerPlayer;import net.minecraft.network.syncher.*;import net.minecraft.nbt.CompoundTag;import net.minecraft.core.BlockPos;import net.minecraft.world.*;import net.minecraft.network.chat.Component;
import net.satinmeat750112.armsandarmistice.item.Moditems;import net.satinmeat750112.armsandarmistice.projectile.*;
public final class KatyushaEntity extends KubelwagenEntity {
 public static final int CAPACITY=16;
 public static final float MIN_ELEVATION=4,MAX_ELEVATION=45,MAX_TRAVERSE=10,AUTHORED_ELEVATION=20;
 private static final EntityDataAccessor<Boolean> FIRING_MODE=SynchedEntityData.defineId(KatyushaEntity.class,EntityDataSerializers.BOOLEAN),SALVO=SynchedEntityData.defineId(KatyushaEntity.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<BlockPos> LOCKED_TARGET=SynchedEntityData.defineId(KatyushaEntity.class,EntityDataSerializers.BLOCK_POS);
 private float cameraYaw,cameraPitch=20;private long lastAimPacket=-1;
 public boolean firingMode(){return entityData.get(FIRING_MODE);}public boolean firingSalvo(){return entityData.get(SALVO);}
 public Vec3 cameraPosition(){return position().add(0,40,0);}
 public void toggleFiringMode(ServerPlayer player){
  if(!isDriver(player))return;
  if(firingSalvo()){player.displayClientMessage(Component.literal("Wait for the salvo to finish."),true);return;}
  if(!firingMode()&&Math.abs(speed())>.002){player.displayClientMessage(Component.literal("Stop the Katyusha before entering firing mode."),true);return;}
  entityData.set(FIRING_MODE,!firingMode());cameraYaw=getYRot();cameraPitch=20;super.drive(0,0,false);
 }
 public void aimCamera(ServerPlayer player,float yaw,float pitch){
  if(!isDriver(player)||!firingMode()||firingSalvo()||!Float.isFinite(yaw)||!Float.isFinite(pitch)||lastAimPacket==level().getGameTime())return;
  lastAimPacket=level().getGameTime();cameraYaw=net.minecraft.util.Mth.wrapDegrees(yaw);cameraPitch=net.minecraft.util.Mth.clamp(pitch,5,85);
 }
 public static boolean withinLimits(float yaw,float pitch){return Float.isFinite(yaw)&&Float.isFinite(pitch)&&Math.abs(yaw)<=MAX_TRAVERSE&&pitch>=MIN_ELEVATION&&pitch<=MAX_ELEVATION;}
 private float[] targetAngles(Vec3 target){var v=trajectory(position().add(PIVOT.yRot((float)-Math.toRadians(getYRot()))),target);return v==null?null:new float[]{(float)net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(-v.x,v.z))-getYRot()),(float)Math.toDegrees(Math.atan2(v.y,v.horizontalDistance()))};}

 private static final EntityDataAccessor<Integer> LOADED=SynchedEntityData.defineId(KatyushaEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> AIM_YAW=SynchedEntityData.defineId(KatyushaEntity.class,EntityDataSerializers.FLOAT),AIM_PITCH=SynchedEntityData.defineId(KatyushaEntity.class,EntityDataSerializers.FLOAT);
 private static final Vec3 PIVOT=new Vec3(0.0,0.9700831249999999,-2.15013625);
 private static final Vec3[] MOUNTS={new Vec3(-1.4951479887406665,2.108608187360277,-3.7370378693993773),new Vec3(-1.4951479887406665,1.7804831873602773,-3.5964128693993773),new Vec3(0.09860201125933353,2.108608187360277,-3.7370378693993773),new Vec3(0.09860201125933361,1.7804831873602773,-3.5964128693993773),new Vec3(-0.6513979887406665,2.108608187360277,-3.7370378693993773),new Vec3(-0.6513979887406663,1.7804831873602773,-3.5964128693993773),new Vec3(0.9423520112593335,2.108608187360277,-3.7370378693993773),new Vec3(0.9423520112593337,1.7804831873602773,-3.5964128693993773),new Vec3(-1.0888979887406665,2.1086081873602773,-3.7370378693993773),new Vec3(-1.0888979887406665,1.7804831873602773,-3.5964128693993773),new Vec3(0.5048520112593335,2.108608187360277,-3.7370378693993773),new Vec3(0.5048520112593337,1.7804831873602773,-3.5964128693993773),new Vec3(-0.24514798874066643,2.108608187360277,-3.7370378693993773),new Vec3(-0.24514798874066634,1.7804831873602773,-3.5964128693993773),new Vec3(1.3486020112593335,2.108608187360277,-3.7370378693993773),new Vec3(1.3486020112593335,1.7804831873602773,-3.5964128693993773)};
 private static final double[][] SEATS={{-6.25,15.747,-8.398},{7.75,15.747,-8.398}};
 private Vec3 volleyTarget;private int volleyRemaining,nextShot;private long readyAt;private boolean detonating;
 public KatyushaEntity(EntityType<? extends KatyushaEntity> type,Level level){super(type,level);}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(LOADED,0);entityData.define(AIM_YAW,0F);entityData.define(AIM_PITCH,AUTHORED_ELEVATION);entityData.define(FIRING_MODE,false);entityData.define(SALVO,false);entityData.define(LOCKED_TARGET,BlockPos.ZERO);}
 public int loadedRockets(){return entityData.get(LOADED);}public float launcherYaw(){return entityData.get(AIM_YAW);}public float launcherPitch(){return entityData.get(AIM_PITCH);}
 @Override protected double[][] seatPositions(){return SEATS;} @Override protected Item vehicleItem(){return Moditems.KATYUSHA.get();} @Override protected Item defaultSpare(){return null;} @Override protected boolean hasAlternatePaint(){return false;}
 @Override public float maxForwardSpeed(){return .42F;} @Override public float maxReverseSpeed(){return .16F;} @Override protected float acceleration(){return .0045F;} @Override protected float steeringRate(){return 1.5F;}
 @Override public void drive(float turn,float forward,boolean active){super.drive(firingMode()?0:turn,firingMode()?0:forward,firingMode()?false:active);}
 public boolean loadRocket(ItemStack stack){if(servicePercent(5)==0||loadedRockets()>=CAPACITY||!stack.is(Moditems.M13_ROCKET.get())||volleyRemaining>0)return false;stack.shrink(1);entityData.set(LOADED,loadedRockets()+1);return true;}
 @Override public InteractionResult interact(Player player,InteractionHand hand){
  if(player.getItemInHand(hand).is(Moditems.M13_ROCKET.get())){if(!level().isClientSide)loadRocket(player.getItemInHand(hand));return InteractionResult.sidedSuccess(level().isClientSide);}
  var result=super.interact(player,hand);
  if(!level().isClientSide&&player.getVehicle()==this&&!player.getPersistentData().getBoolean("AA_KatyushaGuide2")){player.getPersistentData().putBoolean("AA_KatyushaGuide2",true);player.sendSystemMessage(Component.literal("Katyusha: stop, press V (rebindable) to switch driving/firing. Mouse aims from the overhead camera; right-click fires a salvo. Launcher traverse is limited: turn the truck to aim farther sideways. Load M13 rockets by right-clicking with them or putting them in the truck inventory. Loaded rockets explode if the truck is damaged."));}return result;
 }
 @Override public void tick(){if(firingMode())super.drive(0,0,false);super.tick();if(level().isClientSide||!isAlive())return;
  var pilot=getPassengers().stream().filter(e->e instanceof Player p&&isDriver(p)).findFirst().orElse(null);
  if(pilot==null||servicePercent(4)==0||servicePercent(5)==0){entityData.set(FIRING_MODE,false);volleyRemaining=0;volleyTarget=null;}
  if(firingMode()&&volleyRemaining==0){Vec3 aim=aimTarget((Player)pilot);if(aim!=null){float[] angles=targetAngles(aim);if(angles!=null){entityData.set(AIM_YAW,net.minecraft.util.Mth.approach(launcherYaw(),net.minecraft.util.Mth.clamp(angles[0],-MAX_TRAVERSE,MAX_TRAVERSE),.25F));entityData.set(AIM_PITCH,net.minecraft.util.Mth.approach(launcherPitch(),net.minecraft.util.Mth.clamp(angles[1],MIN_ELEVATION,MAX_ELEVATION),.2F));}}}

  if(volleyRemaining>0){if(getPassengers().stream().noneMatch(e->e instanceof Player p&&isDriver(p))){volleyRemaining=0;volleyTarget=null;}else if(--nextShot<=0){fireRocket();nextShot=10;}}
  else if(Math.abs(speed())<.02&&tickCount%10==0&&loadedRockets()<CAPACITY){for(int i=1;i<getStorage().getContainerSize();i++)if(loadRocket(getStorage().getItem(i))){getStorage().setChanged();break;}}
  entityData.set(SALVO,volleyRemaining>0);
 }
 public void requestVolley(ServerPlayer player){
  if(servicePercent(4)==0||servicePercent(5)==0||!firingMode()||!isDriver(player)||Math.abs(speed())>.002||volleyRemaining>0||loadedRockets()==0||level().getGameTime()<readyAt)return;
  Vec3 aim=aimTarget(player);
  if(aim==null){player.displayClientMessage(Component.literal("Aim at loaded terrain at least 32 blocks away."),true);return;}
  float[] angles=targetAngles(aim);
  if(angles==null||!withinLimits(angles[0],angles[1])){player.displayClientMessage(Component.literal("Target outside launcher limits. Reposition the truck."),true);return;}
  if(Math.abs(angles[0]-launcherYaw())>1||Math.abs(angles[1]-launcherPitch())>1){player.displayClientMessage(Component.literal("Launcher is still aligning."),true);return;}
  entityData.set(LOCKED_TARGET,BlockPos.containing(aim));entityData.set(SALVO,true);
  volleyTarget=aim;volleyRemaining=loadedRockets();nextShot=1;readyAt=level().getGameTime()+200;getPersistentData().putUUID("AA_Firer",player.getUUID());
 }
 /** Shared client preview/server firing ray; never requests unloaded chunks. */
 public Vec3 aimTarget(net.minecraft.world.entity.player.Player player){
  if(!firingMode())return null;
  return cameraTarget(cameraYaw,cameraPitch);
 }
 public Vec3 cameraTarget(float yaw,float pitch){
  if(firingSalvo())return level().isClientSide?Vec3.atBottomCenterOf(entityData.get(LOCKED_TARGET)):volleyTarget;
  Vec3 eye=cameraPosition(),look=Vec3.directionFromRotation(pitch,yaw);double range=0;
  for(int d=1;d<=256;d++){if(!level().hasChunkAt(BlockPos.containing(eye.add(look.scale(d)))))break;range=d;}
  if(range<32)return null;
  var hit=level().clip(new ClipContext(eye,eye.add(look.scale(range)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
  return hit.getType()==HitResult.Type.MISS||hit.getLocation().distanceTo(position())<32?null:hit.getLocation();
 }
 public static Vec3 scatter(Vec3 target,net.minecraft.util.RandomSource random){return target.add(random.nextDouble()*50-25,0,random.nextDouble()*50-25);}
 public static Vec3 trajectory(Vec3 from,Vec3 target){
  Vec3 d=target.subtract(from);double horizontal=d.horizontalDistance();if(horizontal<1)return null;
  double v=ProjectileLibrary.M13_ROCKET.speed(),g=ProjectileLibrary.M13_ROCKET.gravity(),disc=v*v*v*v-g*(g*horizontal*horizontal+2*d.y*v*v);if(disc<0)return null;
  double angle=Math.atan((v*v-Math.sqrt(disc))/(g*horizontal));return new Vec3(d.x/horizontal*v*Math.cos(angle),v*Math.sin(angle),d.z/horizontal*v*Math.cos(angle));
 }
 private Vec3 mount(int slot){Vec3 p=MOUNTS[Math.max(0,Math.min(15,slot))].subtract(PIVOT).xRot((float)Math.toRadians(launcherPitch()-AUTHORED_ELEVATION)).yRot((float)-Math.toRadians(launcherYaw())).add(PIVOT);return p.yRot((float)-Math.toRadians(getYRot())).add(position());}
 private void fireRocket(){
  if(volleyTarget==null||loadedRockets()==0){volleyRemaining=0;return;}
  Vec3 target=scatter(volleyTarget,random);BlockPos at=BlockPos.containing(target);if(!level().hasChunkAt(at)){volleyRemaining--;return;}
  target=new Vec3(target.x,level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,at.getX(),at.getZ()),target.z);
  int slot=loadedRockets()-1;Vec3 from=mount(slot),velocity=trajectory(from,target);if(velocity==null){volleyRemaining--;return;}

  from=mount(slot).add(velocity.normalize().scale(.85));velocity=trajectory(from,target);if(velocity==null){volleyRemaining--;return;}
  var shell=ProjectileLibrary.launch(level(),this,ProjectileLibrary.M13_ROCKET,from,velocity);if(getPersistentData().hasUUID("AA_Firer"))shell.getPersistentData().putUUID("AA_Firer",getPersistentData().getUUID("AA_Firer"));
  entityData.set(LOADED,loadedRockets()-1);volleyRemaining--;level().playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH,net.minecraft.sounds.SoundSource.HOSTILE,3, .65F);
 }
 @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
  int rounds=loadedRockets();if(level().isClientSide||detonating||rounds==0||amount<=0||isInvulnerableTo(source))return super.hurt(source,amount);
  detonating=true;entityData.set(LOADED,0);volleyRemaining=0;getPersistentData().putBoolean("KatyushaCookoff",true);Vec3 center=position().add(0,1.8,0);ejectPassengers();
  net.satinmeat750112.armsandarmistice.projectile.KatyushaBlast.explode(level(),this,center);getStorage().clearContent();discard();return true;
 }
 @Override protected void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putInt("LoadedRockets",loadedRockets());tag.putFloat("LauncherYaw",launcherYaw());tag.putFloat("LauncherPitch",launcherPitch());tag.putLong("LauncherReady",readyAt);}
 @Override protected void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);entityData.set(LOADED,net.minecraft.util.Mth.clamp(tag.getInt("LoadedRockets"),0,16));entityData.set(AIM_YAW,Float.isFinite(tag.getFloat("LauncherYaw"))?tag.getFloat("LauncherYaw"):0);entityData.set(AIM_PITCH,Float.isFinite(tag.getFloat("LauncherPitch"))?tag.getFloat("LauncherPitch"):0);readyAt=tag.getLong("LauncherReady");volleyRemaining=0;}
 @Override public AABB componentBox(KubelwagenHitboxes.Part p){return switch(p){
 case HULL->new AABB(-1.65,.4,-4.3,1.65,1.15,4.3);case FRONT_BODY->new AABB(-1.3,1.15,.6,1.3,2.8,2.3);case ENGINE->new AABB(-.9,.7,2.3,.9,1.7,4.3);
 case LEFT_SIDE->new AABB(-1.65,1.15,-4.3,-1.5,1.4,.6);case RIGHT_SIDE->new AABB(1.5,1.15,-4.3,1.65,1.4,.6);case WINDSHIELD->new AABB(-1.2,1.8,2.1,1.2,2.8,2.25);
 case FRONT_LEFT_WHEEL->new AABB(-1.65,0,2,-1.1,1,3.1);case FRONT_RIGHT_WHEEL->new AABB(1.1,0,2,1.65,1,3.1);case REAR_LEFT_WHEEL->new AABB(-1.65,0,-3.6,-1.1,1,-1.6);case REAR_RIGHT_WHEEL->new AABB(1.1,0,-3.6,1.65,1,-1.6);};}
}
