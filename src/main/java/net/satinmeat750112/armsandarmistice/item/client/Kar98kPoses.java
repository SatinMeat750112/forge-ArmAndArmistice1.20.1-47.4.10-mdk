package net.satinmeat750112.armsandarmistice.item.client;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.item.Kar98kItem;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Keep the receiver in the firing hand and solve the supporting hand against the fore-end. */
public final class Kar98kPoses {
    private Kar98kPoses() {}
    public static void initialize() { }
    private static final Map<ModelPart, Float> SCALES = new IdentityHashMap<>();
    public static void restoreScales() {
        SCALES.forEach((part, scale) -> part.yScale = scale);
        SCALES.clear();
    }
    // One shared transform positions the rifle and both hands in player-model pixels.
    // The stock's contact point stays at the shooting shoulder, independent of arm rotations.
    public static Matrix4f shoulderMatrix(float sign, float yaw, float pitch, float ready, boolean crouching) {
        return new Matrix4f().translation(-sign * 3.5F, (crouching ? 3F : 0F) + 2.0F, -2F)
                .rotateY(yaw).rotateX(pitch + (1 - ready) * .85F)
                .rotateZ(Mth.PI).scale(.60F).translate(0, -2.8F, -9F);
    }
    private static void solve(ModelPart arm, Vector3f target, float handSide) {
        float dx = target.x - arm.x, dy = target.y - arm.y, dz = target.z - arm.z;
        float distance = Math.max(.001F, Mth.sqrt(dx * dx + dy * dy + dz * dz));
        arm.xRot = -(float)Math.acos(Mth.clamp(dy / distance, -1, 1));
        arm.yRot = (float)Math.atan2(-dx, -dz);
        arm.zRot = 0;
        Vector3f offset = new org.joml.Quaternionf().rotationYXZ(arm.yRot, arm.xRot, 0)
                .transform(new Vector3f(handSide, 0, 0));
        dx -= offset.x; dy -= offset.y; dz -= offset.z;
        distance = Math.max(.001F, Mth.sqrt(dx * dx + dy * dy + dz * dz));
        arm.xRot = -(float)Math.acos(Mth.clamp(dy / distance, -1, 1));
        arm.yRot = (float)Math.atan2(-dx, -dz);
        SCALES.putIfAbsent(arm, arm.yScale);
        arm.yScale = Mth.clamp(distance / 9F, .55F, 1.65F);
    }
    public static final HumanoidModel.ArmPose HOLD = HumanoidModel.ArmPose.create("KAR98K_HOLD", true,
            (model, entity, side) -> {
                ItemStack stack = entity.getMainHandItem();
                float sign = side == HumanoidArm.RIGHT ? 1 : -1;
                ModelPart main = sign > 0 ? model.rightArm : model.leftArm;
                ModelPart support = sign > 0 ? model.leftArm : model.rightArm;
                int action = Kar98kItem.action(stack);
                float partial = Minecraft.getInstance().getFrameTime();
                float age = stack.hasTag() ? entity.level().getGameTime() - stack.getTag().getLong("Kar98kActionStart") + partial : 0;
                float ready = Kar98kItem.stowed(stack) ? 0 : 1;
                if (action == Kar98kItem.STOW) ready = 1 - Mth.clamp(age / 9, 0, 1);
                if (action == Kar98kItem.DRAW) ready = Mth.clamp(age / 8, 0, 1);
                float pitch = Mth.clamp(model.head.xRot, -.65F, .65F);
                float yaw = Mth.clamp(model.head.yRot, -.6F, .6F);
                float cycle = (action == Kar98kItem.FIRE || action == Kar98kItem.CYCLE)
                        ? Mth.sin(Mth.clamp((age - 3) / 14F, 0, 1) * Mth.PI) : 0;
                boolean loading = action == Kar98kItem.RELOAD_EMPTY || action == Kar98kItem.RELOAD_TACTICAL;
                float reach = loading ? Mth.sin(Mth.clamp(age / Kar98kItem.reloadTicks(stack, action), 0, 1) * Mth.PI) : 0;
                Matrix4f gun = shoulderMatrix(sign, yaw, pitch, ready, entity.isCrouching());
                solve(main, gun.transformPosition(new Vector3f(cycle * 1.5F + reach * .5F, 4.0F + cycle * 1.5F + reach * 3F, 2.5F + cycle * 2F - reach * 4F)), -sign);
                solve(support, gun.transformPosition(new Vector3f(0, 3.4F, -9F)), sign);
                if (model instanceof net.minecraft.client.model.PlayerModel<?> playerModel) {
                    SCALES.putIfAbsent(playerModel.leftSleeve, playerModel.leftSleeve.yScale);
                    SCALES.putIfAbsent(playerModel.rightSleeve, playerModel.rightSleeve.yScale);
                }
                // Vanilla adds idle bob and crouch tilt after custom ArmPose callbacks.
                // Cancel those additions so both hands stay together on the weapon.
                float bobAge = entity.tickCount + partial;
                float bobX = Mth.sin(bobAge * .067F) * .05F;
                float bobZ = Mth.cos(bobAge * .09F) * .05F + .05F;
                main.xRot -= sign * bobX;
                support.xRot += sign * bobX;
                main.zRot -= sign * bobZ;
                support.zRot += sign * bobZ;
                if (entity.isCrouching()) { main.xRot -= .4F; support.xRot -= .4F; }
            });
}
