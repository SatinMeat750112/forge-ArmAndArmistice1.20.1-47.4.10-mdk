package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.world.item.*;import net.minecraft.world.level.block.Block;import software.bernie.geckolib.animatable.GeoItem;import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;import software.bernie.geckolib.core.animation.*;import software.bernie.geckolib.util.GeckoLibUtil;
public final class NavalItem extends BlockItem implements GeoItem {
 public final String asset;private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 public NavalItem(Block b,String asset){super(b,new Item.Properties());this.asset=asset;}
 public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}public void registerControllers(AnimatableManager.ControllerRegistrar c){}
 @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c){c.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions(){private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer renderer;public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer(){if(renderer==null)renderer=new NavalItemRenderer();return renderer;}});}
}
