package net.satinmeat750112.armsandarmistice.creative;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.item.Moditems;

public class MISC_ITEMSTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> TAB =
            CREATIVE_MODE_TABS.register("misc_items",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(Items.COMPASS))
                            .title(Component.literal("Misc. Items"))
                            .displayItems((parameters, output) -> {
                                output.accept(Moditems.COTTON_SEEDS.get());
                                output.accept(Moditems.COTTON_BALL.get());
                                output.accept(Moditems.CORN_SEEDS.get());
                                output.accept(Moditems.CORN.get());
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
