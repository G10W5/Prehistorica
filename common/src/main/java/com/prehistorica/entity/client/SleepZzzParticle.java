package com.prehistorica.entity.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Floating animated "Zzz" particle drifting gently upward from sleeping dinosaurs!
 */
public class SleepZzzParticle extends SingleQuadParticle {
    private final SpriteSet sprites;
    private final float swayPhase;

    protected SleepZzzParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd, sprites.first());
        this.sprites = sprites;
        this.lifetime = 46 + this.random.nextInt(16);
        this.quadSize = 0.16f + this.random.nextFloat() * 0.06f;
        this.xd = (this.random.nextDouble() - 0.5) * 0.01;
        this.yd = 0.028 + this.random.nextDouble() * 0.012;
        this.zd = (this.random.nextDouble() - 0.5) * 0.01;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        this.swayPhase = this.random.nextFloat() * Mth.TWO_PI;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        float progress = (float) this.age / (float) this.lifetime;
        // Gentle floating sine sway while drifting upward
        double sway = Math.sin(this.age * 0.16 + this.swayPhase) * 0.008;
        this.x += this.xd + sway;
        this.y += this.yd;
        this.z += this.zd;
        // Grow gently as it rises, fade out smoothly near end of life
        this.quadSize = Mth.lerp(Math.min(1.0f, progress * 1.4f), 0.13f, 0.25f);
        this.alpha = progress > 0.72f ? Math.clamp(1.0f - (progress - 0.72f) / 0.28f, 0.0f, 1.0f) : 0.95f;
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xd, double yd, double zd,
                                       RandomSource random) {
            return new SleepZzzParticle(level, x, y, z, xd, yd, zd, this.sprites);
        }
    }
}
