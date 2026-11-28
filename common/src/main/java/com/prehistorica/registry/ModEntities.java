package com.prehistorica.registry;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;
import com.prehistorica.platform.Platform;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModEntities {
    private static final Map<String, Supplier<EntityType<DinoEntity>>> SPECIES_ENTITIES = new LinkedHashMap<>();

    private ModEntities() {
    }

    public static void register(Platform platform) {
        SPECIES_ENTITIES.clear();
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            String id = species.id();
            ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Prehistorica.id(id));
            Supplier<EntityType<DinoEntity>> supplier = platform.register(Registries.ENTITY_TYPE, id, () ->
                    EntityType.Builder.<DinoEntity>of((type, level) -> new DinoEntity(type, level, id), MobCategory.CREATURE)
                            .sized(species.hitboxWidth(), species.hitboxHeight())
                            .build(key)
            );
            SPECIES_ENTITIES.put(id, supplier);
        }
    }

    public static Supplier<EntityType<DinoEntity>> bySpecies(String speciesId) {
        return SPECIES_ENTITIES.get(speciesId);
    }

    public static Map<String, Supplier<EntityType<DinoEntity>>> allSpecies() {
        return Collections.unmodifiableMap(SPECIES_ENTITIES);
    }
}
