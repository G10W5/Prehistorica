package com.prehistorica.park;

import com.prehistorica.entity.DinoEntity;
import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * BlockEntity owned by the BASE block of each Electric Fence Pole.
 * Manages pole height, direct Redstone checks, exact 3D diagonal wire barrier collision,
 * non-lethal containment electric shock, and live ambient wire sparks.
 */
public class ElectricFencePoleBlockEntity extends AbstractPowerNodeBlockEntity {
    private int poleHeight = ElectricFencePoleBlock.DEFAULT_HEIGHT;
    private int redstoneTickOffset = 0;

    public ElectricFencePoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_FENCE_POLE.get(), pos, state);
        this.redstoneTickOffset = Math.abs(pos.hashCode()) % 10;
    }

    @Override
    public NodeKind nodeKind() {
        return NodeKind.POLE;
    }

    @Override
    public Vec3 getTerminalOffset() {
        return new Vec3(0.5, poleHeight - 0.55, 0.5);
    }

    @Override
    public int getPoleHeight() {
        return poleHeight;
    }

    public void setPoleHeight(int height) {
        int clamped = Math.clamp(height, 1, ElectricFencePoleBlock.MAX_HEIGHT);
        if (this.poleHeight != clamped) {
            this.poleHeight = clamped;
            syncToClients();
        }
    }

    public boolean hasDirectRedstoneSignal() {
        if (level == null) {
            return false;
        }
        for (int i = 0; i < poleHeight; i++) {
            if (level.hasNeighborSignal(worldPosition.above(i))) {
                return true;
            }
        }
        return false;
    }

    public void applyGridResult(boolean powered, GridSource source) {
        setGridState(powered, source);
        if (level == null || level.isClientSide()) {
            return;
        }
        int measured = ElectricFencePoleBlock.measurePoleHeight(level, worldPosition);
        if (measured != poleHeight) {
            this.poleHeight = measured;
        }
        for (int i = 0; i < poleHeight; i++) {
            BlockPos p = worldPosition.above(i);
            BlockState st = level.getBlockState(p);
            if (st.getBlock() instanceof ElectricFencePoleBlock && st.getValue(ElectricFencePoleBlock.POWERED) != powered) {
                level.setBlock(p, st.setValue(ElectricFencePoleBlock.POWERED, powered), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ElectricFencePoleBlockEntity pole) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        // Periodically verify pole height & grid state if directly powered or uninitialized
        if ((serverLevel.getGameTime() + pole.redstoneTickOffset) % 20 == 0) {
            int measured = ElectricFencePoleBlock.measurePoleHeight(level, pos);
            if (measured != pole.poleHeight) {
                pole.setPoleHeight(measured);
                ParkPowerGrid.recompute(serverLevel, pos);
            }
        }

        // Enforce 3D diagonal wire collision + containment shock on canonical Pole <-> Pole spans
        for (BlockPos targetPos : pole.connections) {
            if (pos.asLong() >= targetPos.asLong()) {
                continue;
            }
            if (!(serverLevel.getBlockEntity(targetPos) instanceof ElectricFencePoleBlockEntity other)) {
                continue;
            }

            int sharedH = Math.max(1, Math.min(pole.poleHeight, other.poleHeight));
            double minY = Math.min(pos.getY(), targetPos.getY()) + 0.15;
            double maxY = Math.max(pos.getY(), targetPos.getY()) + (sharedH - 1) + 0.65;
            double minX = Math.min(pos.getX(), targetPos.getX()) - 0.6;
            double maxX = Math.max(pos.getX(), targetPos.getX()) + 1.6;
            double minZ = Math.min(pos.getZ(), targetPos.getZ()) - 0.6;
            double maxZ = Math.max(pos.getZ(), targetPos.getZ()) + 1.6;

            AABB spanBox = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
            List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, spanBox);

            FenceWireRegistry.WireSegment seg = new FenceWireRegistry.WireSegment(
                    pos, targetPos, pole.poleHeight, other.poleHeight, pole.gridPowered);

            for (LivingEntity living : entities) {
                if (!living.isAlive()) {
                    continue;
                }
                if (living instanceof Player p && (p.isCreative() || p.isSpectator())) {
                    continue;
                }
                if (living.getBoundingBox().maxY < minY || living.getBoundingBox().minY > maxY) {
                    continue;
                }

                FenceWireRegistry.SegmentHit hit = FenceWireRegistry.closestPointXZ(
                        living.getX(), living.getZ(), living.xo, living.zo, seg);

                // Ignore right inside the pole shaft cylinders themselves (pole blocks handle solid shape)
                if (hit.t() < 0.04 || hit.t() > 0.96) {
                    if (hit.distXZ() < 0.25) {
                        continue;
                    }
                }

                double clearance = living.getBbWidth() * 0.5 + 0.14;
                if (hit.distXZ() < clearance) {
                    // Push entity cleanly back onto its approaching side of the wire span
                    double pushOut = clearance - hit.distXZ() + 0.08;
                    living.setPos(living.getX() + hit.normalX() * pushOut, living.getY(), living.getZ() + hit.normalZ() * pushOut);

                    if (pole.gridPowered) {
                        boolean isPlayer = living instanceof Player;
                        if (living.getInvulnerableTime() <= 10) {
                            if (isPlayer) {
                                living.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), 2.0f);
                            } else if (living.getHealth() > 2.0f) {
                                living.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), 1.0f);
                            }
                            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                    hit.closestX(), Math.max(minY + 0.3, Math.min(maxY - 0.2, living.getY() + living.getBbHeight() * 0.5)), hit.closestZ(),
                                    10, 0.25, 0.25, 0.25, 0.12);
                            serverLevel.playSound(null, pos, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.BLOCKS, 0.55f, 1.85f);
                        }
                        double repelSpeed = isPlayer ? 0.65 : 0.60;
                        living.setDeltaMovement(hit.normalX() * repelSpeed, Math.max(0.28, living.getDeltaMovement().y), hit.normalZ() * repelSpeed);
                        living.needsSync = true;
                        if (living instanceof DinoEntity dino) {
                            dino.onElectricFenceShock(hit.normalX(), hit.normalZ());
                        }
                    } else {
                        // Physical wire barrier even when unpowered (stops casual walk-through)
                        Vec3 vel = living.getDeltaMovement();
                        double dot = vel.x * hit.normalX() + vel.z * hit.normalZ();
                        if (dot < 0) {
                            living.setDeltaMovement(vel.x - dot * hit.normalX(), vel.y, vel.z - dot * hit.normalZ());
                            living.needsSync = true;
                        }
                    }
                }
            }

            // Ambient sparks along energized wires
            if (pole.gridPowered && serverLevel.getRandom().nextInt(36) == 0) {
                double t = serverLevel.getRandom().nextDouble();
                int strand = serverLevel.getRandom().nextInt(sharedH);
                double sx = Mth.lerp(t, pos.getX() + 0.5, targetPos.getX() + 0.5);
                double sz = Mth.lerp(t, pos.getZ() + 0.5, targetPos.getZ() + 0.5);
                double sy = Mth.lerp(t, pos.getY(), targetPos.getY()) + strand + 0.45;
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, sx, sy, sz, 2, 0.08, 0.08, 0.08, 0.03);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("PoleHeight", poleHeight);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        poleHeight = Math.clamp(input.getIntOr("PoleHeight", ElectricFencePoleBlock.DEFAULT_HEIGHT), 1, ElectricFencePoleBlock.MAX_HEIGHT);
    }
}
