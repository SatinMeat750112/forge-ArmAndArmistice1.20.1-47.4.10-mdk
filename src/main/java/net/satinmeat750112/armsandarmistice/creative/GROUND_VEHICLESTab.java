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

public class GROUND_VEHICLESTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> TAB =
            CREATIVE_MODE_TABS.register("ground_vehicles",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(Moditems.M4_SHERMAN_SPAWN_EGG.get()))
                            .title(Component.literal("Ground Vehicles"))
                            .displayItems((parameters, output) -> {
                                output.accept(Moditems.M4_SHERMAN_SPAWN_EGG.get());
                        output.accept(Moditems.TIGER_H1_VAR2_SPAWN_EGG.get());
                                output.accept(Moditems.REPAIR_KIT.get());
                                output.accept(Moditems.TIGER_II_SPAWN_EGG.get());
                                output.accept(Moditems.T34_85_SPAWN_EGG.get());
                                output.accept(Moditems.T34_57_SPAWN_EGG.get());
                                output.accept(Moditems.MARK_V_SPAWN_EGG.get());
        output.accept(Moditems.A7V_SPAWN_EGG.get());
                                output.accept(Moditems.SDKFZ_234_SPAWN_EGG.get());
                                output.accept(Moditems.Sdkfz751.get());
                                output.accept(Moditems.PANZER_2C_SPAWN_EGG.get());
                                output.accept(Moditems.STUG_III_G_SPAWN_EGG.get());
                                output.accept(Moditems.L3_35_SPAWN_EGG.get());
output.accept(Moditems.L3_33_SPAWN_EGG.get());
output.accept(Moditems.L3_33_FLAMETHROWER_SPAWN_EGG.get());
                                output.accept(Moditems.MATILDA_II_SPAWN_EGG.get());
                                output.accept(Moditems.CHURCHILL_III_SPAWN_EGG.get());
                                output.accept(Moditems.CHAR_B1_SPAWN_EGG.get());
                                output.accept(Moditems.FLAK_88_SPAWN_EGG.get());
                                output.accept(Moditems.PANTHER_G_SPAWN_EGG.get());
                                output.accept(Moditems.KV2_SPAWN_EGG.get());
                                output.accept(Moditems.M3_STUART_SPAWN_EGG.get());
                                output.accept(Moditems.T26_SPAWN_EGG.get());
                        output.accept(Moditems.PANZER_IV_F2_SPAWN_EGG.get());
                        output.accept(Moditems.KUBELWAGEN.get());
                        output.accept(Moditems.ZIS5.get());
                                output.accept(Moditems.GAZ64.get());
                                output.accept(Moditems.CHEVY_G506.get());
                        output.accept(Moditems.KATYUSHA.get());
                        output.accept(Moditems.M13_ROCKET.get());
                        output.accept(Moditems.KUBELWAGEN_SPARE_TIRE.get());
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
