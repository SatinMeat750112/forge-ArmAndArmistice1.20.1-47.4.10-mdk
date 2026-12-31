package net.satinmeat750112.armsandarmistice.item.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.PlayerModelPart;
import com.mojang.math.Axis;
import software.bernie.geckolib.util.RenderUtils;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.item.Model10Item;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class Model10Renderer extends GeoItemRenderer<Model10Item> {
    private record PlayerContext(net.minecraft.world.entity.player.Player player,
            net.minecraft.client.model.PlayerModel<?> model) { }
    private static final java.util.Deque<PlayerContext> PLAYERS = new java.util.ArrayDeque<>();
    public static void beginPlayer(net.minecraft.world.entity.player.Player player,
            net.minecraft.client.model.PlayerModel<?> model) { PLAYERS.push(new PlayerContext(player, model)); }
    public static void endPlayer() { if (!PLAYERS.isEmpty()) PLAYERS.pop(); }
    private boolean placeAtShoulder(ItemStack stack, ItemDisplayContext context, PoseStack pose) {
        if (PLAYERS.isEmpty() || (context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                && context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) return false;
        var current = PLAYERS.peek();
        var player = current.player();
        if (!(player.getMainHandItem().getItem() instanceof Model10Item)) return false;
        var side = player.getMainArm();
        float sign = side == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
        PoseStack hand = new PoseStack();
        current.model().translateToHand(side, hand);
        hand.mulPose(Axis.XP.rotationDegrees(-90));
        hand.mulPose(Axis.YP.rotationDegrees(180));
        hand.translate(sign / 16F, .125F, -.625F);
        // Third-person item JSON is identity. Remove vanilla's item and hand attachment.
        pose.translate(.5, .5, .5);
        pose.mulPoseMatrix(new org.joml.Matrix4f(hand.last().pose()).invert());
        pose.last().normal().mul(new org.joml.Matrix3f(hand.last().pose()).transpose());
        float partial = Minecraft.getInstance().getFrameTime();
        float age = stack.hasTag() ? player.level().getGameTime() - stack.getTag().getLong("Model10ActionStart") + partial : 0;
        float ready = Model10Item.stowed(stack) ? 0 : 1;
        if (Model10Item.action(stack) == Model10Item.STOW) ready = 1 - net.minecraft.util.Mth.clamp(age / 9, 0, 1);
        if (Model10Item.action(stack) == Model10Item.DRAW) ready = net.minecraft.util.Mth.clamp(age / 8, 0, 1);
        var gun = Model10Poses.shoulderMatrix(sign,
                net.minecraft.util.Mth.clamp(current.model().head.yRot, -.6F, .6F),
                net.minecraft.util.Mth.clamp(current.model().head.xRot, -.65F, .65F), ready, player.isCrouching());
        // Convert the model-pixel translation to renderer units; rotation/scale stay unchanged.
        gun.m30(gun.m30() / 16F); gun.m31(gun.m31() / 16F); gun.m32(gun.m32() / 16F);
        pose.mulPoseMatrix(gun);
        pose.last().normal().mul(new org.joml.Matrix3f(gun).invert().transpose());
        pose.translate(-.5, -.51, -.5);
        return true;
    }
    public Model10Renderer() { super(new Model10Model()); }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                       MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        try {
            // Put the authored grip at the hand origin, instead of carrying the
            // Blockbench modeling height into the player's held-item transform.
            if (!placeAtShoulder(stack, context, pose) && Model10Item.handView(context)) pose.translate(0, -4.4D / 16, -2.5D / 16);
            if (context == ItemDisplayContext.GUI) pose.translate(0, -3.31113D / 16, 8.96559D / 16);
            super.renderByItem(stack, context, pose, buffers, light, overlay);
            if (context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                renderArms(stack, context, pose, buffers, light);
        } finally {
            pose.popPose();
        }
    }
    private void renderArms(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                            MultiBufferSource buffers, int light) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.isInvisible()) return;
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        if (!(renderer instanceof PlayerRenderer playerRenderer)) return;
        boolean right = context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        pose.pushPose();
        try {
            // Match GeckoLib's model translation and the animated weapon root.
            pose.translate(.5, .51, .5);
            getGeoModel().getBone("model10_root").ifPresent(b -> RenderUtils.prepMatrixForBone(pose, b));
            pose.translate(0, 4.4D / 16, 2.5D / 16);
            // Raise the firing hand around the grip, with the elbow down and outward.
            float side = right ? 1 : -1;
            renderArm(playerRenderer, right, pose, buffers, light, side * .025, -.15, .055, side * 8, -70, .92F);
            if (player.getOffhandItem().isEmpty()) {
                float pumpBack = getGeoModel().getBone("m10_pump").map(b -> b.getPosZ() / 16).orElse(0F);
                int action = Model10Item.action(stack);
                boolean loading = action == Model10Item.RELOAD_EMPTY || action == Model10Item.RELOAD_TACTICAL;
                float age = stack.hasTag() ? (player.level().getGameTime() - stack.getTag().getLong("Model10ActionStart")
                        + Minecraft.getInstance().getFrameTime()) : 0;
                float reach = loading ? net.minecraft.util.Mth.sin(net.minecraft.util.Mth.clamp(age / (action == Model10Item.RELOAD_EMPTY ? 24F : 14F), 0, 1) * (float)Math.PI) : 0;
                renderArm(playerRenderer, !right, pose, buffers, light,
                        (right ? -.025 : .025), -.155 - reach * .10, -.76 + pumpBack + reach * .64, -side * 8, -72, 1.45F);
            }
        } finally { pose.popPose(); }
    }

    private void renderArm(PlayerRenderer renderer, boolean right, PoseStack pose,
                           MultiBufferSource buffers, int light, double x, double y, double z, float yaw, float pitch, float armLength) {
        var player = Minecraft.getInstance().player;
        ModelPart arm = right ? renderer.getModel().rightArm : renderer.getModel().leftArm;
        ModelPart sleeve = right ? renderer.getModel().rightSleeve : renderer.getModel().leftSleeve;
        PartPose oldArm = arm.storePose(), oldSleeve = sleeve.storePose();
        boolean armVisible = arm.visible, sleeveVisible = sleeve.visible;
        pose.pushPose();
        try {
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            // Slender forearms converge on the grip rather than running parallel.
            pose.scale(.60F, armLength, .60F);
            // Put the end of the hand at the grip; the forearm extends toward the camera.
            pose.translate(right ? 1D / 16 : -1D / 16, -9D / 16, 0);
            arm.loadPose(PartPose.ZERO);
            sleeve.loadPose(PartPose.ZERO);
            arm.visible = true;
            sleeve.visible = player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);
            arm.render(pose, buffers.getBuffer(RenderType.entitySolid(player.getSkinTextureLocation())), light, OverlayTexture.NO_OVERLAY);
            sleeve.render(pose, buffers.getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation())), light, OverlayTexture.NO_OVERLAY);
        } finally {
            arm.loadPose(oldArm); sleeve.loadPose(oldSleeve);
            arm.visible = armVisible; sleeve.visible = sleeveVisible;
            pose.popPose();
        }
    }

}
