package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;

final class M4ShermanMovingSound extends AbstractTickableSoundInstance {
    enum Layer {
        ENGINE,
        TRACKS
    }

    private static final float MAX_FORWARD_SPEED = 0.32F;
    private static final float MOVEMENT_THRESHOLD = 0.01F;
    private static final float FADE_RATE = 0.16F;

    private final M4ShermanEntity tank;
    private final Layer layer;

    M4ShermanMovingSound(M4ShermanEntity tank, SoundEvent sound, Layer layer) {
        super(sound, SoundSource.NEUTRAL, RandomSource.create());
        this.tank = tank;
        this.layer = layer;
        this.looping = true;
        this.delay = 0;
        this.attenuation = Attenuation.LINEAR;
        this.volume = 0.0F;
        this.pitch = layer == Layer.ENGINE ? 0.72F : 0.80F;
        updatePosition();
    }

    @Override
    public void tick() {
        if (tank.isRemoved() || !tank.isAlive()) {
            stop();
            return;
        }

        updatePosition();
        float speed = Math.max(
                Math.abs(tank.getDriveSpeed()),
                (float) tank.getDeltaMovement().horizontalDistance()
        );
        float normalizedSpeed = Mth.clamp(speed / MAX_FORWARD_SPEED, 0.0F, 1.0F);
        float targetVolume;

        if (layer == Layer.ENGINE && tank.isEngineRunning()) {
            if (speed > MOVEMENT_THRESHOLD) {
                targetVolume = 0.30F + 0.55F * normalizedSpeed;
                pitch = 0.72F + 0.45F * normalizedSpeed;
            } else {
                targetVolume = 0.28F;
                pitch = 0.64F;
            }
        } else if (layer == Layer.TRACKS && speed > MOVEMENT_THRESHOLD
                && tank.isEngineRunning()) {
                targetVolume = 0.10F + 0.65F * normalizedSpeed;
                pitch = 0.80F + 0.30F * normalizedSpeed;
        } else {
            targetVolume = 0.0F;
        }

        volume = Mth.lerp(FADE_RATE, volume, targetVolume);
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    private void updatePosition() {
        x = tank.getX();
        y = tank.getY() + tank.getBbHeight() * 0.4D;
        z = tank.getZ();
    }
}
