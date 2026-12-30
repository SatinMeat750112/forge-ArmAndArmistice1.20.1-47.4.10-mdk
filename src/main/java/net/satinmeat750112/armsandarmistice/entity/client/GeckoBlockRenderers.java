package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.blockentity.ModBlockEntities;

@Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GeckoBlockRenderers {
    private GeckoBlockRenderers() {}

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.BARREL.get(), BarrelBlockRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.COTTON_CROP.get(), CottonCropRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CORN_CROP.get(), CornCropRenderer::new);
    }
}
