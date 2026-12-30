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
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;

public class ARMISTICE_BLOCKSTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArmsAndArmistice.MODID);

    public static final RegistryObject<CreativeModeTab> TAB =
            CREATIVE_MODE_TABS.register("armistice_blocks",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(Items.IRON_BLOCK))
                            .title(Component.literal("Armistice Blocks"))
                            .displayItems((parameters, output) -> {
                                output.accept(ModBlocks.ASSEMBLY_TABLE_TIER_1.get());
                                output.accept(net.satinmeat750112.armsandarmistice.port.PortContent.ITEM.get());
                                net.satinmeat750112.armsandarmistice.naval.NavalContent.ITEMS.getEntries().forEach(i->output.accept(i.get()));
                                net.satinmeat750112.armsandarmistice.crate.Crates.ALL.values().forEach(b->output.accept(b.get()));
                                net.satinmeat750112.armsandarmistice.ship.ShipConstruction.BLOCKS.getEntries().forEach(b->output.accept(b.get()));
                                output.accept(ModBlocks.BARBED_WIRE.get());
                                output.accept(ModBlocks.BARBED_WIRE_WITHOUT_SUPPORT.get());
                                output.accept(ModBlocks.BARBED_WIRE_END.get());
                                output.accept(ModBlocks.CZECH_HEDGEHOG.get());

                                net.satinmeat750112.armsandarmistice.claims.BorderBlocks.TOOLS.values().forEach(item->output.accept(item.get()));
                                output.accept(net.satinmeat750112.armsandarmistice.claims.BorderBlocks.EDIT_STAFF.get());
                                output.accept(net.satinmeat750112.armsandarmistice.claims.BorderBlocks.ERASER.get());
                                net.satinmeat750112.armsandarmistice.Blocks.asphalt.AsphaltBlocks.ALL.values()
                                        .forEach(block -> output.accept(block.get()));
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
