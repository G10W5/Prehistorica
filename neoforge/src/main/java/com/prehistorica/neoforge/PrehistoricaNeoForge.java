package com.prehistorica.neoforge;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;
import com.prehistorica.museum.UpdateExhibitPlaquePayload;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import com.prehistorica.world.NaturalDinoSpawner;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(Prehistorica.MOD_ID)
public final class PrehistoricaNeoForge {
    public PrehistoricaNeoForge(IEventBus modBus) {
        Prehistorica.init(new NeoForgePlatform(modBus));
        modBus.addListener(this::onRegisterAttributes);
        modBus.addListener(this::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(this::onLevelTick);
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                UpdateExhibitPlaquePayload.TYPE,
                UpdateExhibitPlaquePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) {
                        UpdateExhibitPlaquePayload.handleOnServer(payload, sp);
                    }
                })
        );
    }

    private void onRegisterAttributes(EntityAttributeCreationEvent event) {
        for (SpeciesDefinition species : SpeciesRegistry.all()) {
            var entitySupplier = ModEntities.bySpecies(species.id());
            if (entitySupplier != null) {
                event.put(entitySupplier.get(), DinoEntity.createAttributes(species).build());
            }
        }
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            Prehistorica.onPlayerJoin(serverPlayer);
        }
    }

    private void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            NaturalDinoSpawner.tick(serverLevel);
        }
    }
}
