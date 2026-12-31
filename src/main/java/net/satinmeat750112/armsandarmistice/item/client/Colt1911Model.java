package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.item.Colt1911Item;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class Colt1911Model extends GeoModel<Colt1911Item> {
    private static ResourceLocation id(String path) { return new ResourceLocation("arms_and_armistice", path); }
    @Override public ResourceLocation getModelResource(Colt1911Item item) { return id("geo/colt_1911.geo.json"); }
    @Override public ResourceLocation getTextureResource(Colt1911Item item) { return id("textures/entity/colt_1911.png"); }
    @Override public ResourceLocation getAnimationResource(Colt1911Item item) { return id("animations/colt_1911.animation.json"); }
    @Override public void setCustomAnimations(Colt1911Item item, long id, AnimationState<Colt1911Item> state) {
        super.setCustomAnimations(item, id, state);
        ItemStack stack = state.getData(DataTickets.ITEMSTACK);
        if (stack == null) return;
        // The author's full magazine and loose cartridges are modeling alternates.
        // Render a single magazine body, not two overlapping meshes or floating preview rounds.
        getBone("magazine_1911_full").ifPresent(b -> b.setHidden(true));
        getBone("1911_shell").ifPresent(b -> b.setHidden(true));
        getBone("bullet_1911").ifPresent(b -> b.setHidden(true));
        getBone("magazine_1911_empty").ifPresent(b -> b.setHidden(false));
        int action = Colt1911Item.action(stack);
        boolean inHand = Colt1911Item.handView(state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE));
        boolean animateSlide = inHand && (action == Colt1911Item.FIRE || action == Colt1911Item.FIRE_LAST
                || action == Colt1911Item.RELOAD_EMPTY);
        if (!animateSlide) getBone("slide_1911").ifPresent(b -> b.setPosZ(Colt1911Item.chambered(stack) ? 0 : 1.25F));
    }
}
