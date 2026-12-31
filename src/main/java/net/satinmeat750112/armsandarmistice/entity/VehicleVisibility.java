package net.satinmeat750112.armsandarmistice.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

/** Add future large entities to this tag to share tracking and rendering rules. */
public final class VehicleVisibility {
    public static final int TRACKING_CHUNKS = 32;
    public static final double RANGE = TRACKING_CHUNKS * 16D;
    public static final TagKey<EntityType<?>> LONG_RANGE = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("arms_and_armistice", "long_range_visible"));
    public static boolean extended(EntityType<?> type) { return type.is(LONG_RANGE); }
}
