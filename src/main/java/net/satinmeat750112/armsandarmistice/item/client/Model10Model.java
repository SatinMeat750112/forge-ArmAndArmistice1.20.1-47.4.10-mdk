package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.item.Model10Item;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class Model10Model extends GeoModel<Model10Item> {
    private static ResourceLocation id(String path) { return new ResourceLocation("arms_and_armistice", path); }
    @Override public ResourceLocation getModelResource(Model10Item item) { return id("geo/model10.geo.json"); }
    @Override public ResourceLocation getTextureResource(Model10Item item) { return id("textures/entity/model10.png"); }
    @Override public ResourceLocation getAnimationResource(Model10Item item) { return id("animations/model10.animation.json"); }
    @Override public void setCustomAnimations(Model10Item item, long id, AnimationState<Model10Item> state) {
        super.setCustomAnimations(item, id, state);
        ItemStack stack = state.getData(DataTickets.ITEMSTACK);
        if (stack == null) return;
        getBone("pelet_var1").ifPresent(b -> b.setHidden(true));
        getBone("pelet_var2").ifPresent(b -> b.setHidden(true));
        int action = Model10Item.action(stack);
        float age = stack.hasTag() && net.minecraft.client.Minecraft.getInstance().level != null
                ? net.minecraft.client.Minecraft.getInstance().level.getGameTime() - stack.getTag().getLong("Model10ActionStart")
                    + net.minecraft.client.Minecraft.getInstance().getFrameTime() : 0;
        var perspective = state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
        boolean hand = Model10Item.handView(perspective);
        boolean loading = hand && (action == Model10Item.RELOAD_EMPTY || action == Model10Item.RELOAD_TACTICAL)
                && age >= 2 && age < 10;
        boolean ejecting = hand && action == Model10Item.FIRE && age >= 6 && age < 12;
        getBone("shot_gun_shell").ifPresent(b -> {
            b.setHidden(!(loading || ejecting));
            // Anchor to the bottom port before showing it, even on the first animation frame.
            b.setPosX(0);
            b.setRotY(0);
            if (ejecting) {
                float t = net.minecraft.util.Mth.clamp((age - 6) / 6F, 0, 1);
                b.setPosY(-6F * t * t);
                b.setPosZ(.65F * t);
                b.setRotX((float)Math.toRadians(-25 * t));
                b.setRotZ((float)Math.toRadians(12 * t));
            } else {
                float t = net.minecraft.util.Mth.clamp(age / 9.6F, 0, 1);
                b.setPosY(net.minecraft.util.Mth.lerp(t, -3F, -.1F));
                b.setPosZ(net.minecraft.util.Mth.lerp(t, .8F, 0F));
                b.setRotX(0); b.setRotZ(0);
            }
        });
        if (perspective == net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || perspective == net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            // Third-person arm poses carry the receiver; don't animate it away from the grip.
            getBone("model10_root").ifPresent(b -> {
                b.setPosX(0); b.setPosY(0); b.setPosZ(0);
                b.setRotX(0); b.setRotY(0); b.setRotZ(0);
            });
        }
    }
}
