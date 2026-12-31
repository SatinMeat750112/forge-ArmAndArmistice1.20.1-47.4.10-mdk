package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;import net.minecraftforge.gametest.*;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class Sdkfz751MotionGameTests{
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void trackLoopAndWheelPivots(GameTestHelper h){var m=Sdkfz751Entity.MOTION;h.assertTrue(m.count(true)==45&&m.count(false)==45,"Both authored track loops have 45 links");for(var entry:m.BONES.entrySet()){var b=entry.getValue();if(b.link()){var p=m.point(entry.getKey(),b.center(),m.length(b.right()));h.assertTrue(p.distanceTo(b.center())<.00001,"Full track loop returns to original position");var reverse=m.point(entry.getKey(),m.point(entry.getKey(),b.center(),0),-m.length(b.right()));h.assertTrue(reverse.distanceTo(b.center())<.00001,"Reverse loop returns to original position");}else h.assertTrue(m.point(entry.getKey(),b.pivot(),1.0).distanceTo(b.pivot())<.00001,"Wheel axle remains fixed while rotating");}h.succeed();}
}
