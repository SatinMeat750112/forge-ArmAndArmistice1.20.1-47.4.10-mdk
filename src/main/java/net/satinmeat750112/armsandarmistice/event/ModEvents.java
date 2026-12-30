package net.satinmeat750112.armsandarmistice.event;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import net.satinmeat750112.armsandarmistice.entity.custom.Sdkfz751Entity;

@Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {

    // --- MOD BUS: Registration and Startup ---
    @SubscribeEvent
    public static void entityAttributeEvent(EntityAttributeCreationEvent event) {

        event.put(ModEntities.M4_SHERMAN.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.TIGER_H1_VAR2.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.TIGER_II.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.T34_85.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.T34_57.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.MARK_V.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.A7V.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.SDKFZ_234.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.PANZER_2C.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.STUG_III_G.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.L3_35.get(), M4ShermanEntity.setAttributes());
event.put(ModEntities.L3_33.get(), M4ShermanEntity.setAttributes());
event.put(ModEntities.L3_33_FLAMETHROWER.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.MATILDA_II.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.CHURCHILL_III.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.CHAR_B1.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.FLAK_88.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.PANTHER_G.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.KV2.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.M3_STUART.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.T26.get(), M4ShermanEntity.setAttributes());
        event.put(ModEntities.PANZER_IV_F2.get(), M4ShermanEntity.setAttributes());
    }



    @Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBusEvents {
    }
}
