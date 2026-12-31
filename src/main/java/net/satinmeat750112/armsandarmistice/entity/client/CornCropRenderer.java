package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.satinmeat750112.armsandarmistice.blockentity.CornCropBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
public class CornCropRenderer extends GeoBlockRenderer<CornCropBlockEntity> {
    public CornCropRenderer(BlockEntityRendererProvider.Context context) { super(new CornCropModel()); }
}
