package net.satinmeat750112.armsandarmistice.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Place the authored rocket artillery utility vehicle. */
public final class KatyushaItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public KatyushaItem(Properties properties) { super(properties); }
    @Override public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        var level=context.getLevel();
        if(level.isClientSide)return net.minecraft.world.InteractionResult.SUCCESS;
        var car=net.satinmeat750112.armsandarmistice.entity.ModEntities.KATYUSHA.get().create(level);
        if(car==null)return net.minecraft.world.InteractionResult.FAIL;
        var pos=context.getClickedPos().relative(context.getClickedFace());
        car.moveTo(pos.getX()+.5,pos.getY()+.01,pos.getZ()+.5,context.getPlayer()==null?0:context.getPlayer().getYRot(),0);
        car.setPos(car.getX(),car.getY(),car.getZ());
        car.readItem(context.getItemInHand());
        if(!level.noCollision(car))return net.minecraft.world.InteractionResult.FAIL;
        if(!net.satinmeat750112.armsandarmistice.war.Deployments.placing(context.getPlayer(),()->level.addFreshEntity(car)))return net.minecraft.world.InteractionResult.FAIL;
        if(context.getPlayer()==null||!context.getPlayer().getAbilities().instabuild)context.getItemInHand().shrink(1);
        return net.minecraft.world.InteractionResult.CONSUME;
    }
    @Override public void appendHoverText(net.minecraft.world.item.ItemStack stack,net.minecraft.world.level.Level level,
            java.util.List<net.minecraft.network.chat.Component> text,net.minecraft.world.item.TooltipFlag flag){
        text.add(net.minecraft.network.chat.Component.translatable("tooltip.arms_and_armistice.katyusha"));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new net.satinmeat750112.armsandarmistice.item.client.KatyushaRenderer();
                return renderer;
            }
        });
    }
}
