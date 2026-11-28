package com.prehistorica.registry;

import com.prehistorica.Prehistorica;
import com.prehistorica.platform.Platform;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModSounds {
    public static Supplier<SoundEvent> INCUBATOR_HATCH;
    public static Supplier<SoundEvent> MACHINE_WORK;
    public static Supplier<SoundEvent> JOURNAL_OPEN;

    private static final Map<String, Supplier<SoundEvent>> AMBIENT = new LinkedHashMap<>();
    private static final Map<String, Supplier<SoundEvent>> HURT = new LinkedHashMap<>();
    private static final Map<String, Supplier<SoundEvent>> DEATH = new LinkedHashMap<>();
    private static final Map<String, Supplier<SoundEvent>> ATTACK = new LinkedHashMap<>();

    private ModSounds() {
    }

    public static void register(Platform platform) {
        INCUBATOR_HATCH = registerSound(platform, "block.incubator.hatch");
        MACHINE_WORK = registerSound(platform, "block.machine.work");
        JOURNAL_OPEN = registerSound(platform, "item.journal.open");

        AMBIENT.clear();
        HURT.clear();
        DEATH.clear();
        ATTACK.clear();

        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            String id = species.id();
            AMBIENT.put(id, registerSound(platform, "entity." + id + ".ambient"));
            HURT.put(id, registerSound(platform, "entity." + id + ".hurt"));
            DEATH.put(id, registerSound(platform, "entity." + id + ".death"));
            ATTACK.put(id, registerSound(platform, "entity." + id + ".attack"));
        }
    }

    private static Supplier<SoundEvent> registerSound(Platform platform, String path) {
        return platform.register(Registries.SOUND_EVENT, path,
                () -> SoundEvent.createVariableRangeEvent(Prehistorica.id(path)));
    }

    public static SoundEvent ambient(String speciesId) {
        Supplier<SoundEvent> s = AMBIENT.get(speciesId);
        return s != null ? s.get() : null;
    }

    public static SoundEvent hurt(String speciesId) {
        Supplier<SoundEvent> s = HURT.get(speciesId);
        return s != null ? s.get() : null;
    }

    public static SoundEvent death(String speciesId) {
        Supplier<SoundEvent> s = DEATH.get(speciesId);
        return s != null ? s.get() : null;
    }

    public static SoundEvent attack(String speciesId) {
        Supplier<SoundEvent> s = ATTACK.get(speciesId);
        return s != null ? s.get() : null;
    }
}
