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
import net.satinmeat750112.armsandarmistice.item.Colt1911Item;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class Colt1911Renderer extends GeoItemRenderer<Colt1911Item> {
    public Colt1911Renderer() { super(new Colt1911Model()); }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                       MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        try {
            // Put the authored grip at the hand origin, instead of carrying the
            // Blockbench modeling height into the player's held-item transform.
            if (Colt1911Item.handView(context)) pose.translate(0, -11.5D / 16, 1.5D / 16);
            if (context == ItemDisplayContext.GUI) pose.translate(0, -12.8D / 16, 3.8D / 16);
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
            getGeoModel().getBone("colt_1911").ifPresent(b -> RenderUtils.prepMatrixForBone(pose, b));
            pose.translate(0, 11.5D / 16, -1.5D / 16);
            // Raise the firing hand around the grip, with the elbow down and outward.
            float side = right ? 1 : -1;
            renderArm(playerRenderer, right, pose, buffers, light, 0, .10, .025, side * 12, -72);
            if (player.getOffhandItem().isEmpty()) {
                float magazineDrop = getGeoModel().getBone("magazine_1911_empty").map(b -> b.getPosY() / 16).orElse(0F);
                renderArm(playerRenderer, !right, pose, buffers, light,
                        right ? -.095 : .095, .055 + magazineDrop, -.025, -side * 32, -64);
            }
        } finally { pose.popPose(); }
    }

    private void renderArm(PlayerRenderer renderer, boolean right, PoseStack pose,
                           MultiBufferSource buffers, int light, double x, double y, double z, float yaw, float pitch) {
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
            pose.scale(.62F, .78F, .62F);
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
