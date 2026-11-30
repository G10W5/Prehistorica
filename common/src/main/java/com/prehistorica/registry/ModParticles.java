package com.prehistorica.registry;

import com.prehistorica.platform.Platform;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

import java.util.function.Supplier;

public final class ModParticles {
    public static Supplier<SimpleParticleType> SLEEP_ZZZ;

    private ModParticles() {
    }

    public static void register(Platform platform) {
        SLEEP_ZZZ = platform.register(Registries.PARTICLE_TYPE, "sleep_zzz", () -> new PrehistoricaSimpleParticle(false));
    }

    private static final class PrehistoricaSimpleParticle extends SimpleParticleType {
        PrehistoricaSimpleParticle(boolean overrideLimiter) {
            super(overrideLimiter);
        }
    }
}
