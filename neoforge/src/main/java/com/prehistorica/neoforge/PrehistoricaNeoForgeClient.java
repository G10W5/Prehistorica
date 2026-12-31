package com.prehistorica.neoforge;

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
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Objects;

@EventBusSubscriber(modid = Prehistorica.MOD_ID, value = Dist.CLIENT)
public final class PrehistoricaNeoForgeClient {
    private PrehistoricaNeoForgeClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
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
        Prehistorica.setExhibitPlaqueSender(ClientPacketDistributor::sendToServer);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        FieldJournalAnimator.clientTick();
    }

    @SubscribeEvent
    public static void onRegisterClient(RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
            var type = ModParticles.SLEEP_ZZZ.get();
            helper.register(
                    Objects.requireNonNull(BuiltInRegistries.PARTICLE_TYPE.getKey(type)),
                    ParticleResources.instantiateSpriteParticleRegistration(type, SleepZzzParticle.Provider::new)
            );
        });

        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            registerBlockEntityRenderer(helper, ModBlockEntities.ELECTRIC_FENCE_POLE.get(), PowerNodeBlockEntityRenderer::new);
            registerBlockEntityRenderer(helper, ModBlockEntities.POWER_RELAY_POLE.get(), PowerNodeBlockEntityRenderer::new);
            registerBlockEntityRenderer(helper, ModBlockEntities.COAL_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
            registerBlockEntityRenderer(helper, ModBlockEntities.SOLAR_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
            registerBlockEntityRenderer(helper, ModBlockEntities.POWER_BREAKER.get(), PowerNodeBlockEntityRenderer::new);
            registerBlockEntityRenderer(helper, ModBlockEntities.EXHIBIT_PLAQUE.get(),
                    com.prehistorica.museum.client.ExhibitPlaqueBlockEntityRenderer::new);
            registerBlockEntityRenderer(helper, ModBlockEntities.MUSEUM_PEDESTAL.get(),
                    ctx -> new com.prehistorica.museum.client.MuseumPedestalBlockEntityRenderer(ctx) {
                        @Override
                        public net.minecraft.world.phys.AABB getRenderBoundingBox(com.prehistorica.museum.MuseumPedestalBlockEntity be) {
                            return net.minecraft.world.phys.AABB.encapsulatingFullBlocks(
                                    be.getBlockPos().offset(-2, 0, -2),
                                    be.getBlockPos().offset(2, 4, 2));
                        }
                    });
            registerBlockEntityRenderer(helper, ModBlockEntities.FOSSIL_SKULL_DISPLAY.get(),
                    ctx -> new com.prehistorica.museum.client.FossilSkullDisplayBlockEntityRenderer(ctx) {
                        @Override
                        public net.minecraft.world.phys.AABB getRenderBoundingBox(com.prehistorica.museum.FossilSkullDisplayBlockEntity be) {
                            return net.minecraft.world.phys.AABB.encapsulatingFullBlocks(
                                    be.getBlockPos().offset(-1, 0, -1),
                                    be.getBlockPos().offset(1, 2, 1));
                        }
                    });
        });

        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            registerEntityRenderer(helper, ModEntities.DINO_EGG.get(), DinoEggGeoRenderer::new);
            registerEntityRenderer(helper, ModEntities.TRANQ_ARROW.get(), com.prehistorica.entity.client.TranqArrowRenderer::new);
            registerEntityRenderer(helper, ModEntities.BENCH_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            ModEntities.allSpecies().forEach((speciesId, entityType) ->
                    registerEntityRenderer(helper, entityType.get(), ctx -> new DinoGeoRenderer<>(ctx, speciesId))
            );
        });

        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            registerScreen(helper, ModMenus.FOSSIL_BENCH.get(),
                    (FossilBenchMenu menu, Inventory inv, Component title) ->
                            new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.FOSSIL_BENCH));
            registerScreen(helper, ModMenus.GENETIC_LAB.get(),
                    (GeneticLabMenu menu, Inventory inv, Component title) ->
                            new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.GENETIC_LAB));
            registerScreen(helper, ModMenus.BIO_SPLICER.get(),
                    (BioSplicerMenu menu, Inventory inv, Component title) ->
                            new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BIO_SPLICER));
            registerScreen(helper, ModMenus.INCUBATOR.get(),
                    (IncubatorMenu menu, Inventory inv, Component title) ->
                            new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.INCUBATOR));
            registerScreen(helper, ModMenus.BOTANICAL_CULTIVATOR.get(),
                    (BotanicalCultivatorMenu menu, Inventory inv, Component title) ->
                            new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BOTANICAL_CULTIVATOR));
            registerScreen(helper, ModMenus.COAL_GENERATOR.get(), CoalGeneratorScreen::new);
        });
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
            RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper,
            BlockEntityType<? extends T> type,
            BlockEntityRendererProvider<T, S> provider) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }

    private static <T extends Entity> void registerEntityRenderer(
            RegisterEvent.RegisterHelper<EntityRendererProvider<?>> helper,
            EntityType<? extends T> type,
            EntityRendererProvider<T> provider) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerScreen(
            RegisterEvent.RegisterHelper<MenuScreens.ScreenConstructor<?, ?>> helper,
            MenuType<? extends M> type,
            MenuScreens.ScreenConstructor<M, U> constructor) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type)), constructor);
    }
}
