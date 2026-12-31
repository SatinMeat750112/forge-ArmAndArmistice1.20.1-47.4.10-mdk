package net.satinmeat750112.armsandarmistice.event;

import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity;
import net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;

@Mod.EventBusSubscriber(modid = "arms_and_armistice", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TankGunnerEvents {
    private TankGunnerEvents() {}

    public static boolean protectedRider(Entity rider) {
        Entity vehicle = rider.getVehicle();
        return (vehicle instanceof A7VEntity || vehicle instanceof MarkVEntity)
                && !((M4ShermanEntity)vehicle).hullBreached() && ((M4ShermanEntity)vehicle).isCrewMember(rider);
    }

    // Only issued by the server after armor resolution. Ordinary thrown damage
    // keeps its original type and cannot qualify simply by sharing a projectile.
    private static final class CrewHit extends DamageSource {
        private CrewHit(DamageSource source) {
            super(source.typeHolder(), source.getDirectEntity(), source.getEntity());
        }
    }

    public static void afterPenetration(M4ShermanEntity tank, Vec3 entry, Vec3 direction,
                                        float damage, DamageSource source) {
        if (!(tank instanceof A7VEntity || tank instanceof MarkVEntity || tank.hullBreached())
                || tank.level().isClientSide || damage <= 0 || direction.lengthSqr() < 1e-9) return;
        Vec3 end = entry.add(direction.normalize().scale(16));
        Entity nearest = null;
        double best = Double.POSITIVE_INFINITY;
        for (Entity rider : tank.getPassengers()) {
            if (!tank.isCrewMember(rider) || rider.isSpectator()) continue;
            var bounds = rider.getBoundingBox();
            Vec3 hit = bounds.contains(entry) ? entry : bounds.clip(entry, end).orElse(null);
            if (hit != null && entry.distanceToSqr(hit) < best) {
                nearest = rider;
                best = entry.distanceToSqr(hit);
            }
        }
        if (nearest != null) nearest.hurt(new CrewHit(source), damage);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void protectSeatedGunner(LivingAttackEvent event) {
        if (event.getEntity().getVehicle() instanceof M4ShermanEntity tank
                && !tank.hullBreached() && tank.isEnclosedCrew(event.getEntity())) {
            if (event.getSource() instanceof CrewHit && protectedRider(event.getEntity())) return;
            // No persistent invulnerability flag: protection ends immediately on exit.
            event.setCanceled(true);
        }
    }
}
