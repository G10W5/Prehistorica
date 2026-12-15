package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import com.prehistorica.Prehistorica;
import com.prehistorica.item.ElectricWireSpoolItem;
import com.prehistorica.item.FieldJournalItem;
import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import org.jetbrains.annotations.Nullable;

/**
 * Backup Fuel Generator for Prehistorica Park Power Grids.
 * Connects to Power Breakers, Poles, and Solar Generators via Electric Wire Spools.
 * Automatically enters STANDBY mode (0 fuel consumed!) whenever Solar or Redstone powers the grid,
 * and seamlessly fires up at night or during thunderstorms!
 */
public class CoalGeneratorBlock extends BaseEntityBlock {
    public static final MapCodec<CoalGeneratorBlock> CODEC = simpleCodec(CoalGeneratorBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<GeneratorStatus> STATUS = EnumProperty.create("status", GeneratorStatus.class);

    public enum GeneratorStatus implements StringRepresentable {
        OFF("off"),
        ACTIVE("active"),
        STANDBY("standby");

        private final String serialized;

        GeneratorStatus(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }
    }

    public CoalGeneratorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(STATUS, GeneratorStatus.OFF));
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
        builder.add(FACING, STATUS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(STATUS, GeneratorStatus.OFF);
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
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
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
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CoalGeneratorBlockEntity gen) {
                int removed = gen.disconnectAll();
                if (removed > 0) {
                    level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.1f);
                    player.sendOverlayMessage(Component.literal("Disconnected " + removed + " wire(s)"));
                } else {
                    player.sendOverlayMessage(Component.literal("No wires attached to Coal Generator."));
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.getItem() instanceof ElectricWireSpoolItem) {
            return InteractionResult.PASS;
        }

        if (CoalGeneratorBlockEntity.getGeneratorFuelTicks(stack) > 0) {
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CoalGeneratorBlockEntity gen) {
                int want = player.isShiftKeyDown() ? stack.getCount() : 1;
                int inserted = gen.insertFuel(stack, want);
                if (inserted > 0) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(inserted);
                    }
                    level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 1.25f);
                    if (level instanceof ServerLevel sl) {
                        ParkPowerGrid.recompute(sl, pos);
                    }
                    player.sendOverlayMessage(gen.statusMessage());
                } else {
                    player.sendOverlayMessage(Component.literal("Coal Generator fuel hopper is full!"));
                }
            }
            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CoalGeneratorBlockEntity gen) {
            player.sendOverlayMessage(gen.statusMessage());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATUS) == GeneratorStatus.ACTIVE && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.25,
                    pos.getY() + 1.05,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.25,
                    0.0, 0.04, 0.0);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoalGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.COAL_GENERATOR.get(), CoalGeneratorBlockEntity::serverTick);
    }
}
