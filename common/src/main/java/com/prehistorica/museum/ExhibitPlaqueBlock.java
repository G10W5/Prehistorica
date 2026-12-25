package com.prehistorica.museum;

import com.mojang.serialization.MapCodec;

import com.prehistorica.advancement.PrehistoricaAdvancements;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ExhibitPlaqueBlock extends FaceAttachedHorizontalDirectionalBlock implements EntityBlock, SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape FLOOR_SHAPE = Block.box(2, 0, 2, 14, 15, 14);
    private static final VoxelShape WALL_NORTH = Block.box(1, 3, 14, 15, 13, 16);
    private static final VoxelShape WALL_SOUTH = Block.box(1, 3, 0, 15, 13, 2);
    private static final VoxelShape WALL_EAST = Block.box(0, 3, 1, 2, 13, 15);
    private static final VoxelShape WALL_WEST = Block.box(14, 3, 1, 16, 13, 15);

    public ExhibitPlaqueBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACE, AttachFace.FLOOR)
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACE, FACING, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null || state.getValue(FACE) == AttachFace.CEILING) {
            state = this.defaultBlockState()
                    .setValue(FACE, AttachFace.FLOOR)
                    .setValue(FACING, context.getHorizontalDirection().getOpposite());
            if (!state.canSurvive(context.getLevel(), context.getClickedPos())) {
                return null;
            }
        }
        boolean wl = context.getLevel().getFluidState(context.getClickedPos()).isSourceOfType(Fluids.WATER);
        return state.setValue(WATERLOGGED, wl);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(FACE) == AttachFace.CEILING) {
            return false;
        }
        return super.canSurvive(state, level, pos);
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
        if (state.getValue(FACE) == AttachFace.WALL) {
            return switch (state.getValue(FACING)) {
                case SOUTH -> WALL_SOUTH;
                case EAST -> WALL_EAST;
                case WEST -> WALL_WEST;
                default -> WALL_NORTH;
            };
        }
        return FLOOR_SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        String sid = MuseumSpeciesHelper.extractSpecies(stack);
        if (sid != null && level.getBlockEntity(pos) instanceof ExhibitPlaqueBlockEntity be) {
            if (!level.isClientSide()) {
                be.setSpeciesId(sid);
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6f, 1.2f);
                if (player instanceof ServerPlayer sp) {
                    PrehistoricaAdvancements.grant(sp, "museum_curator", "built_exhibit");
                }
                SpeciesDefinition def = SpeciesRegistry.byId(sid);
                String name = def != null ? def.displayName() : sid;
                player.sendOverlayMessage(Component.translatable("message.prehistorica.exhibit_plaque.set", name)
                        .withStyle(ChatFormatting.GOLD));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ExhibitPlaqueBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                String next = MuseumSpeciesHelper.nextSpecies(be.getSpeciesId());
                if (!next.isEmpty()) {
                    be.setSpeciesId(next);
                    level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.6f, 1.1f);
                    if (player instanceof ServerPlayer sp) {
                        PrehistoricaAdvancements.grant(sp, "museum_curator", "built_exhibit");
                    }
                    SpeciesDefinition def = SpeciesRegistry.byId(next);
                    String name = def != null ? def.displayName() : next;
                    player.sendOverlayMessage(Component.translatable("message.prehistorica.exhibit_plaque.set", name)
                            .withStyle(ChatFormatting.GOLD));
                }
                return InteractionResult.SUCCESS;
            }
            if (!be.hasSpecies()) {
                player.sendOverlayMessage(Component.translatable("message.prehistorica.exhibit_plaque.empty")
                        .withStyle(ChatFormatting.GRAY));
            } else {
                SpeciesDefinition def = SpeciesRegistry.byId(be.getSpeciesId());
                if (def != null) {
                    player.sendSystemMessage(Component.translatable(
                            "message.prehistorica.exhibit_plaque.detail",
                            Component.translatable("entity.prehistorica." + def.id()),
                            Component.translatable("diet.prehistorica." + def.diet().name().toLowerCase()),
                            Component.translatable("temperament.prehistorica." + def.temperament().name().toLowerCase()),
                            Component.translatable("locomotion.prehistorica." + def.locomotion().name().toLowerCase())
                    ).withStyle(ChatFormatting.GOLD));
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (level.getBlockEntity(pos) instanceof ExhibitPlaqueBlockEntity be && be.hasSpecies()) {
            stack.set(ModDataComponents.EXHIBIT_SPECIES.get(), be.getSpeciesId());
        }
        return stack;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExhibitPlaqueBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return MapCodec.unit(this);
    }
}
