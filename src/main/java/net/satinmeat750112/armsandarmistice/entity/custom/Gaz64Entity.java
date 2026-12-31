package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.satinmeat750112.armsandarmistice.item.Moditems;
public final class Gaz64Entity extends KubelwagenEntity {
 private static final double[][] SEATS = {{-8.790000000000001,11.670081737370086,3.983366447831184},{9.209999999999999,11.670081737370086,3.983366447831184},{-5.290000000000001,11.670081737370086,18.733366447831184},{5.209999999999999,11.670081737370086,18.733366447831184}};
 public Gaz64Entity(EntityType<? extends Gaz64Entity> type,Level level){super(type,level);}
 @Override protected double[][] seatPositions(){return SEATS;}
 @Override protected Item vehicleItem(){return Moditems.GAZ64.get();}
 @Override protected Item defaultSpare(){return null;}
 @Override protected boolean hasAlternatePaint(){return false;}
 @Override public void registerControllers(software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar controllers){
  controllers.add(new software.bernie.geckolib.core.animation.AnimationController<KubelwagenEntity>(this,"wheels",2,state->{
   float velocity=speed();state.getController().setAnimationSpeed(Math.max(.01,Math.abs(velocity)*20/(Math.PI*.984880217171261)));
   return state.setAndContinue(software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop(Math.abs(velocity)<.002?"idle":velocity>0?"forward":"reverse"));
  }));
 }
 @Override public AABB componentBox(KubelwagenHitboxes.Part part){return switch(part){case HULL -> new AABB(-1.2891464075157137,0.3877038868603481,-2.3542729029894494,1.2891464075157137,0.65,2.3542729029894494);case ENGINE -> new AABB(-0.65,0.65,0.65,0.65,1.15,2.3542729029894494);case FRONT_BODY -> new AABB(-1.2891464075157137,0.65,0.65,1.2891464075157137,1.15,2.3542729029894494);case LEFT_SIDE -> new AABB(-1.2891464075157137,0.65,-2.3542729029894494,-1.1691464075157136,1.1,0.65);case RIGHT_SIDE -> new AABB(1.1691464075157136,0.65,-2.3542729029894494,1.2891464075157137,1.1,0.65);case WINDSHIELD -> new AABB(-1,1.1,0.6,1,1.9,0.7);case FRONT_LEFT_WHEEL -> new AABB(-1.1727668750000002,0.0,0.8331613634249206,-0.8370681250000002,0.984880217171261,1.8180415805961816);case FRONT_RIGHT_WHEEL -> new AABB(0.8370681249999999,0.0,0.8331613634249206,1.1727668749999998,0.984880217171261,1.8180415805961816);case REAR_LEFT_WHEEL -> new AABB(-1.1727668749999998,0.0,-1.8218386365750794,-0.8370681250000002,0.984880217171261,-0.8369584194038184);case REAR_RIGHT_WHEEL -> new AABB(0.8370681249999999,0.0,-1.8218386365750794,1.1727668749999998,0.984880217171261,-0.8369584194038184);};}
}
