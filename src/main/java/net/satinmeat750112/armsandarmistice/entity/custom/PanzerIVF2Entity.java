package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
public final class PanzerIVF2Entity extends TrackedTankEntity {
 private static final TankTrackMotion MOTION=new TankTrackMotion("panzer_iv_motion");
 public PanzerIVF2Entity(EntityType<? extends Animal> type,Level level){super(type,level);}
 @Override public TankTrackMotion getTrackMotion(){return MOTION;}
}
