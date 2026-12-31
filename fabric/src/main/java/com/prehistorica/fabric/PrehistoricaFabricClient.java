package com.prehistorica.fabric;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.client.DinoEggGeoRenderer;
import com.prehistorica.entity.client.DinoGeoRenderer;
import com.prehistorica.entity.client.SleepZzzParticle;
import com.prehistorica.item.client.FieldJournalAnimator;
import com.prehistorica.item.client.FieldJournalScreen;
import com.prehistorica.machine.BioSplicerMenu;
import com.prehistorica.machine.BotanicalCultivatorMenu;
import com.prehistorica.machine.FossilBenchMenu;
import com.prehistorica.machine.GeneticLabMenu;
import com.prehistorica.machine.IncubatorMenu;
import com.prehistorica.machine.client.PrehistoricaMachineScreen;
import com.prehistorica.museum.client.ExhibitPlaqueScreen;
import com.prehistorica.park.CoalGeneratorMenu;
import com.prehistorica.park.client.CoalGeneratorScreen;
import com.prehistorica.park.client.PowerNodeBlockEntityRenderer;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModMenus;
import com.prehistorica.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class PrehistoricaFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Prehistorica.setFieldJournalOpener(hand -> {
            FieldJournalAnimator.triggerOpen();
            Minecraft.getInstance().gui.setScreen(new FieldJournalScreen(hand));
        });
        Prehistorica.setFieldJournalDinoOpener((hand, dino) -> {
            FieldJournalAnimator.triggerOpen();
            Minecraft.getInstance().gui.setScreen(FieldJournalScreen.forDino(hand, dino));
        });
        Prehistorica.setFieldJournalItemOpener((hand, item) -> {
            FieldJournalAnimator.triggerOpen();
            Minecraft.getInstance().gui.setScreen(FieldJournalScreen.forItem(hand, item));
        });

        Prehistorica.setExhibitPlaqueOpener((pos, expectedUuid) -> {
            Minecraft mc = Minecraft.getInstance();
            if (expectedUuid != null && (mc.player == null || !expectedUuid.equals(mc.player.getUUID()))) {
                return;
            }
            mc.gui.setScreen(new ExhibitPlaqueScreen(pos));
        });
        Prehistorica.setExhibitPlaqueSender(ClientPlayNetworking::send);

        ClientTickEvents.END_CLIENT_TICK.register(client -> FieldJournalAnimator.clientTick());

        ParticleProviderRegistry.getInstance().register(ModParticles.SLEEP_ZZZ.get(), SleepZzzParticle.Provider::new);

        BlockEntityRendererRegistry.register(ModBlockEntities.ELECTRIC_FENCE_POLE.get(), PowerNodeBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.POWER_RELAY_POLE.get(), PowerNodeBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.COAL_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.SOLAR_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.POWER_BREAKER.get(), PowerNodeBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.EXHIBIT_PLAQUE.get(),
                com.prehistorica.museum.client.ExhibitPlaqueBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.MUSEUM_PEDESTAL.get(),
                com.prehistorica.museum.client.MuseumPedestalBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.FOSSIL_SKULL_DISPLAY.get(),
                com.prehistorica.museum.client.FossilSkullDisplayBlockEntityRenderer::new);

        EntityRenderers.register(ModEntities.DINO_EGG.get(), DinoEggGeoRenderer::new);
        EntityRenderers.register(ModEntities.TRANQ_ARROW.get(), com.prehistorica.entity.client.TranqArrowRenderer::new);
        EntityRenderers.register(ModEntities.BENCH_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        ModEntities.allSpecies().forEach((speciesId, entityType) ->
                EntityRenderers.register(entityType.get(), ctx -> new DinoGeoRenderer<>(ctx, speciesId))
        );

        MenuScreens.<FossilBenchMenu, PrehistoricaMachineScreen<FossilBenchMenu>>register(
                ModMenus.FOSSIL_BENCH.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.FOSSIL_BENCH));
        MenuScreens.<GeneticLabMenu, PrehistoricaMachineScreen<GeneticLabMenu>>register(
                ModMenus.GENETIC_LAB.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.GENETIC_LAB));
        MenuScreens.<BioSplicerMenu, PrehistoricaMachineScreen<BioSplicerMenu>>register(
                ModMenus.BIO_SPLICER.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BIO_SPLICER));
        MenuScreens.<IncubatorMenu, PrehistoricaMachineScreen<IncubatorMenu>>register(
                ModMenus.INCUBATOR.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.INCUBATOR));
        MenuScreens.<BotanicalCultivatorMenu, PrehistoricaMachineScreen<BotanicalCultivatorMenu>>register(
                ModMenus.BOTANICAL_CULTIVATOR.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BOTANICAL_CULTIVATOR));
        MenuScreens.register(ModMenus.COAL_GENERATOR.get(), CoalGeneratorScreen::new);
    }
}
