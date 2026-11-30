package com.prehistorica.registry;

import com.prehistorica.Prehistorica;
import com.prehistorica.machine.BioSplicerBlock;
import com.prehistorica.machine.FeedingTroughBlock;
import com.prehistorica.machine.FossilBenchBlock;
import com.prehistorica.machine.GeneticLabBlock;
import com.prehistorica.machine.IncubatorBlock;
import com.prehistorica.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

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
    public static Supplier<Block> FEEDING_TROUGH;

    private ModBlocks() {
    }

    public static void register(Platform platform) {
        FOSSILIFEROUS_DIRT = registerBlock(platform, "fossiliferous_dirt", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.8f).sound(SoundType.GRAVEL));
        FOSSILIFEROUS_SAND = registerBlock(platform, "fossiliferous_sand", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8f).sound(SoundType.SAND));
        FOSSILIFEROUS_GRAVEL = registerBlock(platform, "fossiliferous_gravel", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.9f).sound(SoundType.GRAVEL));
        DEEPSLATE_FOSSIL_DEPOSIT = registerBlock(platform, "deepslate_fossil_deposit", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.0f, 6.0f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
        AMBER_ORE = registerBlock(platform, "amber_ore", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));
        AMBER_BLOCK = registerBlock(platform, "amber_block", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5f).sound(SoundType.GLASS));

        FOSSIL_BENCH = registerBlock(platform, "fossil_bench", FossilBenchBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion());
        GENETIC_LAB = registerBlock(platform, "genetic_lab", GeneticLabBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());
        BIO_SPLICER = registerBlock(platform, "bio_splicer", BioSplicerBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());
        INCUBATOR = registerBlock(platform, "incubator", IncubatorBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()
                        .lightLevel(state -> state.getValue(IncubatorBlock.LIT) ? 10 : 0));
        FEEDING_TROUGH = registerBlock(platform, "feeding_trough", FeedingTroughBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion());
    }

    private static Supplier<Block> registerBlock(Platform platform, String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Prehistorica.id(name));
        return platform.register(Registries.BLOCK, name, () -> factory.apply(props.setId(key)));
    }
}
