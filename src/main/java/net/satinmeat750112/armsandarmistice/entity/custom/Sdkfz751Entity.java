package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.world.entity.EntityType;import net.minecraft.world.level.Level;import net.minecraft.world.item.Item;import net.minecraft.world.phys.*;import net.minecraft.network.syncher.*;import net.satinmeat750112.armsandarmistice.item.Moditems;
/** Half-track on the shared fuel, inventory, seat, damage, collision and input system. */
public final class Sdkfz751Entity extends KubelwagenEntity {
 public static final TankTrackMotion MOTION=new TankTrackMotion("sdkfz751_motion");
 private static final double[][] SEATS={{-7.75,20.0424,3.95},{7.75,20.0424,3.95},{-7.75,20.0424,22.7},{7.75,20.0424,22.7},{-7.75,20.0424,41.45},{7.75,20.0424,41.45}};
 public Sdkfz751Entity(EntityType<? extends Sdkfz751Entity> type,Level level){super(type,level);}
 public TankTrackMotion getTrackMotion(){return MOTION;}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(LEFT_DISTANCE,0F);entityData.define(RIGHT_DISTANCE,0F);}
 @Override protected double[][] seatPositions(){return SEATS;}
 @Override protected Item vehicleItem(){return Moditems.Sdkfz751.get();}
 @Override protected Item defaultSpare(){return null;}
 @Override protected boolean hasAlternatePaint(){return false;}
 @Override protected float maxHullHealth(){return 100F;}
 @Override public float maxForwardSpeed(){return .35F;}
 @Override public float maxReverseSpeed(){return .14F;}
 @Override protected float acceleration(){return .0035F;}
 @Override protected float steeringRate(){return 1.2F;}
 @Override public AABB componentBox(KubelwagenHitboxes.Part part){return switch(part){
 case HULL->new AABB(-1.149,.4,-3.524,1.149,1.1,2.073);
 case FRONT_BODY->new AABB(-1.05,1.1,.35,1.05,1.7,2.073);
 case ENGINE->new AABB(-.7,.65,.6,.7,1.5,2.073);
 case LEFT_SIDE->new AABB(-1.149,1.1,-3.524,-.95,1.9,.35);
 case RIGHT_SIDE->new AABB(.95,1.1,-3.524,1.149,1.9,.35);
 case WINDSHIELD->new AABB(-1.05,1.65,.28,1.05,2.188,.4);
 case FRONT_LEFT_WHEEL->wheelBox("front_wheel_left");case FRONT_RIGHT_WHEEL->wheelBox("front_wheel_right");
 case REAR_LEFT_WHEEL->new AABB(-1.149,0,-3.524,-.65,1.31,.85);
 case REAR_RIGHT_WHEEL->new AABB(.65,0,-3.524,1.149,1.31,.85);};}
 private static AABB wheelBox(String name){var b=MOTION.BONES.get(name);var p=b.pivot();return new AABB(p.x-.18,p.y-b.radius(),p.z-b.radius(),p.x+.18,p.y+b.radius(),p.z+b.radius());}
    private static final EntityDataAccessor<Float> LEFT_DISTANCE=SynchedEntityData.defineId(Sdkfz751Entity.class,EntityDataSerializers.FLOAT), RIGHT_DISTANCE=SynchedEntityData.defineId(Sdkfz751Entity.class,EntityDataSerializers.FLOAT);
    private float previousLeft,previousRight,renderLeft,renderRight;
    private Vec3 lastTrackPosition;
    private float lastTrackYaw;
    public float trackDistance(boolean right,float partial){
        float current=level().isClientSide?(right?renderRight:renderLeft):entityData.get(right?RIGHT_DISTANCE:LEFT_DISTANCE);
        return net.minecraft.util.Mth.lerp(partial,right?previousRight:previousLeft,current);
    }
    @Override public void tick(){
        previousLeft=level().isClientSide?renderLeft:entityData.get(LEFT_DISTANCE);
        previousRight=level().isClientSide?renderRight:entityData.get(RIGHT_DISTANCE);
        super.tick();

        if(!level().isClientSide)sampleTrackMovement();
        else {renderLeft=entityData.get(LEFT_DISTANCE);renderRight=entityData.get(RIGHT_DISTANCE);}
    }
    // Rider position packets arrive between ticks, outside super.tick()/travel().
    // Retain the last sampled pose so dedicated servers also see that movement.
    private void sampleTrackMovement(){
        Vec3 current=position();float yaw=getYRot();
        if(lastTrackPosition!=null){
            Vec3 delta=current.subtract(lastTrackPosition);
            double turn=Math.toRadians(net.minecraft.util.Mth.wrapDegrees(yaw-lastTrackYaw));
            double heading=Math.toRadians(lastTrackYaw)+turn/2;
            double forward=-delta.x*Math.sin(heading)+delta.z*Math.cos(heading);
            if(isAlive()&&delta.lengthSqr()<16&&Math.abs(turn)<1)advanceTracks(forward,turn);
        }
        lastTrackPosition=current;lastTrackYaw=yaw;
    }
    void advanceTracks(double forward,double turn){
        entityData.set(LEFT_DISTANCE,(float)(entityData.get(LEFT_DISTANCE)+forward+turn*getTrackMotion().sideX(false)));
        entityData.set(RIGHT_DISTANCE,(float)(entityData.get(RIGHT_DISTANCE)+forward+turn*getTrackMotion().sideX(true)));
    }


}
