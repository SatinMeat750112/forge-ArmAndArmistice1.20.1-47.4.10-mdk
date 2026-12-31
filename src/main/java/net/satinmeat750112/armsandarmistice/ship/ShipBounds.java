package net.satinmeat750112.armsandarmistice.ship;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
/** Exact yaw-only AABB projection, without allocating eight corner vectors per box. */
public final class ShipBounds {
 public static AABB at(AABB b,Vec3 p,float cosine,float sine){
  double x=(b.minX+b.maxX)*.5,z=(b.minZ+b.maxZ)*.5;
  double rx=(b.maxX-b.minX)*.5*Math.abs(cosine)+(b.maxZ-b.minZ)*.5*Math.abs(sine);
  double rz=(b.maxZ-b.minZ)*.5*Math.abs(cosine)+(b.maxX-b.minX)*.5*Math.abs(sine);
  double cx=x*cosine+z*sine+p.x,cz=z*cosine-x*sine+p.z;
  return new AABB(cx-rx,b.minY+p.y,cz-rz,cx+rx,b.maxY+p.y,cz+rz);
 }
 public static AABB union(List<AABB> boxes,Vec3 p,float yaw){
  float angle=(float)-Math.toRadians(yaw),c=Mth.cos(angle),s=Mth.sin(angle);
  double minX=Double.POSITIVE_INFINITY,minY=minX,minZ=minX,maxX=-minX,maxY=-minX,maxZ=-minX;
  for(AABB b:boxes){double x=(b.minX+b.maxX)*.5,z=(b.minZ+b.maxZ)*.5;
   double rx=(b.maxX-b.minX)*.5*Math.abs(c)+(b.maxZ-b.minZ)*.5*Math.abs(s);
   double rz=(b.maxZ-b.minZ)*.5*Math.abs(c)+(b.maxX-b.minX)*.5*Math.abs(s);
   double cx=x*c+z*s+p.x,cz=z*c-x*s+p.z;
   minX=Math.min(minX,cx-rx);maxX=Math.max(maxX,cx+rx);minY=Math.min(minY,b.minY+p.y);maxY=Math.max(maxY,b.maxY+p.y);minZ=Math.min(minZ,cz-rz);maxZ=Math.max(maxZ,cz+rz);
  }
  return boxes.isEmpty()?new AABB(p,p):new AABB(minX,minY,minZ,maxX,maxY,maxZ);
 }
}
