package com.prehistorica.park;

import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * BlockEntity for the slim wall-mounted Power Breaker Box.
 */
public class PowerBreakerBlockEntity extends AbstractPowerNodeBlockEntity {
    public PowerBreakerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_BREAKER.get(), pos, state);
    }

    @Override
    public NodeKind nodeKind() {
        return NodeKind.BREAKER;
    }

    @Override
    public Vec3 getTerminalOffset() {
        BlockState st = getBlockState();
        Direction facing = st.hasProperty(PowerBreakerBlock.FACING) ? st.getValue(PowerBreakerBlock.FACING) : Direction.NORTH;
        return switch (facing) {
            case SOUTH -> new Vec3(0.5, 0.94, 0.14);
            case WEST -> new Vec3(0.86, 0.94, 0.5);
            case EAST -> new Vec3(0.14, 0.94, 0.5);
            default -> new Vec3(0.5, 0.94, 0.86);
        };
    }

    public boolean isBreakerOn() {
        BlockState st = getBlockState();
        return st.getBlock() instanceof PowerBreakerBlock && st.getValue(PowerBreakerBlock.ENABLED);
    }

    public void applyGridResult(boolean powered, GridSource source) {
        GridSource shown = (isBreakerOn() && powered) ? source : GridSource.OFF;
        setGridState(isBreakerOn() && powered, shown);
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockState st = getBlockState();
        if (st.getBlock() instanceof PowerBreakerBlock && st.getValue(PowerBreakerBlock.POWER_SOURCE) != shown) {
            level.setBlock(worldPosition, st.setValue(PowerBreakerBlock.POWER_SOURCE, shown), Block.UPDATE_CLIENTS);
        }
    }
}
