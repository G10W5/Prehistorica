package com.prehistorica.park;

import com.mojang.serialization.MapCodec;

import com.prehistorica.Prehistorica;
import com.prehistorica.item.FieldJournalItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 3-Block-Tall Industrial Park Security Gate:
 *   - Automatically places 3 segments tall (LOWER, MIDDLE, TOP)
 *   - Auto-pairs into a 2-wide x 3-tall double dinosaur gate when placed beside another Security Gate
 *   - Right-click or Redstone toggles all 3 segments + paired gate leaf together cleanly
 */
public class ParkSecurityGateBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<GatePart> PART = EnumProperty.create("part", GatePart.class);
    public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    // Centered along the fence pole axis so gate leaves meet neighboring Electric Fence Poles cleanly
    private static final VoxelShape CLOSED_EW = Block.box(0.0, 0.0, 6.5, 16.0, 16.0, 9.5);
    private static final VoxelShape CLOSED_NS = Block.box(6.5, 0.0, 0.0, 9.5, 16.0, 16.0);
    private static final VoxelShape OPEN_WEST = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
    private static final VoxelShape OPEN_EAST = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape OPEN_NORTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
    private static final VoxelShape OPEN_SOUTH = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);

    public enum GatePart implements StringRepresentable {
        LOWER("lower"),
        MIDDLE("middle"),
        TOP("top");

        private final String serialized;

        GatePart(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public ParkSecurityGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, GatePart.LOWER)
                .setValue(HINGE, DoorHingeSide.LEFT)
                .setValue(OPEN, false)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, HINGE, OPEN, POWERED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean open = state.getValue(OPEN);
        DoorHingeSide hinge = state.getValue(HINGE);
        if (!open) {
            return (facing == Direction.NORTH || facing == Direction.SOUTH) ? CLOSED_EW : CLOSED_NS;
        }
        return switch (facing) {
            case NORTH -> hinge == DoorHingeSide.LEFT ? OPEN_WEST : OPEN_EAST;
            case SOUTH -> hinge == DoorHingeSide.LEFT ? OPEN_EAST : OPEN_WEST;
            case EAST -> hinge == DoorHingeSide.LEFT ? OPEN_NORTH : OPEN_SOUTH;
            case WEST -> hinge == DoorHingeSide.LEFT ? OPEN_SOUTH : OPEN_NORTH;
            default -> CLOSED_EW;
        };
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return switch (type) {
            case LAND, AIR -> state.getValue(OPEN);
            case WATER -> false;
        };
    }

    public static BlockPos findBasePos(LevelReader level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof ParkSecurityGateBlock)) {
            return pos;
        }
        return switch (st.getValue(PART)) {
            case LOWER -> pos;
            case MIDDLE -> pos.below(1);
            case TOP -> pos.below(2);
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (pos.getY() + 2 > level.getMaxY()) {
            return null;
        }
        for (int i = 0; i < 3; i++) {
            BlockPos check = pos.above(i);
            if (!level.getBlockState(check).canBeReplaced(context) || !level.getWorldBorder().isWithinBounds(check)) {
                return null;
            }
        }

        Direction facing = context.getHorizontalDirection();
        Direction leftDir = facing.getCounterClockWise();
        Direction rightDir = facing.getClockWise();
        BlockState leftNeighbor = level.getBlockState(pos.relative(leftDir));
        BlockState rightNeighbor = level.getBlockState(pos.relative(rightDir));

        DoorHingeSide hinge = computeNaturalHinge(context, facing);
        boolean open = false;

        if (leftNeighbor.is(this) && leftNeighbor.getValue(PART) == GatePart.LOWER
                && leftNeighbor.getValue(FACING) == facing && leftNeighbor.getValue(HINGE) == DoorHingeSide.LEFT) {
            hinge = DoorHingeSide.RIGHT;
            open = leftNeighbor.getValue(OPEN);
        } else if (rightNeighbor.is(this) && rightNeighbor.getValue(PART) == GatePart.LOWER
                && rightNeighbor.getValue(FACING) == facing && rightNeighbor.getValue(HINGE) == DoorHingeSide.RIGHT) {
            hinge = DoorHingeSide.LEFT;
            open = rightNeighbor.getValue(OPEN);
        }

        boolean powered = level.hasNeighborSignal(pos)
                || level.hasNeighborSignal(pos.above(1))
                || level.hasNeighborSignal(pos.above(2));
        if (powered) {
            open = true;
        }

        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(PART, GatePart.LOWER)
                .setValue(HINGE, hinge)
                .setValue(OPEN, open)
                .setValue(POWERED, powered);
    }

    private static DoorHingeSide computeNaturalHinge(BlockPlaceContext context, Direction facing) {
        Vec3 hit = context.getClickLocation();
        BlockPos pos = context.getClickedPos();
        double dx = hit.x - pos.getX();
        double dz = hit.z - pos.getZ();
        int stepX = facing.getCounterClockWise().getStepX();
        int stepZ = facing.getCounterClockWise().getStepZ();
        double leftDot = (dx - 0.5) * stepX + (dz - 0.5) * stepZ;
        return leftDot >= 0.0 ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && state.getValue(PART) == GatePart.LOWER) {
            level.setBlock(pos.above(1), state.setValue(PART, GatePart.MIDDLE), Block.UPDATE_ALL);
            level.setBlock(pos.above(2), state.setValue(PART, GatePart.TOP), Block.UPDATE_ALL);
            ElectricFencePoleBlock.syncAdjacentPoles(level, pos, false);
        }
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
        GatePart part = state.getValue(PART);
        if (direction.getAxis() == Direction.Axis.Y) {
            if (part == GatePart.LOWER && direction == Direction.UP && !neighborState.is(this)) {
                return Blocks.AIR.defaultBlockState();
            }
            if (part == GatePart.MIDDLE && (!neighborState.is(this) || (direction == Direction.UP && neighborState.getValue(PART) != GatePart.TOP) || (direction == Direction.DOWN && neighborState.getValue(PART) != GatePart.LOWER))) {
                return Blocks.AIR.defaultBlockState();
            }
            if (part == GatePart.TOP && direction == Direction.DOWN && !neighborState.is(this)) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos basePos = findBasePos(level, pos);
            GatePart broken = state.getValue(PART);
            boolean creative = player.isCreative();

            for (int i = 0; i < 3; i++) {
                BlockPos seg = basePos.above(i);
                if (!seg.equals(pos) && level.getBlockState(seg).is(this)) {
                    level.setBlock(seg, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
            ElectricFencePoleBlock.syncAdjacentPoles(level, basePos, true);
            if (!creative && broken != GatePart.LOWER) {
                Block.popResource(level, basePos, new ItemStack(this));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide()) {
            return;
        }
        BlockPos basePos = findBasePos(level, pos);
        BlockState baseState = level.getBlockState(basePos);
        if (!baseState.is(this)) {
            return;
        }
        boolean signal = level.hasNeighborSignal(basePos)
                || level.hasNeighborSignal(basePos.above(1))
                || level.hasNeighborSignal(basePos.above(2));
        if (signal != baseState.getValue(POWERED)) {
            setGateOpen(level, basePos, baseState, signal, signal, null, true);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isShiftKeyDown() && stack.getItem() instanceof FieldJournalItem) {
            if (level.isClientSide()) {
                FieldJournalItem.setOpenVisual(stack, true);
                player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
                Prehistorica.openFieldJournalForItemClient(hand, this.asItem());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos basePos = findBasePos(level, pos);
        BlockState baseState = level.getBlockState(basePos);
        if (!baseState.is(this)) {
            return InteractionResult.PASS;
        }
        boolean nextOpen = !baseState.getValue(OPEN);
        if (!level.isClientSide()) {
            setGateOpen(level, basePos, baseState, nextOpen, baseState.getValue(POWERED), player, true);
        }
        return InteractionResult.SUCCESS;
    }

    private void setGateOpen(Level level, BlockPos basePos, BlockState baseState, boolean open, boolean powered, @Nullable Player player, boolean syncPartner) {
        Direction facing = baseState.getValue(FACING);
        DoorHingeSide hinge = baseState.getValue(HINGE);

        for (int i = 0; i < 3; i++) {
            BlockPos seg = basePos.above(i);
            BlockState segState = level.getBlockState(seg);
            if (segState.is(this)) {
                level.setBlock(seg, segState.setValue(OPEN, open).setValue(POWERED, powered), Block.UPDATE_ALL);
            }
        }

        if (syncPartner) {
            Direction towardPartner = hinge == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
            BlockPos partnerBase = basePos.relative(towardPartner);
            BlockState partnerState = level.getBlockState(partnerBase);
            if (partnerState.is(this)
                    && partnerState.getValue(PART) == GatePart.LOWER
                    && partnerState.getValue(FACING) == facing
                    && partnerState.getValue(HINGE) != hinge) {
                setGateOpen(level, partnerBase, partnerState, open, partnerState.getValue(POWERED), null, false);
            }
        }

        level.playSound(null, basePos,
                open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE,
                SoundSource.BLOCKS, 0.9f, open ? 1.05f : 0.92f);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, basePos);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : state.rotate(mirror.getRotation(state.getValue(FACING))).cycle(HINGE);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return MapCodec.unit(this);
    }
}
