package com.prehistorica.flora;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Low walkable prehistoric groundcover moss carpet (Cooksonia) with tiny forked spore tips.
 */
public class PrehistoricCarpetBlock extends CarpetBlock implements BonemealableBlock {
    public static final MapCodec<PrehistoricCarpetBlock> CODEC = simpleCodec(PrehistoricCarpetBlock::new);

    public PrehistoricCarpetBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CarpetBlock> codec() {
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
        for (int tries = 0; tries < 14 && placed < 3; tries++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (level.isEmptyBlock(target) && state.canSurvive(level, target)) {
                level.setBlock(target, this.defaultBlockState(), Block.UPDATE_ALL);
                placed++;
            }
        }
    }
}
