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
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Objects;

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

        registerBlockEntityRenderer(ModBlockEntities.ELECTRIC_FENCE_POLE.get(), PowerNodeBlockEntityRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.POWER_RELAY_POLE.get(), PowerNodeBlockEntityRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.COAL_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.SOLAR_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.POWER_BREAKER.get(), PowerNodeBlockEntityRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.MUSEUM_PEDESTAL.get(), com.prehistorica.museum.client.MuseumPedestalBlockEntityRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.FOSSIL_SKULL_DISPLAY.get(), com.prehistorica.museum.client.FossilSkullDisplayBlockEntityRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.EXHIBIT_PLAQUE.get(), com.prehistorica.museum.client.ExhibitPlaqueBlockEntityRenderer::new);

        registerEntityRenderer(ModEntities.DINO_EGG.get(), DinoEggGeoRenderer::new);
        registerEntityRenderer(ModEntities.TRANQ_ARROW.get(), com.prehistorica.entity.client.TranqArrowRenderer::new);
        registerEntityRenderer(ModEntities.BENCH_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        ModEntities.allSpecies().forEach((speciesId, entityType) ->
                registerEntityRenderer(entityType.get(), ctx -> new DinoGeoRenderer<>(ctx, speciesId))
        );

        registerScreen(ModMenus.FOSSIL_BENCH.get(),
                (FossilBenchMenu menu, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.chat.Component title) ->
                        new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.FOSSIL_BENCH));
        registerScreen(ModMenus.GENETIC_LAB.get(),
                (GeneticLabMenu menu, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.chat.Component title) ->
                        new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.GENETIC_LAB));
        registerScreen(ModMenus.BIO_SPLICER.get(),
                (BioSplicerMenu menu, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.chat.Component title) ->
                        new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BIO_SPLICER));
        registerScreen(ModMenus.INCUBATOR.get(),
                (IncubatorMenu menu, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.chat.Component title) ->
                        new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.INCUBATOR));
        registerScreen(ModMenus.BOTANICAL_CULTIVATOR.get(),
                (BotanicalCultivatorMenu menu, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.chat.Component title) ->
                        new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BOTANICAL_CULTIVATOR));
        registerScreen(ModMenus.COAL_GENERATOR.get(), CoalGeneratorScreen::new);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
        Identifier key = Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type));
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, key, provider);
    }

    private static <T extends Entity> void registerEntityRenderer(
            EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        Identifier key = Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type));
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, provider);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerScreen(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> constructor) {
        Identifier key = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type));
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, key, constructor);
    }
}
