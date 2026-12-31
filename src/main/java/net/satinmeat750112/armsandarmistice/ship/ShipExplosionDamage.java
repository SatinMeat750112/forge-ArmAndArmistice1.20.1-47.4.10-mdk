package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.projectile.*;
import net.satinmeat750112.armsandarmistice.claims.Territories;
/** Explosion rays see assembled ship blocks, which are absent from the terrain grid. */
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class ShipExplosionDamage {
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void detonate(ExplosionEvent.Detonate event){
  if(event.getLevel().isClientSide)return;var explosion=event.getExplosion();Entity source=explosion.getDirectSourceEntity();boolean he=source instanceof LibraryProjectileEntity shell&&ProjectileLibrary.isHighExplosive(shell.getDefinition());
  if(!(source instanceof PrimedTnt)&&!(source instanceof MinecartTNT)&&!he)return;
  if(!explosion.interactsWithBlocks())return;
  damage(event.getLevel(),explosion.getPosition(),((net.satinmeat750112.armsandarmistice.mixin.ShipExplosionAccessor)explosion).shipBlastRadius(),source);
 }
 static void damage(Level level,Vec3 center,float power){damage(level,center,power,null);}
 public static void damage(Level level,Vec3 center,float power,Entity source){if(level.isClientSide||!Float.isFinite(power)||power<=0)return;double radius=Math.min(32,power*2);for(var ship:BuiltShipEntity.nearby(level,new AABB(center,center).inflate(radius))){
  boolean naval=source instanceof LibraryProjectileEntity shell&&net.satinmeat750112.armsandarmistice.naval.NavalBlast.naval(shell);boolean direct=naval&&source.getPersistentData().hasUUID("NavalDirectShip")&&source.getPersistentData().getUUID("NavalDirectShip").equals(ship.getUUID());
  var grid=new HashMap<BlockPos,BuiltShipEntity.Part>();for(var part:ship.parts())grid.put(part.offset(),part);var broken=new HashSet<BlockPos>();
  // Fixed surface-ray budget; hull material absorbs energy and shields deeper parts.
  for(int x=0;x<16;x++)for(int y=0;y<16;y++)for(int z=0;z<16;z++){if(x!=0&&x!=15&&y!=0&&y!=15&&z!=0&&z!=15)continue;Vec3 step=new Vec3(x/15D*2-1,y/15D*2-1,z/15D*2-1).normalize().scale(.3);Vec3 point=center;double energy=power*(direct?2.8:1.3);BlockPos last=null;
   for(int n=0;n<Math.ceil(radius/.3)&&energy>0;n++,point=point.add(step)){BlockPos world=BlockPos.containing(point);if(!level.hasChunkAt(world))break;var terrain=level.getBlockState(world);if(!terrain.isAir()&&!(terrain.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock))energy-=(terrain.getBlock().getExplosionResistance()+.3)*.3;
    Vec3 local=ship.worldToLocal(point);BlockPos pos=BlockPos.containing(local.x+.5,local.y,local.z+.5);var part=grid.get(pos);if(part!=null){double resistance=part.state().getBlock().getExplosionResistance();energy-=(resistance+.3)*.3;if(naval&&!pos.equals(last))energy-=ShipConstruction.armor(part.state())*.12;if(energy>0&&!pos.equals(last)&&part.state().getDestroySpeed(level,world)>=0&&!Territories.protectedAt(level,world))broken.add(pos);last=pos;}else last=null;energy-=.225;
   }
  }
  if(!broken.isEmpty())ship.destroyBlastParts(broken);
 }}
 public static void armorImpact(LibraryProjectileEntity shell,EntityHitResult hit){if(!(hit.getEntity() instanceof BuiltShipEntity ship))return;Vec3 local=ship.worldToLocal(hit.getLocation());BuiltShipEntity.Part part=null;double closest=Double.MAX_VALUE;for(var p:ship.parts()){double d=local.distanceToSqr(new Vec3(p.offset().getX(),p.offset().getY()+.5,p.offset().getZ()));if(d<closest){closest=d;part=p;}}if(part==null||!net.satinmeat750112.armsandarmistice.claims.Territories.build(ship.level(),BlockPos.containing(hit.getLocation()),shell.getOwner()))return;double armor=ShipConstruction.armor(part.state());Vec3 c=local.subtract(part.offset().getX(),part.offset().getY()+.5,part.offset().getZ());Vec3 velocity=ship.worldToLocal(hit.getLocation().add(shell.getDeltaMovement())).subtract(local).normalize();double incidence=Math.abs(c.x)>=Math.abs(c.y)&&Math.abs(c.x)>=Math.abs(c.z)?Math.abs(velocity.x):Math.abs(c.y)>=Math.abs(c.z)?Math.abs(velocity.y):Math.abs(velocity.z);if(armor>0&&shell.getDefinition().ballistics().penetrationAt(shell.getTravelDistance())>=armor/Math.max(.15,incidence))ship.destroyBlastParts(Set.of(part.offset()));}
 public static EntityHitResult trace(Level level,Entity owner,Vec3 start,Vec3 end){EntityHitResult closest=null;double distance=start.distanceToSqr(end);for(var ship:BuiltShipEntity.nearby(level,new AABB(start,end).inflate(.1))){if(owner!=null&&owner.getRootVehicle()==ship)continue;Vec3 a=ship.worldToLocal(start),b=ship.worldToLocal(end);for(AABB box:ship.localBoxes()){var hit=box.clip(a,b);if(hit.isEmpty())continue;Vec3 point=ship.localToWorld(hit.get());double d=start.distanceToSqr(point);if(d<distance){distance=d;closest=new EntityHitResult(ship,point);}}}return closest;}
}
