package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import com.prehistorica.Prehistorica;
import com.prehistorica.item.ElectricWireSpoolItem;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.park.AbstractPowerNodeBlockEntity.GridSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Slim Wall-Mounted High-Voltage Park Power Breaker Box:
 *   - Places only on sturdy vertical walls (4.5px slim cabinet profile!)
 *   - Acts as a wired distribution hub between Generators and Electric Fence Poles
 *   - Right-click to toggle grid power ON/OFF (puts connected Coal Generators into Standby)
 *   - Shift+Right-click (empty hand) inspects full live Grid & Hybrid Solar/Coal telemetry
 */
public class PowerBreakerBlock extends BaseEntityBlock {
    public static final MapCodec<PowerBreakerBlock> CODEC = simpleCodec(PowerBreakerBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;
    public static final EnumProperty<GridSource> POWER_SOURCE = EnumProperty.create("power_source", GridSource.class);

    private static final VoxelShape SHAPE_NORTH = Block.box(3.0, 1.5, 11.5, 13.0, 14.5, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(3.0, 1.5, 0.0, 13.0, 14.5, 4.5);
    private static final VoxelShape SHAPE_WEST = Block.box(11.5, 1.5, 3.0, 16.0, 14.5, 13.0);
    private static final VoxelShape SHAPE_EAST = Block.box(0.0, 1.5, 3.0, 4.5, 14.5, 13.0);

    public PowerBreakerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ENABLED, true)
                .setValue(POWER_SOURCE, GridSource.OFF));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ENABLED, POWER_SOURCE);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos behind = pos.relative(facing.getOpposite());
        return level.getBlockState(behind).isFaceSturdy(level, behind, facing);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        if (clicked.getAxis().isHorizontal()) {
            BlockState st = this.defaultBlockState().setValue(FACING, clicked).setValue(ENABLED, true).setValue(POWER_SOURCE, GridSource.OFF);
            if (canSurvive(st, level, pos)) {
                return st;
            }
        }
        for (Direction dir : context.getNearestLookingDirections()) {
            if (dir.getAxis().isHorizontal()) {
                Direction opp = dir.getOpposite();
                BlockState st = this.defaultBlockState().setValue(FACING, opp).setValue(ENABLED, true).setValue(POWER_SOURCE, GridSource.OFF);
                if (canSurvive(st, level, pos)) {
                    return st;
                }
            }
        }
        return null;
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
        if (direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (level instanceof ServerLevel sl) {
            boolean redstone = sl.hasNeighborSignal(pos);
            // Allow optional Redstone control if desired, while keeping manual switch intact on edge
            if (redstone && !state.getValue(ENABLED) && sl.getBlockEntity(pos) instanceof PowerBreakerBlockEntity br) {
                toggleBreaker(sl, pos, state, br, null);
            }
        }
    }

    private void toggleBreaker(ServerLevel level, BlockPos pos, BlockState state, PowerBreakerBlockEntity breaker, @Nullable Player player) {
        boolean next = !state.getValue(ENABLED);
        BlockState updated = state.setValue(ENABLED, next);
        if (!next) {
            updated = updated.setValue(POWER_SOURCE, GridSource.OFF);
        }
        level.setBlock(pos, updated, Block.UPDATE_ALL);
        List<BlockPos> neighbors = new ArrayList<>(breaker.getConnections());
        ParkPowerGrid.recompute(level, pos);
        for (BlockPos n : neighbors) {
            ParkPowerGrid.recompute(level, n);
        }
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1.0f, next ? 1.15f : 0.75f);
        if (next && breaker.isGridPowered()) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.08);
        }
        if (player != null) {
            player.sendOverlayMessage(Component.literal("Breaker " + (next ? "ON" : "OFF") + " — " + ParkPowerGrid.describeGrid(level, pos)));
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
        if (stack.is(Items.SHEARS)) {
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PowerBreakerBlockEntity br) {
                int removed = br.disconnectAll();
                if (removed > 0) {
                    level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.1f);
                    player.sendOverlayMessage(Component.literal("Disconnected " + removed + " wire(s)"));
                } else {
                    player.sendOverlayMessage(Component.literal("No wires attached to Power Breaker."));
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.getItem() instanceof ElectricWireSpoolItem) {
            return InteractionResult.PASS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel sl && level.getBlockEntity(pos) instanceof PowerBreakerBlockEntity br) {
            if (player.isShiftKeyDown()) {
                player.sendOverlayMessage(Component.literal(ParkPowerGrid.describeGrid(sl, pos)));
            } else {
                toggleBreaker(sl, pos, state, br, player);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PowerBreakerBlockEntity(pos, state);
    }
}
