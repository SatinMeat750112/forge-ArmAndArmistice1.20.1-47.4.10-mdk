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

public class SMALL_ARMS_AND_EQUIPMENTTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> TAB =
            CREATIVE_MODE_TABS.register("small_arms_equipment",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(Items.SHIELD))
                            .title(Component.literal("Small arms and equipment"))
                            .displayItems((parameters, output) -> {
                                output.accept(Moditems.COLT_1911.get());
                                output.accept(Moditems.MODEL10.get());
                                output.accept(Moditems.KAR98K.get());
                        output.accept(Moditems.M16.get());
                        output.accept(Moditems.ROUND_556.get());
                                output.accept(Moditems.KAR98K_SCOPED.get());
                                output.accept(Moditems.ROUND_792_MAUSER.get());
                                output.accept(Moditems.M1943_US_UNIFORM.get());
                                output.accept(Moditems.USSR_494TH_INFANTRY_UNIFORM.get());
                                output.accept(Moditems.USSR_56TH_GUARDS_UNIFORM.get());
                                output.accept(Moditems.M36_GERMAN_UNIFORM.get());
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
