package net.satinmeat750112.armsandarmistice.sound;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.armor.ArmorSystem;
import net.satinmeat750112.armsandarmistice.projectile.LibraryProjectileEntity;

/** Server broadcasts positional impacts; the library supplies its armor outcome directly. */
@Mod.EventBusSubscriber(modid="arms_and_armistice", bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class VehicleHitSounds {
    private VehicleHitSounds() {}

    public static void play(Entity vehicle, Vec3 point, Projectile projectile, boolean heavy, boolean ricochet, boolean pellet) {
        if (!(vehicle.level() instanceof ServerLevel server)) return;
        ServerPlayer shooter = projectile.getOwner() instanceof ServerPlayer player ? player : null;
        if (projectile.getPersistentData().hasUUID("AA_Firer"))
            shooter = server.getServer().getPlayerList().getPlayer(projectile.getPersistentData().getUUID("AA_Firer"));
        // A shotgun blast can land many pellets on one plate in one tick. Avoid stacked clipping.
        if (pellet) {
            var data=shooter==null ? vehicle.getPersistentData() : shooter.getPersistentData();
            long tick=server.getGameTime();
            String key="AA_LastVehicleHitSound";
            if(data.contains(key) && data.getLong(key)==tick) return;
            data.putLong(key,tick);
        }
        var sound=ricochet ? ModSounds.VEHICLE_RICOCHET.get() : heavy
                ? ModSounds.VEHICLE_HIT_HEAVY.get() : ModSounds.VEHICLE_HIT_LIGHT.get();
        float pitch=(heavy ? .88F : .97F)+server.getRandom().nextFloat()*.12F;
        server.playSound(shooter,point.x,point.y,point.z,sound,SoundSource.HOSTILE,
                heavy ? 2.0F : .85F,pitch);
        // A private, local confirmation remains audible at long range; exclude it from the world broadcast above.
        if (shooter != null && shooter.serverLevel()==server)
            shooter.playNotifySound(sound,SoundSource.HOSTILE,heavy ? .9F : .65F,pitch);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if(event.getProjectile() instanceof LibraryProjectileEntity
                || event.getImpactResult()==ProjectileImpactEvent.ImpactResult.SKIP_ENTITY) return;
        if(event.getRayTraceResult() instanceof EntityHitResult hit && ArmorSystem.hasArmor(hit.getEntity())) {
            play(hit.getEntity(),hit.getLocation(),event.getProjectile(),false,false,false);
        }
    }
}
