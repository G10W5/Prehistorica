package com.prehistorica.flora;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Two-block tall Dicksonia tree fern for multi-layered Jurassic fern understory.
 */
public class TallTreeFernBlock extends DoublePlantBlock implements BonemealableBlock {
    public static final MapCodec<TallTreeFernBlock> CODEC = simpleCodec(TallTreeFernBlock::new);

    public TallTreeFernBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends DoublePlantBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int placed = 0;
        for (int tries = 0; tries < 14 && placed < 2; tries++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (level.isEmptyBlock(target)
                    && level.isEmptyBlock(target.above())
                    && mayPlaceOn(level.getBlockState(target.below()), level, target.below())) {
                DoublePlantBlock.placeAt(level, this.defaultBlockState(), target, Block.UPDATE_ALL);
                placed++;
            }
        }
    }
}
