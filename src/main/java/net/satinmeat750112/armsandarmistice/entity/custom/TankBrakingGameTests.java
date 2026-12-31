package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class TankBrakingGameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void tanksBrakeSymmetrically(GameTestHelper h){
  for(double speed:new double[]{.16,.32,.96}){
   double f=speed,r=-speed;int ticks=0;
   while(f!=0&&ticks++<300){double next=TankDrivePhysics.nextSpeed(f,0);r=TankDrivePhysics.nextSpeed(r,0);h.assertTrue(next>=0&&next<f,"Coasting slows without changing direction");h.assertTrue(Math.abs(next+r)<1e-9,"Reverse braking matches forward");f=next;}
   h.assertTrue(f==0&&r==0,"Both directions reach a full stop");
  }
  h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void tanksStopBeforeReversing(GameTestHelper h){
  double speed=.32;int coastTicks=0,brakeTicks=0;double coast=speed;
  while(coast>0&&coastTicks++<200)coast=TankDrivePhysics.nextSpeed(coast,0);
  while(speed>0&&brakeTicks++<200){speed=TankDrivePhysics.nextSpeed(speed,-.16);h.assertTrue(speed>=0,"Cannot jump straight into reverse");}
  h.assertTrue(speed==0&&brakeTicks<coastTicks,"Opposite input brakes more strongly than coasting");
  h.assertTrue(TankDrivePhysics.nextSpeed(speed,-.16)<0,"Reverse engages after stopping");
  h.assertTrue(TankDrivePhysics.nextSpeed(0,0)==0,"Parked tank stays still");h.succeed();
 }
}
