package com.prehistorica.registry;

import com.prehistorica.machine.BioSplicerBlockEntity;
import com.prehistorica.machine.BotanicalCultivatorBlockEntity;
import com.prehistorica.machine.FeedingTroughBlockEntity;
import com.prehistorica.machine.FossilBenchBlockEntity;
import com.prehistorica.machine.GeneticLabBlockEntity;
import com.prehistorica.machine.IncubatorBlockEntity;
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
    }
}
