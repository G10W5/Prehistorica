package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Industrial Jurassic Electric Park Fence:
 *   - Tall 1.5-block dino-proof collision wall that auto-connects N/S/E/W
 *   - Propagates Redstone power horizontally & vertically up to 15 blocks along connected fences!
 *   - Energized fences glow amber-cyan and repel non-sneaking mobs/dinosaurs with electric sparks & knockback
 *     (non-lethal so it never kills your prized dinosaurs!).
 */
public class ElectricFenceBlock extends CrossCollisionBlock {
    public static final MapCodec<ElectricFenceBlock> CODEC = simpleCodec(ElectricFenceBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 15);

    public ElectricFenceBlock(Properties properties) {
        super(2.5f, 2.5f, 16.0f, 16.0f, 24.0f, properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(WATERLOGGED, false)
                .setValue(POWERED, false)
                .setValue(CHARGE, 0));
    }

    @Override
    protected MapCodec<? extends CrossCollisionBlock> codec() {
        return CODEC;
    }

    public boolean connectsTo(BlockState state, boolean isSideSolid, Direction direction) {
        Block block = state.getBlock();
        return block instanceof ElectricFenceBlock
                || block instanceof ReinforcedGlassBlock
                || block instanceof IronBarsBlock
                || block instanceof ParkWarningSignBlock
                || (!isExceptionForConnection(state) && isSideSolid);
    }

    private int computeCharge(LevelReader level, BlockPos pos) {
        if (level instanceof Level l && l.hasNeighborSignal(pos)) {
            return 15;
        }
        int best = 0;
        for (Direction dir : Direction.values()) {
            BlockState adj = level.getBlockState(pos.relative(dir));
            if (adj.is(this)) {
                int c = adj.getValue(CHARGE) - 1;
                if (c > best) {
                    best = c;
                }
            }
        }
        return best;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState fluid = level.getFluidState(pos);
        int charge = computeCharge(level, pos);

        BlockPos n = pos.north();
        BlockPos e = pos.east();
        BlockPos s = pos.south();
        BlockPos w = pos.west();
        BlockState ns = level.getBlockState(n);
        BlockState es = level.getBlockState(e);
        BlockState ss = level.getBlockState(s);
        BlockState ws = level.getBlockState(w);

        return this.defaultBlockState()
                .setValue(NORTH, connectsTo(ns, ns.isFaceSturdy(level, n, Direction.SOUTH), Direction.SOUTH))
                .setValue(EAST, connectsTo(es, es.isFaceSturdy(level, e, Direction.WEST), Direction.WEST))
                .setValue(SOUTH, connectsTo(ss, ss.isFaceSturdy(level, s, Direction.NORTH), Direction.NORTH))
                .setValue(WEST, connectsTo(ws, ws.isFaceSturdy(level, w, Direction.EAST), Direction.EAST))
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER)
                .setValue(CHARGE, charge)
                .setValue(POWERED, charge > 0);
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
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        int newCharge = computeCharge(level, pos);
        if (newCharge != state.getValue(CHARGE)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(
                    PROPERTY_BY_DIRECTION.get(direction),
                    connectsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, direction.getOpposite()), direction.getOpposite())
            );
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide()) {
            int newCharge = computeCharge(level, pos);
            if (newCharge != state.getValue(CHARGE)) {
                level.scheduleTick(pos, this, 1);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int newCharge = computeCharge(level, pos);
        if (newCharge != state.getValue(CHARGE) || (newCharge > 0) != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(CHARGE, newCharge).setValue(POWERED, newCharge > 0), Block.UPDATE_ALL);
        }
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return Shapes.block();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean intersects) {
        if (!state.getValue(POWERED) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return;
        }
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            boolean isPlayer = living instanceof Player;
            // Trigger immediately on contact when not in post-hit invulnerability frames
            if (living.invulnerableTime > 10) {
                return;
            }
            if (!isPlayer && living.getHealth() <= 2.0f && (living.tickCount % 10 != 0)) {
                return;
            }

            // Apply shock damage FIRST so knockback applied right after is never overwritten!
            if (isPlayer) {
                living.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), 2.0f);
            } else if (living.getHealth() > 2.0f) {
                // Non-lethal containment shock for prized dinosaurs & mobs
                living.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), 1.0f);
            }

            Vec3 away = living.position().subtract(pos.getX() + 0.5, living.getY(), pos.getZ() + 0.5);
            Vec3 horiz = new Vec3(away.x, 0.0, away.z);
            if (horiz.lengthSqr() < 0.001) {
                Vec3 look = living.getLookAngle();
                horiz = new Vec3(-look.x, 0.0, -look.z);
                if (horiz.lengthSqr() < 0.001) {
                    horiz = new Vec3(0.5, 0.0, 0.5);
                }
            }
            Vec3 push = horiz.normalize().scale(isPlayer ? 0.75 : 0.62);
            living.setDeltaMovement(push.x, Math.max(0.32, living.getDeltaMovement().y), push.z);
            living.hurtMarked = true;

            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5,
                    12, 0.35, 0.35, 0.35, 0.14);
            serverLevel.playSound(null, pos, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.BLOCKS, 0.55f, 1.85f);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED) && random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.25 + random.nextDouble() * 0.5,
                    pos.getY() + 0.3 + random.nextDouble() * 0.65,
                    pos.getZ() + 0.25 + random.nextDouble() * 0.5,
                    0.0, 0.02, 0.0);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, WATERLOGGED, POWERED, CHARGE);
    }
}
