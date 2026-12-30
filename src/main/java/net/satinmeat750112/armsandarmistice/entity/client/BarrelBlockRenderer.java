package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.satinmeat750112.armsandarmistice.blockentity.BarrelBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class BarrelBlockRenderer extends GeoBlockRenderer<BarrelBlockEntity> {
    public BarrelBlockRenderer(BlockEntityRendererProvider.Context context) {
        super(new BarrelBlockModel());
    }
}
