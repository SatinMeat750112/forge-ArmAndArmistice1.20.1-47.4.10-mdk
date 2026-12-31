package net.satinmeat750112.armsandarmistice.item;

import net.minecraft.world.entity.Entity;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;

/** Shared server/client permission for weapon operation and matching arm animations. */
public final class SmallArmsAccess {
    private SmallArmsAccess() {}
    public static boolean permits(Entity entity) {
        if(entity instanceof net.minecraft.world.entity.player.Player p && net.satinmeat750112.armsandarmistice.economy.EconomyService.locked(p,p.getMainHandItem()))return false;
        return !entity.isPassenger()
                || entity.getVehicle() instanceof M4ShermanEntity tiger && tiger.isCommander(entity) && !tiger.isCommanderInside();
    }
}
