package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.satinmeat750112.armsandarmistice.item.Moditems;
public final class ChevyG506Entity extends KubelwagenEntity {
 private static final double[][] SEATS = {{-6.3, 21, -9}, {7, 21, -9}, {-10, 22, 14}, {10, 22, 14}, {-10, 22, 31}, {10, 22, 31}, {-10, 22, 48}, {10, 22, 48}};
 public ChevyG506Entity(EntityType<? extends ChevyG506Entity> type,Level level){super(type,level);}
 @Override protected double[][] seatPositions(){return SEATS;}
 @Override protected Item vehicleItem(){return Moditems.CHEVY_G506.get();}
 @Override protected Item defaultSpare(){return null;}
 @Override protected boolean hasAlternatePaint(){return false;}
 @Override public void registerControllers(software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar controllers){
  controllers.add(new software.bernie.geckolib.core.animation.AnimationController<KubelwagenEntity>(this,"wheels",2,state->{
   float velocity=speed();state.getController().setAnimationSpeed(Math.max(.01,Math.abs(velocity)*20/(Math.PI*1.21)));
   return state.setAndContinue(software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop(Math.abs(velocity)<.002?"idle":velocity>0?"forward":"reverse"));
  }));
 }
 @Override public AABB componentBox(KubelwagenHitboxes.Part part){return switch(part) {
   case HULL -> new AABB(-1.22, 0.39, -3.59, 1.22, 1.25, 3.62);
   case ENGINE -> new AABB(-0.73, 1.25, 1.6, 0.73, 2.1, 3.4);
   case FRONT_BODY -> new AABB(-1.22, 1.25, 1.45, 1.22, 2.1, 3.62);
   case LEFT_SIDE -> new AABB(-1.22, 1.25, -3.59, -1.1, 2, 1.45);
   case RIGHT_SIDE -> new AABB(1.1, 1.25, -3.59, 1.22, 2, 1.45);
   case WINDSHIELD -> new AABB(-1, 2.1, 1.36, 1, 2.95, 1.52);
   case FRONT_LEFT_WHEEL -> new AABB(-1.168153, 0.0, 1.618008, -0.779036, 1.21225, 2.830258);
   case FRONT_RIGHT_WHEEL -> new AABB(0.779036, 0.0, 1.618008, 1.168153, 1.21225, 2.830258);
   case REAR_LEFT_WHEEL -> new AABB(-1.246903, 0.0, -2.949492, -0.522783, 1.21225, -1.737242);
   case REAR_RIGHT_WHEEL -> new AABB(0.522783, 0.0, -2.949492, 1.246903, 1.21225, -1.737242);
  };
 }
}
