package net.satinmeat750112.armsandarmistice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ArmsAndArmistice.MODID);
    public static final RegistryObject<MobEffect> BLINDNESS = EFFECTS.register("blindness", () -> new StatusEffect(0x292929, 0));
    public static final RegistryObject<MobEffect> BLURRY_VISION = EFFECTS.register("blurry_vision", () -> new StatusEffect(0x929EB0, 0));
    public static final RegistryObject<MobEffect> BLEEDING = EFFECTS.register("bleeding", () -> new StatusEffect(0xB02020, 80));
    public static final RegistryObject<MobEffect> BLEEDING_2 = EFFECTS.register("bleeding_2", () -> new StatusEffect(0x790808, 40));

    private static final class StatusEffect extends MobEffect {
        private final int interval;
        private StatusEffect(int color, int interval) {
            super(MobEffectCategory.HARMFUL, color);
            this.interval = interval;
        }
        @Override public boolean isDurationEffectTick(int duration, int amplifier) {
            // Entity age also handles effects with infinite duration.
            return interval > 0;
        }
        @Override public void applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity.level().isClientSide || interval == 0) return;
            if (this == BLEEDING.get() && entity.hasEffect(BLEEDING_2.get())) return;
            if (entity.tickCount % interval == 0) entity.hurt(entity.damageSources().magic(), 1.0F);
        }
    }
}
