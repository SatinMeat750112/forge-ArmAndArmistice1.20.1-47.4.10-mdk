package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.*;
import net.minecraft.world.item.*;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.projectile.*;

/** Two sponson guns and independently crewed rear MG; all firing is server authoritative. */
public class MarkVEntity extends TrackedTankEntity {
    private static final TankTrackMotion MOTION=new TankTrackMotion("mark_v_motion");
    // Index 0 is positive chassis X. The Blockbench left bone renders on that side.
    private static final EntityDataAccessor<Boolean> HAS_BEARING =
            SynchedEntityData.defineId(MarkVEntity.class, EntityDataSerializers.BOOLEAN);
    public static final String[] GUNS={"mark_v_gun_left2","mark_v_gun_right","mark_v_machinegun_front","mark_v_machinegun_left","mark_v_machinegun_right","mark_v_machinegun_back"};
    private static final Vec3[] PIVOTS={new Vec3(1.643393125,1.6370215777550627,2.400625),new Vec3(-1.643393125,1.6370215777550627,2.400625),new Vec3(.004375,2.455659702755063,4.6625),new Vec3(-2.396875,1.7144097027550627,1.596875),new Vec3(2.396875,1.7144097027550627,1.596875),new Vec3(0,1.7056597027550626,-3.441875)};
    private static final float[] BASE={0,0,0,90,-90,180};
    private static final double[] LENGTH={1.38,1.38,.99,.52,.52,.72};
    private static final EntityDataAccessor<Float> REAR_YAW=SynchedEntityData.defineId(MarkVEntity.class,EntityDataSerializers.FLOAT),REAR_PITCH=SynchedEntityData.defineId(MarkVEntity.class,EntityDataSerializers.FLOAT);
    private final long[] nextMgShot=new long[4];
    private int firingMask;
    // Gameplay stops. Keep the two original Blockbench spellings.
    public static final String[] NOZZLES={"gun_nozzle_left", "gun_nozle_right"};
    private static final Vec3[] NOZZLE_PIVOTS={
        new Vec3(2.012291875,1.6532897027550626,2.87),
        new Vec3(-2.012291875,1.6532897027550626,2.791875)
    };
    // Keep the nozzle corners forward of the side plates, even at full elevation.
    private static final float TRAVERSE_LIMIT = 38F;
    // Shared view yaw still drives the side mounts independently of the housing stops.
    private static final float VIEW_LIMIT = 85F;
    private static final float MG_LIMIT = 30F;
    public MarkVEntity(EntityType<? extends Animal> type,Level level){super(type,level);}
    @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(HAS_BEARING,false);entityData.define(REAR_YAW,180F);entityData.define(REAR_PITCH,0F);}
    @Override public TankTrackMotion getTrackMotion(){return MOTION;}
    @Override public String getVehicleId(){return "mark_v";}
    @Override public String getRootBone(){return "mark_v_root";}
    @Override public String getTurretBone(){return "unused_mark_v_turret";}
    @Override public String getGunBone(){return "unused_mark_v_gun";}
    @Override public boolean isEnclosedCrew(Entity rider){return isCrewMember(rider);}
    @Override public boolean isCommanderInside(){return true;}
    @Override public void toggleCommanderHatch(Player player){} // Fixed enclosed station.
    @Override public boolean hasShermanSight(){return true;}
    @Override protected float getHullTurnRate(double speed){return .35F;}
    @Override protected double getMaximumForwardSpeed(){return 8D/72D;}
    @Override protected double getMaximumReverseSpeed(){return 3D/72D;}
    @Override protected float getTurretTraverseRate(){return 18F;}
    @Override protected float getMaximumGunPitch(){return 12F;}
    @Override protected float getSafeGunDepression(){return -6F;}
    @Override protected int mainGunCooldownAfterShot(){return 100;}
    @Override public EntityDimensions getDimensions(Pose pose){return EntityDimensions.fixed(5.84F,2.87F);}
    @Override protected double getObstacleHalfWidth(){return 2.92;}
    @Override protected double getObstacleHalfLength(){return 6.02;}
    @Override public ProjectileDefinition getMainGunProjectile(){return ProjectileLibrary.MARK_V_6_POUNDER;}
    @Override public Item getMainGunAmmunition(){return Moditems.SHELL_6_POUNDER.get();}
    @Override public boolean acceptsMainGunAmmo(ItemStack stack){return super.acceptsMainGunAmmo(stack)||stack.is(Moditems.ROUND_303.get());}
    @Override public boolean isCrewMember(Entity rider){return rider!=null&&rider.isAlive()&&hasPassenger(rider);}
    @Override public boolean isDriver(Entity rider){return isCrewMember(rider)&&rider==getFirstPassenger();}
    @Override public boolean isCommander(Entity rider){return isDriver(rider);}
    @Override public boolean isGunner(Entity rider){return isDriver(rider)&&super.isGunner(rider);}
    @Override public boolean canOperateMainGun(Player player){return player!=null&&!player.isSpectator()&&isAlive()&&!isComponentDestroyed(HitboxPart.TURRET)&&isDriver(player);}
    public boolean canOperateMachineGun(Player player){return player!=null&&!player.isSpectator()&&isAlive()&&isCrewMember(player);}
    @Override public void setGunnerSight(Player player,boolean enabled){if(isDriver(player))super.setGunnerSight(player,enabled);}
    @Override public void switchCrewPosition(Player player){if(isDriver(player))super.switchCrewPosition(player);}
    @Override public net.minecraft.world.InteractionResult mobInteract(Player player,net.minecraft.world.InteractionHand hand){

        if(!player.isShiftKeyDown()&&!hasPassenger(player)&&getPassengers().size()==1){
            if(!level().isClientSide)player.startRiding(this);
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player,hand);
    }
    @Override protected boolean canAddPassenger(Entity rider){return rider instanceof LivingEntity&&getPassengers().size()<2;}
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move){if(!hasPassenger(rider))return;Vec3 p=position().add(bodyVector(isDriver(rider)?new Vec3(0,1.05,3.65):new Vec3(0,.8,-2.75)));VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,p.x,p.y+rider.getMyRidingOffset(),p.z);}
    @Override public Vec3 getCommanderSeatPosition(float yaw){return position().add(bodyVector(new Vec3(0,1.05,3.65)));}
    // The spawn heading is assigned after entity construction. Until the first
    // synchronized bearing, keep the model aligned with the placed chassis.
    @Override public float getTurretYaw() {
        return entityData.get(HAS_BEARING) ? super.getTurretYaw() : getYRot();
    }
    @Override public void setTurretYaw(float yaw){
        entityData.set(HAS_BEARING,true);
        super.setTurretYaw(getYRot()+Mth.clamp(Mth.wrapDegrees(yaw-getYRot()),-VIEW_LIMIT,VIEW_LIMIT));}
    public boolean canPowerTracks(){return isEngineRunning()&&getFuelPercent()>0&&!isComponentDestroyed(HitboxPart.ENGINE)&&!isComponentDestroyed(HitboxPart.LEFT_TRACK)&&!isComponentDestroyed(HitboxPart.RIGHT_TRACK);}
    public void assistHullAim(float targetYaw){
        float error=Mth.wrapDegrees(targetYaw-getYRot());
        if(canPowerTracks()&&onGround()&&Math.abs(error)>TRAVERSE_LIMIT&&Math.copySign(1F,error)*getTurretRelativeYaw()>=TRAVERSE_LIMIT-.01F){
            float old=getTurretYaw();setYRot(getYRot()+Mth.clamp(error-Math.copySign(TRAVERSE_LIMIT,error),-.35F,.35F));super.setTurretYaw(old);
        }
    }
    @Override public void travel(Vec3 input){
        double x=getX(),z=getZ();float yaw=getYRot();
        super.travel(input);
        if(getFuelPercent()<=0){setPos(x,getY(),z);setYRot(yaw);setDeltaMovement(0,getDeltaMovement().y,0);}
    }
    @Override public void tick(){
        // The controlling client predicts the same bounded turn; server remains authoritative.
        if(getFirstPassenger() instanceof Player p&&canOperateMainGun(p))assistHullAim(p.getYRot());
        super.tick();
        if(level().isClientSide)return;
        if(getPassengers().size()>1&&getPassengers().get(1) instanceof LivingEntity rear){
            float yaw=rear.getYRot(),pitch=-rear.getXRot();
            LivingEntity target=rear instanceof Mob mob?mob.getTarget():null;
            if(target!=null&&target.isAlive()&&!hasPassenger(target)&&target!=this){Vec3 d=target.getEyePosition().subtract(position().add(bodyVector(PIVOTS[5])));yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));pitch=(float)Math.toDegrees(Math.atan2(d.y,d.horizontalDistance()));}
            entityData.set(REAR_YAW,180+Mth.clamp(Mth.wrapDegrees(yaw-getYRot()-180),-MG_LIMIT,MG_LIMIT));entityData.set(REAR_PITCH,Mth.clamp(pitch,-8,15));
            if(target!=null&&rear.hasLineOfSight(target)&&Math.abs(Mth.wrapDegrees(yaw-getYRot()-180))<=MG_LIMIT)fireMgMount(rear,5);
        }
    }
    public float rearYaw(){return entityData.get(REAR_YAW);}
    public float rearPitch(){return entityData.get(REAR_PITCH);}
    public float mountYaw(int i){float aim=getTurretRelativeYaw();return switch(i){case 0->Mth.clamp(aim,-TRAVERSE_LIMIT,0);case 1->Mth.clamp(aim,0,TRAVERSE_LIMIT);case 5->rearYaw();default->BASE[i]+Mth.clamp(Mth.wrapDegrees(aim-BASE[i]),-MG_LIMIT,MG_LIMIT);};}
    public float mountPitch(int i){return i==5?rearPitch():Mth.clamp(getGunPitch(),getSafeGunDepression(),getMaximumGunPitch());}
    public float mountBase(int i){return BASE[i];}
    public Vec3 transformGunLocal(String name, Vec3 point) {
        for (int i=0; i<NOZZLES.length; i++) {
            if (NOZZLES[i].equals(name)) return transformNozzle(i, point, mountPitch(i));
        }
        for (int i=0; i<GUNS.length; i++) {
            if (GUNS[i].equals(name)) return transformMount(i, point);
        }
        return point;
    }

    // Child pitch first, then the parent housing's horizontal rotation.
    Vec3 transformNozzle(int i, Vec3 point, float pitch) {
        Vec3 pivot = NOZZLE_PIVOTS[i];
        float angle = Mth.clamp(pitch, getSafeGunDepression(), getMaximumGunPitch());
        return transformMount(i, point.subtract(pivot).xRot(angle*Mth.DEG_TO_RAD).add(pivot));
    }

    public Vec3 transformMount(int i,Vec3 point){
        Vec3 p=point.subtract(PIVOTS[i]);
        double a=i<2 ? 0 : Math.toRadians(mountPitch(i));
        if(i==3||i==4){if(i==3)a=-a;p=new Vec3(p.x*Math.cos(a)-p.y*Math.sin(a),p.x*Math.sin(a)+p.y*Math.cos(a),p.z);}
        else p=p.xRot((float)(i==5?-a:a));
        return p.yRot((float)-Math.toRadians(Mth.wrapDegrees(mountYaw(i)-BASE[i]))).add(PIVOTS[i]);
    }
    public Vec3 bodyVector(Vec3 p){p=p.xRot((float)-Math.toRadians(getChassisPitch()));double r=Math.toRadians(getChassisRoll());return new Vec3(p.x*Math.cos(r)-p.y*Math.sin(r),p.x*Math.sin(r)+p.y*Math.cos(r),p.z).yRot((float)-Math.toRadians(getYRot()));}
    public Vec3 mountDirection(int i){double p=Math.toRadians(mountPitch(i));return bodyVector(new Vec3(0,Math.sin(p),Math.cos(p)).yRot((float)-Math.toRadians(mountYaw(i)))).normalize();}
    public Vec3 mountMuzzle(int i){
        if (i<2) {
            Vec3 pivot = NOZZLE_PIVOTS[i];
            Vec3 tip = new Vec3(pivot.x, pivot.y, 60.53/16.0);
            return position().add(bodyVector(transformNozzle(i, tip, mountPitch(i))));
        }
        return position().add(bodyVector(PIVOTS[i])).add(mountDirection(i).scale(LENGTH[i]));}
    @Override public Vec3 getGunDirection(float yaw,float pitch){return mountDirection(getTurretRelativeYaw()<=0?0:1);}
    @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch){return mountMuzzle(getTurretRelativeYaw()<=0?0:1);}
    public static int cannonMask(float yaw){return Math.abs(yaw)<=5?3:yaw<0?1:2;}
    @Override protected boolean consumeMainGunAmmunition(Player player){
        firingMask=0;if(!super.consumeMainGunAmmunition(player))return false;
        int requested=cannonMask(getTurretRelativeYaw());firingMask=requested==3?1:requested;
        if(requested==3&&super.consumeMainGunAmmunition(player))firingMask=3;
        return true;
    }
    @Override protected void launchMainGunProjectile(Vec3 muzzle,Vec3 direction){for(int i=0;i<2;i++)if((firingMask&(1<<i))!=0)ProjectileLibrary.launch(level(),this,getSelectedMainGunProjectile(),mountMuzzle(i),mountDirection(i));}
    private boolean consumeMg(LivingEntity operator){
        if(operator instanceof Player p&&p.getAbilities().instabuild)return true;
        var inv=getTankInventory();for(int i=1;i<inv.getContainerSize();i++)if(inv.getItem(i).is(Moditems.ROUND_303.get())){inv.getItem(i).shrink(1);inv.setChanged();return true;}
        if(operator instanceof Player p)for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(Moditems.ROUND_303.get())){p.getInventory().getItem(i).shrink(1);p.getInventory().setChanged();return true;}
        return false;
    }
    private void fireMgMount(LivingEntity operator,int i){
        if(level().isClientSide||!isAlive()||isComponentDestroyed(HitboxPart.GUN))return;
        long now=level().getGameTime();if(now<nextMgShot[i-2])return;
        if(!consumeMg(operator))return;nextMgShot[i-2]=now+3;
        Vec3 muzzle=mountMuzzle(i);ProjectileLibrary.launch(level(),this,ProjectileLibrary.ROUND_303,muzzle,mountDirection(i));
        level().playSound(null,muzzle.x,muzzle.y,muzzle.z,net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,net.minecraft.sounds.SoundSource.NEUTRAL,.3F,1.8F);
    }
    public void fireMachineGun(Player player){
        if(level().isClientSide||!canOperateMachineGun(player)||isComponentDestroyed(HitboxPart.GUN))return;
        if(!isDriver(player)){if(Math.abs(Mth.wrapDegrees(player.getYRot()-getYRot()-180))<=MG_LIMIT)fireMgMount(player,5);return;}
        for(int i=2;i<=4;i++)if(Math.abs(Mth.wrapDegrees(getTurretRelativeYaw()-BASE[i]))<=MG_LIMIT)fireMgMount(player,i);
    }

    @Override protected void damageInternalPart(String name,float damage){
        switch(name){
            case "engine" -> damageComponent(HitboxPart.ENGINE, damage);
            case "fuel_tank" -> setFuelPercent(Math.max(0,getFuelPercent()-Mth.ceil(damage/2)));
        }
    }
}
