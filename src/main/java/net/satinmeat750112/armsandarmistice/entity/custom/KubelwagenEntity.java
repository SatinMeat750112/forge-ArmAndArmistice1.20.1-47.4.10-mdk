package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.satinmeat750112.armsandarmistice.item.FuelCans;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Shared server-controlled wheeled chassis; Kubelwagen defaults can be overridden by other utility vehicles. */
public class KubelwagenEntity extends Entity implements GeoEntity {
    private static final EntityDataAccessor<Boolean> CANOPY = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SPARE = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.BOOLEAN);
    public float maxForwardSpeed(){return MAX_FORWARD_SPEED;}
    public float maxReverseSpeed(){return MAX_REVERSE_SPEED;}
    protected float acceleration(){return .008F;}
    protected float steeringRate(){return 2.4F;}
    protected float maxHullHealth(){return 40F;}
    protected double blocksPerFuelPercent(){return BLOCKS_PER_FUEL_PERCENT;}
    protected double[][] seatPositions(){return SEATS;}
    protected Item vehicleItem(){return Moditems.KUBELWAGEN.get();}
    protected Item defaultSpare(){return Moditems.KUBELWAGEN_SPARE_TIRE.get();}
    protected boolean hasAlternatePaint(){return true;}
    public AABB componentBox(KubelwagenHitboxes.Part part){return part.box;}
    public boolean canopyVisible(){return entityData.get(CANOPY);}
    public boolean hasSpare(){return entityData.get(SPARE);}
    public void toggleCanopy(Player player){
        if(level().isClientSide || !isAlive())return;
        boolean storageAccess=player.containerMenu instanceof net.satinmeat750112.armsandarmistice.menu.KubelwagenMenu menu && menu.getVehicle()==this && inventory.stillValid(player);
        if(!isDriver(player) && !storageAccess)return;
        entityData.set(CANOPY,!canopyVisible());
        player.displayClientMessage(Component.literal("Canopy: "+(canopyVisible()?"On":"Off")),true);
    }
    private void updateSpare(){
        if(level().isClientSide)return;
        boolean present=false;
        for(int i=0;i<inventory.getContainerSize();i++)if(defaultSpare()!=null && inventory.getItem(i).is(defaultSpare())){present=true;break;}
        entityData.set(SPARE,present);
    }
    private static final EntityDataAccessor<Integer> PAINT = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> STEER = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.FLOAT);
    public static final float MAX_FORWARD_SPEED = .64F;
    public static final float MAX_REVERSE_SPEED = .24F;
    private static final EntityDataAccessor<Boolean> CRUISE = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.BOOLEAN);
    private float cruiseSpeed;
    private int lastCruiseToggle = -20;
    public boolean isCruiseActive(){return entityData.get(CRUISE);}
    private void cancelCruise(){entityData.set(CRUISE,false);cruiseSpeed=0;}
    public void toggleCruise(Player player) {
        if(level().isClientSide || !isDriver(player) || tickCount-lastCruiseToggle<5)return;
        lastCruiseToggle=tickCount;
        if(isCruiseActive()) {cancelCruise();player.displayClientMessage(Component.literal("Cruise control off"),true);return;}
        if(!isEngineRunning() || getFuelPercent()==0 || speed()<=.01F || !onGround()) {
            player.displayClientMessage(Component.literal("Drive forward before enabling cruise control."),true);return;
        }
        cruiseSpeed=Mth.clamp(speed(),.01F,maxForwardSpeed());entityData.set(CRUISE,true);
        player.displayClientMessage(Component.literal("Cruise control on — S or C to cancel"),true);
    }
    private static final EntityDataAccessor<Integer> FUEL = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENGINE = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SEAT_0 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_1 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_2 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_3 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_4 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_5 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_6 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_7 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_8 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT_9 = SynchedEntityData.defineId(KubelwagenEntity.class, EntityDataSerializers.INT);
    private static final java.util.List<EntityDataAccessor<Integer>> SEAT_IDS = java.util.List.of(SEAT_0, SEAT_1, SEAT_2, SEAT_3, SEAT_4, SEAT_5, SEAT_6, SEAT_7, SEAT_8, SEAT_9);
    private int fuelCooldown, idleTicks, lastEngineToggle = -20, lastSeatChange = -20;
    private static final double BLOCKS_PER_FUEL_PERCENT = 40.0D;
    private static final int IDLE_TICKS_PER_FUEL_PERCENT = 2400;
    private double fuelDistance;
    private final SimpleContainer inventory = new SimpleContainer(27) {
        @Override public boolean stillValid(Player player) {
            return !isRemoved() && isAlive() && getPassengers().isEmpty() && player.distanceToSqr(KubelwagenEntity.this) < 64;
        }
    };
    public int getFuelPercent() { return entityData.get(FUEL); }
    public boolean isEngineRunning() { return entityData.get(ENGINE); }
    public boolean isDriver(Player player) { return hasPassenger(player) && entityData.get(SEAT_0) == player.getId(); }
    public void toggleEngine(Player player) {
        if (level().isClientSide || !isDriver(player) || tickCount-lastEngineToggle<5) return;
        lastEngineToggle=tickCount;
        entityData.set(ENGINE,!isEngineRunning() && servicePercent(0)>0 && getFuelPercent()>0 && !isUnderWater());
        cancelCruise();throttle=0; steering=0; lastInput=-100;
        player.displayClientMessage(Component.literal(isEngineRunning()?"Engine on":"Engine off"),true);
    }
    public void switchSeat(Player player) {
        if (level().isClientSide || !hasPassenger(player) || tickCount-lastSeatChange<5) return;
        lastSeatChange=tickCount;
        int old=seatOf(player),next=(old+1)%seatPositions().length;
        int other=entityData.get(SEAT_IDS.get(next));
        entityData.set(SEAT_IDS.get(old),other);
        entityData.set(SEAT_IDS.get(next),player.getId());
        cancelCruise();throttle=0;steering=0;lastInput=-100;
        player.displayClientMessage(Component.literal(next==0?"Driver":"Passenger "+next),true);
    }
    private int seatOf(Entity rider) {
        for(int i=0;i<seatPositions().length;i++) if(entityData.get(SEAT_IDS.get(i))==rider.getId())return i;
        return Math.max(0,getPassengers().indexOf(rider));
    }
    @Override protected void addPassenger(Entity rider) {
        super.addPassenger(rider);
        if(!level().isClientSide) for(int i=0;i<seatPositions().length;i++) {var seat=SEAT_IDS.get(i);if(entityData.get(seat)==-1) {entityData.set(seat,rider.getId());break;}}
    }
    @Override protected void removePassenger(Entity rider) {
        super.removePassenger(rider);
        if(!level().isClientSide) for(var seat:SEAT_IDS) if(entityData.get(seat)==rider.getId())entityData.set(seat,-1);
        cancelCruise();throttle=0;steering=0;lastInput=-100;
    }
    private void processFuel(double distance) {
        ItemStack can=inventory.getItem(0);
        if(getFuelPercent()<100 && (FuelCans.gas(can)||FuelCans.diesel(can))) {
            if(fuelCooldown>0)fuelCooldown--;
            else {
                entityData.set(FUEL,getFuelPercent()+1);
                int damage=can.getDamageValue()+1;
                if(damage>=can.getMaxDamage()) inventory.setItem(0,new ItemStack(FuelCans.emptyFor(can)));
                else can.setDamageValue(damage);
                inventory.setChanged();fuelCooldown=3;
            }
        } else fuelCooldown=0;
        if(!isEngineRunning()) {idleTicks=0;return;}
        if(distance<=2)fuelDistance+=distance;
        while(fuelDistance>=blocksPerFuelPercent() && getFuelPercent()>0) {fuelDistance-=blocksPerFuelPercent();entityData.set(FUEL,getFuelPercent()-1);}
        if(distance<=.01 && Math.abs(speed())<.01) {
            if(++idleTicks>=IDLE_TICKS_PER_FUEL_PERCENT) {idleTicks=0;entityData.set(FUEL,Math.max(0,getFuelPercent()-1));}
        } else idleTicks=0;
        if(getFuelPercent()==0 || isUnderWater())entityData.set(ENGINE,false);
    }
    private void openStorage(Player player) {
        if(!getPassengers().isEmpty()) {player.displayClientMessage(Component.literal("Vehicle inventory is locked while occupied."),true);return;}
        if(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
            NetworkHooks.openScreen(serverPlayer,new SimpleMenuProvider(
                    (id,inv,p)->new net.satinmeat750112.armsandarmistice.menu.KubelwagenMenu(id,inv,this),
                    getDisplayName()),buffer->buffer.writeInt(getId()));
    }
    public SimpleContainer getStorage(){return inventory;}
    public int getHullPercent(){return Mth.clamp(Math.round(health/maxHullHealth()*100),0,100);}

    private static final double[][] SEATS = {{7.525,9.975,-4.4},{-6.225,9.975,-4.4},
            {7.525,9.975,13.35},{-6.225,9.975,13.35}};
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private float throttle, steering, health = 40;
    private int lastInput = -100, lerpSteps;
    private double targetX, targetY, targetZ;
    private float targetYaw;
    public KubelwagenEntity(EntityType<? extends KubelwagenEntity> type, Level level) {
        super(type, level); setMaxUpStep(.6F); health=maxHullHealth();
        inventory.addListener(container->updateSpare());
        if(!level.isClientSide && defaultSpare()!=null)inventory.setItem(1,new ItemStack(defaultSpare()));
    }
    @Override protected void defineSynchedData() { entityData.define(CANOPY,true); entityData.define(SPARE,false); entityData.define(PAINT,0); entityData.define(SPEED,0F); entityData.define(STEER,0F); entityData.define(FUEL,0); entityData.define(ENGINE,false); entityData.define(CRUISE,false); for(var seat:SEAT_IDS)entityData.define(seat,-1); }
    public boolean alternateFinish(){return hasAlternatePaint();}
    public void setFinish(int index){entityData.set(PAINT,index);}
    private final float[] partDamage=new float[6];
    public int servicePercent(int i){
        if(i==3)return Mth.clamp((int)Math.floor(100*health/maxHullHealth()),0,100);
        return Mth.clamp((int)Math.ceil(100-partDamage[i]),0,100);
    }
    public boolean repairSegment(int i){
        if(level().isClientSide || i<0 || i>=6 || servicePercent(i)>=100)return false;
        if(i==3)health=maxHullHealth();
        partDamage[i]=0;
        return true;
    }
    // Approximate truck regions until individual model hitboxes are supplied.
    private void damageRegion(DamageSource source,float amount){
        var direct=source.getDirectEntity();
        var point=direct instanceof net.minecraft.world.entity.projectile.Projectile ? direct.position() : source.getSourcePosition();
        if(point==null)return;
        var local=point.subtract(position()).yRot((float)Math.toRadians(getYRot()));
        double front=local.z/Math.max(1.0,getBbWidth());
        int part=local.y<getBbHeight()*.32 ? (front>=0?1:2) : front>.32?0:front<-.12?5:4;
        partDamage[part]=Math.min(100,partDamage[part]+amount*200/maxHullHealth());
        if(part==0 && servicePercent(0)==0)entityData.set(ENGINE,false);
    }
    public int paint() { return entityData.get(PAINT); }
    public float speed() { return entityData.get(SPEED); }
    public float steer() { return entityData.get(STEER); }
    public void drive(float turn, float forward, boolean active) {
        if (!Float.isFinite(turn) || !Float.isFinite(forward)) return;
        if(!active || forward<-.001F)cancelCruise();
        steering=active?Mth.clamp(turn,-1,1):0; throttle=active?Mth.clamp(forward,-1,1):0;lastInput=tickCount;
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport) {
        targetX=x;targetY=y;targetZ=z;targetYaw=yaw;lerpSteps=Math.max(1,steps);
    }
    @Override public void tick() {
        super.tick();
        VehicleGroundWear.tick(this);
        if (level().isClientSide) {
            if (lerpSteps>0) {
                setYRot(getYRot()+Mth.wrapDegrees(targetYaw-getYRot())/lerpSteps);
                setPos(getX()+(targetX-getX())/lerpSteps,getY()+(targetY-getY())/lerpSteps,getZ()+(targetZ-getZ())/lerpSteps);
                lerpSteps--;
            }
            return;
        }
        boolean driven=servicePercent(0)>0 && servicePercent(1)>0 && servicePercent(2)>0 && servicePercent(4)>0 && getPassengers().stream().anyMatch(p -> p instanceof Player player && isDriver(player)) && tickCount-lastInput<=5 && isEngineRunning() && getFuelPercent()>0;
        if(!driven || horizontalCollision || isUnderWater())cancelCruise();
        float input=driven?(isCruiseActive()?1:throttle):0, turn=driven?steering:0;
        float desired=isCruiseActive()?cruiseSpeed:input*(input<0?maxReverseSpeed():maxForwardSpeed());
        turn*=.25f+.75f*servicePercent(1)/100f;
        desired*=.25f+.75f*Math.min(servicePercent(1),servicePercent(2))/100f;
        float current=speed();
        float next=Mth.approach(current,desired,input==0?.018F:acceleration());
        if (isInWater()) next*=.85F;
        // Steer only while moving on the ground; signed speed reverses yaw when backing up.
        turn = input!=0 && Math.abs(current)>.005F && Math.abs(next)>.005F && current*next>0 && onGround() && !horizontalCollision ? turn : 0;
        setYRot(Mth.wrapDegrees(getYRot()-turn*steeringRate()*Mth.clamp(next/.25F,-1,1)));
        entityData.set(STEER,turn);
        refreshBox();
        double yaw=Math.toRadians(getYRot());
        double dy=onGround()?-.02:Math.max(-.8,getDeltaMovement().y-.08);
        setDeltaMovement(-Math.sin(yaw)*next,dy,Math.cos(yaw)*next);
        Vec3 before=position();move(MoverType.SELF,getDeltaMovement());
        entityData.set(SPEED,horizontalCollision?0F:next);
        if (position().distanceToSqr(before)<.000001) entityData.set(SPEED,0F);
        processFuel(position().subtract(before).horizontalDistance());
        refreshBox();
    }
    private void refreshBox() {
        setBoundingBox(KubelwagenHitboxes.bounds(this));
    }
    @Override public void setPos(double x,double y,double z) { super.setPos(x,y,z);refreshBox(); }
    @Override public boolean canBeCollidedWith() { return isAlive(); }
    @Override public boolean isPickable() { return isAlive(); }
    @Override protected boolean canAddPassenger(Entity rider) { return getPassengers().size()<seatPositions().length; }
    @Override protected void positionRider(Entity rider, MoveFunction move) {
        if (!hasPassenger(rider)) return;
        int seat=seatOf(rider);double[] p=seatPositions()[Math.min(seatPositions().length-1,seat)];
        Vec3 offset=new Vec3(p[0]/16,p[1]/16,-p[2]/16).yRot((float)Math.toRadians(-getYRot()));
        VehicleSeats.place(this, seat, move, rider,getX()+offset.x,getY()+offset.y+rider.getMyRidingOffset(),getZ()+offset.z);
    }
    @Override public InteractionResult interact(Player player,InteractionHand hand) {
        if (hand!=InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level().isClientSide) return InteractionResult.SUCCESS;
        ItemStack held=player.getItemInHand(hand);
        if (player.isShiftKeyDown() && !held.is(vehicleItem())) {
            openStorage(player);return InteractionResult.CONSUME;
        }
        if (player.isShiftKeyDown() && held.is(vehicleItem()) && getPassengers().isEmpty()) {
            ItemStack item=new ItemStack(vehicleItem());
            item.getOrCreateTag().putInt("Paint",paint());item.getOrCreateTag().putFloat("VehicleHealth",health);
            CompoundTag vehicleData=new CompoundTag();addAdditionalSaveData(vehicleData);vehicleData.putBoolean("EngineRunning",false);
            item.getOrCreateTag().put("VehicleData",vehicleData);
            if (!player.addItem(item)) spawnAtLocation(item);
            discard();return InteractionResult.CONSUME;
        }
        return player.startRiding(this)?InteractionResult.CONSUME:InteractionResult.PASS;
    }
    public void readItem(ItemStack item) {
        if(!item.hasTag())return;
        if(item.getTag().contains("VehicleData")){readAdditionalSaveData(item.getTag().getCompound("VehicleData"));return;}
        entityData.set(PAINT,Mth.clamp(item.getTag().getInt("Paint"),0,1));
        if(item.getTag().contains("VehicleHealth"))health=Mth.clamp(item.getTag().getFloat("VehicleHealth"),1,maxHullHealth());
    }
    @Override public boolean hurt(DamageSource source,float amount) {
        if (!net.satinmeat750112.armsandarmistice.claims.Territories.build(level(), blockPosition(), source.getEntity())) return false;
        if(isInvulnerableTo(source)||level().isClientSide||!Float.isFinite(amount)||amount<=0)return false;
        markHurt();damageRegion(source,amount);health-=amount;
        if(health<=0 || source.getEntity() instanceof Player p && p.getAbilities().instabuild){Containers.dropContents(level(),this,inventory);inventory.clearContent();ejectPassengers();discard();}
        return true;
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {tag.putInt("Paint",paint());tag.putFloat("Health",health);
        for(int i=0;i<6;i++)tag.putFloat("PartDamage"+i,partDamage[i]);
        tag.putBoolean("CanopyVisible",canopyVisible());tag.putBoolean("SpareInitialized",true);
        tag.putInt("Fuel",getFuelPercent());tag.putBoolean("EngineRunning",isEngineRunning());
        CompoundTag storage=new CompoundTag();
        for(int i=0;i<inventory.getContainerSize();i++) if(!inventory.getItem(i).isEmpty())storage.put("Slot"+i,inventory.getItem(i).save(new CompoundTag()));
        tag.put("Storage",storage);tag.putInt("FuelCooldown",fuelCooldown);
        tag.putInt("IdleTicks",idleTicks);tag.putDouble("FuelDistance",fuelDistance);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {entityData.set(PAINT,Mth.clamp(tag.getInt("Paint"),0,1));health=tag.contains("Health")?Mth.clamp(tag.getFloat("Health"),1,maxHullHealth()):maxHullHealth();
        entityData.set(FUEL,Mth.clamp(tag.getInt("Fuel"),0,100));
        entityData.set(ENGINE,tag.getBoolean("EngineRunning") && getFuelPercent()>0);
        entityData.set(CANOPY,!tag.contains("CanopyVisible") || tag.getBoolean("CanopyVisible"));
        inventory.clearContent();
        for(int i=0;i<6;i++)partDamage[i]=tag.getFloat("PartDamage"+i);
        CompoundTag storage=tag.getCompound("Storage");
        for(int i=0;i<inventory.getContainerSize();i++)if(storage.contains("Slot"+i))inventory.setItem(i,ItemStack.of(storage.getCompound("Slot"+i)));fuelCooldown=Mth.clamp(tag.getInt("FuelCooldown"),0,3);
        // Migrate old vehicles once, never recreate a spare deliberately removed after this update.
        if(!tag.getBoolean("SpareInitialized") && defaultSpare()!=null && !hasSpare()) {
            for(int i=1;i<inventory.getContainerSize();i++)if(inventory.getItem(i).isEmpty()) {inventory.setItem(i,new ItemStack(defaultSpare()));break;}
        }
        updateSpare();
        idleTicks=Mth.clamp(tag.getInt("IdleTicks"),0,IDLE_TICKS_PER_FUEL_PERCENT-1);fuelDistance=Mth.clamp(tag.getDouble("FuelDistance"),0,blocksPerFuelPercent());
    }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<KubelwagenEntity>(this,"wheels",2,state->{
            float speed=speed();state.getController().setAnimationSpeed(Math.max(.1,Math.abs(speed)*8));
            return state.setAndContinue(RawAnimation.begin().thenLoop(Math.abs(speed)<.002?"idle":speed>0?"forward":"reverse"));
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
