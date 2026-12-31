package net.satinmeat750112.armsandarmistice.item.client;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.item.M16Item;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
public final class M16Model extends GeoModel<M16Item> {
    private ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", p); }
    public ResourceLocation getModelResource(M16Item item) { return id("geo/m16.geo.json"); }
    public ResourceLocation getTextureResource(M16Item item) { return id("textures/entity/m16.png"); }
    public ResourceLocation getAnimationResource(M16Item item) { return id("animations/m16.animation.json"); }
    @Override public void setCustomAnimations(M16Item item, long id, AnimationState<M16Item> state) {
        super.setCustomAnimations(item,id,state);
        getBone("m16_mag_empty2").ifPresent(b -> b.setHidden(true));
        getBone("m16_shell_behind_bolt").ifPresent(b -> b.setHidden(true));
        ItemStack stack=state.getData(DataTickets.ITEMSTACK);
        if(stack == null) return;
        if(M16Item.action(stack)==M16Item.IDLE && !M16Item.chambered(stack))
            getBone("m16_bolt").ifPresent(b -> b.setPosX(1));
        var p=state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
        if(p==net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || p==net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
            getBone("m16_root").ifPresent(b -> { b.setPosX(0);b.setPosY(0);b.setPosZ(0);b.setRotX(0);b.setRotY(0);b.setRotZ(0); });
    }
}
