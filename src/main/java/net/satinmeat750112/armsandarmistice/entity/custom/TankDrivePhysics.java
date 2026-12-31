package net.satinmeat750112.armsandarmistice.entity.custom;
/** Speeds are blocks per tick. Reversing always brakes through a full stop. */
public final class TankDrivePhysics {
 private TankDrivePhysics(){}
 public static double nextSpeed(double current,double target){
  if(!Double.isFinite(current)||!Double.isFinite(target))return 0;
  boolean opposite=current*target<0;
  double goal=opposite?0:target;
  double rate=Math.abs(target)<1e-8?.004:opposite||Math.abs(target)<Math.abs(current)?.012:.01;
  double difference=goal-current;
  return Math.abs(difference)<=rate?goal:current+Math.copySign(rate,difference);
 }
}
