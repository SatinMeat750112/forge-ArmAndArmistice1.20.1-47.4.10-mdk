package net.satinmeat750112.armsandarmistice.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import net.satinmeat750112.armsandarmistice.entity.custom.PolishWz37Entity;
import net.satinmeat750112.armsandarmistice.entity.custom.Sdkfz751Entity;
import net.satinmeat750112.armsandarmistice.entity.custom.TemplateTankEntity;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ArmsAndArmistice.MODID);

    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity>> BUILT_SHIP = ENTITY_TYPES.register("built_ship",
        () -> EntityType.Builder.<net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity>of(net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity::new,MobCategory.MISC)
            .sized(1,1).clientTrackingRange(32).updateInterval(2).fireImmune().build("arms_and_armistice:built_ship"));

    public static final RegistryObject<EntityType<Sdkfz751Entity>> SDKFZ_751 =
            ENTITY_TYPES.register("sdkfz_751",
                    () -> EntityType.Builder.of(Sdkfz751Entity::new, MobCategory.MISC)
                            .sized(2.0f, 1.5f).clientTrackingRange(32)
                            .build(ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, "sdkfz_751").toString()));

    public static final RegistryObject<EntityType<M4ShermanEntity>> M4_SHERMAN =
            ENTITY_TYPES.register("m4_sherman",
                    () -> EntityType.Builder.of(M4ShermanEntity::new, MobCategory.MISC)
                            .sized(2.0f, 1.5f).clientTrackingRange(32)
                            .build(ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, "m4_sherman").toString()));

    public static final RegistryObject<EntityType<TemplateTankEntity>> TIGER_H1_VAR2 =
            ENTITY_TYPES.register("tiger_h1_var2", () -> EntityType.Builder.<TemplateTankEntity>of(
                    net.satinmeat750112.armsandarmistice.entity.custom.TigerH1Var2Entity::new, MobCategory.MISC)
                    .sized(4.07F,3.3F).clientTrackingRange(32)
                    .build("arms_and_armistice:tiger_h1_var2"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> TIGER_II = ENTITY_TYPES.register("tiger_ii", () -> EntityType.Builder.<TemplateTankEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.TigerIIEntity::new, MobCategory.MISC).sized(3.6F,3.5F).clientTrackingRange(32).build("arms_and_armistice:tiger_ii"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> T34_85 = ENTITY_TYPES.register("t34_85", () -> EntityType.Builder.<TemplateTankEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.T3485Entity::new, MobCategory.MISC).sized(3.2F,3.5F).clientTrackingRange(32).build("arms_and_armistice:t34_85"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> A7V = ENTITY_TYPES.register("a7v", () -> EntityType.Builder.<TemplateTankEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity::new, MobCategory.MISC).sized(3.03F,3.24F).clientTrackingRange(32).build("arms_and_armistice:a7v"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> MARK_V = ENTITY_TYPES.register("mark_v", () -> EntityType.Builder.<TemplateTankEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity::new, MobCategory.MISC).sized(5.84F,2.87F).clientTrackingRange(32).build("arms_and_armistice:mark_v"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> T34_57 = ENTITY_TYPES.register("t34_57", () -> EntityType.Builder.<TemplateTankEntity>of(
                    net.satinmeat750112.armsandarmistice.entity.custom.T34_57Entity::new, MobCategory.MISC)
                    .sized(3.525F, 2.70F).clientTrackingRange(32).build("arms_and_armistice:t34_57"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> SDKFZ_234 = tank("sdkfz_234", 3.0F, 2.3F);
    public static final RegistryObject<EntityType<TemplateTankEntity>> PANZER_IV_F2 = ENTITY_TYPES.register("panzer_iv_f2", () -> EntityType.Builder.<TemplateTankEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.PanzerIVF2Entity::new, MobCategory.MISC).sized(3.2F,3.1F).clientTrackingRange(32).build("arms_and_armistice:panzer_iv_f2"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> STUG_III_G = ENTITY_TYPES.register("stug_iii_g", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.StugIIIGEntity::new, MobCategory.MISC)
            .sized(2.95F,2.3F).clientTrackingRange(32).build("arms_and_armistice:stug_iii_g"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> L3_33 = ENTITY_TYPES.register("l3_33", () -> EntityType.Builder.<TemplateTankEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.L335Entity::new, MobCategory.MISC).sized(1.4F,1.1F).clientTrackingRange(32).build("arms_and_armistice:l3_33"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> L3_33_FLAMETHROWER = ENTITY_TYPES.register("l3_33_flamethrower", () -> EntityType.Builder.<TemplateTankEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.L333FlamethrowerEntity::new, MobCategory.MISC).sized(1.4F,1.1F).clientTrackingRange(32).build("arms_and_armistice:l3_33_flamethrower"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> L3_35 = ENTITY_TYPES.register("l3_35", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.L335Entity::new, MobCategory.MISC)
            .sized(1.4F,1.1F).clientTrackingRange(32).build("arms_and_armistice:l3_35"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> MATILDA_II = ENTITY_TYPES.register("matilda_ii", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.MatildaIIEntity::new, MobCategory.MISC)
            .sized(2.59F,2.2F).clientTrackingRange(32).build("arms_and_armistice:matilda_ii"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> CHURCHILL_III = ENTITY_TYPES.register("churchill_iii", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.ChurchillIIIEntity::new, MobCategory.MISC)
            .sized(4.38855027F,2.7006463199999997F).clientTrackingRange(32).build("arms_and_armistice:churchill_iii"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> PANTHER_G = ENTITY_TYPES.register("panther_g", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.PantherGEntity::new, MobCategory.MISC)
            .sized(3.27F,3.05F).clientTrackingRange(32).build("arms_and_armistice:panther_g"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> FLAK_88 = ENTITY_TYPES.register("flak_88", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.Flak88Entity::new, MobCategory.MISC)
            .sized(5.9F,1.9F).clientTrackingRange(32).build("arms_and_armistice:flak_88"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> CHAR_B1 = ENTITY_TYPES.register("char_b1", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.CharB1Entity::new, MobCategory.MISC)
            .sized(2.5F,3.7F).clientTrackingRange(32).build("arms_and_armistice:char_b1"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> KV2 = ENTITY_TYPES.register("kv2", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.KV2Entity::new, MobCategory.MISC)
            .sized(3.32F,3.34F).clientTrackingRange(32).build("arms_and_armistice:kv2"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> M3_STUART = ENTITY_TYPES.register("m3_stuart", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.M3StuartEntity::new, MobCategory.MISC)
            .sized(2.24F,2.2F).clientTrackingRange(32).build("arms_and_armistice:m3_stuart"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> T26 = ENTITY_TYPES.register("t26", () -> EntityType.Builder.<TemplateTankEntity>of(
            net.satinmeat750112.armsandarmistice.entity.custom.T26Entity::new, MobCategory.MISC)
            .sized(2.44F,2.2F).clientTrackingRange(32).build("arms_and_armistice:t26"));
    public static final RegistryObject<EntityType<TemplateTankEntity>> PANZER_2C = ENTITY_TYPES.register("panzer_2c", () -> EntityType.Builder.<TemplateTankEntity>of(
                    net.satinmeat750112.armsandarmistice.entity.custom.Panzer2cEntity::new, MobCategory.MISC)
                    .sized(2.58F, 2.97F).clientTrackingRange(32).build("panzer_2c"));

    public static final RegistryObject<EntityType<PolishWz37Entity>> POLISH_WZ_37 =
            ENTITY_TYPES.register("polish_wz_37",
                    () -> EntityType.Builder.of(PolishWz37Entity::new, MobCategory.MISC)
                            .sized(2.2F, 1.65F)
                            .clientTrackingRange(32)
                            .build(ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, "polish_wz_37").toString()));

    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.projectile.LibraryProjectileEntity>> LIBRARY_PROJECTILE =
            ENTITY_TYPES.register("library_projectile", () -> EntityType.Builder
                    .<net.satinmeat750112.armsandarmistice.projectile.LibraryProjectileEntity>of(
                            net.satinmeat750112.armsandarmistice.projectile.LibraryProjectileEntity::new, MobCategory.MISC)
                    .sized(0.225F, 0.225F).clientTrackingRange(16).updateInterval(1).fireImmune()
                    .build("arms_and_armistice:library_projectile"));

    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.entity.custom.FlagPoleEntity>> FLAG_POLE =
            ENTITY_TYPES.register("flag_pole", () -> EntityType.Builder
                    .<net.satinmeat750112.armsandarmistice.entity.custom.FlagPoleEntity>of(
                            net.satinmeat750112.armsandarmistice.entity.custom.FlagPoleEntity::new, MobCategory.MISC)
                    .sized(.875F, 11.09375F).clientTrackingRange(16).updateInterval(20)
                    .build("arms_and_armistice:flag_pole"));

    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity>> KUBELWAGEN =
            ENTITY_TYPES.register("kubelwagen", () -> EntityType.Builder
                    .<net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity::new, MobCategory.MISC)
                    .sized(2.375F,1.98F).clientTrackingRange(32).updateInterval(1)
                    .build("arms_and_armistice:kubelwagen"));

    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity>> KATYUSHA = ENTITY_TYPES.register("katyusha", () -> EntityType.Builder.<net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity>of(net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity::new,MobCategory.MISC).sized(3.3F,2.8F).clientTrackingRange(32).build("arms_and_armistice:katyusha"));
    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.entity.custom.Gaz64Entity>> GAZ64 = ENTITY_TYPES.register("gaz64", () -> EntityType.Builder.<net.satinmeat750112.armsandarmistice.entity.custom.Gaz64Entity>of(net.satinmeat750112.armsandarmistice.entity.custom.Gaz64Entity::new, MobCategory.MISC).sized(2.9F,2.4F).clientTrackingRange(32).build("arms_and_armistice:gaz64"));
    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.entity.custom.ChevyG506Entity>> CHEVY_G506 = ENTITY_TYPES.register("chevy_g506", () -> EntityType.Builder.<net.satinmeat750112.armsandarmistice.entity.custom.ChevyG506Entity>of(net.satinmeat750112.armsandarmistice.entity.custom.ChevyG506Entity::new, MobCategory.MISC).sized(2.72F,3.41F).clientTrackingRange(32).build("arms_and_armistice:chevy_g506"));
    public static final RegistryObject<EntityType<net.satinmeat750112.armsandarmistice.entity.custom.Zis5Entity>> ZIS5 =
            ENTITY_TYPES.register("zis5", () -> EntityType.Builder
                    .<net.satinmeat750112.armsandarmistice.entity.custom.Zis5Entity>of(net.satinmeat750112.armsandarmistice.entity.custom.Zis5Entity::new, MobCategory.MISC)
                    .sized(3.46F,4.26F).clientTrackingRange(32).updateInterval(1)
                    .build("arms_and_armistice:zis5"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }

    private static RegistryObject<EntityType<TemplateTankEntity>> tank(String id, float width, float height) {
        return ENTITY_TYPES.register(id,
                () -> EntityType.Builder.of(TemplateTankEntity::new, MobCategory.MISC)
                        .sized(width, height)
                        .clientTrackingRange(32)
                        .build(ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, id).toString()));
    }
}
