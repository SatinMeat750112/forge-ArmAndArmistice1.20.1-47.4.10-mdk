package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.item.Colt1911Item;

/** Aimed two-hand grip, supporting hand reload movement, and lowering into stow. */
public final class Colt1911Poses {
    private Colt1911Poses() {}
    /** Called during item client initialization, never lazily from the first render. */
    public static void initialize() {
        // Invoking this method initializes HOLD before player models are animated.
    }
    public static final HumanoidModel.ArmPose HOLD = HumanoidModel.ArmPose.create("COLT_1911_HOLD", true,
            (model, entity, side) -> {
                ItemStack stack = entity.getMainHandItem();
                boolean right = side == HumanoidArm.RIGHT;
                float sign = right ? 1 : -1;
                ModelPart main = right ? model.rightArm : model.leftArm;
                ModelPart support = right ? model.leftArm : model.rightArm;
                int action = Colt1911Item.action(stack);
                float age = stack.hasTag() ? (entity.level().getGameTime() - stack.getTag().getLong("ColtActionStart")
                        + Minecraft.getInstance().getFrameTime()) : 0;
                float ready = Colt1911Item.stowed(stack) ? 0 : 1;
                if (action == Colt1911Item.STOW) ready = 1 - Mth.clamp(age / 9, 0, 1);
                if (action == Colt1911Item.DRAW) ready = Mth.clamp(age / 8, 0, 1);
                main.xRot = Mth.lerp(ready, -.12F, -Mth.HALF_PI + model.head.xRot);
                main.yRot = ready * (model.head.yRot - sign * .12F);
                main.zRot = 0;
                support.xRot = Mth.lerp(ready, -.1F, -1.45F + model.head.xRot);
                support.yRot = ready * (model.head.yRot + sign * .55F);
                support.zRot = 0;
                if (action == Colt1911Item.RELOAD_EMPTY || action == Colt1911Item.RELOAD_TACTICAL) {
                    float length = action == Colt1911Item.RELOAD_EMPTY ? 42 : 32;
                    float progress = Mth.clamp(age / length, 0, 1);
                    float reach = Mth.sin(progress * Mth.PI);
                    main.xRot += .32F * reach;
                    main.zRot = sign * .24F * reach;
                    support.xRot += .85F * reach;
                    support.yRot += sign * .2F * reach;
                }
            });
}
