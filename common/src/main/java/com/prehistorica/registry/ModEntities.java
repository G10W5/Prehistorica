package com.prehistorica.registry;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEggEntity;
import com.prehistorica.entity.DinoEntity;
import com.prehistorica.entity.TranqArrowEntity;
import com.prehistorica.museum.BenchSeatEntity;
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
    public static Supplier<EntityType<DinoEggEntity>> DINO_EGG;
    public static Supplier<EntityType<TranqArrowEntity>> TRANQ_ARROW;
    public static Supplier<EntityType<BenchSeatEntity>> BENCH_SEAT;
    private static final Map<String, Supplier<EntityType<DinoEntity>>> SPECIES_ENTITIES = new LinkedHashMap<>();

    private ModEntities() {
    }

    public static void register(Platform platform) {
        ResourceKey<EntityType<?>> eggKey = ResourceKey.create(Registries.ENTITY_TYPE, Prehistorica.id("dino_egg"));
        DINO_EGG = platform.register(Registries.ENTITY_TYPE, "dino_egg", () ->
                EntityType.Builder.<DinoEggEntity>of(DinoEggEntity::new, MobCategory.MISC)
                        .sized(0.55f, 0.72f)
                        .clientTrackingRange(8)
                        .updateInterval(2)
                        .build(eggKey)
        );

        ResourceKey<EntityType<?>> tranqKey = ResourceKey.create(Registries.ENTITY_TYPE, Prehistorica.id("tranq_arrow"));
        TRANQ_ARROW = platform.register(Registries.ENTITY_TYPE, "tranq_arrow", () ->
                EntityType.Builder.<TranqArrowEntity>of(TranqArrowEntity::new, MobCategory.MISC)
                        .sized(0.5f, 0.5f)
                        .eyeHeight(0.13f)
                        .clientTrackingRange(4)
                        .updateInterval(20)
                        .build(tranqKey)
        );

        ResourceKey<EntityType<?>> seatKey = ResourceKey.create(Registries.ENTITY_TYPE, Prehistorica.id("bench_seat"));
        BENCH_SEAT = platform.register(Registries.ENTITY_TYPE, "bench_seat", () ->
                EntityType.Builder.<BenchSeatEntity>of(BenchSeatEntity::new, MobCategory.MISC)
                        .sized(0.25f, 0.25f)
                        .fireImmune()
                        .clientTrackingRange(4)
                        .updateInterval(20)
                        .build(seatKey)
        );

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
