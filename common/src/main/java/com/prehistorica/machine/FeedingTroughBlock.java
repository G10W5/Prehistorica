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
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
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

public class FeedingTroughBlock extends BaseEntityBlock {
    public static final MapCodec<FeedingTroughBlock> CODEC = simpleCodec(FeedingTroughBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<TroughContent> CONTENT = EnumProperty.create("content", TroughContent.class);

    private static final VoxelShape SHAPE_NS = Block.box(0.5, 0.0, 2.0, 15.5, 11.0, 14.0);
    private static final VoxelShape SHAPE_EW = Block.box(2.0, 0.0, 0.5, 14.0, 11.0, 15.5);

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
                .setValue(CONTENT, TroughContent.EMPTY));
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
        Direction dir = state.getValue(FACING);
        return (dir == Direction.EAST || dir == Direction.WEST) ? SHAPE_EW : SHAPE_NS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(CONTENT, TroughContent.EMPTY);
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
        builder.add(FACING, CONTENT);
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
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FeedingTroughBlockEntity trough) {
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
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FeedingTroughBlockEntity trough) {
            player.sendOverlayMessage(trough.statusMessage());
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FeedingTroughBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.FEEDING_TROUGH.get(), FeedingTroughBlockEntity::serverTick);
    }
}
