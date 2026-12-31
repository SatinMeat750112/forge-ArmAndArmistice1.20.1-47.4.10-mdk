package net.satinmeat750112.armsandarmistice.projectile;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** HE only destroys approved materials; all other blocks still shield entities from blast. */
@Mod.EventBusSubscriber(modid = "arms_and_armistice")
public final class HEExplosionProtection {
    private static final TagKey<Block> BREAKABLE = TagKey.create(Registries.BLOCK,
            new ResourceLocation("arms_and_armistice", "he_destructible"));

    public static boolean canDestroy(BlockState state) {
        Block block = state.getBlock();
        return state.is(BREAKABLE) || block instanceof FenceBlock || block instanceof FenceGateBlock
                || block instanceof BushBlock || block instanceof LeavesBlock || block instanceof GrowingPlantBlock
                || block instanceof CactusBlock || block instanceof SugarCaneBlock || block instanceof BambooStalkBlock;
    }

    @SubscribeEvent
    public static void restrictBlast(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof LibraryProjectileEntity shell
                && ProjectileLibrary.isHighExplosive(shell.getDefinition())) {
            event.getAffectedBlocks().removeIf(pos -> !(net.satinmeat750112.armsandarmistice.naval.NavalBlast.naval(shell)?net.satinmeat750112.armsandarmistice.naval.NavalBlast.terrain(event.getLevel().getBlockState(pos)):canDestroy(event.getLevel().getBlockState(pos))));
        }
    }
}
