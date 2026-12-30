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

public class ARTILLERY_AND_ANTI_AIRTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> TAB =
            CREATIVE_MODE_TABS.register("artillery_anti_air",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(Items.DISPENSER))
                            .title(Component.literal("Artillery & Anti Air"))
                            .displayItems((parameters, output) -> {
                                // Add items for this category here.
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
