package com.prehistorica.machine;

import com.mojang.serialization.MapCodec;
import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 2-block-wide bed-style Feeding Trough (with safe backward-compatible SINGLE support for legacy v1.0.0 worlds).
 * The LEFT block (or legacy SINGLE) owns the FeedingTroughBlockEntity; the RIGHT block seamlessly extends it
 * in the direction of facing.getClockWise() and mirrors content state & interactions to the master block.
 */
public class FeedingTroughBlock extends BaseEntityBlock {
    public static final MapCodec<FeedingTroughBlock> CODEC = simpleCodec(FeedingTroughBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<TroughContent> CONTENT = EnumProperty.create("content", TroughContent.class);
    public static final EnumProperty<TroughPart> PART = EnumProperty.create("part", TroughPart.class);

    private static final VoxelShape SHAPE_SINGLE_NS = Block.box(0.5, 0.0, 2.0, 15.5, 11.0, 14.0);
    private static final VoxelShape SHAPE_SINGLE_EW = Block.box(2.0, 0.0, 0.5, 14.0, 11.0, 15.5);

    private static final VoxelShape SHAPE_LEFT_N = Block.box(0.5, 0.0, 2.0, 16.0, 11.0, 14.0);
    private static final VoxelShape SHAPE_LEFT_E = Block.box(2.0, 0.0, 0.5, 14.0, 11.0, 16.0);
    private static final VoxelShape SHAPE_LEFT_S = Block.box(0.0, 0.0, 2.0, 15.5, 11.0, 14.0);
    private static final VoxelShape SHAPE_LEFT_W = Block.box(2.0, 0.0, 0.0, 14.0, 11.0, 15.5);

    private static final VoxelShape SHAPE_RIGHT_N = Block.box(0.0, 0.0, 2.0, 15.5, 11.0, 14.0);
    private static final VoxelShape SHAPE_RIGHT_E = Block.box(2.0, 0.0, 0.0, 14.0, 11.0, 15.5);
    private static final VoxelShape SHAPE_RIGHT_S = Block.box(0.5, 0.0, 2.0, 16.0, 11.0, 14.0);
    private static final VoxelShape SHAPE_RIGHT_W = Block.box(2.0, 0.0, 0.5, 14.0, 11.0, 16.0);

    public enum TroughPart implements StringRepresentable {
        SINGLE("single"),
        LEFT("left"),
        RIGHT("right");

        private final String serialized;

        TroughPart(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public enum TroughContent implements StringRepresentable {
        EMPTY("empty"),
        PLANTS_LOW("plants_low"),
        PLANTS_FULL("plants_full"),
        MEAT_LOW("meat_low"),
        MEAT_FULL("meat_full"),
        MIXED_LOW("mixed_low"),
        MIXED_FULL("mixed_full");

        private final String serialized;

        TroughContent(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public FeedingTroughBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTENT, TroughContent.EMPTY)
                .setValue(PART, TroughPart.LEFT));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    public static Direction partnerDirection(Direction facing, TroughPart part) {
        if (part == TroughPart.LEFT) {
            return facing.getClockWise();
        }
        if (part == TroughPart.RIGHT) {
            return facing.getCounterClockWise();
        }
        return null;
    }

    public static BlockPos masterPos(BlockPos pos, BlockState state) {
        if (state.getValue(PART) == TroughPart.RIGHT) {
            return pos.relative(state.getValue(FACING).getCounterClockWise());
        }
        return pos;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction dir = state.getValue(FACING);
        TroughPart part = state.getValue(PART);
        if (part == TroughPart.SINGLE) {
            return (dir == Direction.EAST || dir == Direction.WEST) ? SHAPE_SINGLE_EW : SHAPE_SINGLE_NS;
        }
        if (part == TroughPart.LEFT) {
            return switch (dir) {
                case EAST -> SHAPE_LEFT_E;
                case SOUTH -> SHAPE_LEFT_S;
                case WEST -> SHAPE_LEFT_W;
                default -> SHAPE_LEFT_N;
            };
        }
        return switch (dir) {
            case EAST -> SHAPE_RIGHT_E;
            case SOUTH -> SHAPE_RIGHT_S;
            case WEST -> SHAPE_RIGHT_W;
            default -> SHAPE_RIGHT_N;
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos leftPos = context.getClickedPos();
        BlockPos rightPos = leftPos.relative(facing.getClockWise());
        Level level = context.getLevel();
        if (!level.getBlockState(rightPos).canBeReplaced(context) || !level.getWorldBorder().isWithinBounds(rightPos)) {
            return null;
        }
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(CONTENT, TroughContent.EMPTY)
                .setValue(PART, TroughPart.LEFT);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && state.getValue(PART) == TroughPart.LEFT) {
            BlockPos rightPos = pos.relative(state.getValue(FACING).getClockWise());
            level.setBlock(rightPos, state.setValue(PART, TroughPart.RIGHT), Block.UPDATE_ALL);
            level.updateNeighborsAt(pos, Blocks.AIR);
            state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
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
        TroughPart part = state.getValue(PART);
        Direction partnerDir = partnerDirection(state.getValue(FACING), part);
        if (partnerDir != null && direction == partnerDir) {
            if (!neighborState.is(this)
                    || neighborState.getValue(FACING) != state.getValue(FACING)
                    || neighborState.getValue(PART) == part
                    || neighborState.getValue(PART) == TroughPart.SINGLE) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player.isCreative()) {
            TroughPart part = state.getValue(PART);
            if (part == TroughPart.RIGHT) {
                BlockPos leftPos = pos.relative(state.getValue(FACING).getCounterClockWise());
                BlockState leftState = level.getBlockState(leftPos);
                if (leftState.is(this) && leftState.getValue(PART) == TroughPart.LEFT) {
                    level.setBlock(leftPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                    level.levelEvent(player, 2001, leftPos, Block.getId(leftState));
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONTENT, PART);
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

        boolean isPlant = DinoEntity.isPlantFood(stack);
        boolean isMeat = DinoEntity.isMeatFood(stack);
        if (isPlant || isMeat) {
            BlockPos master = masterPos(pos, state);
            if (!level.isClientSide() && level.getBlockEntity(master) instanceof FeedingTroughBlockEntity trough) {
                int toDeposit = player.isShiftKeyDown() ? stack.getCount() : 1;
                int added = isPlant ? trough.addPlants(toDeposit) : trough.addMeat(toDeposit);
                if (added > 0) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(added);
                    }
                    level.playSound(null, pos, SoundEvents.COMPOSTER_FILL_SUCCESS, SoundSource.BLOCKS, 0.9f, 1.05f);
                    player.sendOverlayMessage(trough.statusMessage());
                } else {
                    level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.6f, 0.8f);
                    player.sendOverlayMessage(Component.literal("Feeding Trough is full for that food type! (" + trough.statusSummary() + ")"));
                }
            }
            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos master = masterPos(pos, state);
        if (!level.isClientSide() && level.getBlockEntity(master) instanceof FeedingTroughBlockEntity trough) {
            player.sendOverlayMessage(trough.statusMessage());
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == TroughPart.RIGHT ? null : new FeedingTroughBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || state.getValue(PART) == TroughPart.RIGHT) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.FEEDING_TROUGH.get(), FeedingTroughBlockEntity::serverTick);
    }
}
