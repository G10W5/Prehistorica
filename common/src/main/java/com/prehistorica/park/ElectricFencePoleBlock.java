package com.prehistorica.park;

import com.mojang.serialization.MapCodec;

import com.prehistorica.Prehistorica;
import com.prehistorica.item.ElectricWireSpoolItem;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModBlocks;
import com.prehistorica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Slim industrial Electric Fence Pole:
 *   - Places 3 blocks tall automatically (BASE, MIDDLE, TOP)
 *   - Right-click with another Electric Fence Pole to extend taller (up to 6 blocks high!)
 *   - Automatically merges into a zero-gap Gate-Fence Connector when adjacent to a Park Security Gate
 *   - Right-click TOP with Amber Enclosure Lamp to mount a pole-top enclosure floodlight
 *   - Connect poles (including diagonals & slopes) with the Electric Wire Spool
 */
public class ElectricFencePoleBlock extends BaseEntityBlock {
    public static final int DEFAULT_HEIGHT = 3;
    public static final int MAX_HEIGHT = 6;

    public static final EnumProperty<PolePart> PART = EnumProperty.create("part", PolePart.class);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<GateAxis> GATE_AXIS = EnumProperty.create("gate_axis", GateAxis.class);

    private static final VoxelShape SHAPE_SHAFT = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
    private static final VoxelShape SHAPE_BASE = Shapes.or(
            Block.box(4.5, 0.0, 4.5, 11.5, 2.0, 11.5),
            SHAPE_SHAFT
    );
    private static final VoxelShape SHAPE_GATE_EW = Shapes.or(
            Block.box(0.0, 0.0, 6.5, 16.0, 16.0, 9.5),
            Block.box(5.5, 0.0, 5.5, 10.5, 16.0, 10.5)
    );
    private static final VoxelShape SHAPE_GATE_NS = Shapes.or(
            Block.box(6.5, 0.0, 0.0, 9.5, 16.0, 16.0),
            Block.box(5.5, 0.0, 5.5, 10.5, 16.0, 10.5)
    );

    public enum PolePart implements StringRepresentable {
        BASE("base"),
        MIDDLE("middle"),
        TOP("top");

        private final String serialized;

        PolePart(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public enum GateAxis implements StringRepresentable {
        NONE("none"),
        EW("ew"),
        NS("ns");

        private final String serialized;

        GateAxis(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public ElectricFencePoleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(PART, PolePart.BASE)
                .setValue(POWERED, false)
                .setValue(GATE_AXIS, GateAxis.NONE));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        GateAxis gateAxis = state.getValue(GATE_AXIS);
        if (gateAxis == GateAxis.EW) {
            return SHAPE_GATE_EW;
        }
        if (gateAxis == GateAxis.NS) {
            return SHAPE_GATE_NS;
        }
        return state.getValue(PART) == PolePart.BASE ? SHAPE_BASE : SHAPE_SHAFT;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, POWERED, GATE_AXIS);
    }

    /** Walks down any pole segment to find its BASE block position. */
    public static BlockPos findBasePos(LevelReader level, BlockPos pos) {
        BlockPos cur = pos;
        for (int i = 0; i < MAX_HEIGHT; i++) {
            BlockState st = level.getBlockState(cur);
            if (!(st.getBlock() instanceof ElectricFencePoleBlock)) {
                return pos;
            }
            if (st.getValue(PART) == PolePart.BASE) {
                return cur;
            }
            cur = cur.below();
        }
        return pos;
    }

    /** Counts total blocks belonging to this pole starting from its BASE. */
    public static int measurePoleHeight(LevelReader level, BlockPos basePos) {
        int h = 0;
        for (int i = 0; i < MAX_HEIGHT; i++) {
            BlockState st = level.getBlockState(basePos.above(i));
            if (!(st.getBlock() instanceof ElectricFencePoleBlock)) {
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

    public static GateAxis detectGateAxis(LevelReader level, BlockPos basePos, int height) {
        return detectGateAxisIgnoring(level, basePos, height, null);
    }

    private static GateAxis detectGateAxisIgnoring(LevelReader level, BlockPos basePos, int height, @Nullable BlockPos ignoredGateBase) {
        for (int i = 0; i < height; i++) {
            BlockPos seg = basePos.above(i);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos adj = seg.relative(side);
                if (ignoredGateBase != null
                        && adj.getX() == ignoredGateBase.getX()
                        && adj.getZ() == ignoredGateBase.getZ()
                        && adj.getY() >= ignoredGateBase.getY()
                        && adj.getY() < ignoredGateBase.getY() + 3) {
                    continue;
                }
                BlockState neighbor = level.getBlockState(adj);
                if (neighbor.getBlock() instanceof ParkSecurityGateBlock) {
                    Direction gateFacing = neighbor.getValue(ParkSecurityGateBlock.FACING);
                    if (side.getAxis() != gateFacing.getAxis()) {
                        return (gateFacing == Direction.NORTH || gateFacing == Direction.SOUTH)
                                ? GateAxis.EW
                                : GateAxis.NS;
                    }
                }
            }
        }
        return GateAxis.NONE;
    }

    public static void syncGateAxis(Level level, BlockPos basePos) {
        syncGateAxis(level, basePos, null);
    }

    public static void syncGateAxis(Level level, BlockPos basePos, @Nullable BlockPos ignoredGateBase) {
        if (level == null || level.isClientSide()) {
            return;
        }
        if (!(level.getBlockState(basePos).getBlock() instanceof ElectricFencePoleBlock)) {
            return;
        }
        int height = measurePoleHeight(level, basePos);
        GateAxis desired = detectGateAxisIgnoring(level, basePos, height, ignoredGateBase);
        for (int i = 0; i < height; i++) {
            BlockPos p = basePos.above(i);
            BlockState st = level.getBlockState(p);
            if (st.getBlock() instanceof ElectricFencePoleBlock && st.getValue(GATE_AXIS) != desired) {
                level.setBlock(p, st.setValue(GATE_AXIS, desired), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    public static void syncAdjacentPoles(Level level, BlockPos gateBasePos, boolean removingGate) {
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockPos ignored = removingGate ? gateBasePos : null;
        for (int i = 0; i < 3; i++) {
            BlockPos gateSeg = gateBasePos.above(i);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos adj = gateSeg.relative(side);
                if (level.getBlockState(adj).getBlock() instanceof ElectricFencePoleBlock) {
                    syncGateAxis(level, findBasePos(level, adj), ignored);
                }
            }
        }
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
        GateAxis gateAxis = detectGateAxis(level, pos, DEFAULT_HEIGHT);
        return this.defaultBlockState()
                .setValue(PART, PolePart.BASE)
                .setValue(POWERED, false)
                .setValue(GATE_AXIS, gateAxis);
    }

    protected BlockState segmentState(BlockState referenceState, PolePart part, boolean powered) {
        return referenceState.setValue(PART, part).setValue(POWERED, powered);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && state.getValue(PART) == PolePart.BASE) {
            level.setBlock(pos.above(1), segmentState(state, PolePart.MIDDLE, false), Block.UPDATE_ALL);
            level.setBlock(pos.above(2), segmentState(state, PolePart.TOP, false), Block.UPDATE_ALL);
            syncGateAxis(level, pos);
            if (level.getBlockEntity(pos) instanceof ElectricFencePoleBlockEntity pole) {
                pole.setPoleHeight(DEFAULT_HEIGHT);
                if (level instanceof ServerLevel sl) {
                    ParkPowerGrid.recompute(sl, pos);
                }
            }
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos basePos = findBasePos(level, pos);
            syncGateAxis(serverLevel, basePos);
            ParkPowerGrid.recompute(serverLevel, basePos);
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            GateAxis axis = state.getValue(GATE_AXIS);
            if (axis == GateAxis.EW) {
                return state.setValue(GATE_AXIS, GateAxis.NS);
            } else if (axis == GateAxis.NS) {
                return state.setValue(GATE_AXIS, GateAxis.EW);
            }
        }
        return state;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state;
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
            if (level.getBlockEntity(basePos) instanceof ElectricFencePoleBlockEntity baseBe) {
                baseBe.disconnectAll();
            }
            boolean creative = player.isCreative();
            PolePart brokenPart = state.getValue(PART);
            int extra = Math.max(0, height - DEFAULT_HEIGHT);

            // Clear all other pole segments cleanly without triggering neighbor shape drops in Creative
            for (int i = 0; i < height; i++) {
                BlockPos segPos = basePos.above(i);
                if (!segPos.equals(pos) && level.getBlockState(segPos).is(this)) {
                    level.setBlock(segPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                }
            }

            BlockPos aboveTop = basePos.above(height);
            BlockState topNeighbor = level.getBlockState(aboveTop);
            if (topNeighbor.getBlock() instanceof AmberLanternBlock
                    && topNeighbor.getValue(AmberLanternBlock.MOUNT) == AmberLanternBlock.LampMount.POLE) {
                level.setBlock(aboveTop, topNeighbor.setValue(AmberLanternBlock.MOUNT, AmberLanternBlock.LampMount.FLOOR), Block.UPDATE_CLIENTS);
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

        // Extend pole height taller by right-clicking with another matching pole!
        if (stack.is(this.asItem())) {
            BlockPos basePos = findBasePos(level, pos);
            int height = measurePoleHeight(level, basePos);
            if (height >= MAX_HEIGHT) {
                if (!level.isClientSide()) {
                    player.sendOverlayMessage(Component.literal("Max pole height reached (" + MAX_HEIGHT + " blocks)"));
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
                boolean powered = state.getValue(POWERED);
                level.setBlock(oldTop, segmentState(state, PolePart.MIDDLE, powered), Block.UPDATE_ALL);
                level.setBlock(newTop, segmentState(state, PolePart.TOP, powered), Block.UPDATE_ALL);
                syncGateAxis(level, basePos);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (level.getBlockEntity(basePos) instanceof ElectricFencePoleBlockEntity baseBe) {
                    baseBe.setPoleHeight(height + 1);
                    if (level instanceof ServerLevel sl) {
                        ParkPowerGrid.recompute(sl, basePos);
                    }
                }
                level.playSound(null, newTop, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.9f, 1.1f);
                player.sendOverlayMessage(Component.literal("Pole extended to " + (height + 1) + " blocks tall"));
            }
            return InteractionResult.SUCCESS;
        }

        // Mount Amber Enclosure Lamp neatly onto the top of the pole!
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
                    level.playSound(null, lampPos, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
                return InteractionResult.SUCCESS;
            }
        }

        // Shears cleanly disconnect all attached wires on this pole
        if (stack.is(Items.SHEARS)) {
            if (!level.isClientSide()) {
                BlockPos basePos = findBasePos(level, pos);
                if (level.getBlockEntity(basePos) instanceof ElectricFencePoleBlockEntity baseBe) {
                    int removed = baseBe.disconnectAll();
                    if (removed > 0) {
                        level.playSound(null, basePos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.1f);
                        player.sendOverlayMessage(Component.literal("Disconnected " + removed + " wire(s)"));
                    } else {
                        player.sendOverlayMessage(Component.literal("No wires attached to this pole."));
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.getItem() instanceof ElectricWireSpoolItem) {
            return InteractionResult.PASS; // Handled directly by ElectricWireSpoolItem.useOn!
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == PolePart.BASE ? new ElectricFencePoleBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || state.getValue(PART) != PolePart.BASE) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.ELECTRIC_FENCE_POLE.get(), ElectricFencePoleBlockEntity::serverTick);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }
}
