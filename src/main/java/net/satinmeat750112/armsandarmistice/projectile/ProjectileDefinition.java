package net.satinmeat750112.armsandarmistice.projectile;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;

/** Shared data for non-incendiary ammunition. Speed is blocks/tick; gravity is blocks/tick squared. */
public record ProjectileDefinition(ResourceLocation id, Supplier<Item> ammunition,
        float damage, float speed, int lifetimeTicks, ResourceLocation model,
        ResourceLocation texture, ResourceLocation animation, BallisticProfile ballistics, double gravity, int caliberMm) {
    public ProjectileDefinition(ResourceLocation id, Supplier<Item> ammunition, float damage, float speed,
            int lifetimeTicks, ResourceLocation model, ResourceLocation texture, ResourceLocation animation,
            BallisticProfile ballistics, double gravity) {
        this(id, ammunition, damage, speed, lifetimeTicks, model, texture, animation, ballistics, gravity, 0);
    }
    /** Cannon damage loses up to half its energy over the configured ballistic range. */
    public float damageAt(double distance) {
        if (caliberMm == 0) return damage;
        double fraction = Math.max(0D, Math.min(1D, distance / ballistics.farRange()));
        return (float)(damage * (1D - .5D * fraction));
    }
    public ProjectileDefinition(ResourceLocation id, Supplier<Item> ammunition, float damage, float speed,
            int lifetimeTicks, ResourceLocation model, ResourceLocation texture, ResourceLocation animation,
            BallisticProfile ballistics) {
        this(id, ammunition, damage, speed, lifetimeTicks, model, texture, animation, ballistics, 0.0D);
    }
    public ProjectileDefinition(ResourceLocation id, Supplier<Item> ammunition, float damage, float speed,
            int lifetimeTicks, ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
        this(id, ammunition, damage, speed, lifetimeTicks, model, texture, animation, BallisticProfile.NONE);
    }
    public ProjectileDefinition {
        java.util.Objects.requireNonNull(ballistics);
        if (!Float.isFinite(damage) || damage < 0 || !Float.isFinite(speed)
                || speed <= 0 || lifetimeTicks <= 0 || !Double.isFinite(gravity) || gravity < 0 || caliberMm < 0) throw new IllegalArgumentException("Invalid projectile stats");
    }
}
