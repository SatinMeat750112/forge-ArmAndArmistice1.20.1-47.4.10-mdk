package net.satinmeat750112.armsandarmistice.event;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.item.Moditems;

/** Replace retired Tiger entries when loading existing worlds. */
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class TigerReplacementMigration {
    @SubscribeEvent public static void missing(MissingMappingsEvent event) {
        for(var mapping:event.getMappings(ForgeRegistries.Keys.ENTITY_TYPES,"arms_and_armistice"))
            if(mapping.getKey().getPath().equals("tiger_h1"))mapping.remap(ModEntities.TIGER_H1_VAR2.get());
        for(var mapping:event.getMappings(ForgeRegistries.Keys.ITEMS,"arms_and_armistice"))
            if(mapping.getKey().getPath().equals("tiger_h1_spawn_egg"))mapping.remap(Moditems.TIGER_H1_VAR2_SPAWN_EGG.get());
    }
}
