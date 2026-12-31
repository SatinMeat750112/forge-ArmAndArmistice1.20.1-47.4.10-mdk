package net.satinmeat750112.armsandarmistice.creative;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.item.Moditems;

public class FLAGSTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> TAB =
            CREATIVE_MODE_TABS.register("flags",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(Moditems.FLAGS.get(5).get()))
                            .title(Component.translatable("creativetab.arms_and_armistice.flags"))
                            .displayItems((parameters, output) -> {
                                output.accept(Moditems.FLAG_POLE.get());
                                Moditems.FLAGS.forEach(flag -> output.accept(flag.get()));
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
