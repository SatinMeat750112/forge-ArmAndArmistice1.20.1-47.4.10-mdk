package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.item.UniformItem;
import software.bernie.geckolib.model.GeoModel;

public class UniformArmorModel extends GeoModel<UniformItem> {
    @Override
    public void setCustomAnimations(UniformItem item, long instanceId, AnimationState<UniformItem> state) {
        super.setCustomAnimations(item, instanceId, state);
        getBone("cape").ifPresent(cape -> {
            // Reset for every wearer/render: shared armor models must not retain another player's sway.
            var rest = cape.getInitialSnapshot();
            cape.setRotX(rest.getRotX());
            cape.setRotY(rest.getRotY());
            cape.setRotZ(rest.getRotZ());
            if (!(state.getData(DataTickets.ENTITY) instanceof Player player)) return;

            float partialTick = state.getPartialTick();
            // Use vanilla's smoothed cloak position, including its teleport reset.
            double dx = Mth.lerp(partialTick, player.xCloakO, player.xCloak)
                    - Mth.lerp(partialTick, player.xo, player.getX());
            double dy = Mth.lerp(partialTick, player.yCloakO, player.yCloak)
                    - Mth.lerp(partialTick, player.yo, player.getY());
            double dz = Mth.lerp(partialTick, player.zCloakO, player.zCloak)
                    - Mth.lerp(partialTick, player.zo, player.getZ());
            float yaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
            double sin = Mth.sin(yaw);
            double back = -Mth.cos(yaw);
            float lift = Mth.clamp((float) dy * 10.0F, -6.0F, 32.0F);
            float trail = Mth.clamp((float) (dx * sin + dz * back) * 100.0F, 0.0F, 150.0F);
            float sway = Mth.clamp((float) (dx * back - dz * sin) * 100.0F, -20.0F, 20.0F);
            float bob = Mth.lerp(partialTick, player.oBob, player.bob);
            lift += Mth.sin(Mth.lerp(partialTick, player.walkDistO, player.walkDist) * 6.0F) * 32.0F * bob;
            if (player.isCrouching()) lift += 25.0F;

            // GeckoLib armor uses upward Y. Negative X swings this authored cape backward.
            // Subtract inherited torso pitch so crouching does not tilt the cape twice.
            float bodyPitch = getBone("armorBody").map(body -> body.getRotX()).orElse(0.0F);
            cape.setRotX(rest.getRotX() - (6.0F + trail * 0.5F + lift) * Mth.DEG_TO_RAD - bodyPitch);
            cape.setRotY(rest.getRotY() + sway * 0.5F * Mth.DEG_TO_RAD);
            cape.setRotZ(rest.getRotZ() + sway * 0.5F * Mth.DEG_TO_RAD);
        });
    }

    @Override
    public ResourceLocation getModelResource(UniformItem item) {
        return new ResourceLocation(ArmsAndArmistice.MODID, "geo/" + item.getModelName() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(UniformItem item) {
        return new ResourceLocation(ArmsAndArmistice.MODID, "textures/armor/" + item.getModelName() + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(UniformItem item) {
        return new ResourceLocation(ArmsAndArmistice.MODID, "animations/uniform.animation.json");
    }
}
