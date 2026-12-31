package net.satinmeat750112.armsandarmistice.blockentity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CottonCropBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public CottonCropBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COTTON_CROP.get(), pos, state);
    }
    @Override public AABB getRenderBoundingBox() {
        // Mature plants extend above the planting block.
        return new AABB(worldPosition).inflate(0.5, 1.0, 0.5);
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
