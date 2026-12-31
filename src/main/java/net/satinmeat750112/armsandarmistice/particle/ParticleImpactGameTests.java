package net.satinmeat750112.armsandarmistice.particle;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.projectile.LibraryProjectileEntity;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class ParticleImpactGameTests {
    private static LibraryProjectileEntity shot(GameTestHelper h) {
        var shot=ModEntities.LIBRARY_PROJECTILE.get().create(h.getLevel());
        shot.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(1,3,2))));
        shot.setDeltaMovement(4,0,0);
        return shot;
    }
    private static boolean splashed(LibraryProjectileEntity shot) throws Exception {
        var field=LibraryProjectileEntity.class.getDeclaredField("waterEntryEffect");
        field.setAccessible(true); return field.getBoolean(shot);
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void fastWaterEntryKeepsBallistics(GameTestHelper h) throws Exception {
        h.setBlock(new BlockPos(3,3,2),Blocks.WATER);
        var shot=shot(h); var start=shot.position(); shot.tick();
        h.assertTrue(splashed(shot),"Fast projectile detects water crossed between ticks");
        h.assertTrue(!shot.isRemoved() && Math.abs(shot.getX()-start.x-4)<1e-6,"Cosmetic water effect preserves projectile travel");
        shot.discard(); h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void wallBlocksSplash(GameTestHelper h) throws Exception {
        h.setBlock(new BlockPos(2,3,2),Blocks.STONE);
        h.setBlock(new BlockPos(3,3,2),Blocks.WATER);
        var shot=shot(h); shot.tick();
        h.assertTrue(!splashed(shot),"Water behind a solid wall produces no splash");
        h.assertTrue(shot.isRemoved(),"Projectile still impacts the nearer wall");
        h.succeed();
    }
}
