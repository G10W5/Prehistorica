package com.prehistorica.flora;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Prehistoric Horsetail (Equisetum) — behaves exactly like Sugar Cane!
 * Plant on Grass, Dirt, Sand, Mud, Moss, or Clay next to water (never inside water),
 * and it grows naturally up to 4 blocks tall along riverbanks & enclosure ponds.
 */
public class PrehistoricHorsetailBlock extends Block implements BonemealableBlock {
    public static final MapCodec<PrehistoricHorsetailBlock> CODEC = simpleCodec(PrehistoricHorsetailBlock::new);
    public static final int MAX_HEIGHT = 4;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public PrehistoricHorsetailBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        // Never allow placing inside water so it doesn't instantly break!
        if (!level.getFluidState(pos).isEmpty()) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (belowState.is(this)) {
            return true;
        }
        if (belowState.is(BlockTags.SUPPORTS_SUGAR_CANE)
                || belowState.is(BlockTags.DIRT)
                || belowState.is(BlockTags.SAND)
                || belowState.is(Blocks.CLAY)
                || belowState.is(Blocks.MUD)) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos adj = belowPos.relative(dir);
                BlockState adjState = level.getBlockState(adj);
                FluidState adjFluid = level.getFluidState(adj);
                if (adjFluid.is(FluidTags.SUPPORTS_SUGAR_CANE_ADJACENTLY)
                        || adjFluid.is(FluidTags.WATER)
                        || adjState.is(BlockTags.SUPPORTS_SUGAR_CANE_ADJACENTLY)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (!state.canSurvive(level, pos)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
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
