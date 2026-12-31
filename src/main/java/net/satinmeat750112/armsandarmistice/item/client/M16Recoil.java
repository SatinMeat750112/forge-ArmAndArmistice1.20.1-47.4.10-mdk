package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.satinmeat750112.armsandarmistice.item.M16Item;

/** Changes the actual look angles used by later shots, rather than a cosmetic camera offset. */
public final class M16Recoil {
    private M16Recoil() { }
    public static void apply(float climb, float sideways) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || !player.isAlive() || player.isSpectator()
                || !(player.getMainHandItem().getItem() instanceof M16Item)
                || mc.screen != null || mc.isPaused()
                || !Float.isFinite(climb) || !Float.isFinite(sideways)) return;
        float steady = Mth.lerp(Colt1911ClientEvents.aimProgress(mc.getFrameTime()), 1F, .80F);
        float previousPitch = player.getXRot();
        player.setXRot(Mth.clamp(previousPitch - Mth.clamp(climb, 0F, 4F) * steady, -90F, 90F));
        float yawKick = Mth.clamp(sideways, -2F, 2F) * steady;
        player.setYRot(player.getYRot() + yawKick);
        // Match vanilla mouse-look interpolation while keeping user compensation additive.
        player.xRotO += player.getXRot() - previousPitch;
        player.yRotO += yawKick;
    }
}
