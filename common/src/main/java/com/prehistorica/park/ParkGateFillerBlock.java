package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Security Gate-to-Fence Filler Connector Pillar:
 *   - Bridges the gap between a Park Security Gate (z=6.5..9.5) and Electric Fence Wires with zero gap!
 *   - Extends ElectricFencePoleBlock so it supports full multi-strand Electric Wire Spool connections,
 *     vertical extension up to 6 blocks, and pole-top Amber Enclosure Lamps.
 *   - Automatically aligns its FACING axis with any adjacent ParkSecurityGateBlock on placement.
 */
public class ParkGateFillerBlock extends ElectricFencePoleBlock {
    public static final MapCodec<ParkGateFillerBlock> CODEC = simpleCodec(ParkGateFillerBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape SHAPE_EW = Shapes.or(
            Block.box(0.0, 0.0, 6.5, 16.0, 16.0, 9.5),
            Block.box(5.5, 0.0, 5.5, 10.5, 16.0, 10.5)
    );
    private static final VoxelShape SHAPE_NS = Shapes.or(
            Block.box(6.5, 0.0, 0.0, 9.5, 16.0, 16.0),
            Block.box(5.5, 0.0, 5.5, 10.5, 16.0, 10.5)
    );

    public ParkGateFillerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(PART, PolePart.BASE)
                .setValue(POWERED, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return (facing == Direction.NORTH || facing == Direction.SOUTH) ? SHAPE_EW : SHAPE_NS;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = super.getStateForPlacement(context);
        if (base == null) {
            return null;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getHorizontalDirection();

        // Auto-align to any adjacent ParkSecurityGateBlock so the steel bridge meets the gate stile seamlessly
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState neighbor = level.getBlockState(pos.relative(side));
            if (neighbor.getBlock() instanceof ParkSecurityGateBlock) {
                Direction gateFacing = neighbor.getValue(ParkSecurityGateBlock.FACING);
                if (side.getAxis() != gateFacing.getAxis()) {
                    facing = gateFacing;
                    break;
                }
            }
            if (neighbor.getBlock() instanceof ParkGateFillerBlock) {
                Direction fillerFacing = neighbor.getValue(FACING);
                if (side.getAxis() != fillerFacing.getAxis()) {
                    facing = fillerFacing;
                    break;
                }
            }
        }
        return base.setValue(FACING, facing);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
