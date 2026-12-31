package com.prehistorica.museum;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Lightweight invisible seat entity spawned when a player sits on a Park Bench.
 */
public class BenchSeatEntity extends Entity {
    public BenchSeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvisible(true);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return false;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        // Bench seat spawned at blockY + 0.3375 => seat surface at 0.3375 + 0.20 = 0.5375 (8.6/16)
        return new Vec3(0.0, 0.20, 0.0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            BlockState state = this.level().getBlockState(this.blockPosition());
            if (!this.isVehicle() || !(state.getBlock() instanceof ParkBenchBlock)) {
                this.discard();
            }
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        BlockPos pos = this.blockPosition();
        BlockState state = this.level().getBlockState(pos);
        if (state.getBlock() instanceof ParkBenchBlock && state.hasProperty(ParkBenchBlock.FACING)) {
            Direction facing = state.getValue(ParkBenchBlock.FACING);
            BlockPos front = pos.relative(facing);
            if (this.level().getBlockState(front).getCollisionShape(this.level(), front).isEmpty()
                    && this.level().getBlockState(front.above()).getCollisionShape(this.level(), front.above()).isEmpty()) {
                return new Vec3(
                        pos.getX() + 0.5 + facing.getStepX() * 0.75,
                        pos.getY() + 0.05,
                        pos.getZ() + 0.5 + facing.getStepZ() * 0.75
                );
            }
        }
        return new Vec3(pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5);
    }
}
