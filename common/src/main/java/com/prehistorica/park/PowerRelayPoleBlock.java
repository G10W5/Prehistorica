package com.prehistorica.park;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.prehistorica.Prehistorica;
import com.prehistorica.item.ElectricWireSpoolItem;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.park.ElectricFencePoleBlock.PolePart;
import com.prehistorica.registry.ModBlocks;
import com.prehistorica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Long-Range Utility Power Relay Pole (Wooden or Metal):
 *   - Places 4 blocks tall automatically (extendable up to 7 or 8 blocks!)
 *   - Routes feeder cables up to 24 blocks per span so one Generator hub can power a whole park!
 *   - Overhead relay wires do NOT glow/shock and let keepers & dinosaurs pass freely underneath.
 */
public class PowerRelayPoleBlock extends BaseEntityBlock {
    public static final MapCodec<PowerRelayPoleBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("max_height").forGetter(b -> b.maxHeight),
            Codec.BOOL.fieldOf("metal").forGetter(b -> b.metal),
            propertiesCodec()
    ).apply(instance, PowerRelayPoleBlock::new));

    public static final int DEFAULT_HEIGHT = 4;
    public static final int ABS_MAX_HEIGHT = 8;

    public static final EnumProperty<PolePart> PART = EnumProperty.create("part", PolePart.class);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape SHAPE_SHAFT = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
    private static final VoxelShape SHAPE_BASE = Shapes.or(
            Block.box(5.0, 0.0, 5.0, 11.0, 3.0, 11.0),
            SHAPE_SHAFT
    );
    private static final VoxelShape SHAPE_TOP_EW = Shapes.or(
            SHAPE_SHAFT,
            Block.box(0.5, 12.0, 6.5, 15.5, 15.5, 9.5)
    );
    private static final VoxelShape SHAPE_TOP_NS = Shapes.or(
            SHAPE_SHAFT,
            Block.box(6.5, 12.0, 0.5, 9.5, 15.5, 15.5)
    );

    private final int maxHeight;
    private final boolean metal;

    public PowerRelayPoleBlock(int maxHeight, boolean metal, Properties properties) {
        super(properties);
        this.maxHeight = maxHeight;
        this.metal = metal;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(PART, PolePart.BASE)
                .setValue(FACING, Direction.NORTH));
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        PolePart part = state.getValue(PART);
        if (part == PolePart.BASE) {
            return SHAPE_BASE;
        }
        if (part == PolePart.TOP) {
            Direction facing = state.getValue(FACING);
            return (facing == Direction.NORTH || facing == Direction.SOUTH) ? SHAPE_TOP_EW : SHAPE_TOP_NS;
        }
        return SHAPE_SHAFT;
    }

    public static BlockPos findBasePos(LevelReader level, BlockPos pos) {
        BlockPos cur = pos;
        for (int i = 0; i < ABS_MAX_HEIGHT; i++) {
            BlockState st = level.getBlockState(cur);
            if (!(st.getBlock() instanceof PowerRelayPoleBlock)) {
                return pos;
            }
            if (st.getValue(PART) == PolePart.BASE) {
                return cur;
            }
            cur = cur.below();
        }
        return pos;
    }

    public static int measurePoleHeight(LevelReader level, BlockPos basePos) {
        int h = 0;
        for (int i = 0; i < ABS_MAX_HEIGHT; i++) {
            BlockState st = level.getBlockState(basePos.above(i));
            if (!(st.getBlock() instanceof PowerRelayPoleBlock)) {
                break;
            }
            if (i > 0 && st.getValue(PART) == PolePart.BASE) {
                break;
            }
            h++;
            if (st.getValue(PART) == PolePart.TOP) {
                break;
            }
        }
        return Math.max(1, h);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (pos.getY() + DEFAULT_HEIGHT - 1 > level.getMaxY()) {
            return null;
        }
        for (int i = 0; i < DEFAULT_HEIGHT; i++) {
            BlockPos check = pos.above(i);
            if (!level.getBlockState(check).canBeReplaced(context) || !level.getWorldBorder().isWithinBounds(check)) {
                return null;
            }
        }
        return this.defaultBlockState()
                .setValue(PART, PolePart.BASE)
                .setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && state.getValue(PART) == PolePart.BASE) {
            Direction facing = state.getValue(FACING);
            for (int i = 1; i < DEFAULT_HEIGHT - 1; i++) {
                level.setBlock(pos.above(i), this.defaultBlockState().setValue(PART, PolePart.MIDDLE).setValue(FACING, facing), Block.UPDATE_ALL);
            }
            level.setBlock(pos.above(DEFAULT_HEIGHT - 1), this.defaultBlockState().setValue(PART, PolePart.TOP).setValue(FACING, facing), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof PowerRelayPoleBlockEntity relay) {
                relay.setPoleHeight(DEFAULT_HEIGHT);
                if (level instanceof ServerLevel sl) {
                    ParkPowerGrid.recompute(sl, pos);
                }
            }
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
        PolePart part = state.getValue(PART);
        if (direction == Direction.DOWN && part != PolePart.BASE) {
            if (!neighborState.is(this)) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        if (direction == Direction.UP && part != PolePart.TOP) {
            if (!neighborState.is(this) || neighborState.getValue(PART) == PolePart.BASE) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos basePos = findBasePos(level, pos);
            int height = measurePoleHeight(level, basePos);
            if (level.getBlockEntity(basePos) instanceof PowerRelayPoleBlockEntity baseBe) {
                baseBe.disconnectAll();
            }
            boolean creative = player.isCreative();
            PolePart brokenPart = state.getValue(PART);
            int extra = Math.max(0, height - DEFAULT_HEIGHT);

            for (int i = 0; i < height; i++) {
                BlockPos segPos = basePos.above(i);
                if (!segPos.equals(pos) && level.getBlockState(segPos).is(this)) {
                    level.setBlock(segPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }

            if (!creative) {
                int drops = (brokenPart == PolePart.BASE) ? extra : (1 + extra);
                if (drops > 0) {
                    Block.popResource(level, basePos, new ItemStack(this.asItem(), drops));
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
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

        if (stack.is(this.asItem())) {
            BlockPos basePos = findBasePos(level, pos);
            int height = measurePoleHeight(level, basePos);
            if (height >= maxHeight) {
                if (!level.isClientSide()) {
                    player.sendOverlayMessage(Component.literal("Max power pole height reached (" + maxHeight + " blocks)"));
                }
                return InteractionResult.SUCCESS;
            }
            BlockPos oldTop = basePos.above(height - 1);
            BlockPos newTop = oldTop.above();
            if (newTop.getY() > level.getMaxY() || !level.getBlockState(newTop).canBeReplaced()) {
                if (!level.isClientSide()) {
                    player.sendOverlayMessage(Component.literal("Space above pole is blocked!"));
                }
                return InteractionResult.SUCCESS;
            }
            if (!level.isClientSide()) {
                Direction facing = state.getValue(FACING);
                level.setBlock(oldTop, this.defaultBlockState().setValue(PART, PolePart.MIDDLE).setValue(FACING, facing), Block.UPDATE_ALL);
                level.setBlock(newTop, this.defaultBlockState().setValue(PART, PolePart.TOP).setValue(FACING, facing), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (level.getBlockEntity(basePos) instanceof PowerRelayPoleBlockEntity relay) {
                    relay.setPoleHeight(height + 1);
                    if (level instanceof ServerLevel sl) {
                        ParkPowerGrid.recompute(sl, basePos);
                    }
                }
                level.playSound(null, newTop, metal ? SoundEvents.METAL_PLACE : SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 1.1f);
                player.sendOverlayMessage(Component.literal("Power pole extended to " + (height + 1) + " blocks tall"));
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.is(ModItems.AMBER_LANTERN.get())) {
            BlockPos basePos = findBasePos(level, pos);
            int height = measurePoleHeight(level, basePos);
            BlockPos lampPos = basePos.above(height);
            if (lampPos.getY() <= level.getMaxY() && level.getBlockState(lampPos).canBeReplaced()) {
                if (!level.isClientSide()) {
                    BlockState lampState = ModBlocks.AMBER_LANTERN.get().defaultBlockState()
                            .setValue(AmberLanternBlock.MOUNT, AmberLanternBlock.LampMount.POLE);
                    level.setBlock(lampPos, lampState, Block.UPDATE_ALL);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    level.playSound(null, lampPos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
                return InteractionResult.SUCCESS;
            }
        }

        if (stack.is(Items.SHEARS)) {
            if (!level.isClientSide()) {
                BlockPos basePos = findBasePos(level, pos);
                if (level.getBlockEntity(basePos) instanceof PowerRelayPoleBlockEntity baseBe) {
                    int removed = baseBe.disconnectAll();
                    if (removed > 0) {
                        level.playSound(null, basePos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.1f);
                        player.sendOverlayMessage(Component.literal("Disconnected " + removed + " wire(s)"));
                    } else {
                        player.sendOverlayMessage(Component.literal("No wires attached to this power pole."));
                    }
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
        if (level instanceof ServerLevel serverLevel) {
            BlockPos basePos = findBasePos(level, pos);
            player.sendOverlayMessage(Component.literal(ParkPowerGrid.describeGrid(serverLevel, basePos)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == PolePart.BASE ? new PowerRelayPoleBlockEntity(pos, state) : null;
    }
}
