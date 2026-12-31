package net.satinmeat750112.armsandarmistice.Blocks.asphalt;

import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;
import net.satinmeat750112.armsandarmistice.item.Moditems;

public final class AsphaltBlocks {
    public record Variant(String shape, String marking, int stage, boolean waxed) {
        public String id() { return (waxed ? "waxed_" : "") + "asphalt_" + shape + marking + (stage == 0 ? "" : "_" + (stage + 1)); }
    }
    public static final Map<Variant, RegistryObject<Block>> ALL = new LinkedHashMap<>();
    static {
        for (String shape : List.of("block", "slab", "stair"))
            for (String marking : List.of("", "_whiteline", "_yellowline"))
                for (int stage = 0; stage < 4; stage++)
                    for (boolean waxed : new boolean[]{false, true}) {
                        Variant variant = new Variant(shape, marking, stage, waxed);
                        RegistryObject<Block> block = ModBlocks.BLOCKS.register(variant.id(), () -> {
                            var props = BlockBehaviour.Properties.copy(Blocks.STONE).strength(2.5F, 6F);
                            return switch (shape) {
                                case "slab" -> new AsphaltSlabBlock(variant, props);
                                case "stair" -> new AsphaltStairBlock(variant,
                                        () -> get(new Variant("block", marking, variant.stage(), variant.waxed())).defaultBlockState(), props);
                                default -> new AsphaltBlock(variant, props);
                            };
                        });
                        ALL.put(variant, block);
                        Moditems.ITEMS.register(variant.id(), () -> new BlockItem(block.get(), new Item.Properties()));
                    }
    }
    private AsphaltBlocks() {}
    public static void bootstrap() { }
    public static Block get(Variant variant) { return ALL.get(variant).get(); }
}
