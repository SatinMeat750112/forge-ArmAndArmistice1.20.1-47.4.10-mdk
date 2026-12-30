package net.satinmeat750112.armsandarmistice.Blocks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.item.Moditems;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ArmsAndArmistice.MODID);

    public static final RegistryObject<Block> MAPLE_PLANKS = registerBlock("maple_planks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<Block> MAPLE_SLAB = registerBlock("maple_slab",
            () -> new net.minecraft.world.level.block.SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)));
    public static final RegistryObject<Block> MAPLE_STAIRS = registerBlock("maple_stairs",
            () -> new net.minecraft.world.level.block.StairBlock(() -> MAPLE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)));
    public static final RegistryObject<Block> MAPLE_FENCE = registerBlock("maple_fence",
            () -> new net.minecraft.world.level.block.FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)));
    public static final RegistryObject<Block> MAPLE_FENCE_GATE = registerBlock("maple_fence_gate",
            () -> new net.minecraft.world.level.block.FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE), net.minecraft.world.level.block.state.properties.WoodType.OAK));
    public static final RegistryObject<Block> MAPLE_BUTTON = registerBlock("maple_button",
            () -> new net.minecraft.world.level.block.ButtonBlock(BlockBehaviour.Properties.copy(Blocks.OAK_BUTTON), net.minecraft.world.level.block.state.properties.BlockSetType.OAK, 30, true));
    public static final RegistryObject<Block> MAPLE_LEAF_WINTER = registerBlock("maple_leaf_winter",
            () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
    public static final RegistryObject<Block> GRASS_BLOCK_WINTER = registerBlock("grass_block_winter",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.GRASS_BLOCK)));
    public static final RegistryObject<Block> GRASS_BLOCK_FULL_WINTER = registerBlock("grass_block_full_winter",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.GRASS_BLOCK)));

    public static final RegistryObject<Block> MAPLE_LOG = registerBlock("maple_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));
    public static final RegistryObject<Block> MAPLE_LEAVES = registerBlock("maple_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
    public static final RegistryObject<Block> HEVEA_LOG = registerBlock("hevea_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));
    public static final RegistryObject<Block> HEVEA_LEAVES = registerBlock("hevea_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
    public static final RegistryObject<Block> ALUMINUM_ORE_BLOCK = registerBlock("aluminum_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));
    public static final RegistryObject<Block> TITANIUM_ORE = registerBlock("titanium_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)));
    public static final RegistryObject<Block> CHROMIUM_ORE = registerBlock("chromium_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)));
    public static final RegistryObject<Block> URANIUM_ORE = registerBlock("uranium_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)));
    public static final RegistryObject<Block> SULFUR_ORE_BLOCK = registerBlock("sulfur_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));
    public static final RegistryObject<Block> NICKEL_ORE_BLOCK = registerBlock("nickel_ore_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));
    public static final RegistryObject<Block> BARREL = registerBlock("barrel",
            () -> new BarrelBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> OIL_REFINERY = registerBlock("oil_refinery",
            () -> new OilRefineryBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Block> ASSEMBLY_TABLE_TIER_1 = registerBlock("assembly_table_tier_1",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<CottonCropBlock> COTTON_CROP = BLOCKS.register("cotton_crop",
            () -> new CottonCropBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT)));

    public static final RegistryObject<CornCropBlock> CORN_CROP = BLOCKS.register("corn_crop",
            () -> new CornCropBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT)));
    public static final RegistryObject<CornStalkBlock> CORN_STALK = BLOCKS.register("corn_stalk",
            () -> new CornStalkBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion()
                    .instabreak().sound(SoundType.CROP)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final RegistryObject<Block> BARBED_WIRE = registerBlock("barbed_wire",
            () -> new RotatableObstacleBlock.SupportedWire(BlockBehaviour.Properties.of().strength(2.0F, 4.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> BARBED_WIRE_WITHOUT_SUPPORT = registerBlock("barbed_wire_without_support",
            () -> new RotatableObstacleBlock(BlockBehaviour.Properties.of().strength(2.0F, 4.0F).sound(SoundType.METAL).noOcclusion().noCollission(), true));
    public static final RegistryObject<Block> BARBED_WIRE_END = registerBlock("barbed_wire_end",
            () -> new RotatableObstacleBlock.SupportedWire(BlockBehaviour.Properties.of().strength(2.0F, 4.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> CZECH_HEDGEHOG = registerBlock("czech_hedgehog",
            () -> new RotatableObstacleBlock(BlockBehaviour.Properties.of().strength(5.0F, 12.0F).sound(SoundType.METAL).noOcclusion(), false));

    public static final RegistryObject<Block> GRASS_PATH_STAGE1 = registerBlock("grass_path_stage1", () -> new VehiclePathBlock(1, false));
    public static final RegistryObject<Block> GRASS_PATH_STAGE2 = registerBlock("grass_path_stage2", () -> new VehiclePathBlock(2, false));
    public static final RegistryObject<Block> GRASS_PATH_STAGE3 = registerBlock("grass_path_stage3", () -> new VehiclePathBlock(3, false));
    public static final RegistryObject<Block> GRASS_PATH_STAGE4 = registerBlock("grass_path_stage4", () -> new VehiclePathBlock(4, false));
    public static final RegistryObject<Block> VEHICLE_MUD_STAGE3 = registerBlock("vehicle_mud_stage3", () -> new VehiclePathBlock(3, true));
    public static final RegistryObject<Block> VEHICLE_MUD_STAGE4 = registerBlock("vehicle_mud_stage4", () -> new VehiclePathBlock(4, true));

    public static final RegistryObject<Block> HELM = registerBlock("helm", () -> new net.satinmeat750112.armsandarmistice.ship.ShipPartBlock(-0.2474800482085464,0.0,-0.109375,1.2368949517914536,2.0947937982085465,0.796875,false));
    public static final RegistryObject<Block> SHIP_ENGINE = registerBlock("ship_engine", net.satinmeat750112.armsandarmistice.ship.ShipEngineBlock::new);
    public static final RegistryObject<Block> SHIP_BATTERY = registerBlock("ship_battery", () -> new net.satinmeat750112.armsandarmistice.ship.ShipPartBlock(0.125,0.0,0.09375,0.875,1.234375,0.796875,false));
    public static final RegistryObject<Block> SHIP_ANCHOR = registerBlock("ship_anchor", () -> new net.satinmeat750112.armsandarmistice.ship.ShipPartBlock(-0.84375,0.0,0.15625,1.84375,4.8125,0.828125,false));
    public static final RegistryObject<Block> SIGNAL_LIGHT = registerBlock("signal_light", () -> new net.satinmeat750112.armsandarmistice.ship.SignalLightBlock());
    public static final RegistryObject<Block> SHIP_PROPELLER = registerBlock("ship_propeller", () -> new net.satinmeat750112.armsandarmistice.ship.ShipPartBlock(-0.04196642340120671,-0.043862103981754164,-0.515625,1.0484386370709649,1.03125,2.0,false));
    public static final RegistryObject<Block> SHIP_RUDDER_SOURCE = registerBlock("ship_rudder_source", () -> new net.satinmeat750112.armsandarmistice.ship.ShipPartBlock(0.354375,0.0,0.010624999999999996,0.645625,1.0,1.0,false));
    public static final RegistryObject<Block> SHIP_RUDDER = registerBlock("ship_rudder", () -> new net.satinmeat750112.armsandarmistice.ship.ShipPartBlock(0.354375,0.0,0.010624999999999996,0.645625,1.0,1.0,false));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        Moditems.ITEMS.register(name, () -> new BlockItem(registeredBlock.get(), new Item.Properties()));
        return registeredBlock;
    }

    public static void register(IEventBus eventBus) {
        net.satinmeat750112.armsandarmistice.Blocks.asphalt.AsphaltBlocks.bootstrap();
        BLOCKS.register(eventBus);
    }
}
