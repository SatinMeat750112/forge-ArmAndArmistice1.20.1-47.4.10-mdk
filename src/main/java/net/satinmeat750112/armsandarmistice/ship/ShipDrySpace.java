package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.Level;import net.minecraft.world.phys.*;
public final class ShipDrySpace {
 public static int index(BlockPos p){int x=p.getX()+49,y=p.getY()+49,z=p.getZ()+49;return x<0||x>=99||y<0||y>=99||z<0||z>=99?-1:(y*99+z)*99+x;}
 public static boolean dry(Level level,Vec3 point){for(var ship:BuiltShipEntity.nearby(level,new AABB(point,point).inflate(.01))){var local=ship.worldToLocal(point);int i=index(BlockPos.containing(local.x+.5,local.y,local.z+.5));if(i>=0&&ship.dryCell(i))return true;}return false;}
}
