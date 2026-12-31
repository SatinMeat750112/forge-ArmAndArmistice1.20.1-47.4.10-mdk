package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
import net.satinmeat750112.armsandarmistice.sound.ModSounds;

final class KubelwagenEngineSound extends AbstractTickableSoundInstance {
    private final KubelwagenEntity car;
    KubelwagenEngineSound(KubelwagenEntity car) {
        super(ModSounds.M4_SHERMAN_ENGINE.get(), SoundSource.NEUTRAL, RandomSource.create());
        this.car=car;looping=true;delay=0;volume=0;attenuation=Attenuation.LINEAR;
    }
    boolean matches(KubelwagenEntity current) { return car==current; }
    @Override public boolean canStartSilent() {return true;}
    @Override public void tick() {
        if(car.isRemoved() || Minecraft.getInstance().level!=car.level()){stop();return;}
        x=car.getX();y=car.getY()+.6;z=car.getZ();
        float motion=Math.min(1,Math.abs(car.speed())/car.maxForwardSpeed());
        volume+=( (car.isEngineRunning()?.2F+.35F*motion:0)-volume)*.16F;
        pitch=.85F+.4F*motion;
    }
}
