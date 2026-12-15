package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import com.prehistorica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 3D industrial steel & glowing prehistoric amber enclosure lamp (light level 15).
 * Automatically snaps into a pole-mounted floodlight bracket when placed atop an Electric Fence Pole.
 */
public class AmberLanternBlock extends Block {
    public static final MapCodec<AmberLanternBlock> CODEC = simpleCodec(AmberLanternBlock::new);
    public static final BooleanProperty ON_POLE = BooleanProperty.create("on_pole");
    private static final VoxelShape SHAPE = Block.box(3.5, 0.0, 3.5, 12.5, 16.0, 12.5);
    private static final VoxelShape SHAPE_POLE = Block.box(3.0, 0.0, 3.0, 13.0, 14.0, 13.0);

    public AmberLanternBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ON_POLE, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ON_POLE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos below = context.getClickedPos().below();
        boolean onPole = context.getLevel().getBlockState(below).is(ModBlocks.ELECTRIC_FENCE_POLE.get());
        return this.defaultBlockState().setValue(ON_POLE, onPole);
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
        if (direction == Direction.DOWN) {
            return state.setValue(ON_POLE, neighborState.is(ModBlocks.ELECTRIC_FENCE_POLE.get()));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(ON_POLE) ? SHAPE_POLE : SHAPE;
    }
}
