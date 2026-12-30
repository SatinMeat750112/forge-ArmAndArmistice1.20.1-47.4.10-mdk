package net.satinmeat750112.armsandarmistice.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;

public class Moditems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArmsAndArmistice.MODID);

    public static final RegistryObject<Item> KUBELWAGEN_SPARE_TIRE = ITEMS.register("kubelwagen_spare_tire", () -> new KubelwagenSpareTireItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FLAG_POLE = ITEMS.register("flag_pole", FlagPoleItem::new);
    public static final java.util.List<String> FLAG_NAMES = java.util.List.of("measurement", "white", "france", "union_jack", "japan", "united_states", "fascist_italy", "italy", "german_empire", "austrian_empire", "hungarian_empire", "russian_empire", "finland", "norway", "sweden", "canada", "ireland", "bangladesh", "switzerland", "netherlands", "luxembourg", "texas", "united_nations", "austria", "romania", "hungary", "moldova", "greece", "czechia", "bavaria", "swedish_norway_union", "denmark", "bulgaria", "montenegro", "kosovo", "croatia", "serbia", "slovenia", "north_macedonia", "south_carolina", "spain", "portugal", "russia", "ussr", "mongolia", "china", "republic_of_china", "north_korea", "south_korea", "valkist_germany", "germany", "philippines", "vietnam", "laos", "cambodia");
    public static final java.util.List<RegistryObject<Item>> FLAGS = registerFlags();
    private static java.util.List<RegistryObject<Item>> registerFlags() {
        var flags = new java.util.ArrayList<RegistryObject<Item>>();
        for (int i = 0; i < FLAG_NAMES.size(); i++) {
            final int variant = i;
            flags.add(ITEMS.register("flag_" + FLAG_NAMES.get(i), () -> new FlagItem(variant)));
        }
        return java.util.List.copyOf(flags);
    }

    public static final RegistryObject<Item> CORN = ITEMS.register("corn",
            () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(3).saturationMod(0.3F).build())));
    public static final RegistryObject<Item> CORN_SEEDS = ITEMS.register("corn_seeds",
            () -> new ItemNameBlockItem(ModBlocks.CORN_CROP.get(), new Item.Properties()));

    public static final RegistryObject<Item> COTTON_BALL = registerItem("cotton_ball");
    public static final RegistryObject<Item> COTTON_SEEDS = ITEMS.register("cotton_seeds",
            () -> new ItemNameBlockItem(
                    ModBlocks.COTTON_CROP.get(), new Item.Properties()));

    public static final RegistryObject<Item> Steel_Ingot = registerItem("steel_ingot");
    public static final RegistryObject<Item> Silver_Ingot = registerItem("silver_ingot");
    public static final RegistryObject<Item> Brass_Ingot = registerItem("brass_ingot");
    public static final RegistryObject<Item> M16 = ITEMS.register("m16", () -> new M16Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ROUND_556 = ITEMS.register("round_556", () -> new Rifle556RoundItem(new Item.Properties()));
    public static final RegistryObject<Item> RAW_TITANIUM = registerItem("raw_titanium");
    public static final RegistryObject<Item> TITANIUM_INGOT = registerItem("titanium_ingot");
    public static final RegistryObject<Item> RAW_CHROMIUM = registerItem("raw_chromium");
    public static final RegistryObject<Item> Chromium_Ingot = registerItem("chromium_ingot");
    public static final RegistryObject<Item> Aluminium_Ingot = registerItem("aluminium_ingot");
    public static final RegistryObject<Item> Unprocessed_Rubber = registerItem("unprocessed_rubber");
    public static final RegistryObject<Item> Processed_Rubber = registerItem("processed_rubber");
    public static final RegistryObject<Item> Raw_Oil = registerItem("raw_oil");
    public static final RegistryObject<Item> Raw_Uranium = registerItem("raw_uranium");
    public static final RegistryObject<Item> METAL_GAS_JERRY_CAN = ITEMS.register("metal_gas_jerry_can", () -> new Item(new Item.Properties().durability(25)));
    public static final RegistryObject<Item> EMPTY_METAL_GAS_JERRY_CAN = registerItem("empty_metal_gas_jerry_can");
    public static final RegistryObject<Item> METAL_DIESEL_JERRY_CAN = ITEMS.register("metal_diesel_jerry_can", () -> new Item(new Item.Properties().durability(25)));
    public static final RegistryObject<Item> EMPTY_METAL_DIESEL_JERRY_CAN = registerItem("empty_metal_diesel_jerry_can");
    public static final RegistryObject<Item> Diesel_Jerry_Can = ITEMS.register("diesel_jerry_can",
            () -> new Item(new Item.Properties().durability(25)));
    public static final RegistryObject<Item> Empty_Diesel_Jerry_Can = registerItem("empty_diesel_jerry_can");
    public static final RegistryObject<Item> Gas_Jerry_Can = ITEMS.register("gas_jerry_can",
            () -> new Item(new Item.Properties().durability(25)));
    public static final RegistryObject<Item> Empty_Gas_Jerry_Can = registerItem("empty_gas_jerry_can");
    public static final RegistryObject<Item> Sdkfz751 = ITEMS.register("sdkfz751", () -> new Sdkfz751Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> M4_SHERMAN_SPAWN_EGG = ITEMS.register(
            "m4_sherman_spawn_egg",
            () -> new VehicleModelSpawnEggItem("m4_sherman", ModEntities.M4_SHERMAN, 0x4B4E3C, 0xE8E6D5,
                    new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> TIGER_H1_VAR2_SPAWN_EGG = vehicleEgg("tiger_h1_var2_spawn_egg", ModEntities.TIGER_H1_VAR2, 0x74747A, 0xC7C2AC);
    public static final RegistryObject<Item> SHELL_88MM = registerItem("shell_88mm");
    public static final RegistryObject<Item> TIGER_II_SPAWN_EGG = vehicleEgg("tiger_ii_spawn_egg", ModEntities.TIGER_II, 0x596047, 0x9A9A77);
    public static final RegistryObject<Item> T34_85_SPAWN_EGG = vehicleEgg("t34_85_spawn_egg", ModEntities.T34_85, 0x596047, 0x9A9A77);
    public static final RegistryObject<Item> T34_57_SPAWN_EGG = vehicleEgg("t34_57_spawn_egg", ModEntities.T34_57, 0x545C42, 0x867E55);
    public static final RegistryObject<Item> SDKFZ_234_SPAWN_EGG = vehicleEgg("sdkfz_234_spawn_egg", ModEntities.SDKFZ_234, 0x4D5046, 0xB5AA87);
    public static final RegistryObject<Item> PANZER_IV_F2_SPAWN_EGG = vehicleEgg("panzer_iv_f2_spawn_egg", ModEntities.PANZER_IV_F2, 0x777777, 0xC4BDA7);
    public static final RegistryObject<Item> STUG_III_G_SPAWN_EGG = vehicleEgg("stug_iii_g_spawn_egg", ModEntities.STUG_III_G, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> L3_33_SPAWN_EGG = vehicleEgg("l3_33_spawn_egg", ModEntities.L3_33, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> L3_33_FLAMETHROWER_SPAWN_EGG = vehicleEgg("l3_33_flamethrower_spawn_egg", ModEntities.L3_33_FLAMETHROWER, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> L3_35_SPAWN_EGG = vehicleEgg("l3_35_spawn_egg", ModEntities.L3_35, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> MATILDA_II_SPAWN_EGG = vehicleEgg("matilda_ii_spawn_egg", ModEntities.MATILDA_II, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> CHURCHILL_III_SPAWN_EGG = vehicleEgg("churchill_iii_spawn_egg", ModEntities.CHURCHILL_III, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> PANTHER_G_SPAWN_EGG = vehicleEgg("panther_g_spawn_egg", ModEntities.PANTHER_G, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> FLAK_88_SPAWN_EGG = vehicleEgg("flak_88_spawn_egg", ModEntities.FLAK_88, 0x60634A, 0x35382A);
    public static final RegistryObject<Item> CHAR_B1_SPAWN_EGG = vehicleEgg("char_b1_spawn_egg", ModEntities.CHAR_B1, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> KV2_SPAWN_EGG = vehicleEgg("kv2_spawn_egg", ModEntities.KV2, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> M3_STUART_SPAWN_EGG = vehicleEgg("m3_stuart_spawn_egg", ModEntities.M3_STUART, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> T26_SPAWN_EGG = vehicleEgg("t26_spawn_egg", ModEntities.T26, 0x777777, 0xAAAAAA);
    public static final RegistryObject<Item> PANZER_2C_SPAWN_EGG = vehicleEgg("panzer_2c_spawn_egg", ModEntities.PANZER_2C, 0x55584F, 0x8C846A);
    public static final RegistryObject<Item> COLT_1911 = ITEMS.register("colt_1911",
            () -> new Colt1911Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> KAR98K = ITEMS.register("kar98k",
            () -> new Kar98kItem(new Item.Properties().stacksTo(1), false));
    public static final RegistryObject<Item> KAR98K_SCOPED = ITEMS.register("kar98k_scoped",
            () -> new Kar98kItem(new Item.Properties().stacksTo(1), true));
    public static final RegistryObject<Item> A7V_SPAWN_EGG = vehicleEgg("a7v_spawn_egg", ModEntities.A7V, 0x58604A, 0x444538);
    public static final RegistryObject<Item> MARK_V_SPAWN_EGG = vehicleEgg("mark_v_spawn_egg", ModEntities.MARK_V, 0x765C3C, 0x4D4D42);
    public static final RegistryObject<Item> ROUND_303 = registerItem("round_303");
    public static final RegistryObject<Item> REPAIR_KIT = registerItem("vehicle_repair_kit");
    public static final RegistryObject<Item> ROUND_792_MG = registerItem("round_792_mg");
    public static final RegistryObject<Item> ROUND_792_MAUSER = ITEMS.register("round_792_mauser",
            () -> new MauserRoundItem(new Item.Properties()));
    public static final RegistryObject<Item> MODEL10 = ITEMS.register("model10",
            () -> new Model10Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SHELL_12_GAUGE = ITEMS.register("shell_12_gauge",
            () -> new Shell12GaugeItem(new Item.Properties()));
    public static final RegistryObject<Item> ROUND_45_ACP = registerItem("round_45_acp");
    public static final RegistryObject<Item> SHELL_45MM = registerItem("shell_45mm");
    public static final RegistryObject<Item> SHELL_37MM = registerItem("shell_37mm");
    public static final RegistryObject<Item> SHELL_152MM = registerItem("shell_152mm");
    public static final RegistryObject<Item> SHELL_47MM = registerItem("shell_47mm");
    public static final RegistryObject<Item> HE_20MM = registerItem("he_20mm");
    public static final RegistryObject<Item> HE_37MM = registerItem("he_37mm");
    public static final RegistryObject<Item> HE_40MM = registerItem("he_40mm");
    public static final RegistryObject<Item> HE_45MM = registerItem("he_45mm");
    public static final RegistryObject<Item> HE_47MM = registerItem("he_47mm");
    public static final RegistryObject<Item> HE_50MM = registerItem("he_50mm");
    public static final RegistryObject<Item> HE_57MM = registerItem("he_57mm");
    public static final RegistryObject<Item> HE_75MM = registerItem("he_75mm");
    public static final RegistryObject<Item> HE_85MM = registerItem("he_85mm");
    public static final RegistryObject<Item> HE_88MM = registerItem("he_88mm");
    public static final RegistryObject<Item> HE_152MM = registerItem("he_152mm");
    public static final RegistryObject<Item> SHELL_6_POUNDER = registerItem("shell_6_pounder");
    public static final RegistryObject<Item> SHELL_2_POUNDER = registerItem("shell_2_pounder");
    public static final RegistryObject<Item> ROUND_8MM_L3 = ITEMS.register("round_8mm_l3", () -> new MauserRoundItem(new Item.Properties()));
    public static final RegistryObject<Item> ROUND_20X138MMB = registerItem("round_20x138mmb");
    public static final RegistryObject<Item> SHELL_75MM = registerItem("shell_75mm");
    public static final RegistryObject<Item> WZ37_AP_ROUND = registerItem("wz37_ap_round");
    public static final RegistryObject<Item> KATYUSHA = ITEMS.register("katyusha", () -> new KatyushaItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> M13_ROCKET = ITEMS.register("m13_rocket", () -> new ModelPreviewItem("m13_rocket",new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> GAZ64 = ITEMS.register("gaz64", () -> new Gaz64Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CHEVY_G506 = ITEMS.register("chevy_g506", () -> new ChevyG506Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ZIS5 = ITEMS.register("zis5", () -> new Zis5Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> KUBELWAGEN = ITEMS.register("kubelwagen",
            () -> new KubelwagenItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> POLISH_WZ_37 = ITEMS.register("polish_wz_37",
            () -> new PolishWz37Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> M1943_US_UNIFORM = ITEMS.register("m1943_us_uniform",
            () -> new UniformItem("m1943_us_uniform", ArmorMaterials.LEATHER,
                    new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> USSR_494TH_INFANTRY_UNIFORM = ITEMS.register("ussr_494th_infantry_uniform",
            () -> new UniformItem("ussr_494th_infantry_uniform", ArmorMaterials.LEATHER,
                    new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> USSR_56TH_GUARDS_UNIFORM = ITEMS.register("ussr_56th_guards_uniform",
            () -> new UniformItem("ussr_56th_guards_uniform", ArmorMaterials.LEATHER,
                    new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> M36_GERMAN_UNIFORM = ITEMS.register("m36_german_uniform",
            () -> new UniformItem("m36_german_uniform", ArmorMaterials.LEATHER,
                    new Item.Properties().stacksTo(1)));

    private static RegistryObject<Item> registerItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static <T extends net.minecraft.world.entity.Mob> RegistryObject<Item> vehicleEgg(
            String name, RegistryObject<net.minecraft.world.entity.EntityType<T>> type,
            int primary, int secondary) {
        return ITEMS.register(name, () -> new VehicleModelSpawnEggItem(name.replace("_spawn_egg", ""), type, primary, secondary,
                new Item.Properties().stacksTo(64)));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
