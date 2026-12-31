package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;import net.minecraft.world.level.BlockAndTintGetter;import net.minecraft.core.BlockPos;import com.mojang.blaze3d.vertex.VertexConsumer;import net.minecraft.world.level.block.state.BlockState;import net.minecraft.world.level.material.FluidState;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LiquidBlockRenderer.class) public abstract class ShipWaterMeshMixin {
 @Inject(method="tesselate",at=@At("HEAD"),cancellable=true) private void shipDryWater(BlockAndTintGetter level,BlockPos pos,VertexConsumer consumer,BlockState block,FluidState fluid,CallbackInfo ci){if(fluid.is(net.minecraft.tags.FluidTags.WATER)&&net.satinmeat750112.armsandarmistice.ship.ShipWaterRendering.hidden(pos))ci.cancel();}
}
