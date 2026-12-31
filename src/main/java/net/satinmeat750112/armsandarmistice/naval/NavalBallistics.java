package net.satinmeat750112.armsandarmistice.naval;
/** 14-inch HC baseline: OP 1167's 2660 ft/s; Minecraft assumes one block/metre. */
public final class NavalBallistics {
 public static final double SPEED=2660*.3048/20,GRAVITY=9.81/400,MASS_KG=1275*.45359237;
 public static final int RELOAD=45*20,VOLLEY_DELAY=4;public static final float BLAST_POWER=6;
 public static final int SOIL_RADIUS=6,ROCK_RADIUS=3;
 public static boolean loadedSegment(net.minecraft.world.level.Level level,net.minecraft.world.phys.Vec3 a,net.minecraft.world.phys.Vec3 b){int minX=net.minecraft.util.Mth.floor(Math.min(a.x,b.x))>>4,maxX=net.minecraft.util.Mth.floor(Math.max(a.x,b.x))>>4,minZ=net.minecraft.util.Mth.floor(Math.min(a.z,b.z))>>4,maxZ=net.minecraft.util.Mth.floor(Math.max(a.z,b.z))>>4;for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)if(!level.hasChunk(x,z))return false;return true;}
 private NavalBallistics(){}
}
