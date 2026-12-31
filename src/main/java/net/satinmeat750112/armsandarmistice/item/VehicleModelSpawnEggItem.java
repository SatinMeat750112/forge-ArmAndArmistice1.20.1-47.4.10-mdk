package net.satinmeat750112.armsandarmistice.item;
public final class VehicleModelSpawnEggItem extends net.minecraftforge.common.ForgeSpawnEggItem implements software.bernie.geckolib.animatable.GeoItem {
    private final String modelName;
    @Override public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context){
        return net.satinmeat750112.armsandarmistice.war.Deployments.placing(context.getPlayer(),()->super.useOn(context));
    }
    @Override public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(
            net.minecraft.world.level.Level level,net.minecraft.world.entity.player.Player player,net.minecraft.world.InteractionHand hand){
        return net.satinmeat750112.armsandarmistice.war.Deployments.placing(player,()->super.use(level,player,hand));
    }
    public VehicleModelSpawnEggItem(String name, java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, int primary, int secondary, Properties properties) {
        super(type, primary, secondary, properties); modelName = name;
    }

    private final software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    @Override public software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar controllers) {}
    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer renderer;
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new net.satinmeat750112.armsandarmistice.item.client.ModelPreviewRenderer<>(modelName, false);
                return renderer;
            }
        });
    }
}
