package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.item.Moditems;

/** Model previews already contain the vehicle colors; vanilla egg tint must not recolor them. */
@Mod.EventBusSubscriber(modid = "arms_and_armistice", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModelIconColors {
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void register(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> 0xFFFFFFFF,
                Moditems.M4_SHERMAN_SPAWN_EGG.get(), Moditems.TIGER_H1_VAR2_SPAWN_EGG.get(),
                Moditems.TIGER_II_SPAWN_EGG.get(), Moditems.T34_85_SPAWN_EGG.get(), Moditems.T34_57_SPAWN_EGG.get(),
                Moditems.SDKFZ_234_SPAWN_EGG.get(), Moditems.PANZER_IV_F2_SPAWN_EGG.get(),
                Moditems.PANZER_2C_SPAWN_EGG.get());
    }
}
