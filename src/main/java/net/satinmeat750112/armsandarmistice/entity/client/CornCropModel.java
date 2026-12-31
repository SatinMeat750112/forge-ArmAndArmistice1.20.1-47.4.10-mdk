package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.Blocks.CornCropBlock;
import net.satinmeat750112.armsandarmistice.blockentity.CornCropBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class CornCropModel extends GeoModel<CornCropBlockEntity> {
    private static final String[] STAGES = {"0", "1", "2", "3", "6"};
    private static final ResourceLocation[] MODELS = new ResourceLocation[STAGES.length];
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[STAGES.length];
    private static final ResourceLocation ANIMATION = resource("animations/corn_crop.animation.json");
    static {
        for (int i = 0; i < STAGES.length; i++) {
            MODELS[i] = resource("geo/corn_crop_stage_" + STAGES[i] + ".geo.json");
            TEXTURES[i] = resource("textures/block/corn_crop_stage_" + STAGES[i] + ".png");
        }
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ArmsAndArmistice.MODID, path); }
    @Override public ResourceLocation getModelResource(CornCropBlockEntity crop) {
        return MODELS[crop.getBlockState().getValue(CornCropBlock.AGE)];
    }
    @Override public ResourceLocation getTextureResource(CornCropBlockEntity crop) {
        return TEXTURES[crop.getBlockState().getValue(CornCropBlock.AGE)];
    }
    @Override public ResourceLocation getAnimationResource(CornCropBlockEntity crop) { return ANIMATION; }
}
