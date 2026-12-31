package net.satinmeat750112.armsandarmistice.entity.custom;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
/** Tiger data adapter; animation math is shared by tracked vehicles. */
public final class TigerTrackMotion {
 public static final TankTrackMotion DATA=new TankTrackMotion("tiger_motion");
 public static final Map<String,TankTrackMotion.Bone> BONES=DATA.BONES;
 public static double length(boolean right){return DATA.length(right);}
 public static double sideX(boolean right){return DATA.sideX(right);}
 public static Vec3 rotate(Vec3 p,double angle){return TankTrackMotion.rotate(p,angle);}
 public static TankTrackMotion.Pose pose(String name,double distance){return DATA.pose(name,distance);}
 public static Vec3 point(String name,Vec3 p,double distance){return DATA.point(name,p,distance);}
}
