package net.satinmeat750112.armsandarmistice.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "arms_and_armistice",
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class M4ShermanProjectileHandler {
    private M4ShermanProjectileHandler() {}

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof SmallFireball projectile)) {
            return;
        }

        if (!projectile.getPersistentData().getBoolean("ShermanFireCharge")) {
            return;
        }

        if (projectile.level().isClientSide) {
            return;
        }

        Vec3 impact = event.getRayTraceResult().getLocation();

        if (event.getRayTraceResult() instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof M4ShermanEntity tank) {
            M4ShermanEntity.HitboxPart part = tank.getHitboxPart(impact)
                    .orElseGet(() -> tank.getClosestHitboxPart(impact));
            tank.damageComponent(part, 25.0F);
        }

        // Preserve the requested red-concrete impact marker.
        projectile.level().setBlockAndUpdate(
                BlockPos.containing(impact),
                Blocks.RED_CONCRETE.defaultBlockState()
        );

        projectile.discard();
    }
}
