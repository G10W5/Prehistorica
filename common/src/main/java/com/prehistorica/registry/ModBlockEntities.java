package com.prehistorica.registry;

import com.prehistorica.machine.BioSplicerBlockEntity;
import com.prehistorica.machine.BotanicalCultivatorBlockEntity;
import com.prehistorica.machine.FeedingTroughBlockEntity;
import com.prehistorica.machine.FossilBenchBlockEntity;
import com.prehistorica.machine.GeneticLabBlockEntity;
import com.prehistorica.machine.IncubatorBlockEntity;
import com.prehistorica.museum.ExhibitPlaqueBlockEntity;
import com.prehistorica.museum.FossilSkullDisplayBlockEntity;
import com.prehistorica.museum.MuseumPedestalBlockEntity;
import com.prehistorica.museum.UnderwaterFeederBlockEntity;
import com.prehistorica.park.CoalGeneratorBlockEntity;
import com.prehistorica.park.ElectricFencePoleBlockEntity;
import com.prehistorica.park.PowerBreakerBlockEntity;
import com.prehistorica.park.PowerRelayPoleBlockEntity;
import com.prehistorica.park.SolarGeneratorBlockEntity;
import com.prehistorica.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public final class ModBlockEntities {
    public static Supplier<BlockEntityType<FossilBenchBlockEntity>> FOSSIL_BENCH;
    public static Supplier<BlockEntityType<GeneticLabBlockEntity>> GENETIC_LAB;
    public static Supplier<BlockEntityType<BioSplicerBlockEntity>> BIO_SPLICER;
    public static Supplier<BlockEntityType<IncubatorBlockEntity>> INCUBATOR;
    public static Supplier<BlockEntityType<BotanicalCultivatorBlockEntity>> BOTANICAL_CULTIVATOR;
    public static Supplier<BlockEntityType<FeedingTroughBlockEntity>> FEEDING_TROUGH;
    public static Supplier<BlockEntityType<ElectricFencePoleBlockEntity>> ELECTRIC_FENCE_POLE;
    public static Supplier<BlockEntityType<PowerRelayPoleBlockEntity>> POWER_RELAY_POLE;
    public static Supplier<BlockEntityType<CoalGeneratorBlockEntity>> COAL_GENERATOR;
    public static Supplier<BlockEntityType<SolarGeneratorBlockEntity>> SOLAR_GENERATOR;
    public static Supplier<BlockEntityType<PowerBreakerBlockEntity>> POWER_BREAKER;
    public static Supplier<BlockEntityType<MuseumPedestalBlockEntity>> MUSEUM_PEDESTAL;
    public static Supplier<BlockEntityType<FossilSkullDisplayBlockEntity>> FOSSIL_SKULL_DISPLAY;
    public static Supplier<BlockEntityType<ExhibitPlaqueBlockEntity>> EXHIBIT_PLAQUE;
    public static Supplier<BlockEntityType<UnderwaterFeederBlockEntity>> UNDERWATER_FEEDER;

    private ModBlockEntities() {
    }

    public static void register(Platform platform) {
        FOSSIL_BENCH = platform.register(Registries.BLOCK_ENTITY_TYPE, "fossil_bench",
                () -> platform.createBlockEntityType(FossilBenchBlockEntity::new, ModBlocks.FOSSIL_BENCH.get()));
        GENETIC_LAB = platform.register(Registries.BLOCK_ENTITY_TYPE, "genetic_lab",
                () -> platform.createBlockEntityType(GeneticLabBlockEntity::new, ModBlocks.GENETIC_LAB.get()));
        BIO_SPLICER = platform.register(Registries.BLOCK_ENTITY_TYPE, "bio_splicer",
                () -> platform.createBlockEntityType(BioSplicerBlockEntity::new, ModBlocks.BIO_SPLICER.get()));
        INCUBATOR = platform.register(Registries.BLOCK_ENTITY_TYPE, "incubator",
                () -> platform.createBlockEntityType(IncubatorBlockEntity::new, ModBlocks.INCUBATOR.get()));
        BOTANICAL_CULTIVATOR = platform.register(Registries.BLOCK_ENTITY_TYPE, "botanical_cultivator",
                () -> platform.createBlockEntityType(BotanicalCultivatorBlockEntity::new, ModBlocks.BOTANICAL_CULTIVATOR.get()));
        FEEDING_TROUGH = platform.register(Registries.BLOCK_ENTITY_TYPE, "feeding_trough",
                () -> platform.createBlockEntityType(FeedingTroughBlockEntity::new, ModBlocks.FEEDING_TROUGH.get()));
        ELECTRIC_FENCE_POLE = platform.register(Registries.BLOCK_ENTITY_TYPE, "electric_fence_pole",
                () -> platform.createBlockEntityType(ElectricFencePoleBlockEntity::new,
                        ModBlocks.ELECTRIC_FENCE_POLE.get()));
        POWER_RELAY_POLE = platform.register(Registries.BLOCK_ENTITY_TYPE, "power_relay_pole",
                () -> platform.createBlockEntityType(PowerRelayPoleBlockEntity::new,
                        ModBlocks.WOODEN_POWER_POLE.get(), ModBlocks.METAL_POWER_POLE.get()));
        COAL_GENERATOR = platform.register(Registries.BLOCK_ENTITY_TYPE, "coal_generator",
                () -> platform.createBlockEntityType(CoalGeneratorBlockEntity::new, ModBlocks.COAL_GENERATOR.get()));
        SOLAR_GENERATOR = platform.register(Registries.BLOCK_ENTITY_TYPE, "solar_generator",
                () -> platform.createBlockEntityType(SolarGeneratorBlockEntity::new, ModBlocks.SOLAR_GENERATOR.get()));
        POWER_BREAKER = platform.register(Registries.BLOCK_ENTITY_TYPE, "power_breaker",
                () -> platform.createBlockEntityType(PowerBreakerBlockEntity::new, ModBlocks.POWER_BREAKER.get()));
        MUSEUM_PEDESTAL = platform.register(Registries.BLOCK_ENTITY_TYPE, "museum_pedestal",
                () -> platform.createBlockEntityType(MuseumPedestalBlockEntity::new, ModBlocks.MUSEUM_PEDESTAL.get()));
        FOSSIL_SKULL_DISPLAY = platform.register(Registries.BLOCK_ENTITY_TYPE, "fossil_skull_display",
                () -> platform.createBlockEntityType(FossilSkullDisplayBlockEntity::new, ModBlocks.FOSSIL_SKULL_DISPLAY.get()));
        EXHIBIT_PLAQUE = platform.register(Registries.BLOCK_ENTITY_TYPE, "exhibit_plaque",
                () -> platform.createBlockEntityType(ExhibitPlaqueBlockEntity::new, ModBlocks.EXHIBIT_PLAQUE.get()));
        UNDERWATER_FEEDER = platform.register(Registries.BLOCK_ENTITY_TYPE, "underwater_feeder",
                () -> platform.createBlockEntityType(UnderwaterFeederBlockEntity::new, ModBlocks.UNDERWATER_FEEDER.get()));
    }
}
