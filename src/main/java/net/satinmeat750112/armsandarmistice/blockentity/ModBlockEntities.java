package net.satinmeat750112.armsandarmistice.blockentity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;
import net.satinmeat750112.armsandarmistice.blockentity.BarrelBlockEntity;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ArmsAndArmistice.MODID);

    public static final RegistryObject<BlockEntityType<BarrelBlockEntity>> BARREL =
            BLOCK_ENTITIES.register("barrel", () ->
                    BlockEntityType.Builder.of(BarrelBlockEntity::new, ModBlocks.BARREL.get()).build(null));

    public static final RegistryObject<BlockEntityType<OilRefineryBlockEntity>> OIL_REFINERY =
            BLOCK_ENTITIES.register("oil_refinery", () ->
                    BlockEntityType.Builder.of(OilRefineryBlockEntity::new, ModBlocks.OIL_REFINERY.get()).build(null));

    public static final RegistryObject<BlockEntityType<CottonCropBlockEntity>> COTTON_CROP =
            BLOCK_ENTITIES.register("cotton_crop", () ->
                    BlockEntityType.Builder.of(CottonCropBlockEntity::new, ModBlocks.COTTON_CROP.get()).build(null));

    public static final RegistryObject<BlockEntityType<CornCropBlockEntity>> CORN_CROP =
            BLOCK_ENTITIES.register("corn_crop", () ->
                    BlockEntityType.Builder.of(CornCropBlockEntity::new, ModBlocks.CORN_CROP.get()).build(null));

    public static final RegistryObject<BlockEntityType<net.satinmeat750112.armsandarmistice.ship.ShipEngineBlockEntity>> SHIP_ENGINE = BLOCK_ENTITIES.register("ship_engine",()->BlockEntityType.Builder.of(net.satinmeat750112.armsandarmistice.ship.ShipEngineBlockEntity::new,ModBlocks.SHIP_ENGINE.get()).build(null));
    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
