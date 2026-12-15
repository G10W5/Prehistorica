package com.prehistorica.park;

import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * BlockEntity for the Power Breaker Box.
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
        return new Vec3(0.5, 0.94, 0.5);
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
