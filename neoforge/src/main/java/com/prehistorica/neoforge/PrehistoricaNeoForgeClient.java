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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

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
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SLEEP_ZZZ.get(), SleepZzzParticle.Provider::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ELECTRIC_FENCE_POLE.get(), PowerNodeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.POWER_RELAY_POLE.get(), PowerNodeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.COAL_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SOLAR_GENERATOR.get(), PowerNodeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.POWER_BREAKER.get(), PowerNodeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.EXHIBIT_PLAQUE.get(),
                com.prehistorica.museum.client.ExhibitPlaqueBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MUSEUM_PEDESTAL.get(),
                ctx -> new com.prehistorica.museum.client.MuseumPedestalBlockEntityRenderer(ctx) {
                    @Override
                    public net.minecraft.world.phys.AABB getRenderBoundingBox(com.prehistorica.museum.MuseumPedestalBlockEntity be) {
                        return net.minecraft.world.phys.AABB.encapsulatingFullBlocks(
                                be.getBlockPos().offset(-2, 0, -2),
                                be.getBlockPos().offset(2, 4, 2));
                    }
                });
        event.registerBlockEntityRenderer(ModBlockEntities.FOSSIL_SKULL_DISPLAY.get(),
                ctx -> new com.prehistorica.museum.client.FossilSkullDisplayBlockEntityRenderer(ctx) {
                    @Override
                    public net.minecraft.world.phys.AABB getRenderBoundingBox(com.prehistorica.museum.FossilSkullDisplayBlockEntity be) {
                        return net.minecraft.world.phys.AABB.encapsulatingFullBlocks(
                                be.getBlockPos().offset(-1, 0, -1),
                                be.getBlockPos().offset(1, 2, 1));
                    }
                });
        event.registerEntityRenderer(ModEntities.DINO_EGG.get(), DinoEggGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.TRANQ_ARROW.get(), com.prehistorica.entity.client.TranqArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.BENCH_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        ModEntities.allSpecies().forEach((speciesId, entityType) ->
                event.registerEntityRenderer(entityType.get(), ctx -> new DinoGeoRenderer<>(ctx, speciesId))
        );
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.<FossilBenchMenu, PrehistoricaMachineScreen<FossilBenchMenu>>register(
                ModMenus.FOSSIL_BENCH.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.FOSSIL_BENCH));
        event.<GeneticLabMenu, PrehistoricaMachineScreen<GeneticLabMenu>>register(
                ModMenus.GENETIC_LAB.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.GENETIC_LAB));
        event.<BioSplicerMenu, PrehistoricaMachineScreen<BioSplicerMenu>>register(
                ModMenus.BIO_SPLICER.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BIO_SPLICER));
        event.<IncubatorMenu, PrehistoricaMachineScreen<IncubatorMenu>>register(
                ModMenus.INCUBATOR.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.INCUBATOR));
        event.<BotanicalCultivatorMenu, PrehistoricaMachineScreen<BotanicalCultivatorMenu>>register(
                ModMenus.BOTANICAL_CULTIVATOR.get(), (menu, inv, title) -> new PrehistoricaMachineScreen<>(menu, inv, title, PrehistoricaMachineScreen.MachineTheme.BOTANICAL_CULTIVATOR));
        event.register(ModMenus.COAL_GENERATOR.get(), CoalGeneratorScreen::new);
    }
}
