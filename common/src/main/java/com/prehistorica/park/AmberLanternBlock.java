package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 3D industrial steel & glowing prehistoric amber enclosure lamp (light level 15).
 * Supports ground standing, snapping atop Electric/Relay Poles, or mounting cleanly onto vertical walls!
 */
public class AmberLanternBlock extends Block {
    public static final MapCodec<AmberLanternBlock> CODEC = simpleCodec(AmberLanternBlock::new);

    public enum LampMount implements StringRepresentable {
        FLOOR("floor"),
        POLE("pole"),
        WALL("wall");

        private final String serialized;

        LampMount(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public static final EnumProperty<LampMount> MOUNT = EnumProperty.create("mount", LampMount.class);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape SHAPE = Block.box(3.5, 0.0, 3.5, 12.5, 16.0, 12.5);
    private static final VoxelShape SHAPE_POLE = Block.box(3.0, 0.0, 3.0, 13.0, 14.0, 13.0);
    private static final VoxelShape SHAPE_WALL_NORTH = Block.box(4.0, 2.0, 5.0, 12.0, 14.5, 16.0);
    private static final VoxelShape SHAPE_WALL_SOUTH = Block.box(4.0, 2.0, 0.0, 12.0, 14.5, 11.0);
    private static final VoxelShape SHAPE_WALL_WEST = Block.box(5.0, 2.0, 4.0, 16.0, 14.5, 12.0);
    private static final VoxelShape SHAPE_WALL_EAST = Block.box(0.0, 2.0, 4.0, 11.0, 14.5, 12.0);

    public AmberLanternBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(MOUNT, LampMount.FLOOR)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOUNT, FACING);
    }

    private static boolean isPoleBlock(BlockState st) {
        Block block = st.getBlock();
        return block instanceof ElectricFencePoleBlock || block instanceof PowerRelayPoleBlock;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        if (clicked.getAxis().isHorizontal()) {
            BlockPos behind = pos.relative(clicked.getOpposite());
            if (level.getBlockState(behind).isFaceSturdy(level, behind, clicked)) {
                return this.defaultBlockState().setValue(MOUNT, LampMount.WALL).setValue(FACING, clicked);
            }
        }
        Direction facing = context.getHorizontalDirection().getOpposite();
        if (isPoleBlock(level.getBlockState(pos.below()))) {
            return this.defaultBlockState().setValue(MOUNT, LampMount.POLE).setValue(FACING, facing);
        }
        return this.defaultBlockState().setValue(MOUNT, LampMount.FLOOR).setValue(FACING, facing);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(MOUNT) == LampMount.WALL) {
            Direction facing = state.getValue(FACING);
            BlockPos behind = pos.relative(facing.getOpposite());
            return level.getBlockState(behind).isFaceSturdy(level, behind, facing);
        }
        return true;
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
        LampMount mount = state.getValue(MOUNT);
        if (mount == LampMount.WALL && direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (mount != LampMount.WALL && direction == Direction.DOWN) {
            return state.setValue(MOUNT, isPoleBlock(neighborState) ? LampMount.POLE : LampMount.FLOOR);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(MOUNT)) {
            case POLE -> SHAPE_POLE;
            case WALL -> switch (state.getValue(FACING)) {
                case SOUTH -> SHAPE_WALL_SOUTH;
                case WEST -> SHAPE_WALL_WEST;
                case EAST -> SHAPE_WALL_EAST;
                default -> SHAPE_WALL_NORTH;
            };
            case FLOOR -> SHAPE;
        };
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
