package com.prehistorica.museum;

import com.mojang.serialization.MapCodec;

import com.prehistorica.entity.DinoEntity;
import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Waterlogged oceanarium bait hopper with 7 visual fill states, player-facing orientation,
 * rising bubble/glow particles when stocked underwater, and redstone comparator output.
 */
public class UnderwaterFeederBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<FeederContent> CONTENT = EnumProperty.create("content", FeederContent.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14.5, 15);

    public enum FeederContent implements StringRepresentable {
        EMPTY("empty"),
        PLANTS_LOW("plants_low"),
        PLANTS_FULL("plants_full"),
        MEAT_LOW("meat_low"),
        MEAT_FULL("meat_full"),
        MIXED_LOW("mixed_low"),
        MIXED_FULL("mixed_full");

        private final String serialized;

        FeederContent(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public UnderwaterFeederBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTENT, FeederContent.EMPTY)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONTENT, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean wl = context.getLevel().getFluidState(context.getClickedPos()).isSourceOfType(Fluids.WATER);
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(CONTENT, FeederContent.EMPTY)
                .setValue(WATERLOGGED, wl);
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
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction dir, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, dir, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction dir) {
        if (level.getBlockEntity(pos) instanceof UnderwaterFeederBlockEntity feeder) {
            return feeder.getComparatorSignal();
        }
        return 0;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(WATERLOGGED) || state.getValue(CONTENT) == FeederContent.EMPTY) {
            return;
        }
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.BUBBLE,
                    pos.getX() + 0.3 + random.nextDouble() * 0.4,
                    pos.getY() + 0.94,
                    pos.getZ() + 0.3 + random.nextDouble() * 0.4,
                    0.0, 0.08 + random.nextDouble() * 0.05, 0.0);
        }
        if (random.nextInt(8) == 0) {
            double sideOffset = random.nextBoolean() ? 0.14 : 0.86;
            boolean xAxis = random.nextBoolean();
            double gx = pos.getX() + (xAxis ? sideOffset : 0.25 + random.nextDouble() * 0.5);
            double gz = pos.getZ() + (xAxis ? 0.25 + random.nextDouble() * 0.5 : sideOffset);
            level.addParticle(ParticleTypes.GLOW, gx, pos.getY() + 0.72, gz, 0.0, 0.015, 0.0);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        boolean meat = DinoEntity.isMeatFood(stack);
        boolean plant = DinoEntity.isPlantFood(stack);
        if (!meat && !plant) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level.getBlockEntity(pos) instanceof UnderwaterFeederBlockEntity feeder)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            int take = player.isShiftKeyDown() ? stack.getCount() : 1;
            int added = meat ? feeder.addMeat(take) : feeder.addPlants(take);
            if (added > 0) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(added);
                }
                if (state.getValue(WATERLOGGED)) {
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_FISH, SoundSource.BLOCKS, 0.65f, 1.05f);
                } else {
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7f, 1.0f);
                }
                player.sendOverlayMessage(feeder.statusMessage().copy().withStyle(ChatFormatting.AQUA));
            } else {
                player.sendOverlayMessage(Component.translatable("message.prehistorica.underwater_feeder.full")
                        .withStyle(ChatFormatting.YELLOW));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof UnderwaterFeederBlockEntity feeder && !level.isClientSide()) {
            player.sendOverlayMessage(feeder.statusMessage().copy().withStyle(ChatFormatting.AQUA));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new UnderwaterFeederBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.UNDERWATER_FEEDER.get(), UnderwaterFeederBlockEntity::serverTick);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }
}
