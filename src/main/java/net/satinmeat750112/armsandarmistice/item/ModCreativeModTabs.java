package net.satinmeat750112.armsandarmistice.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;

public class ModCreativeModTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> SHIP_BUILDING = CREATIVE_MODE_TABS.register("ship_building", () -> CreativeModeTab.builder()
        .title(Component.literal("Ship Building")).icon(()->new ItemStack(ModBlocks.HELM.get())).displayItems((parameters,output)->{
            output.accept(ModBlocks.HELM.get());
            output.accept(ModBlocks.SHIP_ENGINE.get());
            output.accept(ModBlocks.SHIP_BATTERY.get());
            output.accept(ModBlocks.SHIP_ANCHOR.get());
            output.accept(ModBlocks.SIGNAL_LIGHT.get());
            output.accept(ModBlocks.SHIP_PROPELLER.get());
            output.accept(ModBlocks.SHIP_RUDDER.get());
        }).build());

    public static final RegistryObject<CreativeModeTab> Arms_And_Armistice_Tab = CREATIVE_MODE_TABS.register("arms_and_armistice_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(Moditems.Steel_Ingot.get()))
                    .title(Component.translatable("creativetab.arms_and_armistice_tab"))
                    .displayItems((itemDisplayParameters, output) ->
                    {
                        output.accept(Moditems.Steel_Ingot.get());
                        output.accept(Moditems.Silver_Ingot.get());
                        output.accept(Moditems.Brass_Ingot.get());
                        output.accept(Moditems.Aluminium_Ingot.get());
                        output.accept(Moditems.Chromium_Ingot.get());
                        output.accept(Moditems.RAW_CHROMIUM.get());
                        output.accept(ModBlocks.CHROMIUM_ORE.get());
                        output.accept(ModBlocks.TITANIUM_ORE.get());
                        output.accept(Moditems.RAW_TITANIUM.get());
                        output.accept(Moditems.TITANIUM_INGOT.get());
                        output.accept(Moditems.Unprocessed_Rubber.get());
                        output.accept(Moditems.Processed_Rubber.get());
                        output.accept(Moditems.Sdkfz751.get());
                        output.accept(Moditems.M4_SHERMAN_SPAWN_EGG.get());
                        output.accept(Moditems.TIGER_H1_VAR2_SPAWN_EGG.get());
                        output.accept(Moditems.REPAIR_KIT.get());
                        output.accept(Moditems.TIGER_II_SPAWN_EGG.get());
                        output.accept(Moditems.T34_85_SPAWN_EGG.get());
                        output.accept(Moditems.T34_57_SPAWN_EGG.get());
                                output.accept(Moditems.MARK_V_SPAWN_EGG.get());
        output.accept(Moditems.A7V_SPAWN_EGG.get());
                        output.accept(Moditems.SDKFZ_234_SPAWN_EGG.get());
                        output.accept(Moditems.PANZER_2C_SPAWN_EGG.get());
                        output.accept(Moditems.PANZER_IV_F2_SPAWN_EGG.get());
                        output.accept(Moditems.POLISH_WZ_37.get());
                        output.accept(Moditems.KUBELWAGEN.get());
                        output.accept(Moditems.ZIS5.get());
                        output.accept(Moditems.GAZ64.get());
                        output.accept(Moditems.CHEVY_G506.get());
                        output.accept(Moditems.KATYUSHA.get());
                        output.accept(Moditems.M13_ROCKET.get());
                        output.accept(ModBlocks.ALUMINUM_ORE_BLOCK.get());
                        output.accept(ModBlocks.URANIUM_ORE.get());
                        output.accept(Moditems.Raw_Uranium.get());
                        output.accept(ModBlocks.SULFUR_ORE_BLOCK.get());
                        output.accept(ModBlocks.NICKEL_ORE_BLOCK.get());
                        output.accept(ModBlocks.MAPLE_LOG.get());
                        output.accept(ModBlocks.MAPLE_PLANKS.get());
                        output.accept(ModBlocks.MAPLE_SLAB.get());
                        output.accept(ModBlocks.MAPLE_STAIRS.get());
                        output.accept(ModBlocks.MAPLE_FENCE.get());
                        output.accept(ModBlocks.MAPLE_FENCE_GATE.get());
                        output.accept(ModBlocks.MAPLE_BUTTON.get());
                        output.accept(ModBlocks.MAPLE_LEAF_WINTER.get());
                        output.accept(ModBlocks.GRASS_BLOCK_WINTER.get());
                        output.accept(ModBlocks.GRASS_PATH_STAGE1.get());
                        output.accept(ModBlocks.GRASS_PATH_STAGE2.get());
                        output.accept(ModBlocks.GRASS_PATH_STAGE3.get());
                        output.accept(ModBlocks.GRASS_PATH_STAGE4.get());

                        output.accept(ModBlocks.GRASS_BLOCK_FULL_WINTER.get());

                        output.accept(ModBlocks.MAPLE_LEAVES.get());
                        output.accept(ModBlocks.HEVEA_LOG.get());
                        output.accept(ModBlocks.HEVEA_LEAVES.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ARMISTICE_CRAFT_MISC_ITEMS_TAB = CREATIVE_MODE_TABS.register("armistice_craft_misc_items",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(Moditems.Raw_Oil.get()))
                    .title(Component.literal("Armistice Craft Misc. Items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(Moditems.Raw_Oil.get());
                        output.accept(Moditems.Unprocessed_Rubber.get());
                        output.accept(Moditems.Processed_Rubber.get());
                        output.accept(Moditems.Diesel_Jerry_Can.get());
                        output.accept(Moditems.Empty_Diesel_Jerry_Can.get());
                        output.accept(Moditems.Gas_Jerry_Can.get());
                        output.accept(Moditems.Empty_Gas_Jerry_Can.get());
                        output.accept(Moditems.METAL_GAS_JERRY_CAN.get());
                        output.accept(Moditems.EMPTY_METAL_GAS_JERRY_CAN.get());
                        output.accept(Moditems.METAL_DIESEL_JERRY_CAN.get());
                        output.accept(Moditems.EMPTY_METAL_DIESEL_JERRY_CAN.get());

                        output.accept(ModBlocks.BARREL.get());
                        output.accept(ModBlocks.OIL_REFINERY.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
