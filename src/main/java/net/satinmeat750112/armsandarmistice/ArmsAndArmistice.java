package net.satinmeat750112.armsandarmistice;

import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;
import net.satinmeat750112.armsandarmistice.blockentity.ModBlockEntities;
import net.satinmeat750112.armsandarmistice.creative.AMMUNITIONTab;
import net.satinmeat750112.armsandarmistice.creative.ARTILLERY_AND_ANTI_AIRTab;
import net.satinmeat750112.armsandarmistice.creative.MISC_ITEMSTab;
import net.satinmeat750112.armsandarmistice.creative.GROUND_VEHICLESTab;
import net.satinmeat750112.armsandarmistice.creative.AIR_VEHICLESTab;
import net.satinmeat750112.armsandarmistice.creative.SMALL_ARMS_AND_EQUIPMENTTab;
import net.satinmeat750112.armsandarmistice.creative.ARMISTICE_BLOCKSTab;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.entity.client.M4ShermanRenderer;
import net.satinmeat750112.armsandarmistice.entity.client.PolishWz37Renderer;
import net.satinmeat750112.armsandarmistice.entity.client.Sdkfz751Renderer;
import net.satinmeat750112.armsandarmistice.entity.client.TemplateTankRenderer;
import net.satinmeat750112.armsandarmistice.item.ModCreativeModTabs;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.loot.CottonSeedLootModifier;
import net.satinmeat750112.armsandarmistice.menu.ModMenus;
import net.satinmeat750112.armsandarmistice.network.Wz37Network;
import net.satinmeat750112.armsandarmistice.screen.BarrelScreen;
import net.satinmeat750112.armsandarmistice.screen.OilRefineryScreen;
import net.satinmeat750112.armsandarmistice.screen.M4ShermanScreen;
import net.satinmeat750112.armsandarmistice.sound.ModSounds;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

@Mod(ArmsAndArmistice.MODID)
public class ArmsAndArmistice {
    public static final String MODID = "arms_and_armistice";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArmsAndArmistice(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT,
                net.satinmeat750112.armsandarmistice.minimap.MiniMapConfig.SPEC, "arms_and_armistice-minimap.toml");

        ModEntities.register(modEventBus);
        net.satinmeat750112.armsandarmistice.port.PortContent.register(modEventBus);
        net.satinmeat750112.armsandarmistice.particle.ModParticles.TYPES.register(modEventBus);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.ship.ShipNetwork::setup);
        net.satinmeat750112.armsandarmistice.effect.ModEffects.EFFECTS.register(modEventBus);
        ModCreativeModTabs.register(modEventBus);

        AMMUNITIONTab.register(modEventBus);
        ARTILLERY_AND_ANTI_AIRTab.register(modEventBus);
        MISC_ITEMSTab.register(modEventBus);
        net.satinmeat750112.armsandarmistice.creative.FLAGSTab.register(modEventBus);
        GROUND_VEHICLESTab.register(modEventBus);
        AIR_VEHICLESTab.register(modEventBus);
        SMALL_ARMS_AND_EQUIPMENTTab.register(modEventBus);
        ARMISTICE_BLOCKSTab.register(modEventBus);

        Moditems.register(modEventBus);
        ModBlocks.register(modEventBus);
        net.satinmeat750112.armsandarmistice.ship.ShipConstruction.register(modEventBus);
        net.satinmeat750112.armsandarmistice.crate.Crates.register(modEventBus);
        net.satinmeat750112.armsandarmistice.naval.NavalContent.register(modEventBus);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.naval.NavalNetwork::setup);
        net.satinmeat750112.armsandarmistice.claims.BorderBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModSounds.register(modEventBus);
        CottonSeedLootModifier.SERIALIZERS.register(modEventBus);
        net.satinmeat750112.armsandarmistice.loot.CornSeedLootModifier.SERIALIZERS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.claims.ClaimNetwork::setup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.claims.BorderToolNetwork::setup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.admin.PublicFactionNetwork::setup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.war.WarNetwork::setup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.minimap.MiniMapServer.Setup::setup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.minimap.FactionMapNetwork.Setup::setup);
        modEventBus.addListener(Wz37Network::onCommonSetup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.network.Colt1911Network::setup);
        modEventBus.addListener(net.satinmeat750112.armsandarmistice.network.KubelwagenNetwork::setup);
        GeckoLib.initialize();
        MinecraftForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.registerImpactHandler(
                    net.satinmeat750112.armsandarmistice.armor.ArmorSystem::impact);
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(Moditems.CORN);
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(Moditems.Steel_Ingot);
            event.accept(Moditems.Silver_Ingot);
            event.accept(Moditems.Brass_Ingot);
            event.accept(Moditems.Chromium_Ingot);
            event.accept(Moditems.Aluminium_Ingot);
            event.accept(Moditems.Unprocessed_Rubber);
            event.accept(Moditems.Processed_Rubber);
            event.accept(Moditems.Raw_Oil);
            event.accept(Moditems.COTTON_BALL);
            event.accept(Moditems.COTTON_SEEDS);
            event.accept(Moditems.CORN_SEEDS);

        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.MAPLE_LEAVES.get(), RenderType.cutoutMipped()));
            event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.HEVEA_LEAVES.get(), RenderType.cutoutMipped()));
            EntityRenderers.register(ModEntities.FLAG_POLE.get(), net.satinmeat750112.armsandarmistice.entity.client.FlagPoleRenderer::new);
            EntityRenderers.register(ModEntities.SDKFZ_751.get(), Sdkfz751Renderer::new);
            EntityRenderers.register(ModEntities.ZIS5.get(), net.satinmeat750112.armsandarmistice.entity.client.Zis5Renderer::new);
            EntityRenderers.register(ModEntities.GAZ64.get(), net.satinmeat750112.armsandarmistice.entity.client.Gaz64Renderer::new);
            EntityRenderers.register(ModEntities.CHEVY_G506.get(), net.satinmeat750112.armsandarmistice.entity.client.ChevyG506Renderer::new);
            EntityRenderers.register(ModEntities.KATYUSHA.get(), net.satinmeat750112.armsandarmistice.entity.client.KatyushaRenderer::new);
            EntityRenderers.register(ModEntities.KUBELWAGEN.get(), net.satinmeat750112.armsandarmistice.entity.client.KubelwagenRenderer::new);
            EntityRenderers.register(ModEntities.M4_SHERMAN.get(), M4ShermanRenderer::new);
            EntityRenderers.register(ModEntities.LIBRARY_PROJECTILE.get(),
                    net.satinmeat750112.armsandarmistice.projectile.client.LibraryProjectileRenderer::new);
            EntityRenderers.register(ModEntities.TIGER_H1_VAR2.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.TIGER_II.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.T34_85.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.T34_57.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.MARK_V.get(), TemplateTankRenderer::new);
        EntityRenderers.register(ModEntities.A7V.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.SDKFZ_234.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.PANZER_2C.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.STUG_III_G.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.L3_35.get(), TemplateTankRenderer::new);
EntityRenderers.register(ModEntities.L3_33.get(), TemplateTankRenderer::new);
EntityRenderers.register(ModEntities.L3_33_FLAMETHROWER.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.MATILDA_II.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.CHURCHILL_III.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.CHAR_B1.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.FLAK_88.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.PANTHER_G.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.KV2.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.M3_STUART.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.T26.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.PANZER_IV_F2.get(), TemplateTankRenderer::new);
            EntityRenderers.register(ModEntities.POLISH_WZ_37.get(), PolishWz37Renderer::new);
            event.enqueueWork(() -> {
                net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.OIL_REFINERY_MENU.get(), OilRefineryScreen::new);
                net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.SHIP_ENGINE.get(), net.satinmeat750112.armsandarmistice.ship.ShipEngineScreen::new);
                net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.BARREL_MENU.get(), BarrelScreen::new);
                net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.M4_SHERMAN_MENU.get(), M4ShermanScreen::new);
                net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.KUBELWAGEN_MENU.get(), net.satinmeat750112.armsandarmistice.screen.KubelwagenScreen::new);
            });
        }
    }
}
