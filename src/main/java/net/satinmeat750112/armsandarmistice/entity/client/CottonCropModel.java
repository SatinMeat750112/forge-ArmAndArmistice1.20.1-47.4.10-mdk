package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.Blocks.CottonCropBlock;
import net.satinmeat750112.armsandarmistice.blockentity.CottonCropBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class CottonCropModel extends GeoModel<CottonCropBlockEntity> {
    private static final String[] STAGES = {"seed", "sprout", "1", "2", "3", "4"};
    private static final ResourceLocation[] MODELS = new ResourceLocation[STAGES.length];
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[STAGES.length];
    private static final ResourceLocation ANIMATION = resource("animations/cotton_crop.animation.json");
    static {
        for (int i = 0; i < STAGES.length; i++) {
            MODELS[i] = resource("geo/cotton_crop_stage_" + STAGES[i] + ".geo.json");
            TEXTURES[i] = resource("textures/block/cotton_crop_stage_" + STAGES[i] + ".png");
        }
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ArmsAndArmistice.MODID, path); }
    @Override public ResourceLocation getModelResource(CottonCropBlockEntity crop) {
        return MODELS[CottonCropBlock.visualStage(crop.getBlockState())];
    }
    @Override public ResourceLocation getTextureResource(CottonCropBlockEntity crop) {
        return TEXTURES[CottonCropBlock.visualStage(crop.getBlockState())];
    }
    @Override public ResourceLocation getAnimationResource(CottonCropBlockEntity crop) { return ANIMATION; }
}
