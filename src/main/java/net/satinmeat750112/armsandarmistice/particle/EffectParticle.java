package net.satinmeat750112.armsandarmistice.particle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="arms_and_armistice", bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class EffectParticle extends TextureSheetParticle {
    private final int kind;
    private final float baseSize;
    private EffectParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, int kind) {
        super(level,x,y,z);
        this.kind=kind; this.xd=vx; this.yd=vy; this.zd=vz;
        this.hasPhysics=kind>=2; this.friction=.96F;
        this.lifetime=kind<2?40+random.nextInt(20):kind==4?10:60;
        this.baseSize=kind<2?.35F:kind==4?.35F:.14F;
        this.quadSize=baseSize;
        this.gravity=kind<2?-.015F:kind==2?.25F:kind==3?.015F:.06F;
        if(kind==3) this.yd=-.04;
        pickSprite(sprites);
    }
    @Override public void tick() {
        super.tick();
        float progress=(float)age/lifetime;
        alpha=Math.max(0,1-progress);
        if(kind<2) quadSize=baseSize*(1+progress*2);
        if(kind>=2 && onGround) remove();
    }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    @SubscribeEvent public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SMOKE.get(), sprites -> (type,level,x,y,z,vx,vy,vz) -> new EffectParticle(level,x,y,z,vx,vy,vz,sprites,0));
        event.registerSpriteSet(ModParticles.STEAM.get(), sprites -> (type,level,x,y,z,vx,vy,vz) -> new EffectParticle(level,x,y,z,vx,vy,vz,sprites,1));
        event.registerSpriteSet(ModParticles.HAIL.get(), sprites -> (type,level,x,y,z,vx,vy,vz) -> new EffectParticle(level,x,y,z,vx,vy,vz,sprites,2));
        event.registerSpriteSet(ModParticles.SNOWFLAKE_1.get(), sprites -> (type,level,x,y,z,vx,vy,vz) -> new EffectParticle(level,x,y,z,vx,vy,vz,sprites,3));
        event.registerSpriteSet(ModParticles.SNOWFLAKE_2.get(), sprites -> (type,level,x,y,z,vx,vy,vz) -> new EffectParticle(level,x,y,z,vx,vy,vz,sprites,3));
        event.registerSpriteSet(ModParticles.SMALL_BULLET_SPLASH.get(), sprites -> (type,level,x,y,z,vx,vy,vz) -> new EffectParticle(level,x,y,z,vx,vy,vz,sprites,4));
    }
}
