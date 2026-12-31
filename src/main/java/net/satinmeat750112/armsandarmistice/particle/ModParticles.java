package net.satinmeat750112.armsandarmistice.particle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.*;
public final class ModParticles {
    private ModParticles() {}
    public static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "arms_and_armistice");
    public static final RegistryObject<SimpleParticleType> SMOKE = type("smoke"), STEAM = type("steam"), HAIL = type("hail"), SNOWFLAKE_1 = type("snowflake_1"), SNOWFLAKE_2 = type("snowflake_2"), SMALL_BULLET_SPLASH = type("small_bullet_splash");
    private static RegistryObject<SimpleParticleType> type(String name) { return TYPES.register(name, () -> new SimpleParticleType(false)); }
}
