package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.satinmeat750112.armsandarmistice.blockentity.CottonCropBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
public class CottonCropRenderer extends GeoBlockRenderer<CottonCropBlockEntity> {
    public CottonCropRenderer(BlockEntityRendererProvider.Context context) { super(new CottonCropModel()); }
}
