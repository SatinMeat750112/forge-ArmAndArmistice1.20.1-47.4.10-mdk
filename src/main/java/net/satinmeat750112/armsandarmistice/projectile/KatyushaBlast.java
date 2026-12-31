package net.satinmeat750112.armsandarmistice.projectile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.*;
/** Separates the small terrain footprint from the 15-block anti-personnel blast. */
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class KatyushaBlast {
 public static final double ENTITY_RADIUS=15;
 public static boolean matches(Entity source){return source instanceof LibraryProjectileEntity shell&&shell.getDefinition()==ProjectileLibrary.M13_ROCKET||source instanceof KatyushaEntity&&source.getPersistentData().getBoolean("KatyushaCookoff");}
 public static void explode(Level level,Entity source,Vec3 point){if(!level.isClientSide)level.explode(source,point.x,point.y,point.z,7.5F,false,Level.ExplosionInteraction.MOB);}
 public static boolean insideCrater(Vec3 center,BlockPos block){BlockPos origin=BlockPos.containing(center);return Math.abs(block.getX()-origin.getX())<=1&&Math.abs(block.getZ()-origin.getZ())<=1&&block.getY()>=origin.getY()-1&&block.getY()<=origin.getY()+1;}
 public static boolean exposed(Level level,Vec3 center,Entity target){
  var b=target.getBoundingBox();
  for(double y:new double[]{b.minY+.1,(b.minY+b.maxY)*.5,b.maxY-.1}){
   Vec3 to=new Vec3(target.getX(),y,target.getZ());
   var wall=level.clip(new ClipContext(center,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,target));if(wall.getType()!=HitResult.Type.MISS)continue;
   if(net.satinmeat750112.armsandarmistice.ship.ShipExplosionDamage.trace(level,null,center,to)!=null)continue;
   boolean covered=false;
   for(var shield:level.getEntities(target,new AABB(center,to).inflate(.01))){
    if(shield instanceof M4ShermanEntity tank){
     if(PanzerIVHitboxes.applies(tank)?PanzerIVHitboxes.trace(tank,center,to).isPresent():tank.getBoundingBox().clip(center,to).isPresent()){covered=true;break;}
    }else if(shield instanceof KubelwagenEntity car&&!car.getPersistentData().getBoolean("KatyushaCookoff")&&KubelwagenHitboxes.trace(car,center,to).isPresent()){covered=true;break;}
   }
   if(!covered)return true;
  }
  return false;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void detonate(ExplosionEvent.Detonate event){
  var explosion=event.getExplosion();var source=explosion.getDirectSourceEntity();if(event.getLevel().isClientSide||!matches(source))return;
  Vec3 center=explosion.getPosition();var level=event.getLevel();
  // Check cover against intact terrain before Minecraft removes the bounded crater.
  var victims=new java.util.ArrayList<>(event.getAffectedEntities());
  event.getAffectedEntities().removeIf(e->e.position().distanceToSqr(center)>ENTITY_RADIUS*ENTITY_RADIUS);
  for(var e:victims)if(e instanceof Player player&&!player.isSpectator()&&!player.getAbilities().invulnerable&&player.position().distanceToSqr(center)<=ENTITY_RADIUS*ENTITY_RADIUS){
   if(net.satinmeat750112.armsandarmistice.claims.Territories.protectedAt(level,player.blockPosition())){event.getAffectedEntities().remove(player);continue;}
   if(exposed(level,center,player))player.hurt(level.damageSources().genericKill(),Float.MAX_VALUE);
   // Fully protected players must not receive vanilla damage through vehicle geometry.
   event.getAffectedEntities().remove(player);
  }
  event.getAffectedBlocks().removeIf(p->!insideCrater(center,p)||!level.hasChunkAt(p)||!net.satinmeat750112.armsandarmistice.naval.NavalBlast.terrain(level.getBlockState(p))||net.satinmeat750112.armsandarmistice.claims.Territories.protectedAt(level,p));
  if(explosion.interactsWithBlocks())net.satinmeat750112.armsandarmistice.ship.ShipExplosionDamage.damage(level,center,1.5F,source);
 }
}
