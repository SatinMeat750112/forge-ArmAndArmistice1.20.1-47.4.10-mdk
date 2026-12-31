package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.core.BlockPos;import net.minecraft.world.phys.Vec3;import net.minecraft.world.level.block.state.BlockState;import net.minecraft.tags.BlockTags;import net.minecraftforge.event.level.ExplosionEvent;import net.minecraftforge.eventbus.api.*;import net.minecraftforge.fml.common.Mod;import net.satinmeat750112.armsandarmistice.projectile.*;
/** Bounded crater footprint for 14-inch HE; no chunk generation or unbounded blast rays. */
@Mod.EventBusSubscriber(modid="arms_and_armistice") public final class NavalBlast {
 public static boolean naval(LibraryProjectileEntity shell){return shell.getDefinition().id().getNamespace().equals("arms_and_armistice")&&(shell.getDefinition().caliberMm()==155||shell.getDefinition().caliberMm()==380||shell.getDefinition().caliberMm()==356||shell.getDefinition().caliberMm()==460)&&ProjectileLibrary.isHighExplosive(shell.getDefinition());}
 public static int radius(LibraryProjectileEntity shell){return shell.getDefinition().caliberMm()==155?3:shell.getDefinition().caliberMm()==460?8:NavalBallistics.SOIL_RADIUS;}
 public static float power(LibraryProjectileEntity shell){return shell.getDefinition().caliberMm()==155?3F:shell.getDefinition().caliberMm()==460?7.5F:NavalBallistics.BLAST_POWER;}
 public static int materialRadius(BlockState state){return state.is(BlockTags.BASE_STONE_OVERWORLD)||state.is(net.minecraft.world.level.block.Blocks.COBBLESTONE)?NavalBallistics.ROCK_RADIUS:NavalBallistics.SOIL_RADIUS;}
 public static boolean terrain(BlockState s){return HEExplosionProtection.canDestroy(s)||s.is(BlockTags.DIRT)||s.is(BlockTags.SAND)||s.is(BlockTags.BASE_STONE_OVERWORLD)||s.is(net.minecraft.world.level.block.Blocks.GRAVEL);}
 public static boolean inside(Vec3 center,BlockPos pos,int radius){Vec3 d=Vec3.atCenterOf(pos).subtract(center);return (d.x*d.x+d.z*d.z+4*d.y*d.y)<=radius*radius;}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void crater(ExplosionEvent.Detonate e){if(e.getLevel().isClientSide||!(e.getExplosion().getDirectSourceEntity() instanceof LibraryProjectileEntity shell)||!naval(shell)||!e.getExplosion().interactsWithBlocks())return;Vec3 center=e.getExplosion().getPosition();
  // Keep Minecraft's energy/resistance-tested blast rays, then bound the crater by material.
  // This preserves shielding by rock, armor and unbreakable blocks without a second terrain scan.
  e.getAffectedBlocks().removeIf(p->{if(!e.getLevel().hasChunkAt(p))return true;var state=e.getLevel().getBlockState(p);return !terrain(state)||!inside(center,p,Math.min(radius(shell),materialRadius(state)+(shell.getDefinition().caliberMm()==460?(materialRadius(state)==NavalBallistics.ROCK_RADIUS?1:2):0)))||state.getDestroySpeed(e.getLevel(),p)<0||net.satinmeat750112.armsandarmistice.claims.Territories.protectedAt(e.getLevel(),p);});
 }
}
