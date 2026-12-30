package com.prehistorica.fabric;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;
import com.prehistorica.museum.UpdateExhibitPlaquePayload;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import com.prehistorica.world.NaturalDinoSpawner;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;

public final class PrehistoricaFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Prehistorica.init(new FabricPlatform());

        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            var entitySupplier = ModEntities.bySpecies(species.id());
            if (entitySupplier != null) {
                FabricDefaultAttributeRegistry.register(entitySupplier.get(), DinoEntity.createAttributes(species));
            }
        }

        PayloadTypeRegistry.serverboundPlay().register(UpdateExhibitPlaquePayload.TYPE, UpdateExhibitPlaquePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(UpdateExhibitPlaquePayload.TYPE, (payload, context) ->
                context.server().execute(() -> UpdateExhibitPlaquePayload.handleOnServer(payload, context.player()))
        );

        // First-join Field Journal delivery
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                Prehistorica.onPlayerJoin(handler.getPlayer())
        );

        // Optional natural dinosaur spawning (controlled by prehistorica:natural_dino_spawning gamerule)
        ServerTickEvents.END_LEVEL_TICK.register(NaturalDinoSpawner::tick);

        // Register natural fossil & amber worldgen into Overworld biomes
        addOverworldOre("fossil_dirt_placed");
        addOverworldOre("fossil_sand_placed");
        addOverworldOre("fossil_gravel_placed");
        addOverworldOre("deepslate_fossil_placed");
        addOverworldOre("amber_ore_placed");
    }

    private static void addOverworldOre(String placedFeaturePath) {
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, Prehistorica.id(placedFeaturePath))
        );
    }
}
