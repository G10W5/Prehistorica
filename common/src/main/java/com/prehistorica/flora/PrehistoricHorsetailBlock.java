package com.prehistorica.flora;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Prehistoric Horsetail (Equisetum) — stackable segmented Jurassic reed growing up to 4 blocks tall!
 */
public class PrehistoricHorsetailBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<PrehistoricHorsetailBlock> CODEC = simpleCodec(PrehistoricHorsetailBlock::new);
    public static final int MAX_HEIGHT = 4;
    private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

    public PrehistoricHorsetailBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(this)
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.SAND)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.MUD);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    private int stalkHeightBelow(BlockGetter level, BlockPos pos) {
        int h = 1;
        while (h < MAX_HEIGHT && level.getBlockState(pos.below(h)).is(this)) {
            h++;
        }
        return h;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.isEmptyBlock(pos.above()) && stalkHeightBelow(level, pos) < MAX_HEIGHT && random.nextInt(8) == 0) {
            level.setBlock(pos.above(), this.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        BlockPos top = pos;
        while (level.getBlockState(top.above()).is(this)) {
            top = top.above();
        }
        return level.getBlockState(top.above()).isAir() && stalkHeightBelow(level, top) < MAX_HEIGHT;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos top = pos;
        while (level.getBlockState(top.above()).is(this)) {
            top = top.above();
        }
        if (level.isEmptyBlock(top.above()) && stalkHeightBelow(level, top) < MAX_HEIGHT) {
            level.setBlock(top.above(), this.defaultBlockState(), Block.UPDATE_ALL);
        }
    }
}
