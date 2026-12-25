package com.prehistorica.museum;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Waterloggable steel-and-glass viewing railing with auto-connecting rails and 1.5-block anti-jump collision.
 */
public class ViewingRailingBlock extends CrossCollisionBlock {
    public ViewingRailingBlock(Properties properties) {
        super(4.0F, 16.0F, 2.0F, 16.0F, 24.0F, properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, WATERLOGGED);
    }

    private boolean attachesTo(BlockGetter level, BlockPos neighborPos, Direction fromNeighbor) {
        BlockState state = level.getBlockState(neighborPos);
        if (state.getBlock() instanceof ViewingRailingBlock) {
            return true;
        }
        return state.isFaceSturdy(level, neighborPos, fromNeighbor)
                || state.is(BlockTags.FENCES)
                || state.is(BlockTags.WALLS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean wl = level.getFluidState(pos).isSourceOfType(Fluids.WATER);
        return this.defaultBlockState()
                .setValue(NORTH, attachesTo(level, pos.north(), Direction.SOUTH))
                .setValue(EAST, attachesTo(level, pos.east(), Direction.WEST))
                .setValue(SOUTH, attachesTo(level, pos.south(), Direction.NORTH))
                .setValue(WEST, attachesTo(level, pos.west(), Direction.EAST))
                .setValue(WATERLOGGED, wl);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(PROPERTY_BY_DIRECTION.get(direction),
                    attachesTo(level, neighborPos, direction.getOpposite()));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected MapCodec<? extends CrossCollisionBlock> codec() {
        return MapCodec.unit(this);
    }
}
