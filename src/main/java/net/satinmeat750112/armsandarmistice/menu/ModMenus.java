package net.satinmeat750112.armsandarmistice.menu;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ArmsAndArmistice.MODID);

    public static final RegistryObject<MenuType<BarrelMenu>> BARREL_MENU =
            MENUS.register("barrel", () -> IForgeMenuType.create(BarrelMenu::new));

    public static final RegistryObject<MenuType<OilRefineryMenu>> OIL_REFINERY_MENU =
            MENUS.register("oil_refinery", () -> IForgeMenuType.create(OilRefineryMenu::new));

    public static final RegistryObject<MenuType<M4ShermanMenu>> M4_SHERMAN_MENU =
            MENUS.register("m4_sherman", () -> IForgeMenuType.create(M4ShermanMenu::new));

    public static final RegistryObject<MenuType<KubelwagenMenu>> KUBELWAGEN_MENU =
            MENUS.register("kubelwagen", () -> IForgeMenuType.create(KubelwagenMenu::new));

    public static final RegistryObject<MenuType<net.satinmeat750112.armsandarmistice.ship.ShipEngineMenu>> SHIP_ENGINE = MENUS.register("ship_engine",()->IForgeMenuType.create(net.satinmeat750112.armsandarmistice.ship.ShipEngineMenu::new));
    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
