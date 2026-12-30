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

public class AMMUNITIONTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> TAB =
            CREATIVE_MODE_TABS.register("ammunition",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(Items.ARROW))
                            .title(Component.literal("Ammunition"))
                            .displayItems((parameters, output) -> {
                                output.accept(Moditems.WZ37_AP_ROUND.get());
                                output.accept(Moditems.SHELL_75MM.get());
                                output.accept(Moditems.ROUND_20X138MMB.get());
                                output.accept(Moditems.ROUND_8MM_L3.get());
                                output.accept(Moditems.SHELL_2_POUNDER.get());
                                output.accept(Moditems.SHELL_6_POUNDER.get());
                                output.accept(Moditems.HE_20MM.get());
                                output.accept(Moditems.HE_37MM.get());
                                output.accept(Moditems.HE_40MM.get());
                                output.accept(Moditems.HE_45MM.get());
                                output.accept(Moditems.HE_47MM.get());
                                output.accept(Moditems.HE_50MM.get());
                                output.accept(Moditems.HE_57MM.get());
                                output.accept(Moditems.HE_75MM.get());
                                output.accept(Moditems.HE_85MM.get());
                                output.accept(Moditems.HE_88MM.get());
                                output.accept(Moditems.HE_152MM.get());
                                output.accept(Moditems.SHELL_47MM.get());
                                output.accept(Moditems.SHELL_152MM.get());
                                output.accept(Moditems.SHELL_37MM.get());
                                output.accept(Moditems.SHELL_45MM.get());
                                output.accept(Moditems.SHELL_88MM.get());
                                output.accept(Moditems.ROUND_45_ACP.get());
                                output.accept(Moditems.ROUND_792_MG.get());
                                output.accept(Moditems.ROUND_303.get());
                                output.accept(Moditems.SHELL_12_GAUGE.get());
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
