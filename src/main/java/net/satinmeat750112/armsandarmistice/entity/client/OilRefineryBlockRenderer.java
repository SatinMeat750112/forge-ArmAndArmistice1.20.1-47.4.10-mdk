package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.satinmeat750112.armsandarmistice.blockentity.OilRefineryBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class OilRefineryBlockRenderer extends GeoBlockRenderer<OilRefineryBlockEntity> {
    public OilRefineryBlockRenderer(BlockEntityRendererProvider.Context context) {
        super(new OilRefineryBlockModel());
    }
}
