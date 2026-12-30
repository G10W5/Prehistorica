package com.prehistorica.registry;

import com.prehistorica.Prehistorica;
import com.prehistorica.flora.PrehistoricCarpetBlock;
import com.prehistorica.flora.PrehistoricHorsetailBlock;
import com.prehistorica.flora.PrehistoricLeavesBlock;
import com.prehistorica.flora.PrehistoricPlantBlock;
import com.prehistorica.flora.PrehistoricSaplingBlock;
import com.prehistorica.flora.PrehistoricWaterPlantBlock;
import com.prehistorica.flora.TallTreeFernBlock;
import com.prehistorica.machine.BioSplicerBlock;
import com.prehistorica.machine.BotanicalCultivatorBlock;
import com.prehistorica.machine.FeedingTroughBlock;
import com.prehistorica.machine.FossilBenchBlock;
import com.prehistorica.machine.GeneticLabBlock;
import com.prehistorica.machine.IncubatorBlock;
import com.prehistorica.museum.ConcreteParkPathBlock;
import com.prehistorica.museum.ExhibitPlaqueBlock;
import com.prehistorica.museum.FossilSkullDisplayBlock;
import com.prehistorica.museum.MuseumPedestalBlock;
import com.prehistorica.museum.ParkBenchBlock;
import com.prehistorica.museum.UnderwaterFeederBlock;
import com.prehistorica.museum.ViewingRailingBlock;
import com.prehistorica.park.AbstractPowerNodeBlockEntity;
import com.prehistorica.park.AmberLanternBlock;
import com.prehistorica.park.CoalGeneratorBlock;
import com.prehistorica.park.ElectricFenceBlock;
import com.prehistorica.park.ElectricFencePoleBlock;
import com.prehistorica.park.ParkSecurityGateBlock;
import com.prehistorica.park.ParkWarningSignBlock;
import com.prehistorica.park.PowerBreakerBlock;
import com.prehistorica.park.PowerRelayPoleBlock;
import com.prehistorica.park.ReinforcedGlassBlock;
import com.prehistorica.park.SolarGeneratorBlock;
import com.prehistorica.park.StrawNestBlock;
import com.prehistorica.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;
import java.util.function.Supplier;

public final class ModBlocks {
    public static Supplier<Block> FOSSILIFEROUS_DIRT;
    public static Supplier<Block> FOSSILIFEROUS_SAND;
    public static Supplier<Block> FOSSILIFEROUS_GRAVEL;
    public static Supplier<Block> DEEPSLATE_FOSSIL_DEPOSIT;
    public static Supplier<Block> AMBER_ORE;
    public static Supplier<Block> AMBER_BLOCK;

    public static Supplier<Block> FOSSIL_BENCH;
    public static Supplier<Block> GENETIC_LAB;
    public static Supplier<Block> BIO_SPLICER;
    public static Supplier<Block> INCUBATOR;
    public static Supplier<Block> BOTANICAL_CULTIVATOR;
    public static Supplier<Block> FEEDING_TROUGH;

    // Park Builder Kit (v0.9.0 + v1.1.0)
    public static Supplier<Block> ELECTRIC_FENCE; // Legacy hidden block
    public static Supplier<Block> ELECTRIC_FENCE_POLE;
    public static Supplier<Block> WOODEN_POWER_POLE;
    public static Supplier<Block> METAL_POWER_POLE;
    public static Supplier<Block> COAL_GENERATOR;
    public static Supplier<Block> SOLAR_GENERATOR;
    public static Supplier<Block> POWER_BREAKER;
    public static Supplier<Block> PARK_SECURITY_GATE;
    public static Supplier<Block> REINFORCED_GLASS;
    public static Supplier<Block> AMBER_LANTERN;
    public static Supplier<Block> STRAW_NEST;
    public static Supplier<Block> PARK_WARNING_SIGN;

    // Museum & Visitor Center Kit (v1.2.0)
    public static Supplier<Block> MUSEUM_PEDESTAL;
    public static Supplier<Block> FOSSIL_SKULL_DISPLAY;
    public static Supplier<Block> EXHIBIT_PLAQUE;
    public static Supplier<Block> VIEWING_RAILING;
    public static Supplier<Block> PARK_BENCH;
    public static Supplier<Block> CONCRETE_PARK_PATH;
    public static Supplier<Block> UNDERWATER_FEEDER;

    // Prehistoric Flora — Trees & Plants (v0.8.0 + v1.1.0)
    public static Supplier<Block> GINKGO_LOG;
    public static Supplier<Block> GINKGO_PLANKS;
    public static Supplier<Block> GINKGO_LEAVES;
    public static Supplier<Block> GINKGO_SAPLING;

    public static Supplier<Block> ARAUCARIA_LOG;
    public static Supplier<Block> ARAUCARIA_PLANKS;
    public static Supplier<Block> ARAUCARIA_LEAVES;
    public static Supplier<Block> ARAUCARIA_SAPLING;

    public static Supplier<Block> CYCAD_LOG;
    public static Supplier<Block> CYCAD_PLANKS;
    public static Supplier<Block> CYCAD_LEAVES;
    public static Supplier<Block> CYCAD_SAPLING;

    public static Supplier<Block> PREHISTORIC_FERN;
    public static Supplier<Block> HORSETAIL;
    public static Supplier<Block> CLUBMOSS;
    public static Supplier<Block> TALL_TREE_FERN;
    public static Supplier<Block> WILLIAMSONIA;
    public static Supplier<Block> ARCHAEFRUCTUS;
    public static Supplier<Block> ZAMITES;
    public static Supplier<Block> COOKSONIA_CARPET;

    private ModBlocks() {
    }

    public static void register(Platform platform) {
        FOSSILIFEROUS_DIRT = registerBlock(platform, "fossiliferous_dirt", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.8f).sound(BlockSoundSets.GRAVEL));
        FOSSILIFEROUS_SAND = registerBlock(platform, "fossiliferous_sand", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8f).sound(BlockSoundSets.SAND));
        FOSSILIFEROUS_GRAVEL = registerBlock(platform, "fossiliferous_gravel", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.9f).sound(BlockSoundSets.GRAVEL));
        DEEPSLATE_FOSSIL_DEPOSIT = registerBlock(platform, "deepslate_fossil_deposit", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.0f, 6.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.DEEPSLATE));
        AMBER_ORE = registerBlock(platform, "amber_ore", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0f, 3.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.STONE));
        AMBER_BLOCK = registerBlock(platform, "amber_block", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5f).sound(BlockSoundSets.GLASS));

        FOSSIL_BENCH = registerBlock(platform, "fossil_bench", FossilBenchBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(BlockSoundSets.WOOD).noOcclusion());
        GENETIC_LAB = registerBlock(platform, "genetic_lab", GeneticLabBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion());
        BIO_SPLICER = registerBlock(platform, "bio_splicer", BioSplicerBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion());
        INCUBATOR = registerBlock(platform, "incubator", IncubatorBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(IncubatorBlock.LIT) ? 10 : 0));
        BOTANICAL_CULTIVATOR = registerBlock(platform, "botanical_cultivator", BotanicalCultivatorBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.2f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(BotanicalCultivatorBlock.LIT) ? 11 : 0));
        FEEDING_TROUGH = registerBlock(platform, "feeding_trough", FeedingTroughBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(BlockSoundSets.WOOD).noOcclusion());

        // Park Builder Kit (v0.9.0 + v1.1.0)
        ELECTRIC_FENCE = registerBlock(platform, "electric_fence", ElectricFenceBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 12.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(ElectricFenceBlock.POWERED) ? 7 : 0));
        ELECTRIC_FENCE_POLE = registerBlock(platform, "electric_fence_pole", ElectricFencePoleBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.5f, 12.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(ElectricFencePoleBlock.POWERED) ? 9 : 0));
        WOODEN_POWER_POLE = registerBlock(platform, "wooden_power_pole", props -> new PowerRelayPoleBlock(7, false, props),
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f, 6.0f).sound(BlockSoundSets.WOOD).noOcclusion());
        METAL_POWER_POLE = registerBlock(platform, "metal_power_pole", props -> new PowerRelayPoleBlock(8, true, props),
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0f, 10.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion());
        COAL_GENERATOR = registerBlock(platform, "coal_generator", CoalGeneratorBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.5f, 10.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(CoalGeneratorBlock.STATUS) == CoalGeneratorBlock.GeneratorStatus.ACTIVE ? 11
                                : (state.getValue(CoalGeneratorBlock.STATUS) == CoalGeneratorBlock.GeneratorStatus.STANDBY ? 5 : 0)));
        SOLAR_GENERATOR = registerBlock(platform, "solar_generator", SolarGeneratorBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(3.5f, 8.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(SolarGeneratorBlock.ACTIVE) ? 6 : 0));
        POWER_BREAKER = registerBlock(platform, "power_breaker", PowerBreakerBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0f, 10.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(PowerBreakerBlock.POWER_SOURCE) != AbstractPowerNodeBlockEntity.GridSource.OFF ? 8 : 0));
        PARK_SECURITY_GATE = registerBlock(platform, "park_security_gate", ParkSecurityGateBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 12.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion());
        REINFORCED_GLASS = registerBlock(platform, "reinforced_glass", ReinforcedGlassBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(4.0f, 1200.0f).sound(BlockSoundSets.GLASS)
                        .noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
                        .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
        AMBER_LANTERN = registerBlock(platform, "amber_lantern", AmberLanternBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0f, 6.0f).sound(BlockSoundSets.LANTERN).noOcclusion()
                        .lightLevel(state -> 15));
        STRAW_NEST = registerBlock(platform, "straw_nest", StrawNestBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(BlockSoundSets.GRASS).noOcclusion());
        PARK_WARNING_SIGN = registerBlock(platform, "park_warning_sign", ParkWarningSignBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(2.5f, 6.0f).sound(BlockSoundSets.METAL).noOcclusion());

        // Museum & Visitor Center Kit (v1.2.0)
        MUSEUM_PEDESTAL = registerBlock(platform, "museum_pedestal", MuseumPedestalBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(3.0f, 6.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.POLISHED_DEEPSLATE).noOcclusion());
        FOSSIL_SKULL_DISPLAY = registerBlock(platform, "fossil_skull_display", FossilSkullDisplayBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2.5f, 6.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.BONE_BLOCK).noOcclusion());
        EXHIBIT_PLAQUE = registerBlock(platform, "exhibit_plaque", ExhibitPlaqueBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 6.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion());
        VIEWING_RAILING = registerBlock(platform, "viewing_railing", ViewingRailingBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f, 10.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
        PARK_BENCH = registerBlock(platform, "park_bench", ParkBenchBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f, 4.0f).sound(BlockSoundSets.WOOD).noOcclusion());
        CONCRETE_PARK_PATH = registerBlock(platform, "concrete_park_path", ConcreteParkPathBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 6.0f).requiresCorrectToolForDrops().sound(BlockSoundSets.STONE).noOcclusion().speedFactor(1.15f));
        UNDERWATER_FEEDER = registerBlock(platform, "underwater_feeder", UnderwaterFeederBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 8.0f)
                        .requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).noOcclusion()
                        .isRedstoneConductor((s, l, p) -> false)
                        .lightLevel(state -> state.getValue(UnderwaterFeederBlock.CONTENT) == UnderwaterFeederBlock.FeederContent.EMPTY ? 0 : 6));

        // Ginkgo Tree (Golden Jurassic fan leaves & honey timber)
        GINKGO_LOG = registerBlock(platform, "ginkgo_log", RotatedPillarBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
        GINKGO_PLANKS = registerBlock(platform, "ginkgo_planks", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
        GINKGO_LEAVES = registerBlock(platform, "ginkgo_leaves", PrehistoricLeavesBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS)
                        .noOcclusion().isValidSpawn((s, l, p, e) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false)
                        .ignitedByLava().pushReaction(PushReaction.POPPED));
        GINKGO_SAPLING = registerBlock(platform, "ginkgo_sapling", props -> new PrehistoricSaplingBlock("ginkgo", props),
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));

        // Araucaria / Monkey Puzzle Tree (Tall tiered Jurassic conifer & redwood planks)
        ARAUCARIA_LOG = registerBlock(platform, "araucaria_log", RotatedPillarBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(2.2f).sound(BlockSoundSets.WOOD).ignitedByLava());
        ARAUCARIA_PLANKS = registerBlock(platform, "araucaria_planks", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
        ARAUCARIA_LEAVES = registerBlock(platform, "araucaria_leaves", PrehistoricLeavesBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS)
                        .noOcclusion().isValidSpawn((s, l, p, e) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false)
                        .ignitedByLava().pushReaction(PushReaction.POPPED));
        ARAUCARIA_SAPLING = registerBlock(platform, "araucaria_sapling", props -> new PrehistoricSaplingBlock("araucaria", props),
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));

        // Cycad Palm (Armored tropical Mesozoic palm trunk & lush fronds)
        CYCAD_LOG = registerBlock(platform, "cycad_log", RotatedPillarBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
        CYCAD_PLANKS = registerBlock(platform, "cycad_planks", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
        CYCAD_LEAVES = registerBlock(platform, "cycad_leaves", PrehistoricLeavesBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS)
                        .noOcclusion().isValidSpawn((s, l, p, e) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false)
                        .ignitedByLava().pushReaction(PushReaction.POPPED));
        CYCAD_SAPLING = registerBlock(platform, "cycad_sapling", props -> new PrehistoricSaplingBlock("cycad", props),
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));

        // Prehistoric Ground & Aquatic Plants
        PREHISTORIC_FERN = registerBlock(platform, "prehistoric_fern", PrehistoricPlantBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
        HORSETAIL = registerBlock(platform, "horsetail", PrehistoricHorsetailBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
        CLUBMOSS = registerBlock(platform, "clubmoss", PrehistoricPlantBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.EMERALD).noCollision().instabreak().sound(BlockSoundSets.MOSS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
        TALL_TREE_FERN = registerBlock(platform, "tall_tree_fern", TallTreeFernBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
        WILLIAMSONIA = registerBlock(platform, "williamsonia", PrehistoricPlantBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
        ARCHAEFRUCTUS = registerBlock(platform, "archaefructus", PrehistoricWaterPlantBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).instabreak().sound(BlockSoundSets.LILY_PAD).noOcclusion().pushReaction(PushReaction.POPPED));
        ZAMITES = registerBlock(platform, "zamites", PrehistoricPlantBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
        COOKSONIA_CARPET = registerBlock(platform, "cooksonia_carpet", PrehistoricCarpetBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.EMERALD).noCollision().instabreak().sound(BlockSoundSets.MOSS_CARPET).pushReaction(PushReaction.POPPED));
    }

    private static Supplier<Block> registerBlock(Platform platform, String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Prehistorica.id(name));
        return platform.register(Registries.BLOCK, name, () -> factory.apply(props.setId(key)));
    }
}
