package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
/** Server-synchronized, distance-driven running gear for element-animated tanks. */
public abstract class TrackedTankEntity extends TemplateTankEntity {
 public TrackedTankEntity(EntityType<? extends Animal> type,Level level){super(type,level);}
 public abstract TankTrackMotion getTrackMotion();
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(LEFT_DISTANCE,0F);entityData.define(RIGHT_DISTANCE,0F);}
    private static final EntityDataAccessor<Float> LEFT_DISTANCE=SynchedEntityData.defineId(TrackedTankEntity.class,EntityDataSerializers.FLOAT), RIGHT_DISTANCE=SynchedEntityData.defineId(TrackedTankEntity.class,EntityDataSerializers.FLOAT);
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
