package net.satinmeat750112.armsandarmistice.item.client;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.item.Kar98kItem;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
public final class Kar98kModel extends GeoModel<Kar98kItem> {
    private ResourceLocation id(String path) { return new ResourceLocation("arms_and_armistice", path); }
    private String variant(Kar98kItem item) { return item.scoped ? "kar98k_scoped" : "kar98k"; }
    @Override public ResourceLocation getModelResource(Kar98kItem item) { return id("geo/" + variant(item) + ".geo.json"); }
    @Override public ResourceLocation getTextureResource(Kar98kItem item) { return id("textures/entity/kar98k_scoped.png"); }
    @Override public ResourceLocation getAnimationResource(Kar98kItem item) { return id("animations/" + variant(item) + ".animation.json"); }
    @Override public void setCustomAnimations(Kar98kItem item, long id, AnimationState<Kar98kItem> state) {
        super.setCustomAnimations(item, id, state);
        // The scope parent's quarter-turn maps local X translation onto the barrel axis.
        getBone("scope_crosshairs").ifPresent(b -> b.setPosX(Kar98kSightAlignment.RETICLE_FORWARD));
        ItemStack stack = state.getData(DataTickets.ITEMSTACK);
        if (stack == null) return;
        var mc = net.minecraft.client.Minecraft.getInstance();
        float age = stack.hasTag() && mc.level != null ? mc.level.getGameTime() - stack.getTag().getLong("Kar98kActionStart") + mc.getFrameTime() : 0;
        int action = Kar98kItem.action(stack);
        boolean hand = Kar98kItem.handView(state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE));
        boolean loading = hand && (action == Kar98kItem.RELOAD_EMPTY || action == Kar98kItem.RELOAD_TACTICAL);
        boolean clipLoad = loading && !item.scoped && action == Kar98kItem.RELOAD_EMPTY;
        getBone("clip").ifPresent(b -> b.setHidden(!(clipLoad && age >= 6 && age < 45)));
        // Once stripped, rounds stay in the magazine rather than following the empty clip out.
        getBone("bullets").ifPresent(b -> b.setHidden(!(clipLoad && age >= 6 && age < 31)));
        boolean feeding = hand && (action == Kar98kItem.FIRE || action == Kar98kItem.CYCLE)
                && Kar98kItem.magazine(stack) > 0 && age >= 11 && age < 17;
        getBone("bullet_under_bolt").ifPresent(b -> {
            b.setHidden(!((loading && !clipLoad && age > 6 && age < Kar98kItem.reloadTicks(stack, action) - 5) || feeding));
            if (feeding) {
                float t=net.minecraft.util.Mth.clamp((age-11)/6F,0,1);
                b.setPosX(0); b.setPosY(.225F*t); b.setPosZ(3.375F*t);
            }
        });
        getBone("bullet_in_chamber").ifPresent(b -> b.setHidden(!(hand && action == Kar98kItem.FIRE && age >= 8 && age < 13)));
        getBone("cartridge_tip").ifPresent(b -> b.setHidden(true));
        var perspective = state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
        if (action == Kar98kItem.IDLE &&
                (perspective == net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                 || perspective == net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_LEFT_HAND)) {
            float aim = Colt1911ClientEvents.aimProgress(mc.getFrameTime());
            getBone("kar98k_root").ifPresent(b -> b.setPosY(b.getPosY() * (1 - aim)));
        }

        if (perspective == net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || perspective == net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
            getBone("kar98k_root").ifPresent(b -> { b.setPosX(0); b.setPosY(0); b.setPosZ(0); b.setRotX(0); b.setRotY(0); b.setRotZ(0); });
    }
}
